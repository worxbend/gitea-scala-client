package io.worxbend.gitea4s.internal.http

import io.worxbend.gitea4s.http.GiteaEndpoint
import sttp.model.Method

import java.util.Locale

/** Reads a `GiteaEndpoint`'s verb as an sttp `Method`, case-insensitive and ignoring surrounding HTTP OWS. */
private[gitea4s] object EndpointMethods:
  extension (endpoint: GiteaEndpoint)
    /** `Left` with a message for a null or invalid method token; never throws. */
    def parsedMethod: Either[String, Method] =
      Option(endpoint.method)
        .toRight("HTTP method must not be null")
        .flatMap { raw =>
          val normalized = trimOws(raw).toUpperCase(Locale.ROOT)
          if normalized.isEmpty then Left("HTTP method must not be blank")
          else Method.safeApply(normalized)
        }

    /** Throws `IllegalArgumentException` for an invalid verb, so use it only with built-in endpoints. */
    def httpMethod: Method =
      parsedMethod.fold(message => throw IllegalArgumentException(message), identity)

  private def trimOws(value: String): String =
    val start = value.indexWhere(ch => ch != ' ' && ch != '\t')
    if start < 0 then ""
    else
      val end = value.lastIndexWhere(ch => ch != ' ' && ch != '\t')
      value.substring(start, end + 1)
