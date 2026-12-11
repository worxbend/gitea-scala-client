package io.worxbend.gitea4s.internal

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.{GiteaRequest, GiteaResponseMapper}
import io.worxbend.gitea4s.model.Page
import io.worxbend.gitea4s.observability.{GiteaObserver, RequestEvent, RequestOutcome}
import sttp.capabilities.StreamMaxLengthExceededException
import sttp.client4.{Backend, Response, SttpClientException}
import sttp.model.StatusCode
import zio.{Clock, Exit, IO, Random, Task, UIO, ZIO}
import zio.stream.ZStream

import java.time.{Duration, Instant}
import java.util.concurrent.TimeoutException

final class GiteaRequestExecutor(
    backend: Backend[Task],
    maxRetries: Int,
    observer: GiteaObserver = GiteaObserver.noop,
    attemptTimeout: Duration = GiteaRequestExecutor.defaultAttemptTimeout
):
  private val retryBudget: Int = math.max(0, maxRetries)

  /** Runs `request`, retrying where its policy allows.
    *
    * By-name so the request — a multipart copy, a JSON encoding — is built
    * when the returned effect runs, not when the API method is called, and
    * once per run.
    */
  def send[A](request: => GiteaRequest[A]): IO[GiteaError, A] =
    ZIO.suspendSucceed {
      val built = request
      if observer eq GiteaObserver.noop then
        sendWithRetryPolicy(built, GiteaRequestExecutor.AttemptRecorder.discarding)
      else
        // The telemetry holder is allocated only when somebody is listening, so
        // the default configuration keeps the zero-overhead path it documents.
        ZIO.succeed(new GiteaRequestExecutor.Telemetry).flatMap { telemetry =>
          observed(built, telemetry, sendWithRetryPolicy(built, telemetry))
        }
    }

  /** Streams every item of a paginated listing, one lazy request per page.
    *
    * Starts at `startPage` (the first page when absent) and stops on an empty
    * page or when the server reports no next page; see
    * [[Pagination.paginatedFrom]].
    */
  private[gitea4s] def stream[A](startPage: Option[Int])(
      pageRequest: Int => GiteaRequest[Page[A]]
  ): ZStream[Any, GiteaError, A] =
    Pagination.paginatedFrom(startPage.getOrElse(1))(page => send(pageRequest(page)))

  /** Streams every item of a paginated listing from the first page. */
  private[gitea4s] def stream[A](pageRequest: Int => GiteaRequest[Page[A]]): ZStream[Any, GiteaError, A] =
    stream(None)(pageRequest)

  private def sendWithRetryPolicy[A](
      request: GiteaRequest[A],
      recorder: GiteaRequestExecutor.AttemptRecorder
  ): IO[GiteaError, A] =
    if request.retryable && retryBudget > 0 then sendWithRetries(request, attempt = 1, recorder)
    else sendOnce(request, recorder)

  private def observed[A](
      request: GiteaRequest[A],
      telemetry: GiteaRequestExecutor.Telemetry,
      call: IO[GiteaError, A]
  ): IO[GiteaError, A] =
    for
      start <- Clock.nanoTime
      exit <- call.exit
      stop <- Clock.nanoTime
      _ <- ZIO.foreachDiscard(GiteaRequestExecutor.outcomeOf(exit)) { outcome =>
        notifyObserver(
          RequestEvent(
            endpoint = request.endpoint,
            duration = Duration.ofNanos(stop - start),
            outcome = outcome,
            status = telemetry.lastStatus,
            attempts = telemetry.attempts
          )
        )
      }
      value <- exit
    yield value

  /** The observer runs disconnected under `observerBudget` so a slow or
    * blocked callback cannot delay the result. `catchAllCause` covers an
    * observer that fails; the budget covers one that never finishes, such as
    * an offer to a full `Queue`. `disconnect` puts the callback on its own
    * fiber so the timeout can interrupt it rather than wait for the next yield.
    * Observer failures are swallowed: telemetry must not change the result.
    */
  private def notifyObserver(event: RequestEvent): UIO[Unit] =
    observer
      .onComplete(event)
      .disconnect
      .timeout(GiteaRequestExecutor.observerBudget)
      .catchAllCause(_ => ZIO.unit)
      .unit

  private def sendWithRetries[A](
      request: GiteaRequest[A],
      attempt: Int,
      recorder: GiteaRequestExecutor.AttemptRecorder
  ): IO[GiteaError, A] =
    sendOnce(request, recorder).catchAll { error =>
      // Compared against the budget rather than `retryBudget + 1` attempts so
      // `maxRetries = Int.MaxValue` cannot overflow into "never retry".
      if attempt > retryBudget then ZIO.fail(error)
      else
        retryDelay(error, attempt).flatMap {
          case Some(delay) =>
            ZIO.sleep(delay) *> sendWithRetries(request, attempt + 1, recorder)
          case None =>
            ZIO.fail(error)
        }
    }

  private def sendOnce[A](
      request: GiteaRequest[A],
      recorder: GiteaRequestExecutor.AttemptRecorder
  ): IO[GiteaError, A] =
    ZIO.suspendSucceed {
      recorder.startAttempt()
      // Suspended so a backend whose `send` throws before returning an effect
      // surfaces as a `TransportError` rather than a defect.
      ZIO
        .suspend(request.request.send(backend))
        .mapError(GiteaError.TransportError.apply)
        .flatMap { response =>
          recorder.recordStatus(response.code.code)
          decodeOnClock(request, response)
        }
        .timeoutFail(GiteaRequestExecutor.attemptBudgetExhausted(attemptTimeout))(attemptTimeout)
    }

  /** Decodes `response`, re-anchoring a relative `Retry-After` to ZIO's `Clock`.
    *
    * The mapper anchors that delay to the wall clock, but `retryDelay`
    * measures the wait with `Clock`; on any other clock the two disagree and
    * the wait collapses to the cap or to zero.
    */
  private def decodeOnClock[A](request: GiteaRequest[A], response: Response[request.Body]): IO[GiteaError, A] =
    request.decode(response) match
      case Left(GiteaError.RateLimited(_, body)) if response.code == StatusCode.TooManyRequests =>
        Clock.instant.flatMap { now =>
          ZIO.fail(GiteaError.RateLimited(GiteaResponseMapper.retryAtFromHeaders(response, now), body))
        }
      case decoded => ZIO.fromEither(decoded)

  private def retryDelay(error: GiteaError, attempt: Int): UIO[Option[Duration]] =
    error match
      // Checked ahead of the general transport case, which would otherwise
      // catch it. An exhausted attempt budget is not retried: a stalled body
      // is unlikely to recover.
      case GiteaError.TransportError(_: GiteaRequestExecutor.AttemptBudgetExhausted) =>
        ZIO.succeed(None)
      case GiteaError.TransportError(cause) if GiteaRequestExecutor.isPermanentTransportFailure(cause) =>
        ZIO.succeed(None)
      case GiteaError.RateLimited(Some(resetAt), _) =>
        Clock.instant.map(now => Some(boundedDelay(now, resetAt)))
      case GiteaError.TransportError(_) | GiteaError.RateLimited(None, _) =>
        jitteredBackoff(attempt).map(Some(_))
      case GiteaError.ServerError(status, _) if GiteaRequestExecutor.retryableServerStatuses.contains(status) =>
        jitteredBackoff(attempt).map(Some(_))
      case _: (GiteaError.StatusFailure | GiteaError.DecodeError | GiteaError.ServerError) =>
        ZIO.succeed(None)

  private def jitteredBackoff(attempt: Int): UIO[Duration] =
    val multiplier = 1L << math.min(math.max(attempt - 1, 0), 10)
    val baseMillis =
      math.min(GiteaRequestExecutor.baseBackoff.toMillis * multiplier, GiteaRequestExecutor.maxBackoff.toMillis)

    Random.nextDoubleBetween(0.8, 1.2).map { jitter =>
      Duration.ofMillis(math.max(1L, math.round(baseMillis.toDouble * jitter)))
    }

  /** How long to wait before retrying a rate-limited request.
    *
    * Clamped at both ends. The lower clamp keeps an already-elapsed reset time
    * from producing a negative sleep. The upper one caps a remote reset time at
    * `maxRateLimitWait` (60 s) per retry, whatever `GiteaConfig.timeout` says,
    * so a well-formed hour-long reset window cannot block a call for an hour.
    * A caller that needs an overall deadline wraps the call in ZIO's `.timeout`.
    */
  private def boundedDelay(now: Instant, retryAt: Instant): Duration =
    val delay = Duration.between(now, retryAt)
    if delay.isNegative then Duration.ZERO
    else if delay.compareTo(GiteaRequestExecutor.maxRateLimitWait) > 0 then GiteaRequestExecutor.maxRateLimitWait
    else delay

