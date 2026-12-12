package io.worxbend.gitea4s.observability

import io.worxbend.gitea4s.ClientSpecFixtures.*
import io.worxbend.gitea4s.{GiteaClient, GiteaConfig}
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.{GiteaEndpoint, GiteaEndpoints, GiteaRequests}
import io.worxbend.gitea4s.internal.GiteaRequestExecutor
import io.worxbend.gitea4s.model.User
import sttp.client4.*
import sttp.client4.testing.ResponseStub
import sttp.model.StatusCode
import zio.metrics.{Metric, MetricKeyType, MetricLabel}
import zio.{Chunk, Duration, LogLevel, Ref, Task, UIO, ZIO, durationInt}
import zio.test.*

object GiteaObserverSpec extends ZIOSpecDefault:
  private val config = GiteaConfig.anonymous(uri"https://gitea.example")

  private def stub(body: String, status: StatusCode): Backend[Task] =
    taskStub.whenAnyRequest.thenRespond(ResponseStub.adjust(body, status))

  /** Sends `currentUser` once without retries, returning the result and every event the observer was told. */
  private def sendCurrentUser(backend: Backend[Task]): UIO[(Either[GiteaError, User], Chunk[RequestEvent])] =
    for
      ref <- Ref.make(Chunk.empty[RequestEvent])
      result <- GiteaRequestExecutor(backend, maxRetries = 0, recordingObserver(ref))
        .send(GiteaRequests.currentUser(config))
        .either
      events <- ref.get
    yield (result, events)

  private def labelling(name: String, events: Ref[Chunk[String]]): GiteaObserver =
    GiteaObserver.fromFunction(_ => events.update(_ :+ name))

  private val dying: GiteaObserver = GiteaObserver.fromFunction(_ => ZIO.die(new RuntimeException("boom")))

  /** Throws while building its effect, before any ZIO combinator could catch it. */
  private val throwing: GiteaObserver = new GiteaObserver:
    def onComplete(event: RequestEvent): UIO[Unit] = throw new IllegalStateException("observer blew up")

  /** Runs `effect`, then returns every warning line logged so far. */
  private def warningsAfter(effect: UIO[Any]): UIO[Chunk[String]] =
    effect *> ZTestLogger.logOutput.map(_.filter(_.logLevel == LogLevel.Warning).map(_.message()))

  private def sendWithLogging(backend: Backend[Task]): UIO[Either[GiteaError, User]] =
    GiteaRequestExecutor(backend, maxRetries = 0, GiteaObserver.logging).send(GiteaRequests.currentUser(config)).either

  /** Mirrors the observer's private bucket boundaries; a histogram's key includes them. */
  private val durationBoundaries: MetricKeyType.Histogram.Boundaries =
    MetricKeyType.Histogram.Boundaries.fromChunk(
      Chunk(5.0, 10.0, 25.0, 50.0, 100.0, 250.0, 500.0, 1000.0, 2500.0, 5000.0, 10000.0, 30000.0, 60000.0)
    )

  /** The metric values recorded under one tag set; the registry is global, so tests compare deltas. */
  private final case class MetricsReading(requests: Double, attempts: Double, durationCount: Long, durationSum: Double)

  private def readMetrics(tags: Set[MetricLabel]): UIO[MetricsReading] =
    for
      requests <- Metric.counter("gitea4s_requests_total").tagged(tags).value
      attempts <- Metric.counter("gitea4s_request_attempts_total").tagged(tags).value
      duration <- Metric.histogram("gitea4s_request_duration_ms", durationBoundaries).tagged(tags).value
    yield MetricsReading(requests.count, attempts.count, duration.count, duration.sum)

  private def metricTags(event: RequestEvent, outcome: String): Set[MetricLabel] =
    Set(
      MetricLabel("method", event.endpoint.method),
      MetricLabel("operation", event.endpoint.operationId),
      MetricLabel("outcome", outcome)
    )

  private val retriedSuccess: RequestEvent = RequestEvent(
    endpoint = GiteaEndpoints.userGetCurrent,
    duration = Duration.fromMillis(42),
    outcome = RequestOutcome.Success,
    status = Some(200),
    attempts = 2
  )

  def spec =
    suite("GiteaObserver")(
      test("combining noop with noop yields noop itself, keeping the executor short-circuit") {
        assertTrue((GiteaObserver.noop ++ GiteaObserver.noop) eq GiteaObserver.noop)
      },
      test("combining noop with another observer yields that observer itself, on either side") {
        assertTrue(
          (GiteaObserver.noop ++ GiteaObserver.logging) eq GiteaObserver.logging,
          (GiteaObserver.logging ++ GiteaObserver.noop) eq GiteaObserver.logging
        )
      },
      test("notifies a success event with the called endpoint when a request succeeds") {
        val backend = stub("""{"id":1,"login":"alice"}""", StatusCode.Ok)
        sendCurrentUser(backend).map { case (_, events) =>
          assertTrue(
            events.map(_.endpoint) == Chunk(GiteaEndpoints.userGetCurrent),
            events.forall(_.succeeded)
          )
        }
      },
      test("notifies a failure event carrying the GiteaError when a request fails") {
        val body = """{"message":"missing"}"""
        val backend = stub(body, StatusCode.NotFound)
        sendCurrentUser(backend).map { case (result, events) =>
          assertTrue(
            result == Left(GiteaError.NotFound("missing", body)),
            events.map(_.outcome) == Chunk(RequestOutcome.Failure(GiteaError.NotFound("missing", body)))
          )
        }
      },
      test("an observer set through config.withObserver sees calls made through GiteaClient.fromBackend") {
        val backend = stub("""{"id":1,"login":"alice"}""", StatusCode.Ok)
        for
          ref <- Ref.make(Chunk.empty[RequestEvent])
          _ <- GiteaClient.fromBackend(config.withObserver(recordingObserver(ref)), backend).users.me
          events <- ref.get
        yield assertTrue(
          events.map(_.endpoint) == Chunk(GiteaEndpoints.userGetCurrent),
          events.forall(_.succeeded)
        )
      },
      test("a GiteaClient.fromBackend call that fails reaches the configured observer as a Failure") {
        val body = """{"message":"missing"}"""
        val backend = stub(body, StatusCode.NotFound)
        for
          ref <- Ref.make(Chunk.empty[RequestEvent])
          _ <- GiteaClient.fromBackend(config.withObserver(recordingObserver(ref)), backend).users.me.either
          events <- ref.get
        yield assertTrue(events.map(_.outcome) == Chunk(RequestOutcome.Failure(GiteaError.NotFound("missing", body))))
      },
      test("the logging observer warns once, naming the wrapped cause and the status") {
        // The class name alone cannot tell a DNS failure from a TLS error or a
        // 502 from a 403, so the line must carry the error summary and status.
        val backend = stub("""{"message":"boom"}""", StatusCode.BadGateway)

        warningsAfter(sendWithLogging(backend)).map { warnings =>
          assertTrue(
            warnings.size == 1,
            warnings.forall(line => line.contains("ServerError(502)") && line.contains("status=502")),
            warnings.forall(!_.contains("boom"))
          )
        }
      },
      test("the logging observer leaves the server's error message out of the line") {
        val backend = stub("""{"message":"token ghp_leak"}""", StatusCode.Unauthorized)

        warningsAfter(sendWithLogging(backend)).map { warnings =>
          assertTrue(
            warnings.size == 1,
            warnings.forall(line => line.contains("Unauthorized") && line.contains("status=401")),
            warnings.forall(!_.contains("ghp_leak"))
          )
        }
      },
      test("the logging observer omits the status when no response arrived") {
        val failure = retriedSuccess.copy(
          outcome = RequestOutcome.Failure(GiteaError.TransportError(new java.net.ConnectException("refused"))),
          status = None
        )

        warningsAfter(GiteaObserver.logging.onComplete(failure)).map { warnings =>
          assertTrue(
            warnings.size == 1,
            warnings.forall(_.contains("TransportError(ConnectException)")),
            warnings.forall(!_.contains("status="))
          )
        }
      },
      test("the logging observer names an anonymous transport cause by its full class name") {
        // An anonymous class has an empty simple name, which would log as a bare `TransportError()`.
        val anonymousCause = new java.io.IOException("socket closed") {}
        val failure = retriedSuccess.copy(outcome = RequestOutcome.Failure(GiteaError.TransportError(anonymousCause)))

        warningsAfter(GiteaObserver.logging.onComplete(failure)).map { warnings =>
          assertTrue(
            warnings.size == 1,
            warnings.forall(_.contains(s"TransportError(${anonymousCause.getClass.getName})")),
            warnings.forall(!_.contains("socket closed"))
          )
        }
      },
      test("the logging observer reports a retried success at debug level") {
        for
          _ <- GiteaObserver.logging.onComplete(retriedSuccess)
          debugLines <- ZTestLogger.logOutput.map(_.filter(_.logLevel == LogLevel.Debug).map(_.message()))
        yield assertTrue(
          debugLines.size == 1,
          debugLines.forall(line => line.contains("succeeded") && line.contains("after 2 attempts"))
        )
      },
      test("the metrics observer counts requests and attempts by method, operation and outcome") {
        val event = retriedSuccess.copy(endpoint = GiteaEndpoints.repoGet, attempts = 3)
        val tags = metricTags(event, "success")

        for
          before <- readMetrics(tags)
          _ <- GiteaObserver.metrics.onComplete(event)
          after <- readMetrics(tags)
        yield assertTrue(
          after.requests - before.requests == 1.0,
          after.attempts - before.attempts == 3.0,
          after.durationCount - before.durationCount == 1L,
          after.durationSum - before.durationSum == event.duration.toMillis.toDouble
        )
      },
      test("the metrics observer tags a failed request with outcome=failure") {
        val event = retriedSuccess.copy(
          endpoint = GiteaEndpoints.repoGet,
          outcome = RequestOutcome.Failure(GiteaError.ServerError(503, ""))
        )
        val tags = metricTags(event, "failure")

        for
          before <- readMetrics(tags)
          _ <- GiteaObserver.metrics.onComplete(event)
          after <- readMetrics(tags)
        yield assertTrue(after.requests - before.requests == 1.0, after.attempts - before.attempts == 2.0)
      },
      test("logging and metrics normalize lowercase and padded endpoint methods to uppercase") {
        val unnormalizedEndpoint = GiteaEndpoint("\t get ", "/custom/observer", "customObserverGet", Nil, "")
        val canonicalEndpoint = unnormalizedEndpoint.copy(method = "GET")
        val unnormalizedEvent = RequestEvent(
          endpoint = unnormalizedEndpoint,
          duration = Duration.fromMillis(15),
          outcome = RequestOutcome.Success,
          status = Some(200),
          attempts = 1
        )
        val canonicalEvent = unnormalizedEvent.copy(endpoint = canonicalEndpoint)
        val canonicalTags = metricTags(canonicalEvent, "success")
        val rawTags = metricTags(unnormalizedEvent, "success")

        for
          beforeCanonical <- readMetrics(canonicalTags)
          beforeRaw <- readMetrics(rawTags)
          _ <- GiteaObserver.logging.onComplete(unnormalizedEvent)
          _ <- GiteaObserver.metrics.onComplete(unnormalizedEvent)
          _ <- GiteaObserver.metrics.onComplete(canonicalEvent)
          debugLines <- ZTestLogger.logOutput.map(_.filter(_.logLevel == LogLevel.Debug).map(_.message()))
          afterCanonical <- readMetrics(canonicalTags)
          afterRaw <- readMetrics(rawTags)
        yield assertTrue(
          debugLines.size == 1,
          debugLines.forall(line =>
            line.contains("gitea4s GET /custom/observer (customObserverGet)") && !line.contains("\t get ")
          ),
          afterCanonical.requests - beforeCanonical.requests == 2.0,
          afterCanonical.attempts - beforeCanonical.attempts == 2.0,
          afterCanonical.durationCount - beforeCanonical.durationCount == 2L,
          afterRaw.requests - beforeRaw.requests == 0.0
        )
      },
      test("logging and metrics handle null endpoint methods safely without throwing") {
        val nullMethodEndpoint = GiteaEndpoint(null, "/custom/null-method", "customNullMethodOp", Nil, "")
        val nullMethodEvent = RequestEvent(
          endpoint = nullMethodEndpoint,
          duration = Duration.fromMillis(5),
          outcome = RequestOutcome.Success,
          status = Some(200),
          attempts = 1
        )
        val normalizedTags = Set(
          MetricLabel("method", ""),
          MetricLabel("operation", "customNullMethodOp"),
          MetricLabel("outcome", "success")
        )

        for
          before <- readMetrics(normalizedTags)
          _ <- GiteaObserver.logging.onComplete(nullMethodEvent)
          _ <- GiteaObserver.metrics.onComplete(nullMethodEvent)
          debugLines <- ZTestLogger.logOutput.map(_.filter(_.logLevel == LogLevel.Debug).map(_.message()))
          after <- readMetrics(normalizedTags)
        yield assertTrue(
          debugLines.size == 1,
          debugLines.forall(_.contains("gitea4s  /custom/null-method (customNullMethodOp)")),
          after.requests - before.requests == 1.0
        )
      },
      test("a composite observer runs the left observer first") {
        for
          ref <- Ref.make(Chunk.empty[String])
          _ <- (labelling("a", ref) ++ labelling("b", ref)).onComplete(retriedSuccess)
          order <- ref.get
        yield assertTrue(order == Chunk("a", "b"))
      },
      test("a dying observer does not stop the next one in a composite") {
        for
          ref <- Ref.make(Chunk.empty[RequestEvent])
          _ <- (dying ++ recordingObserver(ref)).onComplete(retriedSuccess)
          events <- ref.get
        yield assertTrue(events == Chunk(retriedSuccess))
      },
      test("an observer that throws before returning an effect does not stop the next one in a composite") {
        for
          ref <- Ref.make(Chunk.empty[String])
          _ <- (throwing ++ labelling("b", ref)).onComplete(retriedSuccess)
          order <- ref.get
        yield assertTrue(order == Chunk("b"))
      },
      test("a self-interrupting observer does not stop the next one in a composite") {
        val selfInterrupting = GiteaObserver.fromFunction(_ => ZIO.interrupt)
        for
          ref <- Ref.make(Chunk.empty[RequestEvent])
          _ <- (selfInterrupting ++ recordingObserver(ref)).onComplete(retriedSuccess)
          events <- ref.get
        yield assertTrue(events == Chunk(retriedSuccess))
      },
      test("interrupting the left observer in a composite skips the right observer") {
        for
          started <- zio.Promise.make[Nothing, Unit]
          ranRight <- Ref.make(false)
          left = GiteaObserver.fromFunction(_ => started.succeed(()) *> ZIO.never)
          right = GiteaObserver.fromFunction(_ => ranRight.set(true))
          fiber <- (left ++ right).onComplete(retriedSuccess).fork
          _ <- started.await
          exit <- fiber.interrupt
          rightInvoked <- ranRight.get
        yield assertTrue(exit.isInterrupted, !rightInvoked)
      },
      test("logging and metrics survive Duration.Infinity, overflow boundary, and negative duration/attempts without throwing") {
        val extremeEndpoint = GiteaEndpoint("GET", "/custom/extreme-duration", "customExtremeDurationOp", Nil, "")
        val extremeEvent = RequestEvent(
          endpoint = extremeEndpoint,
          duration = zio.Duration.Infinity,
          outcome = RequestOutcome.Success,
          status = Some(200),
          attempts = -3
        )
        val overflowBoundaryEvent =
          extremeEvent.copy(duration = java.time.Duration.ofSeconds(Long.MaxValue / 1000L, 900_000_000L))
        val negativeEvent = extremeEvent.copy(duration = zio.Duration.fromMillis(-50L))
        val tags = metricTags(extremeEvent, "success")

        for
          before <- readMetrics(tags)
          _ <- GiteaObserver.logging.onComplete(extremeEvent)
          _ <- GiteaObserver.metrics.onComplete(extremeEvent)
          _ <- GiteaObserver.logging.onComplete(overflowBoundaryEvent)
          _ <- GiteaObserver.metrics.onComplete(overflowBoundaryEvent)
          _ <- GiteaObserver.logging.onComplete(negativeEvent)
          _ <- GiteaObserver.metrics.onComplete(negativeEvent)
          debugLines <- ZTestLogger.logOutput.map(_.filter(_.logLevel == LogLevel.Debug).map(_.message()))
          after <- readMetrics(tags)
        yield assertTrue(
          debugLines == Chunk(
            s"gitea4s GET /custom/extreme-duration (customExtremeDurationOp) succeeded in ${zio.Duration.Infinity.toMillis}ms",
            s"gitea4s GET /custom/extreme-duration (customExtremeDurationOp) succeeded in ${Long.MaxValue}ms",
            "gitea4s GET /custom/extreme-duration (customExtremeDurationOp) succeeded in 0ms"
          ),
          debugLines.forall(!_.contains("after -3 attempts")),
          after.requests - before.requests == 3.0,
          after.attempts - before.attempts == 0.0,
          after.durationCount - before.durationCount == 3L
        )
      },
      test("a defecting observer never breaks the underlying request") {
        val backend = stub("""{"id":1,"login":"alice"}""", StatusCode.Ok)
        GiteaRequestExecutor(backend, maxRetries = 0, dying)
          .send(GiteaRequests.currentUser(config))
          .either
          .map(result => assertTrue(result.map(_.login) == Right(Some("alice"))))
      }
    ) @@ TestAspect.timeout(60.seconds)
