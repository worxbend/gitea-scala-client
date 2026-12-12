package io.worxbend.gitea4s.backend.zio

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.{
  ArchiveParams,
  ContentsParams,
  GiteaDownloadRequest,
  GiteaRequests,
  GiteaResponseMapper
}
import io.worxbend.gitea4s.internal.http.ErrorBodyTruncation
import sttp.capabilities.zio.ZioStreams
import sttp.client4.*
import sttp.model.HeaderNames
import zio.{Chunk, Clock, Duration, Exit, Fiber, IO, Scope, Task, Unsafe, ZIO, durationInt}
import zio.stream.ZStream

import java.util.concurrent.TimeoutException

/** Streaming binary downloads, exposed only on `backend-zio`.
  *
  * Unlike `GiteaClient`'s `repos.rawFile` / `repos.mediaFile` / `repos.archive`,
  * which buffer the whole body into a `Chunk[Byte]`, these stream the response
  * lazily as `ZStream[Any, GiteaError, Byte]`, so large files and archives never
  * have to fit in memory. This requires a `ZioStreams` stream backend, which the
  * OkHttp bridge cannot provide — hence it lives here rather than on
  * `GiteaClient`.
  *
  * The returned stream is consume-once. Nothing happens until it is run; running
  * it sends the request and hands the still-open HTTP response to the stream,
  * which from that point owns the connection. The connection is released when the
  * stream reaches its end, fails, or the scope it runs in closes — so an early
  * exit such as `runHead`, `take(n)` or interruption cancels the download instead
  * of reading the rest of the body. An interruption before the response headers
  * arrive waits for them, bounded by `GiteaConfig.timeout` (the JDK request
  * timeout) per request, including each redirect that is followed; once the
  * headers are in, it cancels at once. The value cannot be
  * replayed: running it a second time sends a second request rather than
  * re-reading the first response.
  *
  * These streams are not retried: a partially consumed body cannot be safely
  * replayed. Use the buffered `GiteaClient` methods where retry matters.
  *
  * They also emit no `GiteaObserver` events. The request is sent straight at
  * the backend rather than through `GiteaRequestExecutor`, which is what owns
  * the observer — so a configured observer sees every `GiteaClient` call and
  * none of these.
  *
  * A stalled download fails rather than hanging. The budget measures the gap
  * between chunks, not the total download time, so an archive that takes an
  * hour to arrive is never penalised as long as it keeps arriving — see
  * [[ZioGiteaDownloads.stallTimeout]]. A non-2xx answer whose error body
  * stalls or breaks before it is read fails with that `TransportError` rather
  * than the `GiteaError` its status maps to.
  */
trait GiteaDownloads:
  /** Streams `filepath` of `owner/repo` from `GET /repos/{owner}/{repo}/raw/{filepath}`,
    * at the ref named in `params` (the default branch when unset).
    *
    * A non-2xx answer fails the stream with the `GiteaError` its status maps to;
    * a body that stalls fails it with `TransportError(TimeoutException)`. A
    * non-2xx answer whose error body stalls or breaks before it is read fails
    * with that `TransportError` instead of the status-mapped error.
    */
  def rawFile(
      owner: String,
      repo: String,
      filepath: String,
      params: ContentsParams = ContentsParams.default
  ): ZStream[Any, GiteaError, Byte]

  /** Streams `filepath` of `owner/repo` from `GET /repos/{owner}/{repo}/media/{filepath}`,
    * resolving Git LFS pointers to their content, at the ref named in `params`.
    *
    * Fails like [[rawFile]]: a non-2xx answer with its mapped `GiteaError`, a
    * stalled body with `TransportError(TimeoutException)`.
    */
  def mediaFile(
      owner: String,
      repo: String,
      filepath: String,
      params: ContentsParams = ContentsParams.default
  ): ZStream[Any, GiteaError, Byte]

  /** Streams an archive of `owner/repo` from `GET /repos/{owner}/{repo}/archive/{archive}`,
    * where `archive` names a ref plus format, such as `main.zip` or `v1.0.tar.gz`.
    *
    * Fails like [[rawFile]]: a non-2xx answer with its mapped `GiteaError`, a
    * stalled body with `TransportError(TimeoutException)`.
    */
  def archive(
      owner: String,
      repo: String,
      archive: String,
      params: ArchiveParams = ArchiveParams.default
  ): ZStream[Any, GiteaError, Byte]

