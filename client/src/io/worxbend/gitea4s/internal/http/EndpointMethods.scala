package io.worxbend.gitea4s.internal.http

import io.worxbend.gitea4s.http.GiteaEndpoint
import sttp.model.Method

import java.util.Locale

/** Reads a `GiteaEndpoint`'s verb as an sttp `Method`, case-insensitive and ignoring surrounding whitespace. */
private[gitea4s] object EndpointMethods:
  extension (endpoint: GiteaEndpoint)
    /** `Left` with sttp's message for an invalid method token; never throws. */
    def parsedMethod: Either[String, Method] =
      Method.safeApply(endpoint.method.trim.toUpperCase(Locale.ROOT))

    /** Throws `IllegalArgumentException` for an invalid verb, so use it only with built-in endpoints. */
    def httpMethod: Method =
      parsedMethod.fold(message => throw IllegalArgumentException(message), identity)
