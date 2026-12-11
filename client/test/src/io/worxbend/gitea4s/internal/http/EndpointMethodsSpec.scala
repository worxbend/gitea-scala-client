package io.worxbend.gitea4s.internal.http

import io.worxbend.gitea4s.http.{GiteaEndpoint, GiteaEndpoints, GiteaRequest}
import io.worxbend.gitea4s.internal.http.EndpointMethods.httpMethod
import sttp.model.Method
import zio.test.*

object EndpointMethodsSpec extends ZIOSpecDefault:
  private val supportedMethods: Set[Method] = Set(Method.GET, Method.POST, Method.PUT, Method.PATCH, Method.DELETE)

  def spec =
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
      }
    )
