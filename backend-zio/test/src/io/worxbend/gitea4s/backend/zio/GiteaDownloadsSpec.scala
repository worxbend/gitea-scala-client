package io.worxbend.gitea4s.backend.zio

import io.worxbend.gitea4s.{CredentialHeaders, GiteaConfig}
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.{ContentsParams, GiteaRequests}
import io.worxbend.gitea4s.internal.http.ErrorBodyTruncation
import io.worxbend.gitea4s.model.Auth
import sttp.capabilities.Effect
import sttp.capabilities.zio.ZioStreams
import sttp.client4.*
import sttp.client4.impl.zio.RIOMonadAsyncError
import sttp.client4.testing.{ResponseStub, StreamBackendStub}
import sttp.model.{Header, HeaderNames, StatusCode}
import sttp.monad.MonadError
import zio.{Chunk, Clock, Duration, Promise, Ref, Task, ZIO, durationInt}
import zio.stream.ZStream
import zio.test.*

import java.nio.charset.StandardCharsets
import java.time.Instant
import java.util.concurrent.TimeoutException

object GiteaDownloadsSpec extends ZIOSpecDefault:
  private val config = GiteaConfig.default(uri"https://gitea.example", Auth.Token("secret"))

  private def utf8Body(text: String): ZStream[Any, Throwable, Byte] =
    ZStream.fromChunk(Chunk.fromArray(text.getBytes(StandardCharsets.UTF_8)))

  private val awaitPendingSleep: ZIO[Any, Nothing, Unit] =
    (ZIO.yieldNow *> TestClock.sleeps).repeatUntil(_.nonEmpty).unit

  private def awaitSleepsAndAdjust(step: Duration, stallBudget: Duration): ZIO[Any, Nothing, Unit] =
    Clock.instant.flatMap { now =>
      val stepDeadline = now.plus(step)
      val stallDeadline = now.plus(stallBudget)
      (ZIO.yieldNow *> TestClock.sleeps)
        .repeatUntil(sleeps => sleeps.contains(stepDeadline) && sleeps.contains(stallDeadline)) *>
        TestClock.adjust(step)
    }

  private def streamStub: StreamBackendStub[Task, ZioStreams]#WhenRequest =
    StreamBackendStub[Task, ZioStreams](new RIOMonadAsyncError[Any]).whenAnyRequest

  private def stubBackend(body: ZStream[Any, Throwable, Byte]): StreamBackend[Task, ZioStreams] =
    streamStub.thenRespond(ResponseStub.adjust(body))

  private def stubBackend(body: ZStream[Any, Throwable, Byte], status: StatusCode): StreamBackend[Task, ZioStreams] =
    streamStub.thenRespond(ResponseStub.adjust(body, status))

  /** A backend that throws from `send` itself instead of returning a failed effect. */
  private def throwingBackend(failure: Throwable): StreamBackend[Task, ZioStreams] =
    new StreamBackend[Task, ZioStreams]:
      override def send[T](request: GenericRequest[T, ZioStreams & Effect[Task]]): Task[Response[T]] =
        throw failure
      override def close(): Task[Unit] = ZIO.unit
      override def monad: MonadError[Task] = new RIOMonadAsyncError[Any]

  /** Answers every request with an empty body and remembers the last one sent. */
  private def recordingBackend(
      sent: Ref[Option[GenericRequest[?, ?]]]
  ): StreamBackend[Task, ZioStreams] =
    val body: ZStream[Any, Throwable, Byte] = ZStream.empty
    streamStub.thenRespondF(request => sent.set(Some(request)).as(ResponseStub.adjust(body)))

  /** Runs `download` against a recording backend and returns the request it sent. */
  private def sentRequest(
      download: GiteaDownloads => ZStream[Any, GiteaError, Byte]
  ): ZIO[Any, GiteaError, Option[GenericRequest[?, ?]]] =
    for
      sent <- Ref.make(Option.empty[GenericRequest[?, ?]])
      _ <- download(ZioGiteaDownloads(config, recordingBackend(sent))).runDrain
      request <- sent.get
    yield request

  def spec: Spec[TestEnvironment, Any] =
    suite("GiteaDownloads")(
      test("streams raw file bytes from a successful response") {
        val payload = Chunk[Byte](1, 2, 3, 4, 5)
        val body: ZStream[Any, Throwable, Byte] = ZStream.fromChunk(payload)

        ZioGiteaDownloads(config, stubBackend(body))
          .rawFile("alice", "api", "README.md")
          .runCollect
          .map(bytes => assertTrue(bytes == payload))
      },
      test("maps a request failure to a transport error retaining its cause") {
        val cause = new java.io.IOException("connection refused")
        val backend = streamStub.thenRespondF(_ => ZIO.fail(cause))

        ZioGiteaDownloads(config, backend)
          .rawFile("alice", "api", "README.md")
          .runCollect
          .either
          .map {
            case Left(GiteaError.TransportError(error)) => assertTrue(error.getCause == cause)
            case other => assertNever(s"expected a transport error, got $other")
          }
      },
      test("maps a backend whose send throws to a transport error retaining the thrown cause") {
        val failure = new IllegalStateException("backend closed")

        ZioGiteaDownloads(config, throwingBackend(failure))
          .rawFile("alice", "api", "README.md")
          .runCollect
          .either
          .map {
            case Left(GiteaError.TransportError(cause)) => assertTrue(cause eq failure)
            case other => assertNever(s"expected a transport error, got $other")
          }
      },
      test("preserves the cause of a response body failure as a transport error") {
        val cause = new java.io.IOException("response body disconnected")
        val body: ZStream[Any, Throwable, Byte] = ZStream.fail(cause)

        ZioGiteaDownloads(config, stubBackend(body))
          .mediaFile("alice", "api", "image.png")
          .runCollect
          .either
          .map(result => assertTrue(result == Left(GiteaError.TransportError(cause))))
      },
      test("emits initial bytes before TransportError and releases body when a 2xx body fails mid-stream") {
        val cause = new java.io.IOException("stream reset mid-body")
        val initialBytes = Chunk[Byte](1, 2, 3)

        for
          received <- Ref.make(Chunk.empty[Byte])
          released <- Ref.make(false)
          body = ZStream
            .acquireReleaseWith(ZIO.unit)(_ => released.set(true))
            .flatMap(_ => ZStream.fromChunk(initialBytes) ++ ZStream.fail(cause))
          result <- ZioGiteaDownloads(config, stubBackend(body))
            .rawFile("alice", "api", "README.md")
            .runForeachChunk(chunk => received.update(_ ++ chunk))
            .either
          bytes <- received.get
          wasReleased <- released.get
        yield assertTrue(
          bytes == initialBytes,
          result == Left(GiteaError.TransportError(cause)),
          wasReleased
        )
      },
      test("releases the response body when interrupted after the response and before the body starts") {
        // sttp cancels an unsafe JDK publisher only when send ends abnormally. ZStream.unwrap
        // yields between that successful send and the body channel, so a pending interrupt
        // in the gap never installs the body finalizer.
        def untilInterrupted: ZIO[Any, Nothing, Unit] =
          ZIO.descriptor.flatMap { descriptor =>
            if descriptor.interrupters.nonEmpty then ZIO.unit
            else ZIO.yieldNow *> untilInterrupted
          }

        for
          released <- Ref.make(0)
          responseReady <- Promise.make[Nothing, Unit]
          body = ZStream.unwrapScoped {
            ZIO.acquireRelease(ZIO.unit)(_ => released.update(_ + 1)).as(ZStream.never)
          }
          backend =
            streamStub.thenRespondF { _ =>
              ZIO.uninterruptible {
                responseReady.succeed(()) *> untilInterrupted.as(ResponseStub.adjust(body))
              }
            }
          fiber <-
            ZioGiteaDownloads(config, backend).rawFile("alice", "api", "README.md").runDrain.fork
          _ <- responseReady.await
          _ <- fiber.interruptFork
          exit <- fiber.await
          releaseCount <- released.get
        yield assertTrue(exit.isInterrupted, releaseCount == 1)
      },
      test("releases the response body when the stream is consumed only partially") {
        for
          released <- Ref.make(0)
          reachedEnd <- Ref.make(false)
          // The tail runs only if something keeps pulling past the first chunk, so it
          // detects a release that drains the rest of the body instead of cancelling it.
          body = (ZStream.fromChunk(Chunk[Byte](1, 2, 3)) ++ ZStream.fromZIO(reachedEnd.set(true)).drain)
            .ensuring(released.update(_ + 1))
          head <- ZioGiteaDownloads(config, stubBackend(body)).archive("alice", "api", "main.zip").runHead
          releaseCount <- released.get
          drained <- reachedEnd.get
        yield assertTrue(head.contains(1.toByte), releaseCount == 1, !drained)
      },
      test("fails a download that stops producing instead of hanging") {
        // This path sends straight at the backend, outside the executor's
        // attempt budget, and `readTimeout` reaches the JDK as
        // `HttpRequest.timeout`, which stops applying once headers arrive.
        // Only the stall timeout stops a server that answers 200 and then goes
        // quiet from holding the consumer open forever.
        val body: ZStream[Any, Throwable, Byte] = ZStream.fromChunk(Chunk[Byte](1, 2, 3)) ++ ZStream.fromZIO(ZIO.never)

        for
          fiber <- ZioGiteaDownloads
            .withStallTimeout(config, stubBackend(body), 200.millis)
            .archive("alice", "api", "main.zip")
            .runCollect
            .either
            .fork
          _ <- awaitPendingSleep
          _ <- TestClock.adjust(200.millis)
          result <- fiber.join
        yield result match
          case Left(GiteaError.TransportError(cause: TimeoutException)) =>
            assertTrue(cause.getMessage == "Gitea download produced no data for PT0.2S")
          case other => assertNever(s"expected a stall timeout, got $other")
      },
      test("succeeds when chunks arrive with inter-chunk gaps shorter than stallTimeout whose total exceeds it") {
        val stallBudget = 200.millis
        val chunkGap = 150.millis
        val firstChunk = Chunk[Byte](1, 2)
        val secondChunk = Chunk[Byte](3, 4)
        val thirdChunk = Chunk[Byte](5, 6)

        def delayedChunk(bytes: Chunk[Byte]): ZStream[Any, Throwable, Byte] =
          ZStream.fromZIO(ZIO.sleep(chunkGap).as(bytes)).flatMap(ZStream.fromChunk)

        val body: ZStream[Any, Throwable, Byte] =
          ZStream.fromChunk(firstChunk) ++ delayedChunk(secondChunk) ++ delayedChunk(thirdChunk)

        for
          fiber <- ZioGiteaDownloads
            .withStallTimeout(config, stubBackend(body), stallBudget)
            .archive("alice", "api", "main.zip")
            .runCollect
            .either
            .fork
          _ <- awaitSleepsAndAdjust(chunkGap, stallBudget)
          _ <- awaitSleepsAndAdjust(chunkGap, stallBudget)
          result <- fiber.join
        yield assertTrue(result == Right(firstChunk ++ secondChunk ++ thirdChunk))
      },
      test("succeeds when the first chunk arrives asynchronously before the stall timeout") {
        val stallBudget = 200.millis
        val firstDelay = 100.millis
        val firstChunk = Chunk[Byte](1, 2)
        val secondChunk = Chunk[Byte](3, 4)
        val body: ZStream[Any, Throwable, Byte] =
          ZStream.fromZIO(ZIO.sleep(firstDelay).as(firstChunk)).flatMap(ZStream.fromChunk) ++
            ZStream.fromChunk(secondChunk)

        for
          fiber <- ZioGiteaDownloads
            .withStallTimeout(config, stubBackend(body), stallBudget)
            .rawFile("alice", "api", "README.md")
            .runCollect
            .either
            .fork
          _ <- awaitSleepsAndAdjust(firstDelay, stallBudget)
          result <- fiber.join
        yield assertTrue(result == Right(firstChunk ++ secondChunk))
      },
      test("returns an empty chunk when an async first pull finishes empty before the stall timeout") {
        val stallBudget = 200.millis
        val firstDelay = 100.millis
        val body: ZStream[Any, Throwable, Byte] = ZStream.fromZIO(ZIO.sleep(firstDelay)).drain

        for
          fiber <- ZioGiteaDownloads
            .withStallTimeout(config, stubBackend(body), stallBudget)
            .rawFile("alice", "api", "README.md")
            .runCollect
            .either
            .fork
          _ <- awaitSleepsAndAdjust(firstDelay, stallBudget)
          result <- fiber.join
        yield assertTrue(result == Right(Chunk.empty))
      },
      test("surfaces TransportError and releases body when an async first pull fails before the stall timeout") {
        val stallBudget = 200.millis
        val firstDelay = 100.millis
        val ioException = new java.io.IOException("async first pull failed")

        for
          released <- Ref.make(false)
          body = ZStream
            .acquireReleaseWith(ZIO.unit)(_ => released.set(true))
            .flatMap(_ =>
              ZStream
                .fromZIO(ZIO.sleep(firstDelay) *> ZIO.fail(ioException))
                .flatMap(_ => ZStream.fromChunk(Chunk.empty[Byte]))
            )
          fiber <- ZioGiteaDownloads
            .withStallTimeout(config, stubBackend(body), stallBudget)
            .rawFile("alice", "api", "README.md")
            .runCollect
            .either
            .fork
          _ <- awaitSleepsAndAdjust(firstDelay, stallBudget)
          result <- fiber.join
          wasReleased <- released.get
        yield assertTrue(result == Left(GiteaError.TransportError(ioException)), wasReleased)
      },
      test("maps a non-2xx download response to a typed GiteaError") {
        val errorBody = """{"message":"repository does not exist"}"""
        val backend = stubBackend(utf8Body(errorBody), StatusCode.NotFound)

        ZioGiteaDownloads(config, backend)
          .archive("alice", "api", "main.zip")
          .runCollect
          .either
          // A typed error, not a TransportError wrapping a stream failure: the error body
          // is read and mapped before the stream fails.
          .map(result => assertTrue(result == Left(GiteaError.NotFound("repository does not exist", errorBody))))
      },
      test("anchors a 429 Retry-After delay to the ZIO clock") {
        val fixed = Instant.parse("2026-01-01T00:00:00Z")
        val response = ResponseStub.adjust(utf8Body("slow down"), StatusCode.TooManyRequests, Seq(Header(HeaderNames.RetryAfter, "30")))
        val backend = streamStub.thenRespond(response)

        for
          _ <- TestClock.setTime(fixed)
          result <- ZioGiteaDownloads(config, backend).rawFile("alice", "api", "README.md").runCollect.either
        yield assertTrue(result == Left(GiteaError.RateLimited(Some(fixed.plusSeconds(30)), "slow down")))
      },
      test("fails a non-2xx response whose error body never ends instead of hanging") {
        val body = utf8Body("partial") ++ ZStream.fromZIO(ZIO.never)
        val backend = stubBackend(body, StatusCode.InternalServerError)

        for
          fiber <- ZioGiteaDownloads
            .withStallTimeout(config, backend, 200.millis)
            .archive("alice", "api", "main.zip")
            .runCollect
            .either
            .fork
          _ <- awaitPendingSleep
          _ <- TestClock.adjust(200.millis)
          result <- fiber.join
        yield
          val stallMessage = result.left.toOption.collect {
            case GiteaError.TransportError(cause: TimeoutException) => cause.getMessage
          }
          assertTrue(stallMessage == Some("Gitea download produced no data for PT0.2S"))
      },
      test("surfaces TransportError when a non-2xx error body fails mid-stream") {
        val ioException = new java.io.IOException("error stream reset")
        val body = utf8Body("partial") ++ ZStream.fail(ioException)
        val backend = stubBackend(body, StatusCode.InternalServerError)

        ZioGiteaDownloads(config, backend)
          .archive("alice", "api", "main.zip")
          .runCollect
          .either
          .map(result => assertTrue(result == Left(GiteaError.TransportError(ioException))))
      },
      test("caps an endless non-2xx error body instead of reading it whole") {
        for
          released <- Ref.make(false)
          body: ZStream[Any, Throwable, Byte] = ZStream
            .acquireReleaseWith(ZIO.unit)(_ => released.set(true))
            .flatMap(_ => ZStream.repeat('x'.toByte))
          backend = stubBackend(body, StatusCode.InternalServerError)
          result <- ZioGiteaDownloads(config, backend)
            .rawFile("alice", "api", "README.md")
            .runCollect
            .either
          wasReleased <- released.get
        yield assertTrue(
          result == Left(GiteaError.ServerError(500, "x" * GiteaError.maxBodyChars)),
          wasReleased
        )
      },
      test("reads one lookahead byte on streaming error bodies without draining trailing data") {
        val utf8Char = Chunk.fromArray("\u20AC".getBytes(StandardCharsets.UTF_8))
        val straddlingPrefix = Chunk.fill(ErrorBodyTruncation.errorBodyLimitBytes - 2)('a'.toByte)
        val exactEofBody =
          Chunk.fill(ErrorBodyTruncation.errorBodyLimitBytes - utf8Char.length)('a'.toByte) ++ utf8Char
        val trailing = Chunk.fromArray("trailing".getBytes(StandardCharsets.UTF_8))

        for
          pulledLookahead <- Ref.make(false)
          pulledTrailing <- Ref.make(false)
          straddlingStream: ZStream[Any, Throwable, Byte] =
            ZStream.fromChunk(straddlingPrefix ++ utf8Char.take(2)) ++
              ZStream.fromZIO(pulledLookahead.set(true)).drain ++
              ZStream.fromChunk(utf8Char.drop(2)) ++
              ZStream.fromZIO(pulledTrailing.set(true)).drain ++
              ZStream.fromChunk(trailing)
          straddlingResult <- ZioGiteaDownloads(config, stubBackend(straddlingStream, StatusCode.InternalServerError))
            .rawFile("alice", "api", "README.md")
            .runCollect
            .either
          exactEofResult <- ZioGiteaDownloads(
            config,
            stubBackend(ZStream.fromChunk(exactEofBody), StatusCode.InternalServerError)
          )
            .rawFile("alice", "api", "README.md")
            .runCollect
            .either
          lookaheadRead <- pulledLookahead.get
          trailingRead <- pulledTrailing.get
        yield
          // GiteaError.ServerError truncates the decoded string to GiteaError.maxBodyChars (8192 UTF-16 chars),
          // which masks byte 32766 here; the 32 KiB UTF-8 cut itself is verified in ErrorBodyTruncationSpec.
          val straddlingBody = straddlingResult.left.toOption.collect { case GiteaError.ServerError(500, b) => b }
          val exactEofText = exactEofResult.left.toOption.collect { case GiteaError.ServerError(500, b) => b }
          val expectedBody = Some("a" * GiteaError.maxBodyChars)
          assertTrue(
            lookaheadRead,
            !trailingRead,
            straddlingBody == expectedBody,
            exactEofText == expectedBody
          )
      },
      test("sends nothing until the stream runs") {
        for
          sent <- Ref.make(Option.empty[GenericRequest[?, ?]])
          download = ZioGiteaDownloads(config, recordingBackend(sent)).rawFile("alice", "api", "README.md")
          beforeRun <- sent.get
          _ <- download.runDrain
          afterRun <- sent.get
        yield assertTrue(beforeRun.isEmpty, afterRun.isDefined)
      },
      test("does not follow redirects when a one-time password is set") {
        // sttp strips Authorization on a redirect but forwards X-Gitea-OTP.
        // The buffered builders already refuse; this path sends basicRequest itself.
        def observed(downloadConfig: GiteaConfig): ZIO[Any, GiteaError, SentDownload] =
          val body: ZStream[Any, Throwable, Byte] = ZStream.empty
          for
            followRedirects <- Ref.make(Option.empty[Boolean])
            otpHeader <- Ref.make(Option.empty[String])
            backend =
              streamStub.thenRespondF { request =>
                followRedirects.set(Some(request.options.followRedirects)) *>
                  otpHeader.set(request.header(CredentialHeaders.Otp)) *>
                  ZIO.succeed(ResponseStub.adjust(body))
              }
            _ <- ZioGiteaDownloads(downloadConfig, backend).rawFile("alice", "api", "README.md").runDrain
            followed <- followRedirects.get
            sentOtp <- otpHeader.get
          yield SentDownload(followed, sentOtp)

        for
          withOtp <- observed(config.withOtp(Some("123456")))
          withoutOtp <- observed(config)
        yield assertTrue(
          withOtp == SentDownload(followRedirects = Some(false), otpHeader = Some("123456")),
          withoutOtp == SentDownload(followRedirects = Some(true), otpHeader = None)
        )
      },
      test("sends the raw file request its descriptor names") {
        val params = ContentsParams(ref = Some("main"))
        for request <- sentRequest(_.rawFile("alice", "api", "README.md", params))
        yield assertTrue(
          request.map(_.uri) == Some(GiteaRequests.rawFileDownload(config, "alice", "api", "README.md", params).uri),
          request.flatMap(_.header(HeaderNames.Authorization)) == Some("token secret"),
          request.map(_.options.readTimeout) == Some(config.timeout)
        )
      },
      test("streams an empty 2xx response body as an empty chunk") {
        val body: ZStream[Any, Throwable, Byte] = ZStream.empty

        ZioGiteaDownloads(config, stubBackend(body))
          .rawFile("alice", "api", "README.md")
          .runCollect
          .map(bytes => assertTrue(bytes.isEmpty))
      },
      test("releases the response body when interrupted mid-stream on a stalled chunk") {
        for
          firstChunkRead <- Promise.make[Nothing, Unit]
          released <- Ref.make(false)
          body = ZStream
            .acquireReleaseWith(ZIO.unit)(_ => released.set(true))
            .flatMap(_ =>
              ZStream.fromChunk(Chunk[Byte](1, 2)) ++
                ZStream.fromZIO(firstChunkRead.succeed(()) *> ZIO.never)
            )
          fiber <- ZioGiteaDownloads(config, stubBackend(body))
            .rawFile("alice", "api", "README.md")
            .runDrain
            .fork
          _ <- firstChunkRead.await
          _ <- fiber.interrupt
          wasReleased <- released.get
        yield assertTrue(wasReleased)
      },
      test("fails and releases body when a download stalls before the first byte") {
        for
          released <- Ref.make(false)
          body = ZStream.acquireReleaseWith(ZIO.unit)(_ => released.set(true)).flatMap(_ => ZStream.fromZIO(ZIO.never))
          fiber <- ZioGiteaDownloads
            .withStallTimeout(config, stubBackend(body), 150.millis)
            .rawFile("alice", "api", "README.md")
            .runDrain
            .either
            .fork
          _ <- awaitPendingSleep
          _ <- TestClock.adjust(150.millis)
          result <- fiber.join
          wasReleased <- released.get
        yield assertTrue(
          result.left.exists {
            case GiteaError.TransportError(_: TimeoutException) => true
            case _                                              => false
          },
          wasReleased
        )
      },
      test("sends the media file and archive requests their descriptors name") {
        for
          media <- sentRequest(_.mediaFile("alice", "api", "image.png"))
          archive <- sentRequest(_.archive("alice", "api", "main.zip"))
        yield assertTrue(
          media.map(_.uri) == Some(GiteaRequests.mediaFileDownload(config, "alice", "api", "image.png").uri),
          archive.map(_.uri) == Some(GiteaRequests.archiveDownload(config, "alice", "api", "main.zip").uri)
        )
      }
    ) @@ TestAspect.timeout(60.seconds)

  /** What a download request carried that decides whether a one-time password can leak on a redirect. */
  private final case class SentDownload(followRedirects: Option[Boolean], otpHeader: Option[String])
