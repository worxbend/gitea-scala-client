package io.worxbend.gitea4s.observability

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.GiteaEndpoint
import zio.metrics.{Metric, MetricKeyType, MetricLabel}
import zio.{Chunk, Duration, UIO, ZIO}

/** The outcome of a completed Gitea request.
  *
  * Every call that completes is reported exactly once, so success and failure
  * counts sum to the completed calls. An interrupted call is not reported.
  */
enum RequestOutcome:
  case Success

  /** The call failed with `error`.
    *
    * A defect is reported as `Failure(GiteaError.TransportError(defect))`; the
    * caller still sees the defect itself, not a typed error.
    */
  case Failure(error: GiteaError)

/** A completed request.
  *
  * `duration` covers the whole call including any retries and the waiting
  * between them, so it is end-to-end latency as the caller experienced it, not
  * the duration of the final attempt.
  *
  * @param endpoint the Gitea operation that was called
  * @param duration how long the whole call took, retries and backoff included
  * @param outcome whether it succeeded, and the error if it did not
  * @param status the HTTP status of the most recent response received during
  *               the call, which can come from an earlier attempt when a later
  *               one failed without a response; absent when no attempt got a
  *               response at all (a connection failure, or the time budget
  *               expiring)
  * @param attempts how many HTTP requests were actually issued; greater than
  *                 one means the call was retried
  */
final case class RequestEvent(
    endpoint: GiteaEndpoint,
    duration: Duration,
    outcome: RequestOutcome,
    status: Option[Int] = None,
    attempts: Int = 1
):
  // Preserve the signatures emitted for the three-field case class in 1.0.0.
  def this(endpoint: GiteaEndpoint, duration: Duration, outcome: RequestOutcome) =
    this(endpoint, duration, outcome, None, 1)

  def copy(endpoint: GiteaEndpoint, duration: Duration, outcome: RequestOutcome): RequestEvent =
    new RequestEvent(endpoint, duration, outcome, status, attempts)

  def succeeded: Boolean =
    outcome match
      case RequestOutcome.Success => true
      case RequestOutcome.Failure(_) => false

  /** Whether this call was retried at least once. */
  def retried: Boolean = attempts > 1

object RequestEvent:
  def apply(endpoint: GiteaEndpoint, duration: Duration, outcome: RequestOutcome): RequestEvent =
    new RequestEvent(endpoint, duration, outcome, None, 1)

  // Keeps the compiler-synthesised companion toString (and its api-snapshot
  // entry), which this explicit companion would otherwise change.
  override def toString: String = "RequestEvent"

/** A hook invoked after every Gitea request completes.
  *
  * Observers are for cross-cutting concerns such as logging, metrics, and
  * tracing. The callback runs on its own fiber after the request finishes and
  * cannot change the result; any failure it raises is swallowed so a faulty
  * observer never breaks a request. The default ([[GiteaObserver.noop]]) does
  * nothing and is fully short-circuited, so it adds no overhead.
  *
  * The caller waits for the callback, up to a one-second budget shared by
  * every observer combined with `++`, so it must not block and must not
  * perform unbounded I/O. Hand work off instead — offer to a `Queue` the
  * application drains elsewhere, or use ZIO's own metrics, which are
  * non-blocking.
  *
  * A callback that has not finished within that budget is abandoned and its
  * event dropped, so an observer cannot withhold a completed result
  * indefinitely. Note the limit: that frees the caller, not the thread. An
  * observer that blocks its carrier thread inside `ZIO.succeed` still ties up
  * that thread, because nothing can interrupt code that never yields.
  *
  * Set one through `GiteaConfig.withObserver(...)`, for example
  * `config.withObserver(GiteaObserver.logging ++ GiteaObserver.metrics)`.
  */
trait GiteaObserver:
  def onComplete(event: RequestEvent): UIO[Unit]

  /** Run this observer and then `that` for each event; a failure in this one does not skip `that`.
    *
    * Combining with [[GiteaObserver.noop]] returns the other observer itself,
    * so `noop ++ noop` stays `noop` and keeps the executor's short-circuit.
    */
  final def ++(that: GiteaObserver): GiteaObserver =
    if this eq GiteaObserver.noop then that
    else if that eq GiteaObserver.noop then this
    else sequence(that)

  private def sequence(that: GiteaObserver): GiteaObserver =
    val self = this
    new GiteaObserver:
      def onComplete(event: RequestEvent): UIO[Unit] =
        // Telemetry defects are swallowed so one observer cannot silence the next,
        // while external fiber interruption still propagates and skips `that`.
        ZIO.suspendSucceed(self.onComplete(event)).catchAllDefect(_ => ZIO.unit) *>
          ZIO.suspendSucceed(that.onComplete(event))

