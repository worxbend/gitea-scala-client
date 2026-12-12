package io.worxbend.gitea4s.error

import zio.test.*

import java.io.IOException
import java.time.Instant

object GiteaErrorSpec extends ZIOSpecDefault:
  private val body = """{"message":"ignored"}"""

  def spec =
    suite("GiteaError")(
      messageSuite,
      statusCodeSuite,
      responseBodySuite
    )

  private def messageSuite =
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
          GiteaError.TransportError(IOException("")).message == "java.io.IOException",
          GiteaError.TransportError(IOException("  ")).message == "java.io.IOException"
        )
      },
      test("TransportError truncates oversized messages at maxBodyChars without splitting surrogate pairs") {
        val exact = "x" * GiteaError.maxBodyChars
        val exactSurrogate = ("x" * (GiteaError.maxBodyChars - 2)) + "\uD83D\uDE00"
        val oversized = "x" * (GiteaError.maxBodyChars + 1)
        val prefixBeforeSurrogate = "x" * (GiteaError.maxBodyChars - 1)
        val straddlingSurrogate = prefixBeforeSurrogate + "\uD83D\uDE00tail"

        assertTrue(
          GiteaError.TransportError(IOException(exact)).message == exact,
          GiteaError.TransportError(IOException(exactSurrogate)).message == exactSurrogate,
          GiteaError.TransportError(IOException(oversized)).message == exact,
          GiteaError.TransportError(IOException(straddlingSurrogate)).message == prefixBeforeSurrogate
        )
      }
    )

  private def statusCodeSuite =
    suite("GiteaError.statusCode")(
      test("reports the HTTP status of each status case, and None for errors without a failed status") {
        val cases: List[(String, GiteaError, Option[Int])] = List(
          ("BadRequest", GiteaError.BadRequest("m", body), Some(400)),
          ("Unauthorized", GiteaError.Unauthorized("m", body), Some(401)),
          ("Forbidden", GiteaError.Forbidden("m", body), Some(403)),
          ("NotFound", GiteaError.NotFound("m", body), Some(404)),
          ("MethodNotAllowed", GiteaError.MethodNotAllowed("m", body), Some(405)),
          ("Conflict", GiteaError.Conflict("m", body), Some(409)),
          ("PreconditionFailed", GiteaError.PreconditionFailed("m", body), Some(412)),
          ("UnprocessableEntity", GiteaError.UnprocessableEntity("m", body), Some(422)),
          ("Locked", GiteaError.Locked("m", body), Some(423)),
          ("RateLimited", GiteaError.RateLimited(None, body), Some(429)),
          ("ServerError(302)", GiteaError.ServerError(302, body), Some(302)),
          ("ServerError(503)", GiteaError.ServerError(503, body), Some(503)),
          ("DecodeError", GiteaError.DecodeError("bad json", body), None),
          ("TransportError", GiteaError.TransportError(IOException("reset")), None)
        )

        val actual = cases.map((name, error, _) => name -> error.statusCode)
        val expected = cases.map((name, _, status) => name -> status)

        assertTrue(actual == expected)
      }
    )

  private def responseBodySuite =
    suite("GiteaError.responseBody")(
      test("returns Some(body) for all response-carrying cases and None for TransportError") {
        val cases: List[(String, GiteaError, Option[String])] = List(
          ("BadRequest", GiteaError.BadRequest("m", "b-400"), Some("b-400")),
          ("Unauthorized", GiteaError.Unauthorized("m", "b-401"), Some("b-401")),
          ("Forbidden", GiteaError.Forbidden("m", "b-403"), Some("b-403")),
          ("NotFound", GiteaError.NotFound("m", "b-404"), Some("b-404")),
          ("MethodNotAllowed", GiteaError.MethodNotAllowed("m", "b-405"), Some("b-405")),
          ("Conflict", GiteaError.Conflict("m", "b-409"), Some("b-409")),
          ("PreconditionFailed", GiteaError.PreconditionFailed("m", "b-412"), Some("b-412")),
          ("UnprocessableEntity", GiteaError.UnprocessableEntity("m", "b-422"), Some("b-422")),
          ("Locked", GiteaError.Locked("m", "b-423"), Some("b-423")),
          ("RateLimited", GiteaError.RateLimited(None, "b-429"), Some("b-429")),
          ("ServerError", GiteaError.ServerError(503, "b-503"), Some("b-503")),
          ("DecodeError", GiteaError.DecodeError("bad json", body), Some(body)),
          ("DecodeError(empty)", GiteaError.DecodeError("empty", ""), Some("")),
          ("DecodeError(redacted)", GiteaError.DecodeError("bad secret", "<redacted>"), Some("<redacted>")),
          ("TransportError", GiteaError.TransportError(IOException("reset")), None)
        )

        val actual = cases.map((name, error, _) => name -> error.responseBody)
        val expected = cases.map((name, _, expectedBody) => name -> expectedBody)

        assertTrue(actual == expected)
      }
    )
