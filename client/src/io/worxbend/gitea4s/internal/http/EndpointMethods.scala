package io.worxbend.gitea4s.internal.http

import io.worxbend.gitea4s.http.GiteaEndpoint
import sttp.model.Method

import java.util.Locale

/** Reads an endpoint's verb as an sttp `Method`, upper-casing it on every call.
  *
  * Throws for a verb that is not a valid HTTP method token; the built-in
  * endpoints all carry valid verbs.
  */
private[gitea4s] object EndpointMethods:
  extension (endpoint: GiteaEndpoint)
    def httpMethod: Method =
      Method.unsafeApply(endpoint.method.toUpperCase(Locale.ROOT))
