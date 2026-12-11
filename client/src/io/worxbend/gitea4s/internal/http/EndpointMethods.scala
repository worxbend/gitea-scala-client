package io.worxbend.gitea4s.internal.http

import io.worxbend.gitea4s.http.GiteaEndpoint
import sttp.model.Method

import java.util.Locale

/** Reads an endpoint's verb as an sttp `Method`, trimming and upper-casing it on every call.
  *
  * `httpMethod` throws for a verb that is not a valid HTTP method token; the
  * built-in endpoints all carry valid verbs.
  */
private[gitea4s] object EndpointMethods:
  extension (endpoint: GiteaEndpoint)
    def parsedMethod: Either[String, Method] =
      Method.safeApply(endpoint.method.trim.toUpperCase(Locale.ROOT))

    def httpMethod: Method =
      parsedMethod.fold(message => throw IllegalArgumentException(message), identity)