final class ZioGiteaDownloads private (
    config: GiteaConfig,
    backend: StreamBackend[Task, ZioStreams],
    stallTimeout: Duration
) extends GiteaDownloads:
  /** Uses the standard stall budget; callers do not configure it per download. */
  def this(config: GiteaConfig, backend: StreamBackend[Task, ZioStreams]) =
    this(config, backend, ZioGiteaDownloads.stallTimeout)

  override def rawFile(
      owner: String,
      repo: String,
      filepath: String,
      params: ContentsParams = ContentsParams.default
  ): ZStream[Any, GiteaError, Byte] =
    stream(GiteaRequests.rawFileDownload(config, owner, repo, filepath, params))

  override def mediaFile(
      owner: String,
      repo: String,
      filepath: String,
      params: ContentsParams = ContentsParams.default
  ): ZStream[Any, GiteaError, Byte] =
    stream(GiteaRequests.mediaFileDownload(config, owner, repo, filepath, params))

  override def archive(
      owner: String,
      repo: String,
      archive: String,
      params: ArchiveParams = ArchiveParams.default
  ): ZStream[Any, GiteaError, Byte] =
    stream(GiteaRequests.archiveDownload(config, owner, repo, archive, params))

  private type ResponseBytes = ZStream[Any, Throwable, Byte]

  private def stream(descriptor: GiteaDownloadRequest): ZStream[Any, GiteaError, Byte] =
    // sttp cancels the JDK publisher only when send ends abnormally. unwrap would
    // yield between that success and the body channel, so a pending interrupt in
    // the gap never installs the subscription finalizer. Fetch and the first pull
    // stay in one uninterruptible region until that finalizer is on the scope.
    ZStream.unwrapScoped[Any] {
      ZIO.uninterruptible {
        fetch(descriptor).flatMap(openResponse)
      }
    }

  private def openResponse(
      response: Response[ResponseBytes]
  ): ZIO[Scope, GiteaError, ZStream[Any, GiteaError, Byte]] =
    // Both outcomes arm the body the same way, so an error body is released on
    // the same scope and bounded by the same stall budget as a download.
    response.body
      .mapError(GiteaError.TransportError.apply)
      .toPull
      .flatMap(armPull)
      .map(protectBody)
      .map(body => if response.isSuccess then body else failWithErrorBody(response, body))

  private def failWithErrorBody(
      response: Response[ResponseBytes],
      errorBody: ZStream[Any, GiteaError, Byte]
  ): ZStream[Any, GiteaError, Byte] =
    ZStream.fromZIO(
      errorBody
        .take(ErrorBodyTruncation.errorBodyStreamLimitBytes)
        .runCollect
        .flatMap { bytes =>
          Clock.instant.flatMap(now =>
            ZIO.fail(GiteaResponseMapper.bytesToError(response.copy(body = bytes.toArray), now))
          )
        }
    )

  private def armPull(
      pull: ZIO[Any, Option[GiteaError], Chunk[Byte]]
  ): ZIO[Scope, GiteaError, ZStream[Any, GiteaError, Byte]] =
    ZIO.runtime[Any].flatMap { runtime =>
      // toPull only registers executor close. The subscription finalizer is
      // created when the pull runs, which suspends at the first unread byte.
      // The pull must be interruptible: this region is not, and a child that
      // copied that flag would ignore the scope's fiber.interrupt.
      Unsafe.unsafe { unsafe ?=>
        runtime.unsafe.runOrFork(pull.interruptible)
      } match
        case Right(exit) => streamFromExit(pull, exit)
        case Left(fiber) => ZIO.addFinalizer(fiber.interrupt).as(streamFromFiber(pull, fiber))
    }

  private def streamFromFiber(
      pull: ZIO[Any, Option[GiteaError], Chunk[Byte]],
      fiber: Fiber.Runtime[Option[GiteaError], Chunk[Byte]]
  ): ZStream[Any, GiteaError, Byte] =
    ZStream.unwrap(fiber.await.flatMap(streamFromExit(pull, _)))

  private def streamFromExit(
      pull: ZIO[Any, Option[GiteaError], Chunk[Byte]],
      exit: Exit[Option[GiteaError], Chunk[Byte]]
  ): ZIO[Any, GiteaError, ZStream[Any, GiteaError, Byte]] =
    exit match
      case Exit.Success(chunk) =>
        ZIO.succeed(ZStream.fromChunk(chunk) ++ ZStream.repeatZIOChunkOption(pull))
      case Exit.Failure(cause) =>
        cause.failureOrCause match
          case Left(Some(error)) => ZIO.fail(error)
          case Left(None)        => ZIO.succeed(ZStream.empty)
          case Right(other)      => ZIO.failCause(other)

  private def fetch(descriptor: GiteaDownloadRequest): IO[GiteaError, Response[ResponseBytes]] =
    // The unsafe response description transfers the open body to the returned stream.
    // Safe variants close it when their callback returns. The "always" variant hands
    // over non-2xx bodies too, so openResponse reads them with a cap and a stall
    // budget instead of sttp buffering them whole. Followed 3xx redirects are
    // drained with `ignore` so FollowRedirectsBackend never discards an unsubscribed
    // JDK publisher and leaks its connection. Suspended so a backend whose send
    // throws fails the stream with a TransportError instead of a defect.
    ZIO
      .suspend {
        val request = GiteaRequests.binaryGet(config, descriptor)
        request
          .response(downloadResponse(request.options.followRedirects))
          .send(backend)
      }
      .mapError(GiteaError.TransportError.apply)

  private def downloadResponse(followRedirects: Boolean): StreamResponseAs[ResponseBytes, ZioStreams] =
    fromMetadata(
      ignore.map(_ => ZStream.empty: ResponseBytes),
      ConditionalResponseAs(
        meta => !(followRedirects && meta.isRedirect && meta.header(HeaderNames.Location).isDefined),
        asStreamAlwaysUnsafe(ZioStreams)
      )
    )

  private def protectBody(bytes: ZStream[Any, GiteaError, Byte]): ZStream[Any, GiteaError, Byte] =
    // The JDK request timeout stops applying once headers arrive. Bound each
    // subsequent pull so stalled bodies fail without limiting total download time.
    // Timeout stays outside the armed pull: its race suspends before the body
    // subscription exists, which would leave that subscription unguarded.
    bytes.timeoutFail(ZioGiteaDownloads.stalled(stallTimeout))(stallTimeout)

object ZioGiteaDownloads:
  /** How long a running download may go without producing a single byte.
    *
    * Deliberately generous: this is a backstop against a connection that has
    * stopped producing, not a latency target.
    */
  val stallTimeout: Duration = 5.minutes

  /** Builds a downloader with a shorter budget, so the stall path can be
    * exercised against a real clock instead of racing a `TestClock`.
    */
  private[zio] def withStallTimeout(
      config: GiteaConfig,
      backend: StreamBackend[Task, ZioStreams],
      stallTimeout: Duration
  ): ZioGiteaDownloads =
    new ZioGiteaDownloads(config, backend, stallTimeout)

  private def stalled(after: Duration): GiteaError =
    GiteaError.TransportError(
      new TimeoutException(s"Gitea download produced no data for $after")
    )