object GiteaRequestExecutor:
  /** Ceiling on one attempt, end to end.
    *
    * `GiteaConfig.timeout` reaches the JDK as `HttpRequest.timeout`, which the
    * client cancels the moment response *headers* arrive; the body that
    * follows is untimed. A server that answers `200 OK` immediately and then
    * dribbles the body one byte at a time therefore hangs the call forever.
    * This bounds the whole attempt instead.
    *
    * It is deliberately far larger than a typical `GiteaConfig.timeout`: this
    * is a backstop against a stalled connection, not a latency target, and a
    * legitimately large `repos.archive` fetch must still be able to finish.
    *
    * It bounds one *attempt*, not the call. Because it is applied inside the
    * retry loop it starts again on each attempt — but an exhausted budget is
    * not itself retried (see `retryDelay`), so a call spends this budget at
    * most once. A caller who wants a single deadline covering retries,
    * backoff sleeps and all should wrap the call in ZIO's own `.timeout`.
    */
  val defaultAttemptTimeout: Duration = GiteaConfig.attemptTimeoutCeiling

  /** Raised when one attempt outlives [[defaultAttemptTimeout]].
    *
    * A distinct type purely so `retryDelay` can tell this apart from the
    * transport failures that *are* worth retrying. It extends
    * `TimeoutException` so that callers matching on the exception type — and
    * sttp's own timeouts, which stay retryable — keep behaving as before.
    */
  private final class AttemptBudgetExhausted(message: String) extends TimeoutException(message)

  /** How long a `GiteaObserver` callback may take before it is abandoned.
    *
    * Generous for anything an observer should be doing — recording a metric or
    * emitting a log line is microseconds — and short enough that a misbehaving
    * one cannot hold a finished request. When it expires the event is dropped
    * rather than retried: it is telemetry, and the request's result matters
    * more.
    *
    * The honest limit: this frees the *caller*. An observer that blocks its
    * carrier thread inside `ZIO.succeed` still ties up that thread, because
    * nothing can interrupt code that never yields.
    */
  private val observerBudget: Duration = Duration.ofSeconds(1)

  /** Bounds the cause-chain walk so a cyclic `getCause` cannot loop forever. */
  private val maxCauseDepth: Int = 16

  /** Transport failures that repeat identically on every attempt: a redirect
    * loop, or a body larger than the configured limit. Retrying them only
    * multiplies the cost, so they surface at once. Wrapped causes count too.
    */
  private def isPermanentTransportFailure(cause: Throwable): Boolean =
    Iterator
      .unfold(Option(cause))(current => current.map(c => (c, Option(c.getCause))))
      .take(maxCauseDepth)
      .exists {
        case _: (SttpClientException.TooManyRedirectsException | StreamMaxLengthExceededException) => true
        case _ => false
      }

  private val retryableServerStatuses: Set[Int] = Set(500, 502, 503, 504)

  private val baseBackoff: Duration = Duration.ofMillis(100)

  private val maxBackoff: Duration = Duration.ofSeconds(5)

  private val maxRateLimitWait: Duration = Duration.ofSeconds(60)

  /** Classifies a finished call for the observer.
    *
    * Defects are reported as `TransportError` so success and failure counts
    * sum to the request count; interruption is not reported.
    */
  private def outcomeOf(exit: Exit[GiteaError, ?]): Option[RequestOutcome] =
    exit match
      case Exit.Success(_) => Some(RequestOutcome.Success)
      case Exit.Failure(cause) =>
        cause.failureOption
          .map(RequestOutcome.Failure.apply)
          .orElse(cause.dieOption.map(defect => RequestOutcome.Failure(GiteaError.TransportError(defect))))

  private def attemptBudgetExhausted(after: Duration): GiteaError =
    GiteaError.TransportError(new AttemptBudgetExhausted(s"Gitea request attempt exceeded its time budget of $after"))

  /** Separates request attempts from received responses: a transport failure
    * still counts as an attempt even though it has no HTTP status.
    */
  private sealed trait AttemptRecorder:
    def startAttempt(): Unit
    def recordStatus(code: Int): Unit

  private object AttemptRecorder:
    /** Shared and stateless, so the default path still allocates nothing. */
    val discarding: AttemptRecorder = new AttemptRecorder:
      def startAttempt(): Unit = ()
      def recordStatus(code: Int): Unit = ()

  /** Per-call scratch space for the facts an observer wants but the result type
    * does not carry: how many HTTP requests were issued, and what the last one
    * answered.
    *
    * Written from the fiber running the call and read once that call has
    * finished, so the two never race; `@volatile` covers the executor handing
    * the fiber between threads in between.
    */
  private final class Telemetry extends AttemptRecorder:
    @volatile private var status: Option[Int] = None
    @volatile private var count: Int = 0

    def startAttempt(): Unit =
      count += 1

    def recordStatus(code: Int): Unit =
      status = Some(code)

    def lastStatus: Option[Int] = status

    def attempts: Int = count
