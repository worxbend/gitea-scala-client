package io.worxbend.gitea4s.internal.http

import io.worxbend.gitea4s.http.{GiteaEndpoint, GiteaEndpoints, GiteaRequest}
import io.worxbend.gitea4s.internal.http.EndpointMethods.{httpMethod, parsedMethod}
import sttp.model.Method
import zio.test.*

import scala.util.Try

object EndpointMethodsSpec extends ZIOSpecDefault:
  private val supportedMethods: Set[Method] = Set(Method.GET, Method.POST, Method.PUT, Method.PATCH, Method.DELETE)

  def spec: Spec[Any, Any] =
    suite("Endpoint methods")(
      test("every declared endpoint uses a supported HTTP method") {
        val unsupported = GiteaEndpoints.all.filterNot(endpoint => supportedMethods.contains(endpoint.httpMethod))

        assertTrue(GiteaEndpoints.all.nonEmpty, unsupported.isEmpty)
      },
      test("normalises a lower-case verb") {
        val endpoint = GiteaEndpoint("get", "/x", "x", Nil, "")

        assertTrue(endpoint.httpMethod == Method.GET)
      },
      test("trims a padded lower-case verb in both httpMethod and isReadOnly") {
        val endpoint = GiteaEndpoint(" get ", "/x", "x", Nil, "")

        assertTrue(endpoint.httpMethod == Method.GET, GiteaRequest.isReadOnly(endpoint))
      },
      test("isReadOnly answers false for a malformed verb instead of throwing") {
        assertTrue(
          !GiteaRequest.isReadOnly(GiteaEndpoint("bad method", "/x", "x", Nil, "")),
          GiteaRequest.isReadOnly(GiteaEndpoint("head", "/x", "x", Nil, ""))
        )
      },
      test("parsedMethod returns a Left with a message for a malformed verb") {
        val parsed = malformedEndpoint.parsedMethod

        assertTrue(parsed.left.exists(_.nonEmpty))
      },
      test("httpMethod throws IllegalArgumentException for a malformed verb") {
        val failure = Try(malformedEndpoint.httpMethod).failed.toOption.map(_.getClass)

        assertTrue(failure == Some(classOf[IllegalArgumentException]))
      },
      test("parsedMethod rejects blank, null, and control-character verbs and accepts valid non-read-only verbs") {
        assertTrue(
          GiteaEndpoint("", "/x", "x", Nil, "").parsedMethod.isLeft,
          GiteaEndpoint("   ", "/x", "x", Nil, "").parsedMethod.isLeft,
          GiteaEndpoint("\r\nGET\u0000", "/x", "x", Nil, "").parsedMethod.isLeft,
          GiteaEndpoint(null, "/x", "x", Nil, "").parsedMethod.isLeft,
          GiteaEndpoint("options", "/x", "x", Nil, "").parsedMethod == Right(Method.OPTIONS),
          !GiteaRequest.isReadOnly(GiteaEndpoint("options", "/x", "x", Nil, ""))
        )
      },
      test("normalizeMethod trims OWS, uppercases with Locale.ROOT, and handles null") {
        assertTrue(
          EndpointMethods.normalizeMethod("GET") == "GET",
          EndpointMethods.normalizeMethod("\t get ") == "GET",
          EndpointMethods.normalizeMethod("   ") == "",
          EndpointMethods.normalizeMethod(null) == ""
        )
      }
    )

  private val malformedEndpoint: GiteaEndpoint = GiteaEndpoint("bad method", "/x", "x", Nil, "")
