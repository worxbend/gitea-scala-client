package io.worxbend.gitea4s.observability

import io.worxbend.gitea4s.ClientSpecFixtures.*
import io.worxbend.gitea4s.{GiteaClient, GiteaConfig}
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.{GiteaEndpoints, GiteaRequests}
import io.worxbend.gitea4s.internal.GiteaRequestExecutor
import io.worxbend.gitea4s.model.User
import sttp.client4.*
import sttp.client4.testing.ResponseStub
import sttp.model.StatusCode
import zio.metrics.{Metric, MetricLabel}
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

        for
          _ <- GiteaRequestExecutor(backend, maxRetries = 0, GiteaObserver.logging)
            .send(GiteaRequests.currentUser(config))
            .either
          warnings <- ZTestLogger.logOutput.map(_.filter(_.logLevel == LogLevel.Warning).map(_.message()))
        yield assertTrue(
          warnings.size == 1,
          warnings.forall(line => line.contains("ServerError(502)") && line.contains("status=502")),
          warnings.forall(!_.contains("boom"))
        )
      },
      test("the logging observer leaves the server's error message out of the line") {
        val backend = stub("""{"message":"token ghp_leak"}""", StatusCode.Unauthorized)

        for
          _ <- GiteaRequestExecutor(backend, maxRetries = 0, GiteaObserver.logging)
            .send(GiteaRequests.currentUser(config))
            .either
          warnings <- ZTestLogger.logOutput.map(_.filter(_.logLevel == LogLevel.Warning).map(_.message()))
        yield assertTrue(warnings.size == 1, warnings.forall(!_.contains("ghp_leak")))
      },
      test("the logging observer names an anonymous transport cause by its full class name") {
        // An anonymous class has an empty simple name, which would log as a bare `TransportError()`.
        val anonymousCause = new java.io.IOException("socket closed") {}
        val failure = retriedSuccess.copy(outcome = RequestOutcome.Failure(GiteaError.TransportError(anonymousCause)))

        for
          _ <- GiteaObserver.logging.onComplete(failure)
          warnings <- ZTestLogger.logOutput.map(_.filter(_.logLevel == LogLevel.Warning).map(_.message()))
        yield assertTrue(
          warnings.size == 1,
          warnings.forall(_.contains(s"TransportError(${anonymousCause.getClass.getName})")),
          warnings.forall(!_.contains("socket closed"))
        )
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
        val tags = Set(
          MetricLabel("method", event.endpoint.method),
          MetricLabel("operation", event.endpoint.operationId),
          MetricLabel("outcome", "success")
        )

        for
          _ <- GiteaObserver.metrics.onComplete(event)
          requests <- Metric.counter("gitea4s_requests_total").tagged(tags).value
          attempts <- Metric.counter("gitea4s_request_attempts_total").tagged(tags).value
        yield assertTrue(requests.count == 1.0, attempts.count == 3.0)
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
      test("a defecting observer never breaks the underlying request") {
        val backend = stub("""{"id":1,"login":"alice"}""", StatusCode.Ok)
        GiteaRequestExecutor(backend, maxRetries = 0, dying)
          .send(GiteaRequests.currentUser(config))
          .either
          .map(result => assertTrue(result.map(_.login) == Right(Some("alice"))))
      }
    ) @@ TestAspect.timeout(60.seconds)
