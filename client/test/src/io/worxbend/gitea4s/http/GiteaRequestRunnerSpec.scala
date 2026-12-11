package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.ClientSpecFixtures.taskStub
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.HttpSpecFixtures.config
import io.worxbend.gitea4s.model.contract
import sttp.client4.testing.{BackendStub, ResponseStub}
import sttp.model.StatusCode
import zio.test.*
import zio.{Duration, Ref, Task}

/** The public runner sends a builder's request through the backend and decodes the answer. */
object GiteaRequestRunnerSpec extends ZIOSpecDefault:
  /** Answers every request with `status` and `body`, recording `METHOD path` of each request sent. */
  private def countingBackend(sent: Ref[List[String]], status: StatusCode, body: String): BackendStub[Task] =
    taskStub.whenAnyRequest.thenRespondF { request =>
      sent.update(_ :+ s"${request.method} ${request.uri.path.mkString("/")}").as(ResponseStub.adjust(body, status))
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
    }
  ) @@ TestAspect.timeout(Duration.fromSeconds(30))
