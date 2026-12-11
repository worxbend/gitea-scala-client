package io.worxbend.gitea4s.error

import java.time.Instant

/** The error channel for every gitea4s call.
  *
  * HTTP failures keep the response body; resource-state statuses map to explicit
  * cases (`MethodNotAllowed` 405, `PreconditionFailed` 412, `Locked` 423, …);
  * `RateLimited` carries the reset time when Gitea sends one; `DecodeError` keeps
  * the raw body; and `TransportError` preserves the underlying cause. Every
  * `body` is the server response, truncated when it exceeds the mapper's limit.
  */
sealed trait GiteaError extends Product with Serializable:
  /** A one-line summary of what went wrong, defined for every case.
    *
    * It is not a replacement for the server response: match on the case and read `body`.
    */
  def message: String

object GiteaError:
  /** HTTP 400. */
  final case class BadRequest(message: String, body: String) extends GiteaError
  /** HTTP 401: missing or rejected credentials. */
  final case class Unauthorized(message: String, body: String) extends GiteaError
  /** HTTP 403. */
  final case class Forbidden(message: String, body: String) extends GiteaError
  /** HTTP 404. */
  final case class NotFound(message: String, body: String) extends GiteaError
  /** HTTP 405. */
  final case class MethodNotAllowed(message: String, body: String) extends GiteaError
  /** HTTP 409. */
  final case class Conflict(message: String, body: String) extends GiteaError
  /** HTTP 412. */
  final case class PreconditionFailed(message: String, body: String) extends GiteaError
  /** HTTP 422. */
  final case class UnprocessableEntity(message: String, body: String) extends GiteaError
  /** HTTP 423. */
  final case class Locked(message: String, body: String) extends GiteaError
  /** HTTP 429; `resetAt` is the reset time when Gitea sends one. */
  final case class RateLimited(resetAt: Option[Instant], body: String) extends GiteaError:
    def message: String = resetAt.fold("Rate limited")(instant => s"Rate limited until $instant")

  /** Any HTTP status without a dedicated case. */
  final case class ServerError(status: Int, body: String) extends GiteaError:
    def message: String = s"HTTP $status"

  /** A successful response whose body did not decode; `body` keeps the raw response text. */
  final case class DecodeError(message: String, body: String) extends GiteaError

  /** The request never produced a response; `cause` keeps the underlying failure. */
  final case class TransportError(cause: Throwable) extends GiteaError:
    // A `Throwable` may have a null message, and `getClass.getName` is more use
    // to a reader than the word "null".
    def message: String = Option(cause.getMessage).getOrElse(cause.toString)
