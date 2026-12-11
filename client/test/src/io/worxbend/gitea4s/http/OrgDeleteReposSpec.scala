package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.ClientSpecFixtures.taskStub
import io.worxbend.gitea4s.GiteaClient
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.HttpSpecFixtures.*
import sttp.client4.*
import sttp.client4.testing.ResponseStub
import sttp.model.{Method, StatusCode}
import zio.test.*

object OrgDeleteReposSpec extends ZIOSpecDefault:
  def spec =
    suite("delete organization repositories")(
      test("accepts only the documented 202 and 204 statuses") {
        val built = GiteaRequests.orgDeleteRepos(config, "space org")
        val request = built.request
        val accepted = respond("", StatusCode.Accepted)
        val noContent = respond("", StatusCode.NoContent)
        val loginPage = respond("<html>login</html>")
        val denied = respond("", StatusCode.Forbidden)
        val acceptedResult = built.decode(request.send(accepted))
        val noContentResult = built.decode(request.send(noContent))
        val loginResult = built.decode(request.send(loginPage))
        val deniedResult = built.decode(request.send(denied))

        assertTrue(
          built.endpoint == GiteaEndpoints.orgDeleteRepos,
          request.method == Method.DELETE,
          request.uri.toString == "https://gitea.example/root/api/v1/orgs/space%20org/repos",
          request.header("Authorization").contains("token secret"),
          request.body == NoBody,
          !built.retryable,
          acceptedResult == Right(()),
          noContentResult == Right(()),
          loginResult == Left(GiteaError.ServerError(200, "<html>login</html>")),
          deniedResult == Left(GiteaError.Forbidden("Forbidden", ""))
        )
      },
      test("the versioned facade exposes explicit bulk deletion") {
        val backend = taskStub
          .whenAnyRequest.thenRespond(ResponseStub.adjust("", StatusCode.Accepted))
        val client = GiteaClient.fromBackend(config, backend)

        assertZIO(client.orgs.deleteAllRepositories("example"))(Assertion.equalTo(()))
      }
    )
