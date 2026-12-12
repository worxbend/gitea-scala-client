package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.ClientSpecFixtures.{elapseRetrySleeps, taskStub}
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.HttpSpecFixtures.config
import io.worxbend.gitea4s.model.{EditGitHookOption, GitHook, contract}
import io.worxbend.gitea4s.observability.GiteaObserver
import sttp.client4.testing.{BackendStub, ResponseStub}
import sttp.model.StatusCode
import zio.test.*
import zio.{Duration, Ref, Task}

import java.util.concurrent.atomic.AtomicInteger

/** The public runner sends a builder's request through the backend and decodes the answer. */
object GiteaRequestRunnerSpec extends ZIOSpecDefault:
  /** Answers every request with `status` and `body`, recording `METHOD path` of each request sent. */
  private def countingBackend(sent: Ref[List[String]], status: StatusCode, body: String): BackendStub[Task] =
    taskStub.whenAnyRequest.thenRespondF { request =>
      sent.update(_ :+ s"${request.method} ${request.uri.path.mkString("/")}").as(ResponseStub.adjust(body, status))
    }

  /** Answers the first attempt with 503 ServiceUnavailable and subsequent attempts with 200 OK. */
  private def transientFailureThenOkBackend(attempts: Ref[Int], okBody: String): BackendStub[Task] =
    taskStub.whenAnyRequest.thenRespondF { _ =>
      attempts.updateAndGet(_ + 1).map { n =>
        if n == 1 then ResponseStub.adjust("unavailable", StatusCode.ServiceUnavailable)
        else ResponseStub.adjust(okBody, StatusCode.Ok)
      }
    }

  def spec: Spec[Any, GiteaError] = suite("GiteaRequestRunner")(
    test("sends the request through the backend and decodes the body") {
      for
        sent <- Ref.make(List.empty[String])
        runner = GiteaRequestRunner.fromConfig(config, countingBackend(sent, StatusCode.Ok, """{"version":"1.27.3"}"""))
        version <- runner.send(GeneratedCatalogRequests.getVersion(config))
        requests <- sent.get
      yield assertTrue(
        version == contract.ServerVersion(Some("1.27.3")),
        requests == List("GET root/api/v1/version")
      )
    },
    test("sends nothing until the effect runs, then once per run") {
      for
        sent <- Ref.make(List.empty[String])
        runner = GiteaRequestRunner.fromConfig(config, countingBackend(sent, StatusCode.Ok, "{}"))
        effect = runner.send(GeneratedCatalogRequests.getVersion(config))
        beforeRun <- sent.get
        _ <- effect *> effect
        afterRuns <- sent.get
      yield assertTrue(beforeRun.isEmpty, afterRuns.size == 2)
    },
    test("fails with a GiteaError on a non-success status") {
      for
        sent <- Ref.make(List.empty[String])
        runner = GiteaRequestRunner.fromConfig(
          config.withMaxRetries(0),
          countingBackend(sent, StatusCode.NotFound, """{"message":"missing"}""")
        )
        result <- runner.send(GeneratedCatalogRequests.getVersion(config)).either
      yield assertTrue(result.left.exists(_.isInstanceOf[GiteaError.NotFound]))
    },
    test("retries an idempotent write opted in via copy(retryable = true) and notifies observer") {
      val original = GiteaRequests.editGitHook(
        config,
        "octocat",
        "hello-world",
        "pre-receive",
        EditGitHookOption(content = Some("#!/bin/sh"))
      )
      for
        unoptedAttempts <- Ref.make(0)
        unoptedRunner = GiteaRequestRunner.fromConfig(
          config.withMaxRetries(1),
          transientFailureThenOkBackend(unoptedAttempts, """{"name":"pre-receive"}""")
        )
        unoptedResult <- unoptedRunner.send(original).either
        unoptedTotal <- unoptedAttempts.get
        attempts <- Ref.make(0)
        observed <- Ref.make(0)
        observer = GiteaObserver.fromFunction(_ => observed.update(_ + 1))
        runner = GiteaRequestRunner.fromConfig(
          config.withMaxRetries(1).withObserver(observer),
          transientFailureThenOkBackend(attempts, """{"name":"pre-receive"}""")
        )
        builtCount = new AtomicInteger(0)
        effect = runner.send {
          val _ = builtCount.incrementAndGet()
          original.copy(retryable = true)
        }
        builtBeforeRun = builtCount.get()
        fiber <- effect.fork
        _ <- elapseRetrySleeps(1)
        hook <- fiber.join
        totalAttempts <- attempts.get
        totalObserved <- observed.get
      yield assertTrue(
        !original.retryable,
        unoptedResult == Left(GiteaError.ServerError(503, "unavailable")),
        unoptedTotal == 1,
        builtBeforeRun == 0,
        hook == GitHook(name = Some("pre-receive")),
        totalAttempts == 2,
        totalObserved == 1,
        builtCount.get() == 1
      )
    },
    test("maps malformed JSON on 200 to DecodeError") {
      for
        sent <- Ref.make(List.empty[String])
        runner = GiteaRequestRunner.fromConfig(config.withMaxRetries(0), countingBackend(sent, StatusCode.Ok, "{bad"))
        result <- runner.send(GeneratedCatalogRequests.getVersion(config)).either
      yield assertTrue(result.left.exists(_.isInstanceOf[GiteaError.DecodeError]))
    }
  ) @@ TestAspect.timeout(Duration.fromSeconds(30))
