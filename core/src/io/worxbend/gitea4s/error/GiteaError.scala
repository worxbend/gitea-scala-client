package io.worxbend.gitea4s.error

import io.worxbend.gitea4s.internal.ErrorTextTruncation

import java.time.Instant

/** The error channel for every gitea4s call.
  *
  * HTTP failures keep the response body; resource-state statuses map to explicit
  * cases (`MethodNotAllowed` 405, `PreconditionFailed` 412, `Locked` 423, …);
  * `RateLimited` carries the reset time when Gitea sends one; `DecodeError` keeps
  * the raw body (or `"<redacted>"` when a credential-bearing response fails to
  * decode via `GiteaResponseMapper.decodeJsonAtRedacted`); and `TransportError`
  * preserves the underlying cause.
  *
  * Every `body`, including `DecodeError.body`, is the server response
  * truncated to at most [[GiteaError.maxBodyChars]] characters (except when
  * redacted to `"<redacted>"` for credential-bearing decode failures); a binary error
  * body has at most four bytes per kept character decoded. Truncation never splits a character: it stops
  * before a cut UTF-8 sequence or surrogate pair. A message lifted from an
  * error body is bounded the same way; a `DecodeError.message` is the
  * decoder's own description and is not truncated.
  */
sealed trait GiteaError extends Product with Serializable:
  /** A short summary of what went wrong, defined for every case.
    *
    * It is not a replacement for the server response: match on the case and read `body`. For the 4xx cases and
    * `TransportError` it is server or exception text, truncated but not sanitised, so it can span lines or hold
    * control characters. Escape it before writing it to a line-oriented log.
    */
  def message: String

  /** The HTTP status of the response that caused this error, or `None` when no failed status applies.
    *
    * `DecodeError` came from an accepted response and `TransportError` from no response at all, so both give
    * `None`.
    */
  def statusCode: Option[Int] = this match
    case _: GiteaError.BadRequest => Some(400)
    case _: GiteaError.Unauthorized => Some(401)
    case _: GiteaError.Forbidden => Some(403)
    case _: GiteaError.NotFound => Some(404)
    case _: GiteaError.MethodNotAllowed => Some(405)
    case _: GiteaError.Conflict => Some(409)
    case _: GiteaError.PreconditionFailed => Some(412)
    case _: GiteaError.UnprocessableEntity => Some(422)
    case _: GiteaError.Locked => Some(423)
    case _: GiteaError.RateLimited => Some(429)
    case GiteaError.ServerError(status, _) => Some(status)
    case _: GiteaError.DecodeError => None
    case _: GiteaError.TransportError => None

  /** The server response body associated with this error, or `None` when no response arrived.
    *
    * Returns `Some(body)` for every HTTP and decode failure (following the same truncation and `"<redacted>"`
    * rules as each case's `body` field, including `Some("")` for a bodiless `DecodeError`), and `None` for
    * `TransportError`.
    */
  def responseBody: Option[String] = this match
    case GiteaError.BadRequest(_, body)          => Some(body)
    case GiteaError.Unauthorized(_, body)        => Some(body)
    case GiteaError.Forbidden(_, body)           => Some(body)
    case GiteaError.NotFound(_, body)            => Some(body)
    case GiteaError.MethodNotAllowed(_, body)    => Some(body)
    case GiteaError.Conflict(_, body)            => Some(body)
    case GiteaError.PreconditionFailed(_, body)  => Some(body)
    case GiteaError.UnprocessableEntity(_, body) => Some(body)
    case GiteaError.Locked(_, body)              => Some(body)
    case GiteaError.RateLimited(_, body)         => Some(body)
    case GiteaError.ServerError(_, body)         => Some(body)
    case GiteaError.DecodeError(_, body)         => Some(body)
    case _: GiteaError.TransportError            => None

object GiteaError:
  /** The most characters of server-supplied text a `GiteaError` keeps, in `body` and in a lifted `message`.
    *
    * Longer server text is cut at this length without splitting a character.
    */
  final val maxBodyChars: Int = 8192

  /** The 4xx cases that carry a server `message` and `body` and are never retried. */
  private[gitea4s] type StatusFailure = BadRequest | Unauthorized | Forbidden | NotFound | MethodNotAllowed |
    Conflict | PreconditionFailed | UnprocessableEntity | Locked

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

  /** A successful response the client could not turn into the expected value.
    *
    * `body` is usually the raw response text that failed to decode, cut short when long. It is `"<redacted>"` when a
    * credential-bearing response fails to decode (via `GiteaResponseMapper.decodeJsonAtRedacted`), and empty when the
    * client detects the problem itself, for example a 204 where content was required, or pagination past the
    * page limit.
    */
  final case class DecodeError(message: String, body: String) extends GiteaError

  /** No usable response arrived; `cause` keeps the underlying failure.
    *
    * Covers a connection failure, a redirect loop or response size limit, and a body that stalled past the
    * attempt timeout. The server may already have processed the request, so a retry is not always safe.
    */
  final case class TransportError(cause: Throwable) extends GiteaError:
    def message: String = ErrorTextTruncation.throwableMessage(cause, maxBodyChars)