object GiteaObserver:
  /** Does nothing. The executor short-circuits this observer entirely. */
  val noop: GiteaObserver = new GiteaObserver:
    def onComplete(event: RequestEvent): UIO[Unit] = ZIO.unit

  /** Emits a structured log line per request through ZIO's logging system:
    * `debug` on success, `warning` on failure. Only the error type is logged,
    * never response bodies or credentials.
    */
  val logging: GiteaObserver = new GiteaObserver:
    def onComplete(event: RequestEvent): UIO[Unit] =
      // The label and error description are built inside each lazy log
      // message, so a disabled level skips them; only the short retries and
      // status suffixes are built eagerly.
      val endpoint = event.endpoint
      val elapsedMillis = clampedMillis(event.duration)
      val retries = if event.retried then s" after ${event.attempts} attempts" else ""
      event.outcome match
        case RequestOutcome.Success =>
          ZIO.logDebug(s"${requestLabel(endpoint)} succeeded in ${elapsedMillis}ms$retries")
        case RequestOutcome.Failure(error) =>
          val status = event.status.fold("")(code => s" status=$code")
          ZIO.logWarning(s"${requestLabel(endpoint)} failed in ${elapsedMillis}ms$retries$status: ${describe(error)}")

  private val MaxMillisDuration: Duration = Duration.fromMillis(Long.MaxValue)

  private def clampedMillis(duration: Duration): Long =
    if duration.isNegative then 0L
    else if duration.compareTo(MaxMillisDuration) >= 0 then Long.MaxValue
    else duration.toMillis

  private def requestLabel(endpoint: GiteaEndpoint): String =
    s"gitea4s ${endpoint.method} ${endpoint.path} (${endpoint.operationId})"

  /** Names a failure precisely enough to act on, and nothing more.
    *
    * A bare class name would collapse every network problem into the single
    * word `TransportError` and hide which 5xx a `ServerError` carried, so the
    * transport cause type and the status code are included.
    *
    * Unwraps exactly one level. Only type names and a status code are
    * produced, so the guarantee above — never response bodies, never
    * credentials — still holds: an exception *message* can quote a URL or a
    * header and is deliberately not included.
    */
  private def describe(error: GiteaError): String =
    error match
      case GiteaError.TransportError(cause) => s"TransportError(${typeName(cause.getClass)})"
      case GiteaError.ServerError(status, _) => s"ServerError($status)"
      case other: (GiteaError.StatusFailure | GiteaError.RateLimited | GiteaError.DecodeError) =>
        typeName(other.getClass)

  /** The simple name, or the full name for an anonymous or local class, whose simple name is empty. */
  private def typeName(cls: Class[?]): String =
    val simple = cls.getSimpleName
    if simple.isEmpty then cls.getName else simple

  /** Latency buckets, in milliseconds.
    *
    * Buckets span 5 ms to 60 s to cover the default 30 s timeout and retry
    * backoff, so `histogram_quantile` stays meaningful for slow and retried
    * calls; nothing below 5 ms, which no real network round trip reaches.
    */
  private val durationBoundaries: MetricKeyType.Histogram.Boundaries =
    MetricKeyType.Histogram.Boundaries.fromChunk(
      Chunk(5.0, 10.0, 25.0, 50.0, 100.0, 250.0, 500.0, 1000.0, 2500.0, 5000.0, 10000.0, 30000.0, 60000.0)
    )

  private val requestsTotal: Metric.Counter[Long] = Metric.counter("gitea4s_requests_total")

  private val requestAttemptsTotal: Metric.Counter[Long] = Metric.counter("gitea4s_request_attempts_total")

  private val requestDurationMs: Metric.Histogram[Double] =
    Metric.histogram("gitea4s_request_duration_ms", durationBoundaries)

  /** Records a `gitea4s_requests_total` counter and a
    * `gitea4s_request_duration_ms` histogram, each tagged with the HTTP method,
    * the Gitea operation id, and the outcome (`success`/`failure`); plus a
    * `gitea4s_request_attempts_total` counter of HTTP requests actually issued,
    * which read against `gitea4s_requests_total` gives the retry amplification.
    *
    * Label cardinality is bounded: `operationId` and `method` both come from
    * the fixed `GiteaEndpoints` table, so no user-supplied value reaches a tag.
    */
  val metrics: GiteaObserver = new GiteaObserver:
    def onComplete(event: RequestEvent): UIO[Unit] =
      val tags = Set(
        MetricLabel("method", event.endpoint.method),
        MetricLabel("operation", event.endpoint.operationId),
        MetricLabel("outcome", if event.succeeded then "success" else "failure")
      )
      requestsTotal.tagged(tags).update(1L) *>
        requestAttemptsTotal.tagged(tags).update(math.max(0, event.attempts).toLong) *>
        requestDurationMs.tagged(tags).update(clampedMillis(event.duration).toDouble)

  /** Build an observer from a plain effectful callback.
    *
    * The callback runs under the time budget described on [[GiteaObserver]],
    * so it must not block. To
    * report somewhere slow, offer to a queue the application drains elsewhere:
    * {{{
    * GiteaObserver.fromFunction(event => events.offer(event).unit)
    * }}}
    */
  def fromFunction(f: RequestEvent => UIO[Unit]): GiteaObserver =
    new GiteaObserver:
      def onComplete(event: RequestEvent): UIO[Unit] = f(event)
