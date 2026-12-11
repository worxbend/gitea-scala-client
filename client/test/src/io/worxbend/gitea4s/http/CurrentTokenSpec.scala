package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.ClientSpecFixtures.taskStub
import io.worxbend.gitea4s.GiteaClient
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.HttpSpecFixtures.*
import sttp.client4.*
import sttp.client4.testing.ResponseStub
import sttp.model.{Method, StatusCode}
import zio.test.*

object CurrentTokenSpec extends ZIOSpecDefault:
  def spec =
    suite("current token operations")(
      test("builds an authenticated metadata request and decodes the response") {
        val built = GiteaRequests.currentToken(config)
        val request = built.request
        val backend = respond("""{"id":42,"name":"automation","user":{"login":"alice"}}""")
        val result = built.decode(request.send(backend))

        assertTrue(
          built.endpoint == GiteaEndpoints.getCurrentToken,
          request.method == Method.GET,
          request.uri.toString == "https://gitea.example/root/api/v1/token",
          request.header("Authorization").contains("token secret"),
          built.retryable,
          result.map(_.name) == Right(Some("automation"))
        )
      },
      test("revokes the token only on successful responses") {
        val built = GiteaRequests.deleteCurrentToken(config)
        val request = built.request
        val success = respond("", StatusCode.NoContent)
        val failure = respond("""{"message":"forbidden"}""", StatusCode.Forbidden)
        val loginPage = respond("<html>login</html>")
        val successResult = built.decode(request.send(success))
        val failureResult = built.decode(request.send(failure))
        val loginResult = built.decode(request.send(loginPage))

        assertTrue(
          built.endpoint == GiteaEndpoints.deleteCurrentToken,
          request.method == Method.DELETE,
          request.uri.toString == "https://gitea.example/root/api/v1/token",
          request.header("Authorization").contains("token secret"),
          !built.retryable,
          successResult == Right(()),
          failureResult == Left(GiteaError.Forbidden("forbidden", """{"message":"forbidden"}""")),
          loginResult == Left(GiteaError.ServerError(200, "<html>login</html>"))
        )
      },
      test("exposes token operations through the versioned facade") {
        val backend = taskStub
          .whenRequestMatches(_.method == Method.GET)
          .thenRespond(ResponseStub.adjust("""{"id":42,"name":"automation"}"""))
          .whenRequestMatches(_.method == Method.DELETE)
          .thenRespond(ResponseStub.adjust("", StatusCode.NoContent))
        val client = GiteaClient.fromBackend(config, backend)

        for
          token <- client.tokens.current
          _ <- client.tokens.revokeCurrent
        yield assertTrue(token.id.contains(42L))
      }
    )
