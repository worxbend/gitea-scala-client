package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.model.Auth
import sttp.client4.*
import sttp.client4.testing.{BackendStub, ResponseStub}
import sttp.model.StatusCode
import zio.test.*

object CreatedStopwatchSuccessSpec extends ZIOSpecDefault:
  private val config = GiteaConfig.default(uri"https://gitea.example/root", Auth.Token("secret"))

  private val calls: List[(String, GiteaRequest[Unit])] = List(
    "startIssueStopwatch" -> GiteaRequests.startIssueStopwatch(config, "owner", "repo", 7),
    "stopIssueStopwatch" -> GiteaRequests.stopIssueStopwatch(config, "owner", "repo", 7)
  )

  def spec =
    suite("201-only stopwatch writes")(
      test("201 succeeds and 200 fails") {
        val login = BackendStub.synchronous.whenAnyRequest.thenRespond(
          ResponseStub.adjust("<html>login</html>", StatusCode.Ok)
        )
        val created = BackendStub.synchronous.whenAnyRequest.thenRespond(
          ResponseStub.adjust("", StatusCode.Created)
        )
        val acceptedLogin = calls.collect {
          case (name, built) if built.decode(built.request.send(login)).isRight => name
        }
        val rejectedCreated = calls.collect {
          case (name, built) if built.decode(built.request.send(created)).isLeft => name
        }

        assertTrue(calls.length == 2, acceptedLogin == Nil, rejectedCreated == Nil)
      }
    )
