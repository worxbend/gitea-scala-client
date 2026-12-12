package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.internal.http.EndpointMethods.parsedMethod
import sttp.client4.{Request, Response}
import sttp.model.Method

/** An immutable description of one Gitea call that yields an `A`.
  *
  * Building one does nothing: no request is sent until a client, or a
  * [[GiteaRequestRunner]] built with the same configuration, sends it, and
  * the same value may be sent any number of times.
  */
sealed trait GiteaRequest[A]:
  type Body

  def endpoint: GiteaEndpoint
  private[gitea4s] def request: Request[Body]
  private[gitea4s] def decode(response: Response[Body]): Either[GiteaError, A]
  /** Whether the executor may resend after a transient failure.
    *
    * When true, a 429, a 500/502/503/504, or any transport failure except a
    * redirect loop, an oversized body or an exhausted attempt timeout is
    * retried up to `GiteaConfig.maxRetries` times; every other failure
    * surfaces at once.
    * When false, the request is sent exactly once. Requests built by
    * [[GiteaRequests]] are retryable exactly when [[GiteaRequest.isReadOnly]]
    * holds for their endpoint.
    */
  def retryable: Boolean

  /** The same request with its retry policy replaced, e.g. to opt an idempotent write into retries. */
  def copy(retryable: Boolean = this.retryable): GiteaRequest[A] =
    GiteaRequest.withBody(endpoint, request, decode, retryable)

object GiteaRequest:
  private val readOnlyMethods: Set[Method] = Set(Method.GET, Method.HEAD)

  /** A request whose response body is read as a `String`, the form every JSON endpoint uses. */
  def apply[A](
      endpoint: GiteaEndpoint,
      request: Request[String],
      decode: Response[String] => Either[GiteaError, A],
      retryable: Boolean
  ): GiteaRequest[A] { type Body = String } =
    new Impl[A, String](endpoint, request, decode, retryable)

  /** A request with a custom sttp response body `B`, such as `Array[Byte]` for binary downloads. */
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

    override def copy(retryable: Boolean = this.retryable): GiteaRequest[A] =
      if retryable == this.retryable then this
      else new Impl(endpoint, request, decodeResponse, retryable)
