package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.HttpSpecFixtures.*
import io.worxbend.gitea4s.model.contract
import sttp.model.StatusCode
import zio.test.*

object SecretBearingDecodeFailureSpec extends ZIOSpecDefault:
  private val secret = "SECRET-SENTINEL-4f1c"

  def spec =
    suite("decode failures on secret-bearing responses")(
      test("a malformed created token keeps neither the secret in the body nor in toString") {
        val created = GeneratedUsersRequests.userCreateToken(config, "alice", contract.CreateAccessTokenOption("ci"))
        val malformed = s"""{"sha1":"$secret","id":"not-a-number"}"""

        val result = created.decode(created.request.send(respond(malformed, StatusCode.Created)))

        assertTrue(
          result match
            case Left(error @ GiteaError.DecodeError(_, body)) =>
              body == "<redacted>" && !error.toString.contains(secret)
            case _ => false
        )
      },
      test("a status error on a secret-bearing endpoint keeps the server's body") {
        val created = GeneratedUsersRequests.userCreateToken(config, "alice", contract.CreateAccessTokenOption("ci"))
        val errorBody = """{"message":"name taken"}"""

        val result = created.decode(created.request.send(respond(errorBody, StatusCode.UnprocessableEntity)))

        assertTrue(result == Left(GiteaError.UnprocessableEntity("name taken", errorBody)))
      }
    )
