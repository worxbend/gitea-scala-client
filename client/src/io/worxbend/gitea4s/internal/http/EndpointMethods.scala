package io.worxbend.gitea4s.internal.http

import io.worxbend.gitea4s.http.GiteaEndpoint
import sttp.model.Method

import java.util.Locale

/** Reads and normalizes a `GiteaEndpoint`'s HTTP verb, case-insensitive and ignoring surrounding HTTP OWS. */
private[gitea4s] object EndpointMethods:
  private val RightGet: Either[String, Method] = Right(Method.GET)
  private val RightPost: Either[String, Method] = Right(Method.POST)
  private val RightPut: Either[String, Method] = Right(Method.PUT)
  private val RightPatch: Either[String, Method] = Right(Method.PATCH)
  private val RightDelete: Either[String, Method] = Right(Method.DELETE)
  private val RightHead: Either[String, Method] = Right(Method.HEAD)

  def isReadOnly(method: Method): Boolean =
    method == Method.GET || method == Method.HEAD

  /** Trims HTTP OWS and uppercases with `Locale.ROOT`, returning `""` for `null`. */
  def normalizeMethod(raw: String): String =
    if raw == null then ""
    else
      raw match
        case "GET" | "POST" | "PUT" | "PATCH" | "DELETE" | "HEAD" => raw
        case _                                                    => trimOws(raw).toUpperCase(Locale.ROOT)

  extension (endpoint: GiteaEndpoint)
    /** `Left` with a message for a null or invalid method token; never throws. */
    def parsedMethod: Either[String, Method] =
      val raw = endpoint.method
      if raw == null then Left("HTTP method must not be null")
      else
        raw match
          case "GET"    => RightGet
          case "POST"   => RightPost
          case "PUT"    => RightPut
          case "PATCH"  => RightPatch
          case "DELETE" => RightDelete
          case "HEAD"   => RightHead
          case _ =>
            val normalized = normalizeMethod(raw)
            if normalized.isEmpty then Left("HTTP method must not be blank")
            else Method.safeApply(normalized)

    /** Throws `IllegalArgumentException` for an invalid verb, so use it only with built-in endpoints. */
    def httpMethod: Method =
      parsedMethod.fold(message => throw IllegalArgumentException(message), identity)

  private def trimOws(value: String): String =
    val start = value.indexWhere(ch => ch != ' ' && ch != '\t')
    if start < 0 then ""
    else
      val end = value.lastIndexWhere(ch => ch != ' ' && ch != '\t')
      value.substring(start, end + 1)
