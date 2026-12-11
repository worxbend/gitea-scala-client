package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.internal.http.EndpointMethods.parsedMethod
import sttp.client4.{Request, Response}
import sttp.model.Method

sealed trait GiteaRequest[A]:
  type Body

  def endpoint: GiteaEndpoint
  private[gitea4s] def request: Request[Body]
  private[gitea4s] def decode(response: Response[Body]): Either[GiteaError, A]
  def retryable: Boolean

  def copy(retryable: Boolean = this.retryable): GiteaRequest[A] =
    GiteaRequest.withBody(endpoint, request, decode, retryable)

object GiteaRequest:
  private val readOnlyMethods: Set[Method] = Set(Method.GET, Method.HEAD)

  def apply[A](
      endpoint: GiteaEndpoint,
      request: Request[String],
      decode: Response[String] => Either[GiteaError, A],
      retryable: Boolean
  ): GiteaRequest[A] { type Body = String } =
    new Impl[A, String](endpoint, request, decode, retryable)

  def withBody[A, B](
      endpoint: GiteaEndpoint,
      request: Request[B],
      decode: Response[B] => Either[GiteaError, A],
      retryable: Boolean
  ): GiteaRequest[A] { type Body = B } =
    new Impl(endpoint, request, decode, retryable)

  /** Whether the endpoint's verb is GET or HEAD; a verb that is not a valid HTTP method is not read-only. */
  def isReadOnly(endpoint: GiteaEndpoint): Boolean =
    endpoint.parsedMethod.toOption.exists(readOnlyMethods.contains)

  private final class Impl[A, B](
      val endpoint: GiteaEndpoint,
      val request: Request[B],
      decodeResponse: Response[B] => Either[GiteaError, A],
      val retryable: Boolean
  ) extends GiteaRequest[A]:
    type Body = B

    def decode(response: Response[B]): Either[GiteaError, A] =
      decodeResponse(response)
