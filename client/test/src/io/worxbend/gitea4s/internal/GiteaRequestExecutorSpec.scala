package io.worxbend.gitea4s.internal

import io.worxbend.gitea4s.ClientSpecFixtures.*
import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.{ContentsParams, GiteaDownloadRequest, GiteaEndpoints, GiteaRequest, GiteaRequests}
import io.worxbend.gitea4s.model.User
import io.worxbend.gitea4s.observability.{GiteaObserver, RequestEvent, RequestOutcome}
import sttp.client4.*
import sttp.client4.impl.zio.RIOMonadAsyncError
import sttp.client4.testing.{ResponseStub, StubBody}
import sttp.model.{Header, StatusCode}
import zio.test.*
import zio.{Chunk, Clock, Duration, Ref, Task, UIO, ZIO}

import java.time.Instant

/** Retry timing, the total time budget, and what an observer is told.
  *
  * Every case runs on the test clock. The executor anchors a relative
  * `Retry-After` delay to ZIO's `Clock`, and `x-ratelimit-reset` is already
  * absolute, so a long wait can be observed without waiting it out.
  */
object GiteaRequestExecutorSpec extends ZIOSpecDefault:
  private val config = GiteaConfig.anonymous(uri"https://gitea.example")
  private val user = """{"id":1,"login":"alice"}"""

  /** Answers each request with the next response, repeating the last one once the others are spent. */
  private def respondWith(first: Response[StubBody], rest: Response[StubBody]*): UIO[Backend[Task]] =
    Ref.make((first, rest.toList)).map { remaining =>
      taskStub.whenAnyRequest.thenRespondF { _ =>
        remaining.modify {
          case (current, next :: later) => (current, (next, later))
          case last @ (current, Nil) => (current, last)
        }
      }
    }

  private def rateLimited(headers: (String, String)*): Response[StubBody] =
    ResponseStub.adjust("", StatusCode.TooManyRequests, headers.map(Header(_, _)))

  private def ok(body: String): Response[StubBody] =
    ResponseStub.adjust(body, StatusCode.Ok)

  private def serviceUnavailableForever(sent: Ref[Int]): Backend[Task] =
    taskStub.whenAnyRequest.thenRespondF { _ =>
      sent.update(_ + 1).as(ResponseStub.adjust("", StatusCode.ServiceUnavailable))
    }

  /** The message of the `TimeoutException` a failed call carries, if it carries one. */
  private def timeoutMessage(result: Either[GiteaError, ?]): Option[String] =
    result match
      case Left(GiteaError.TransportError(cause: java.util.concurrent.TimeoutException)) => Some(cause.getMessage)
      case _                                                                                => None

  /** What the executor's own timeout says once `budget` is exhausted. */
  private def budgetExhausted(budget: Duration): String =
    s"Gitea request attempt exceeded its time budget of $budget"

  /** Sends `currentUser` once, returning the result and every event the observer was told. */
  private def sendCurrentUser(
      backend: Backend[Task],
      maxRetries: Int
  ): UIO[(Either[GiteaError, User], Chunk[RequestEvent])] =
    for
      ref <- Ref.make(Chunk.empty[RequestEvent])
      result <- GiteaRequestExecutor(backend, maxRetries, recordingObserver(ref))
        .send(GiteaRequests.currentUser(config))
        .either
      events <- ref.get
    yield (result, events)

  /** A backend that answers `status` once and then succeeds, counting every send. */
  private def failingOnceWith(status: StatusCode, sent: Ref[Int]): Backend[Task] =
    taskStub.whenAnyRequest.thenRespondF { _ =>
      sent.getAndUpdate(_ + 1).map(previous => if previous == 0 then ResponseStub.adjust("down", status) else ok(user))
    }

  /** Counts sends against a backend that fails every one with `failure`. */
  private def countingFailures(sent: Ref[Int], failure: Throwable): Backend[Task] =
    taskStub.whenAnyRequest
      .thenRespondF(_ => sent.update(_ + 1) *> ZIO.fail(failure))

  private def attemptsUntilFailure(failure: Throwable): ZIO[Any, Nothing, (Either[GiteaError, ?], Int)] =
    for
      sent <- Ref.make(0)
      result <- GiteaRequestExecutor(countingFailures(sent, failure), maxRetries = 3)
        .send(GiteaRequests.currentUser(config))
        .either
      attempts <- sent.get
    yield (result, attempts)

  /** A backend that throws from `send` itself instead of returning a failed effect. */
  private final class ThrowingBackend(failure: Throwable) extends Backend[Task]:
    private val taskMonad = new RIOMonadAsyncError[Any]

    override def send[T](request: GenericRequest[T, sttp.capabilities.Effect[Task]]): Task[Response[T]] =
      throw failure

    override def close(): Task[Unit] = ZIO.unit

    override def monad: sttp.monad.MonadError[Task] = taskMonad

  def spec: Spec[Any, Any] = suite("GiteaRequestExecutor")(
    suite("retry delays")(
      test("caps the wait when the server names a reset instant in the far future") {
        // A proxy that reports the reset in milliseconds sends a value that is
        // a valid epoch *second* thousands of years out. Waiting for it is
        // indistinguishable from a hang, so the wait is capped at 60 seconds.
        // Observed rather than waited out: at 59 seconds the retry has not
        // happened, two seconds later it has.
        for
          backend <- respondWith(rateLimited("x-ratelimit-reset" -> "99999999999"), ok(user))
          _ <- TestClock.setTime(Instant.parse("2030-01-01T00:00:00Z"))
          fiber <- GiteaRequestExecutor(backend, maxRetries = 1).send(GiteaRequests.currentUser(config)).fork
          _ <- awaitRetrySleep
          _ <- TestClock.adjust(Duration.fromSeconds(59))
          early <- fiber.poll
          _ <- TestClock.adjust(Duration.fromSeconds(2))
          result <- fiber.join
        yield assertTrue(early.isEmpty, result.login.contains("alice"))
      },
      test("waits exactly as long as the server asked when that is under the cap") {
        val now = Instant.parse("2030-01-01T00:00:00Z")
        val resetHeader = "x-ratelimit-reset" -> now.plusSeconds(5).getEpochSecond.toString

        for
          backend <- respondWith(rateLimited(resetHeader), ok(user))
          _ <- TestClock.setTime(now)
          fiber <- GiteaRequestExecutor(backend, maxRetries = 1).send(GiteaRequests.currentUser(config)).fork
          _ <- awaitRetrySleep
          _ <- TestClock.adjust(Duration.fromSeconds(4))
          early <- fiber.poll
          _ <- TestClock.adjust(Duration.fromSeconds(2))
          result <- fiber.join
        yield assertTrue(early.isEmpty, result.login.contains("alice"))
      },
      test("waits exactly the Retry-After delay, measured on the effect clock, and then succeeds") {
        for
          backend <- respondWith(rateLimited("retry-after" -> "5"), ok(user))
          _ <- TestClock.setTime(Instant.parse("2030-01-01T00:00:00Z"))
          fiber <- GiteaRequestExecutor(backend, maxRetries = 2).send(GiteaRequests.currentUser(config)).fork
          _ <- awaitRetrySleep
          _ <- TestClock.adjust(Duration.fromSeconds(4))
          early <- fiber.poll
          _ <- TestClock.adjust(Duration.fromSeconds(1))
          alice <- fiber.join
        yield assertTrue(early.isEmpty, alice.login.contains("alice"))
      },
      test("caps the wait when Retry-After exceeds 60 seconds") {
        for
          backend <- respondWith(rateLimited("retry-after" -> "120"), ok(user))
          _ <- TestClock.setTime(Instant.parse("2030-01-01T00:00:00Z"))
          fiber <- GiteaRequestExecutor(backend, maxRetries = 1).send(GiteaRequests.currentUser(config)).fork
          _ <- awaitRetrySleep
          _ <- TestClock.adjust(Duration.fromSeconds(59))
          early <- fiber.poll
          _ <- TestClock.adjust(Duration.fromSeconds(1))
          alice <- fiber.join
        yield assertTrue(early.isEmpty, alice.login.contains("alice"))
      },
      test("backs off and retries a 429 that names no reset time") {
        for
          backend <- respondWith(rateLimited(), ok(user))
          ref <- Ref.make(Chunk.empty[RequestEvent])
          fiber <- GiteaRequestExecutor(backend, maxRetries = 1, recordingObserver(ref))
            .send(GiteaRequests.currentUser(config))
            .fork
          _ <- elapseRetrySleeps(1)
          result <- fiber.join
          events <- ref.get
        yield assertTrue(result.login.contains("alice"), events.map(_.attempts) == Chunk(2))
      },
      test("retries at once when the reset instant has already passed") {
        // A zero sleep completes on the test clock without any adjustment, so
        // finishing at all proves no wait was scheduled.
        val now = Instant.parse("2030-01-01T00:00:00Z")
        val resetHeader = "x-ratelimit-reset" -> now.minusSeconds(10).getEpochSecond.toString

        for
          backend <- respondWith(rateLimited(resetHeader), ok(user))
          _ <- TestClock.setTime(now)
          (result, events) <- sendCurrentUser(backend, maxRetries = 1)
        yield assertTrue(result.map(_.login) == Right(Some("alice")), events.map(_.attempts) == Chunk(2))
      },
      test("treats a negative retry count as no retries") {
        for
          sent <- Ref.make(0)
          result <- GiteaRequestExecutor(serviceUnavailableForever(sent), maxRetries = -1)
            .send(GiteaRequests.currentUser(config))
            .either
          attempts <- sent.get
        yield assertTrue(result == Left(GiteaError.ServerError(503, "")), attempts == 1)
      },
      test("gives up once the retry budget is spent instead of retrying forever") {
        // The attempt count, not `result.isLeft`, shows the budget was spent.
        val now = Instant.parse("2030-01-01T00:00:00Z")

        for
          backend <- respondWith(rateLimited("retry-after" -> "0"))
          _ <- TestClock.setTime(now)
          (result, events) <- sendCurrentUser(backend, maxRetries = 2)
        yield assertTrue(
          result == Left(GiteaError.RateLimited(Some(now), "")),
          events.headOption.map(_.attempts) == Some(3)
        )
      },
      test("backs off further after each failed attempt") {
        // Wait for each retry sleep to be registered before advancing time.
        // The backend counter advances earlier, so observing an attempt alone
        // does not guarantee that its backoff can see the clock adjustment.
        //
        // Waits double from 100ms, and jitter spans 0.8-1.2, so attempt N is
        // unblocked by at most 120/240/480ms while a flat policy would need at
        // most 120ms every time. Advancing the maximum for each growing wait
        // and then a further 150ms proves growth: a flat delay would have sent
        // the fourth attempt within that 150ms, and a doubling one cannot,
        // because it still needs at least 320ms.
        for
          sent <- Ref.make(0)
          fiber <- GiteaRequestExecutor(serviceUnavailableForever(sent), maxRetries = 3)
            .send(GiteaRequests.currentUser(config))
            .either
            .fork
          // The first attempt needs no clock movement.
          _ <- awaitCount(sent, 1)
          _ <- awaitRetrySleep
          _ <- TestClock.adjust(Duration.fromMillis(120))
          _ <- awaitCount(sent, 2)
          _ <- awaitRetrySleep
          _ <- TestClock.adjust(Duration.fromMillis(240))
          _ <- awaitCount(sent, 3)
          _ <- awaitRetrySleep
          _ <- TestClock.adjust(Duration.fromMillis(150))
          attempts <- sent.get
          _ <- TestClock.adjust(Duration.fromSeconds(5))
          result <- fiber.join
          finalAttempts <- sent.get
        yield assertTrue(
          attempts == 3,
          result == Left(GiteaError.ServerError(503, "")),
          finalAttempts == 4
        )
      },
      test("does not retry an error that cannot be retried") {
        val body = """{"message":"nope"}"""

        for
          backend <- respondWith(ResponseStub.adjust(body, StatusCode.NotFound))
          (result, events) <- sendCurrentUser(backend, maxRetries = 3)
        yield assertTrue(
          result == Left(GiteaError.NotFound("nope", body)),
          events.size == 1,
          events.headOption.map(_.attempts) == Some(1)
        )
      },
      test("does not retry a 200 OK response whose JSON fails to decode") {
        val request = GiteaRequests.currentUser(config)
        val malformed = "{not json"

        for
          sent <- Ref.make(0)
          backend = taskStub.whenAnyRequest.thenRespondF(_ => sent.update(_ + 1).as(ok(malformed)))
          result <- GiteaRequestExecutor(backend, maxRetries = 3).send(request).either
          attempts <- sent.get
        yield assertTrue(
          request.retryable,
          result.left.exists {
            case GiteaError.DecodeError(message, body) => message.nonEmpty && body == malformed
            case _                                     => false
          },
          attempts == 1
        )
      },
      test("never retries a write, even when the failure would otherwise qualify") {
        // Retryability is decided from the HTTP method, so a POST that comes
        // back rate-limited has to surface rather than be sent a second time.
        val request =
          GiteaRequests.createIssue(config, "owner", "repo", io.worxbend.gitea4s.model.CreateIssue(title = "t"))

        val now = Instant.parse("2030-01-01T00:00:00Z")

        for
          backend <- respondWith(rateLimited("retry-after" -> "0"))
          _ <- TestClock.setTime(now)
          ref <- Ref.make(Chunk.empty[RequestEvent])
          result <- GiteaRequestExecutor(backend, maxRetries = 3, recordingObserver(ref)).send(request).either
          events <- ref.get
        yield assertTrue(
          !request.retryable,
          result == Left(GiteaError.RateLimited(Some(now), "")),
          events.headOption.map(_.attempts) == Some(1)
        )
      },
      test("does not retry a redirect loop") {
        val redirectLoop =
          new SttpClientException.TooManyRedirectsException(basicRequest.get(uri"https://gitea.example"), 32)

        attemptsUntilFailure(redirectLoop).map { case (result, attempts) =>
          assertTrue(result == Left(GiteaError.TransportError(redirectLoop)), attempts == 1)
        }
      },
      test("does not retry a body over the length limit, even when wrapped") {
        val overLimit = new RuntimeException("read failed", sttp.capabilities.StreamMaxLengthExceededException(1024L))

        // The stub backend wraps the failure in its own `ReadException`, so the
        // limit sits two causes deep: the predicate has to walk the chain.
        attemptsUntilFailure(overLimit).map { case (result, attempts) =>
          val limitInCauseChain = result match
            case Left(GiteaError.TransportError(cause)) =>
              Iterator.unfold(Option(cause))(_.map(c => (c, Option(c.getCause)))).collectFirst {
                case limit: sttp.capabilities.StreamMaxLengthExceededException => limit.maxBytes
              }
            case _ => None

          assertTrue(limitInCauseChain == Some(1024L), attempts == 1)
        }
      },
      test("retries normally when a transport failure has a cyclic cause chain") {
        val cyclic = new RuntimeException("cyclic cause"):
          override def getCause: Throwable = this
        val okBackend = taskStub.whenAnyRequest.thenRespond(ok(user))

        for
          sent <- Ref.make(0)
          backend = new Backend[Task]:
            override def send[T](request: GenericRequest[T, sttp.capabilities.Effect[Task]]): Task[Response[T]] =
              sent.getAndUpdate(_ + 1).flatMap { previous =>
                if previous == 0 then ZIO.fail(cyclic)
                else okBackend.send(request)
              }
            override def close(): Task[Unit] = ZIO.unit
            override def monad: sttp.monad.MonadError[Task] = okBackend.monad
          fiber <- GiteaRequestExecutor(backend, maxRetries = 1)
            .send(GiteaRequests.currentUser(config))
            .fork
          _ <- elapseRetrySleeps(1)
          result <- fiber.join
          attempts <- sent.get
        yield assertTrue(result.login.contains("alice"), attempts == 2)
      },
      test("caps exponential backoff past maxBackoffDoublings without shift overflow") {
        // With maxRetries = 12, attempt 12 has attempt - 1 = 11 > maxBackoffDoublings (10),
        // exercising the doubling cap while keeping jittered waits within [4s, 6s].
        val maxRetries = 12
        val maxJitteredBackoff = Duration.fromSeconds(6)

        for
          sent <- Ref.make(0)
          fiber <- GiteaRequestExecutor(serviceUnavailableForever(sent), maxRetries = maxRetries)
            .send(GiteaRequests.currentUser(config))
            .either
            .fork
          delays <- ZIO.foreach(1 to maxRetries)(_ => measureNextRetrySleep)
          result <- fiber.join
          attempts <- sent.get
        yield assertTrue(
          result == Left(GiteaError.ServerError(503, "")),
          attempts == maxRetries + 1,
          delays.size == maxRetries,
          delays.forall(d => !d.isZero && !d.isNegative && d.compareTo(maxJitteredBackoff) <= 0),
          delays.drop(10).forall(d => d.toMillis >= 4000L && d.toMillis <= 6000L)
        )
      },
      test("retries the transient server statuses 500, 502, 503 and 504") {
        check(Gen.fromIterable(List(500, 502, 503, 504))) { code =>
          for
            sent <- Ref.make(0)
            fiber <- GiteaRequestExecutor(failingOnceWith(StatusCode(code), sent), maxRetries = 1)
              .send(GiteaRequests.currentUser(config))
              .fork
            _ <- awaitRetrySleep
            _ <- TestClock.adjust(Duration.fromSeconds(1))
            result <- fiber.join
            attempts <- sent.get
          yield assertTrue(result.login.contains("alice"), attempts == 2)
        }
      },
      test("does not follow or retry a redirect, which surfaces as a ServerError") {
        // The OTP request disables redirects on purpose, so a 3xx can reach the mapper.
        for
          sent <- Ref.make(0)
          backend = taskStub.whenAnyRequest.thenRespondF { _ =>
            sent.update(_ + 1).as(ResponseStub.adjust("moved", StatusCode.Found, Seq(Header("Location", "/login"))))
          }
          result <- GiteaRequestExecutor(backend, maxRetries = 3).send(GiteaRequests.currentUser(config)).either
          attempts <- sent.get
        yield assertTrue(result == Left(GiteaError.ServerError(302, "moved")), attempts == 1)
      },
      test("does not retry the server statuses 501 and 505, which will not change on a second attempt") {
        check(Gen.fromIterable(List(501, 505))) { code =>
          for
            sent <- Ref.make(0)
            result <- GiteaRequestExecutor(failingOnceWith(StatusCode(code), sent), maxRetries = 1)
              .send(GiteaRequests.currentUser(config))
              .either
            attempts <- sent.get
          yield assertTrue(result == Left(GiteaError.ServerError(code, "down")), attempts == 1)
        }
      }
    ),
    suite("request construction")(
      test("builds the by-name request once per run, not when the effect is built, and not again on a retry") {
        val built = new java.util.concurrent.atomic.AtomicInteger(0)
        def countedRequest: GiteaRequest[User] =
          built.incrementAndGet()
          GiteaRequests.currentUser(config)

        for
          sent <- Ref.make(0)
          call = GiteaRequestExecutor(failingOnceWith(StatusCode.ServiceUnavailable, sent), maxRetries = 1)
            .send(countedRequest)
          beforeRun = built.get
          fiber <- call.fork
          _ <- awaitRetrySleep
          _ <- TestClock.adjust(Duration.fromSeconds(1))
          _ <- fiber.join
          afterFirstRun = built.get
          attempts <- sent.get
          _ <- call
          afterSecondRun = built.get
        yield assertTrue(beforeRun == 0, attempts == 2, afterFirstRun == 1, afterSecondRun == 2)
      },
      test("omits query parameters and fragment from a programmatic baseUrl on outbound requests") {
        val credentialed =
          GiteaConfig.anonymous(uri"https://alice:hunter2@gitea.example/root?access_token=secret#frag_secret")
        for
          captured <- Ref.make(Chunk.empty[sttp.model.Uri])
          backend = taskStub.whenAnyRequest.thenRespondF { request =>
            captured.update(_ :+ request.uri).as(ok(user))
          }
          _ <- GiteaRequestExecutor(backend, maxRetries = 0).send(GiteaRequests.currentUser(credentialed))
          _ <- GiteaRequestExecutor(backend, maxRetries = 0).send(
            GiteaRequests.repoRawFile(credentialed, "alice", "api", "README.md", ContentsParams(ref = Some("main")))
          )
          descriptorBuilt = GiteaRequests.binaryGet(
            credentialed,
            GiteaDownloadRequest(
              endpoint = GiteaEndpoints.repoGetRawFile,
              uri = uri"https://alice:hunter2@gitea.example/root/api/v1/repos/alice/api/raw/README.md?ref=main#frag_secret",
              headers = Map.empty,
              timeout = credentialed.timeout
            )
          )
          uris <- captured.get
        yield assertTrue(
          uris.map(_.toString) == Chunk(
            "https://gitea.example/root/api/v1/user",
            "https://gitea.example/root/api/v1/repos/alice/api/raw/README.md?ref=main"
          ),
          descriptorBuilt.uri.toString == "https://gitea.example/root/api/v1/repos/alice/api/raw/README.md?ref=main"
        )
      }
    ),
    suite("interruption")(
      test("an interrupted retry loop stops sending and reports nothing to the observer") {
        for
          sent <- Ref.make(0)
          ref <- Ref.make(Chunk.empty[RequestEvent])
          fiber <- GiteaRequestExecutor(serviceUnavailableForever(sent), maxRetries = 3, recordingObserver(ref))
            .send(GiteaRequests.currentUser(config))
            .fork
          _ <- awaitRetrySleep
          exit <- fiber.interrupt
          attempts <- sent.get
          events <- ref.get
        yield assertTrue(exit.isInterrupted, attempts == 1, events.isEmpty)
      },
      test("interrupting a fiber blocked inside backend.send stops without retrying and reports nothing to the observer") {
        for
          sent <- Ref.make(0)
          started <- zio.Promise.make[Nothing, Unit]
          ref <- Ref.make(Chunk.empty[RequestEvent])
          backend = taskStub.whenAnyRequest.thenRespondF { _ =>
            sent.update(_ + 1) *> started.succeed(()) *> ZIO.never
          }
          fiber <- GiteaRequestExecutor(backend, maxRetries = 3, recordingObserver(ref))
            .send(GiteaRequests.currentUser(config))
            .fork
          _ <- started.await
          exit <- fiber.interrupt
          attempts <- sent.get
          events <- ref.get
        yield assertTrue(exit.isInterrupted, attempts == 1, events.isEmpty)
      },
      test("an interrupted call whose finalizer dies reports nothing to the observer") {
        val backend = taskStub.whenAnyRequest.thenRespondF { _ =>
          ZIO.interrupt.ensuring(ZIO.succeed(throw new RuntimeException("finalizer blew up")))
        }

        for
          ref <- Ref.make(Chunk.empty[RequestEvent])
          exit <- GiteaRequestExecutor(backend, maxRetries = 0, recordingObserver(ref))
            .send(GiteaRequests.currentUser(config))
            .exit
          events <- ref.get
        yield assertTrue(
          exit.isInterrupted,
          exit.causeOption.exists(_.dieOption.isDefined),
          events.isEmpty
        )
      }
    ),
    suite("transport failures")(
      test("keeps a programmatic baseUrl's password out of a transport error") {
        val credentialed = GiteaConfig.anonymous(uri"https://alice:hunter2@gitea.example")
        val backend = taskStub.whenAnyRequest.thenRespondF { request =>
          ZIO.fail(new SttpClientException.ConnectException(request, new java.net.ConnectException("refused")))
        }

        GiteaRequestExecutor(backend, maxRetries = 0).send(GiteaRequests.currentUser(credentialed)).either.map {
          result =>
            val error = result.swap.toOption
            val causeClass = error.collect { case GiteaError.TransportError(cause) => cause.getClass }
            assertTrue(
              causeClass == Some(classOf[SttpClientException.ConnectException]),
              error.exists(_.message.contains("gitea.example")),
              !error.exists(_.message.contains("hunter2")),
              !error.exists(_.toString.contains("hunter2"))
            )
        }
      },
      test("keeps a programmatic baseUrl's query parameters and fragment out of a transport error") {
        val credentialed = GiteaConfig.anonymous(uri"https://gitea.example/root?access_token=secret#frag_secret")
        val backend = taskStub.whenAnyRequest.thenRespondF { request =>
          ZIO.fail(new SttpClientException.ConnectException(request, new java.net.ConnectException("refused")))
        }

        GiteaRequestExecutor(backend, maxRetries = 0).send(GiteaRequests.currentUser(credentialed)).either.map {
          result =>
            val error = result.swap.toOption
            val causeClass = error.collect { case GiteaError.TransportError(cause) => cause.getClass }
            assertTrue(
              causeClass == Some(classOf[SttpClientException.ConnectException]),
              error.exists(_.message.contains("gitea.example")),
              !error.exists(_.message.contains("access_token")),
              !error.exists(_.message.contains("secret")),
              !error.exists(_.message.contains("frag_secret")),
              !error.exists(_.toString.contains("secret")),
              !error.exists(_.toString.contains("frag_secret"))
            )
        }
      },
      test("a backend whose send throws fails with a TransportError, not a defect") {
        val failure = new IllegalStateException("backend closed")

        GiteaRequestExecutor(ThrowingBackend(failure), maxRetries = 0)
          .send(GiteaRequests.currentUser(config))
          .either
          .map(result => assertTrue(result == Left(GiteaError.TransportError(failure))))
      }
    ),
    suite("attempt time budget")(
      test("a response that never arrives fails instead of hanging") {
        // `GiteaConfig.timeout` reaches the JDK as HttpRequest.timeout, which
        // stops applying once response headers arrive, so it cannot bound a
        // body that never ends. This budget can.
        val backend = taskStub.whenAnyRequest.thenRespondF(_ => ZIO.never)

        for
          fiber <- GiteaRequestExecutor(backend, maxRetries = 0, attemptTimeout = Duration.fromMillis(200))
            .send(GiteaRequests.currentUser(config))
            .either
            .fork
          _ <- awaitPendingSleep
          _ <- TestClock.adjust(Duration.fromMillis(200))
          result <- fiber.join
        yield assertTrue(timeoutMessage(result) == Some(budgetExhausted(Duration.fromMillis(200))))
      },
      test("an exhausted budget is surfaced, not retried") {
        // A stalled body is unlikely to recover, so an exhausted budget fails the call at once.
        val request = GiteaRequests.currentUser(config)

        for
          // Count backend calls independently of the observer to verify that
          // timeout exhaustion actually prevents another send.
          sent <- Ref.make(0)
          backend = taskStub.whenAnyRequest
            .thenRespondF(_ => sent.update(_ + 1) *> ZIO.never)
          fiber <- GiteaRequestExecutor(
            backend,
            maxRetries = 3,
            attemptTimeout = Duration.fromMillis(200)
          ).send(request).either.fork
          _ <- awaitPendingSleep
          _ <- TestClock.adjust(Duration.fromMillis(200))
          result <- fiber.join
          attempts <- sent.get
        yield assertTrue(
          // A retryable GET with three retries available: without the guard
          // this reaches the backend four times and costs four budgets.
          request.retryable,
          timeoutMessage(result) == Some(budgetExhausted(Duration.fromMillis(200))),
          attempts == 1
        )
      },
      test("halts retries and reports prior status when a retried attempt exceeds its budget") {
        val budget = Duration.fromMillis(200)
        val request = GiteaRequests.currentUser(config)

        for
          sent <- Ref.make(0)
          ref <- Ref.make(Chunk.empty[RequestEvent])
          backend = taskStub.whenAnyRequest.thenRespondF { _ =>
            sent.getAndUpdate(_ + 1).flatMap { previous =>
              if previous == 0 then ZIO.succeed(ResponseStub.adjust("", StatusCode.ServiceUnavailable))
              else ZIO.never
            }
          }
          fiber <- GiteaRequestExecutor(
            backend,
            maxRetries = 3,
            observer = recordingObserver(ref),
            attemptTimeout = budget
          ).send(request).either.fork
          start <- Clock.instant
          // Wait for attempt 1's jittered retry backoff (80-120 ms), ignoring its 200 ms budget sleep.
          retryDeadline <- (ZIO.yieldNow *> TestClock.sleeps)
            .map(_.filter(d => d.isAfter(start) && !d.isAfter(start.plusMillis(150))))
            .repeatUntil(_.nonEmpty)
            .map(_.min)
          _ <- TestClock.setTime(retryDeadline)
          _ <- awaitCount(sent, 2)
          _ <- (ZIO.yieldNow *> TestClock.sleeps)
            .repeatUntil(_.exists(!_.isBefore(retryDeadline.plus(budget))))
          _ <- TestClock.adjust(budget)
          result <- fiber.join
          attempts <- sent.get
          events <- ref.get
          event = events.headOption
          outcomeTimeout = event.map(_.outcome).collect {
            case RequestOutcome.Failure(GiteaError.TransportError(cause: java.util.concurrent.TimeoutException)) =>
              cause.getMessage
          }
        yield assertTrue(
          request.retryable,
          attempts == 2,
          timeoutMessage(result) == Some(budgetExhausted(budget)),
          events.size == 1,
          event.map(_.attempts) == Some(2),
          event.exists(_.retried),
          event.flatMap(_.status) == Some(503),
          outcomeTimeout == Some(budgetExhausted(budget))
        )
      }
    ),
    suite("telemetry")(
      test("reports the HTTP status of the response that arrived") {
        for
          backend <- respondWith(ok(user))
          (_, events) <- sendCurrentUser(backend, maxRetries = 0)
        yield assertTrue(events.headOption.flatMap(_.status) == Some(200), events.size == 1, !events.exists(_.retried))
      },
      test("counts every attempt a retried call made") {
        for
          backend <- respondWith(rateLimited("retry-after" -> "0"), ok(user))
          (_, events) <- sendCurrentUser(backend, maxRetries = 2)
        yield assertTrue(events.size == 1, events.headOption.map(_.attempts) == Some(2), events.exists(_.retried))
      },
      test("counts transport failures before a successful response") {
        for
          sent <- Ref.make(0)
          backend = taskStub.whenAnyRequest.thenRespondF { _ =>
            sent.getAndUpdate(_ + 1).flatMap { previous =>
              if previous < 2 then ZIO.fail(new RuntimeException("connection refused"))
              else ZIO.succeed(ok(user))
            }
          }
          ref <- Ref.make(Chunk.empty[RequestEvent])
          fiber <- GiteaRequestExecutor(backend, maxRetries = 2, recordingObserver(ref))
            .send(GiteaRequests.currentUser(config))
            .fork
          _ <- elapseRetrySleeps(2)
          result <- fiber.join
          events <- ref.get
          issued <- sent.get
        yield assertTrue(
          result.login.contains("alice"),
          issued == 3,
          events.size == 1,
          events.headOption.map(_.attempts) == Some(issued),
          events.headOption.flatMap(_.status) == Some(200),
          events.exists(_.retried)
        )
      },
      test("counts every failed transport attempt when no response arrives") {
        val refused = new RuntimeException("connection refused")
        val backend = taskStub.whenAnyRequest.thenRespondF(_ => ZIO.fail(refused))

        for
          ref <- Ref.make(Chunk.empty[RequestEvent])
          fiber <- GiteaRequestExecutor(backend, maxRetries = 2, recordingObserver(ref))
            .send(GiteaRequests.currentUser(config))
            .either
            .fork
          _ <- elapseRetrySleeps(2)
          result <- fiber.join
          events <- ref.get
        yield assertTrue(
          result == Left(GiteaError.TransportError(refused)),
          events.size == 1,
          events.headOption.map(_.attempts) == Some(3),
          events.forall(_.status.isEmpty),
          events.exists(_.retried)
        )
      },
      test("an observer that never finishes cannot withhold the result") {
        // `catchAllCause` handles an observer that fails, not one that hangs.
        // The recommended escape hatch in the scaladoc — offer to a `Queue` —
        // is precisely what suspends forever once that queue is full, so this
        // is the shape a well-intentioned observer actually fails in.
        for
          interrupted <- zio.Promise.make[Nothing, Unit]
          stalling = new GiteaObserver:
            def onComplete(event: RequestEvent): UIO[Unit] = ZIO.never.onInterrupt(interrupted.succeed(()).unit)
          backend <- respondWith(ok(user))
          fiber <- GiteaRequestExecutor(backend, maxRetries = 0, stalling)
            .send(GiteaRequests.currentUser(config))
            .fork
          // The observer budget, not the attempt timeout the finished call left behind.
          _ <- awaitSleepWithin(Duration.fromSeconds(1))
          early <- fiber.poll
          _ <- TestClock.adjust(Duration.fromSeconds(1))
          result <- fiber.join
          _ <- interrupted.await
        yield assertTrue(early.isEmpty, result.login.contains("alice"))
      },
      test("an observer that throws before returning an effect cannot break a successful call") {
        val throwing = new GiteaObserver:
          def onComplete(event: RequestEvent): UIO[Unit] = throw new IllegalStateException("observer blew up")

        for
          backend <- respondWith(ok(user))
          result <- GiteaRequestExecutor(backend, maxRetries = 0, throwing).send(GiteaRequests.currentUser(config))
        yield assertTrue(result.login.contains("alice"))
      },
      test("emits an event when the call dies with a defect") {
        // A defect is reported as a TransportError so success and failure counts sum to the request count.
        val exploding = GiteaRequest(
          endpoint = GiteaEndpoints.userGetCurrent,
          request = basicRequest.get(uri"https://gitea.example/api/v1/user").response(asStringAlways),
          decode = _ => throw new RuntimeException("decode blew up"),
          retryable = false
        )

        for
          backend <- respondWith(ok(user))
          ref <- Ref.make(Chunk.empty[RequestEvent])
          exit <- GiteaRequestExecutor(backend, maxRetries = 0, recordingObserver(ref)).send(exploding).exit
          events <- ref.get
        yield assertTrue(
          exit.causeOption.flatMap(_.dieOption).map(_.getMessage) == Some("decode blew up"),
          events.size == 1,
          events.map(_.outcome).collect { case RequestOutcome.Failure(GiteaError.TransportError(cause)) =>
            cause.getMessage
          } == Chunk("decode blew up")
        )
      },
      test("reports the end-to-end duration of the call") {
        val slowBackend = taskStub.whenAnyRequest.thenRespondF(_ => ZIO.sleep(Duration.fromSeconds(2)).as(ok(user)))

        for
          ref <- Ref.make(Chunk.empty[RequestEvent])
          fiber <- GiteaRequestExecutor(slowBackend, maxRetries = 0, recordingObserver(ref))
            .send(GiteaRequests.currentUser(config))
            .fork
          // The attempt timeout and the backend's own sleep.
          _ <- awaitPendingSleeps(2)
          _ <- TestClock.adjust(Duration.fromSeconds(2))
          _ <- fiber.join
          events <- ref.get
        yield assertTrue(events.map(_.duration) == Chunk(Duration.fromSeconds(2)))
      },
      test("reports the status of an earlier attempt when the final attempt got no response") {
        val refused = new RuntimeException("connection refused")

        for
          sent <- Ref.make(0)
          backend = taskStub.whenAnyRequest.thenRespondF { _ =>
            sent.getAndUpdate(_ + 1).flatMap { previous =>
              if previous == 0 then ZIO.succeed(ResponseStub.adjust("", StatusCode.ServiceUnavailable))
              else ZIO.fail(refused)
            }
          }
          ref <- Ref.make(Chunk.empty[RequestEvent])
          fiber <- GiteaRequestExecutor(backend, maxRetries = 1, recordingObserver(ref))
            .send(GiteaRequests.currentUser(config))
            .either
            .fork
          _ <- elapseRetrySleeps(1)
          result <- fiber.join
          events <- ref.get
        yield assertTrue(
          result == Left(GiteaError.TransportError(refused)),
          events.size == 1,
          events.headOption.flatMap(_.status) == Some(503),
          events.headOption.map(_.attempts) == Some(2)
        )
      },
      test("reports no status when no response ever arrived") {
        val backend = taskStub
          .whenAnyRequest
          .thenRespondF(_ => ZIO.fail(new RuntimeException("connection refused")))

        sendCurrentUser(backend, maxRetries = 0).map { case (_, events) =>
          assertTrue(events.size == 1, events.forall(_.status.isEmpty), events.headOption.map(_.attempts) == Some(1))
        }
      },
      test("propagates caller interruption while waiting on a stalling observer") {
        val backend = taskStub.whenAnyRequest.thenRespond(ok(user))
        for
          observerStarted <- zio.Promise.make[Nothing, Unit]
          stallingObserver = GiteaObserver.fromFunction(_ => observerStarted.succeed(()) *> ZIO.never)
          fiber <- GiteaRequestExecutor(backend, maxRetries = 0, stallingObserver)
            .send(GiteaRequests.currentUser(config))
            .fork
          _ <- observerStarted.await
          exit <- fiber.interrupt
        yield assertTrue(exit.isInterrupted)
      },
      test("a self-interrupting observer cannot cancel the completed request") {
        val backend = taskStub.whenAnyRequest.thenRespond(ok(user))
        val selfInterrupting = GiteaObserver.fromFunction(_ => ZIO.interrupt)
        GiteaRequestExecutor(backend, maxRetries = 0, selfInterrupting)
          .send(GiteaRequests.currentUser(config))
          .map(result => assertTrue(result.login.contains("alice")))
      }
    )
  ) @@ TestAspect.timeout(Duration.fromSeconds(60))
