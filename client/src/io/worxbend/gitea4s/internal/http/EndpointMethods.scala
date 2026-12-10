package io.worxbend.gitea4s.internal.http

import io.worxbend.gitea4s.http.GiteaEndpoint
import sttp.model.Method

import java.util.Locale

/** Reads an endpoint's verb as an sttp `Method`, normalised once. */
private[gitea4s] object EndpointMethods:
  extension (endpoint: GiteaEndpoint)
    def httpMethod: Method =
      Method.unsafeApply(endpoint.method.toUpperCase(Locale.ROOT))
