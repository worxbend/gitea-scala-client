package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.internal.http.{ErrorBodyTruncation, PaginationLinks, RetryAfterHeaders}
import io.worxbend.gitea4s.model.{GiteaErrorPayload, Page, TopicNames, User}
import sttp.client4.Response
import sttp.model.{HasHeaders, HeaderNames, StatusCode}
import zio.Chunk
import zio.json.*

import java.time.Instant

/** Turns sttp responses into `Either[GiteaError, A]`.
  *
  * Each decoder accepts a fixed set of statuses; any other status goes through
  * [[toError]]. Server-supplied text kept on an error is capped at
  * [[GiteaError.maxBodyChars]] characters. A
  * body that fails to decode on an accepted status becomes a
  * `GiteaError.DecodeError` carrying the raw body under the same cap.
  */
object GiteaResponseMapper:
  /** How much of a binary error body is decoded before `GiteaError.maxBodyChars` applies. */
  private[gitea4s] val errorBodyLimitBytes: Int = ErrorBodyTruncation.errorBodyLimitBytes

  /** Gitea's total item count on a paged list response. */
  private val totalCountHeader: String = "x-total-count"

  private val acceptedOrNoContentStatuses: Set[StatusCode] = Set(StatusCode.Accepted, StatusCode.NoContent)

  /** Decodes the JSON body of any 2xx response. */
  def decodeJson[A: JsonDecoder](response: Response[String]): Either[GiteaError, A] =
    accepting(response, response.isSuccess)(decodeBody[A](response))

  /** Decodes the JSON body only when the status is exactly `status`; a write only succeeds with the status its
    * endpoint promises.
    */
  def decodeJsonAt[A: JsonDecoder](response: Response[String], status: StatusCode): Either[GiteaError, A] =
    accepting(response, isAcceptedAt(response, status))(decodeBody[A](response))

  /** `decodeJsonAt` for a body that carries secrets: a decode failure keeps its message but not the body.
    *
    * The decoded model hides its secrets in `toString`; copying the raw body onto a `DecodeError` would
    * undo that. A status error keeps its body, because it is the server's error payload, not the model.
    */
  private[gitea4s] def decodeJsonAtRedacted[A: JsonDecoder](
      response: Response[String],
      status: StatusCode
  ): Either[GiteaError, A] =
    decodeJsonAt[A](response, status).left.map {
      case GiteaError.DecodeError(message, _) => GiteaError.DecodeError(message, redactedBody)
      case statusError => statusError
    }

  /** What a secret-bearing body is replaced with on a `DecodeError`. */
  private val redactedBody: String = "<redacted>"

  /** Decodes the JSON body only when the status is a 2xx in `accepted`; any other status is an error. */
  private[gitea4s] def decodeJsonAt[A: JsonDecoder](
      response: Response[String],
      accepted: Set[StatusCode]
  ): Either[GiteaError, A] =
    accepting(response, isAcceptedAt(response, accepted))(decodeBody[A](response))

  /** `None` for an `absent` status, the decoded JSON body for a `present` one; any other status is an error.
    *
    * For endpoints that document both a bodiless and a JSON success, such as 204 next to 200.
    */
  private[gitea4s] def decodeOptionalJsonAt[A: JsonDecoder](
      response: Response[String],
      present: Set[StatusCode],
      absent: Set[StatusCode]
  ): Either[GiteaError, Option[A]] =
    if isAcceptedAt(response, absent) then Right(None)
    else decodeJsonAt[A](response, present).map(Some(_))

  /** `decodeJson`, except that a 204 becomes `noContentError` instead of a decode failure on an empty body.
    *
    * For endpoints that document 204 as "this resource exists but has no
    * representation here", such as a comment that is not a plain comment.
    */
  private[gitea4s] def decodeJsonUnlessNoContent[A: JsonDecoder](
      response: Response[String],
      noContentError: => GiteaError
  ): Either[GiteaError, A] =
    if response.code == StatusCode.NoContent then Left(noContentError) else decodeJson[A](response)

  /** Discards the body of any 2xx response. */
  def decodeUnit(response: Response[String]): Either[GiteaError, Unit] =
    accepting(response, response.isSuccess)(Right(()))

  /** Accepts only 204; destructive endpoints must not accept an unrelated 200 login page as success. */
  def decodeNoContent(response: Response[String]): Either[GiteaError, Unit] =
    decodeUnitAt(response, StatusCode.NoContent)

  /** Accepts only 202 or 204, discarding the body. */
  def decodeAcceptedOrNoContent(response: Response[String]): Either[GiteaError, Unit] =
    decodeUnitAt(response, acceptedOrNoContentStatuses)

  /** Succeeds only with a 2xx among the statuses the endpoint promises; any other status is an error. */
  private[gitea4s] def decodeUnitAt(response: Response[String], accepted: Set[StatusCode]): Either[GiteaError, Unit] =
    accepting(response, isAcceptedAt(response, accepted))(Right(()))

  /** Succeeds only when the response carries `status` and it is a 2xx; any other status is an error. */
  private[gitea4s] def decodeUnitAt(response: Response[String], status: StatusCode): Either[GiteaError, Unit] =
    accepting(response, isAcceptedAt(response, status))(Right(()))

  /** The raw body, only when the response carries exactly `status` and it is a 2xx. */
  private[gitea4s] def decodeStringAt(response: Response[String], status: StatusCode): Either[GiteaError, String] =
    accepting(response, isAcceptedAt(response, status))(Right(response.body))

  /** The raw body of any 2xx response. */
  def decodeString(response: Response[String]): Either[GiteaError, String] =
    accepting(response, response.isSuccess)(Right(response.body))

  /** The raw bytes of any 2xx response; an error body is decoded as UTF-8 up to the cap. */
  def decodeBytes(response: Response[Array[Byte]]): Either[GiteaError, Chunk[Byte]] =
    if response.isSuccess then Right(Chunk.fromArray(response.body))
    else Left(errorFor(ErrorBodyTruncation.bytesResponseAsString(response), () => Instant.now()))

  /** Maps a failed binary response, decoding at most [[errorBodyLimitBytes]] of its body as UTF-8.
    *
    * A relative `Retry-After` delay is anchored to `now`.
    */
  private[gitea4s] def bytesToError(response: Response[Array[Byte]], now: Instant): GiteaError =
    toError(ErrorBodyTruncation.bytesResponseAsString(response), now)

  /** A listed status that is also a 2xx; an endpoint's promise never turns a non-2xx into success. */
  private def isAcceptedAt(response: Response[?], accepted: Set[StatusCode]): Boolean =
    accepted.contains(response.code) && response.isSuccess

  /** A single status that is also a 2xx; an endpoint's promise never turns a non-2xx into success. */
  private def isAcceptedAt(response: Response[?], status: StatusCode): Boolean =
    response.code == status && response.isSuccess

  /** Runs `onAccepted` for an accepted response; any other response becomes its `toError` value. */
  private def accepting[A](response: Response[String], isAccepted: Boolean)(
      onAccepted: => Either[GiteaError, A]
  ): Either[GiteaError, A] =
    if isAccepted then onAccepted else Left(toError(response))

  /** The body decoded as JSON; a decode failure keeps the raw body under the error cap. */
  private def decodeBody[A: JsonDecoder](response: Response[String]): Either[GiteaError, A] =
    response.body.fromJson[A].left.map(message => GiteaError.DecodeError(message, ErrorBodyTruncation.truncate(response.body)))

  /** Answers a 204/404 membership question, and nothing else.
    *
    * Only 204 is yes and only 404 is no; any other status, including 2xx, is
    * an error, because a lapsed proxy session answers `200 OK` with a login page.
    *
    * The remaining ambiguity is upstream's and cannot be resolved here: Gitea
    * returns 404 both for "not a collaborator" and for "repository not visible
    * to you".
    */
  def decodeNoContentOrNotFoundBoolean(response: Response[String]): Either[GiteaError, Boolean] =
    response.code match
      case StatusCode.NoContent => Right(true)
      case StatusCode.NotFound => Right(false)
      case _ => Left(toError(response))

  /** Decodes a JSON array from any 2xx response. */
  def decodeChunk[A: JsonDecoder](response: Response[String]): Either[GiteaError, Chunk[A]] =
    // Decodes straight into Chunk to avoid an intermediate List copy.
    decodeJson[Chunk[A]](response)

  /** Decodes a JSON array from any 2xx response into one `Page`, reading `Link` and `x-total-count`. */
  def decodePage[A: JsonDecoder](
      response: Response[String],
      page: Int,
      pageSize: Int
  ): Either[GiteaError, Page[A]] =
    decodeEnvelopePage[Chunk[A], A](response, page, pageSize)(identity)

  /** `decodePage` for the `{"topics": [...]}` envelope; an absent list is an empty page. */
  def decodeTopicNamesPage(
      response: Response[String],
      page: Int,
      pageSize: Int
  ): Either[GiteaError, Page[String]] =
    decodeEnvelopePage[TopicNames, String](response, page, pageSize)(value =>
      Chunk.fromIterable(value.topics.getOrElse(Nil))
    )

  /** `decodePage` for the `{"data": [...]}` user-search envelope; an absent list is an empty page. */
  def decodeUserSearchPage(
      response: Response[String],
      page: Int,
      pageSize: Int
  ): Either[GiteaError, Page[User]] =
    decodeEnvelopePage[UserSearchResults, User](response, page, pageSize)(_.data.getOrElse(Chunk.empty))

  /** Decodes a 2xx body as `E` and builds one `Page` from the items `items` extracts. */
  private def decodeEnvelopePage[E: JsonDecoder, A](
      response: Response[String],
      page: Int,
      pageSize: Int
  )(items: E => Chunk[A]): Either[GiteaError, Page[A]] =
    decodeJson[E](response).map(envelope => toPage(response, page, pageSize, items(envelope)))

  /** Assembles the `Page` around whatever the decoder extracted.
    *
    * Taking the values rather than a count derives the received size here, so
    * no call site can pass `pageSize` where `hasNextPage` needs the number of
    * items received.
    */
  private def toPage[A](
      response: Response[String],
      page: Int,
      pageSize: Int,
      values: Chunk[A]
  ): Page[A] =
    val totalCount = nonNegativeLongHeader(response, totalCountHeader)
    Page(
      data = values,
      totalCount = totalCount,
      page = page,
      pageSize = pageSize,
      hasNext = hasNextPage(response, page, values.size, totalCount)
    )

  /** Maps a failed response to its `GiteaError`; a relative `Retry-After` delay is anchored to `Instant.now()`. */
  def toError(response: Response[String]): GiteaError =
    errorFor(response, () => Instant.now())

  /** Maps a failed response, anchoring any relative `Retry-After` delay to `now`. */
  private[gitea4s] def toError(response: Response[String], now: Instant): GiteaError =
    errorFor(response, () => now)

  /** Reads `now` only for a 429, the one status whose `Retry-After` delay needs anchoring. */
  private def errorFor(response: Response[String], now: () => Instant): GiteaError =
    val body = ErrorBodyTruncation.truncate(response.body)
    // Lazy: 429 and the ServerError fallback carry no message, so they skip the JSON parse.
    lazy val message = errorMessage(response)

    response.code match
      case StatusCode.BadRequest          => GiteaError.BadRequest(message, body)
      case StatusCode.Unauthorized        => GiteaError.Unauthorized(message, body)
      case StatusCode.Forbidden           => GiteaError.Forbidden(message, body)
      case StatusCode.NotFound            => GiteaError.NotFound(message, body)
      case StatusCode.MethodNotAllowed    => GiteaError.MethodNotAllowed(message, body)
      case StatusCode.Conflict            => GiteaError.Conflict(message, body)
      case StatusCode.PreconditionFailed  => GiteaError.PreconditionFailed(message, body)
      case StatusCode.UnprocessableEntity => GiteaError.UnprocessableEntity(message, body)
      case StatusCode.Locked              => GiteaError.Locked(message, body)
      case StatusCode.TooManyRequests     => GiteaError.RateLimited(retryAtFromHeaders(response, now()), body)
      case status                         => GiteaError.ServerError(status.code, body)

  /** Unused; kept for binary compatibility. See [[retryAtFromHeaders]]. */
  private[gitea4s] def retryAt(response: Response[String]): Option[Instant] =
    retryAt(response, Instant.now())

  /** Unused; kept for binary compatibility. See [[retryAtFromHeaders]]. */
  private[gitea4s] def retryAt(response: Response[String], now: Instant): Option[Instant] =
    retryAtFromHeaders(response, now)

  /** When the server says it will accept another request, if it says at all.
    *
    * `Retry-After` is checked first: it is the standard header for 429 and 503,
    * and the one nginx, HAProxy and Cloudflare actually send. Gitea itself has
    * no built-in API rate limiter, so in practice a 429 comes from exactly
    * those front-ends. `x-ratelimit-reset` is the fallback.
    *
    * The value is reported exactly as the server gave it, including one that is
    * implausibly far ahead — a proxy reporting the reset in milliseconds sends
    * something that is a valid epoch *second* thousands of years out. Deciding
    * how long to actually wait is the executor's job, and it caps the wait.
    * Reads headers alone, so it works for a response of any body type; a
    * delay-seconds value is counted from `now`.
    */
  private[gitea4s] def retryAtFromHeaders(response: HasHeaders, now: Instant): Option[Instant] =
    RetryAfterHeaders.retryAtFromHeaders(response, now)

  /** The server's explanation of a failure, bounded like the body it came from.
    *
    * Every source here is server-controlled, so the result is truncated too;
    * otherwise a huge JSON `message` would bypass the body ceiling.
    */
  private def errorMessage(response: Response[String]): String =
    ErrorBodyTruncation.truncate(
      nonBlank(response.body.fromJson[GiteaErrorPayload].toOption.flatMap(_.message))
        .orElse(nonBlank(response.header("message")))
        // The JDK backend leaves statusText empty, so the status code is the last resort.
        .orElse(nonBlank(Option(response.statusText)))
        .getOrElse(s"HTTP ${response.code.code}")
    )

  private def nonBlank(candidate: Option[String]): Option[String] =
    candidate.filter(_.trim.nonEmpty)

  private def nonNegativeLongHeader(response: HasHeaders, name: String): Option[Long] =
    response.headers(name).iterator.flatMap(_.trim.toLongOption.filter(_ >= 0L)).nextOption()

  /** Whether another page exists, judged from what actually arrived.
    *
    * The count that matters is the number of items received, not the number
    * requested: Gitea clamps `limit` to its `MAX_RESPONSE_ITEMS` setting
    * (default 50), so the requested size would overstate progress and end the
    * stream early on endpoints without a `Link` header.
    *
    * `page * received` is a deliberate under-estimate of how much has been
    * seen: it assumes every earlier page was as small as this one. On a final
    * partial page that can read as "there may be more", costing one extra
    * request that comes back empty and ends the stream through the empty-page
    * guard in `Pagination`. Over-fetching one page is recoverable; silently
    * truncating a collection is not.
    *
    * `received >= pageSize` is deliberately not used instead: under the very
    * clamping this exists to fix, 50 >= 100 is false.
    *
    * A `page` below 1 counts as the first page, so a reply holding the whole
    * collection is not read as having a successor.
    *
    * No `Link` header and no total count means the last page. Continuing on
    * no evidence would add a request to every such stream, and against a
    * server that keeps answering with a full page it would never terminate.
    */
  private def hasNextPage(
      response: Response[String],
      page: Int,
      received: Int,
      totalCount: Option[Long]
  ): Boolean =
    PaginationLinks.hasNext(response.headers(HeaderNames.Link)) ||
      (received > 0 && totalCount.exists(total => math.max(page, 1).toLong * received.toLong < total))

  private final case class UserSearchResults(
      data: Option[Chunk[User]] = None,
      // Unread, but its accessors are in the bytecode API baseline, so it stays.
      ok: Option[Boolean] = None
  )

  private object UserSearchResults:
    given JsonDecoder[UserSearchResults] = DeriveJsonDecoder.gen[UserSearchResults]
