package io.worxbend.gitea4s.error

import zio.test.*

import java.io.IOException
import java.time.Instant

object GiteaErrorSpec extends ZIOSpecDefault:
  private val body = """{"message":"ignored"}"""

  def spec =
    suite("GiteaError.message")(
      test("a 4xx case reports the server message it was built with") {
        assertTrue(GiteaError.Locked("repository is archived", body).message == "repository is archived")
      },
      test("RateLimited names the reset time only when Gitea sent one") {
        val resetAt = Instant.parse("2026-06-18T00:00:00Z")

        assertTrue(
          GiteaError.RateLimited(None, body).message == "Rate limited",
          GiteaError.RateLimited(Some(resetAt), body).message == s"Rate limited until $resetAt"
        )
      },
      test("ServerError reports the HTTP status") {
        assertTrue(GiteaError.ServerError(503, body).message == "HTTP 503")
      },
      test("TransportError reports the cause message, or the cause itself when it has none") {
        assertTrue(
          GiteaError.TransportError(IOException("reset")).message == "reset",
          GiteaError.TransportError(IOException()).message == "java.io.IOException",
          GiteaError.TransportError(IOException("")).message == "java.io.IOException"
        )
      }
    )
