package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.internal.http.PaginationLinks
import io.worxbend.gitea4s.model.{GiteaErrorPayload, Page, TopicNames, User}
import sttp.client4.Response
import sttp.model.{HasHeaders, HeaderNames, StatusCode}
import zio.Chunk
import zio.json.*

import java.nio.charset.StandardCharsets
import java.time.format.{DateTimeFormatter, DateTimeFormatterBuilder}
import java.time.temporal.ChronoField
import java.time.{Instant, LocalDate, LocalDateTime, ZoneOffset, ZonedDateTime}
import java.util.Locale
import scala.annotation.tailrec
import scala.util.Try

/** Turns sttp responses into `Either[GiteaError, A]`.
  *
  * Each decoder accepts a fixed set of statuses; any other status goes through
  * [[toError]]. Server-supplied text kept on an error is capped at
  * [[GiteaError.maxBodyChars]] characters. A
  * body that fails to decode on an accepted status becomes a
  * `GiteaError.DecodeError` carrying the raw body under the same cap.
  */
object GiteaResponseMapper:
  /** How much server-supplied text is kept on the returned error.
    *
    * The body is genuinely useful — Gitea puts validation detail in it — but a
    * `GiteaError` is a value users log, and without a ceiling a single failed
    * request could put a multi-megabyte payload into a log line. Real 422
    * payloads run to a few kilobytes.
    *
    * Bounds both fields a `GiteaError` carries: the body and the message
    * lifted out of it. Capping only the body would leave the ceiling defeated
    * by moving the payload inside the JSON.
    */
  private val errorBodyLimitChars: Int = GiteaError.maxBodyChars

  /** How much of a binary error body is decoded before `errorBodyLimitChars` applies.
    *
    * N bytes decode to at most N chars, so a byte budget equal to the char cap would keep only about a third of
    * the cap for three-byte text. A UTF-8 char takes at most 4 bytes, so 4 bytes per kept char always covers it.
    */
  private[gitea4s] val errorBodyLimitBytes: Int = errorBodyLimitChars * 4

  /** Gitea's total item count on a paged list response. */
  private val totalCountHeader: String = "x-total-count"

  /** Rate-limit reset headers, as epoch seconds, in the order they are tried after `Retry-After`. */
  private val rateLimitResetHeaders: List[String] = List("x-ratelimit-reset", "x-rate-limit-reset")

  /** Decodes the JSON body of any 2xx response. */
  def decodeJson[A: JsonDecoder](response: Response[String]): Either[GiteaError, A] =
    accepting(response, response.isSuccess)(decodeBody[A](response))

  /** Decodes the JSON body only when the status is exactly `status`; a write only succeeds with the status its
    * endpoint promises.
    */
  def decodeJsonAt[A: JsonDecoder](response: Response[String], status: StatusCode): Either[GiteaError, A] =
    decodeJsonAt[A](response, Set(status))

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
    decodeUnitAt(response, Set(StatusCode.NoContent))

  /** Accepts only 202 or 204, discarding the body. */
  def decodeAcceptedOrNoContent(response: Response[String]): Either[GiteaError, Unit] =
    decodeUnitAt(response, Set(StatusCode.Accepted, StatusCode.NoContent))

  /** Succeeds only with a 2xx among the statuses the endpoint promises; any other status is an error. */
  private[gitea4s] def decodeUnitAt(response: Response[String], accepted: Set[StatusCode]): Either[GiteaError, Unit] =
    accepting(response, isAcceptedAt(response, accepted))(Right(()))

  /** The raw body, only when the response carries exactly `status` and it is a 2xx. */
  private[gitea4s] def decodeStringAt(response: Response[String], status: StatusCode): Either[GiteaError, String] =
    accepting(response, isAcceptedAt(response, Set(status)))(Right(response.body))

  /** The raw body of any 2xx response. */
  def decodeString(response: Response[String]): Either[GiteaError, String] =
    accepting(response, response.isSuccess)(Right(response.body))

  /** The raw bytes of any 2xx response; an error body is decoded as UTF-8 up to the cap. */
  def decodeBytes(response: Response[Array[Byte]]): Either[GiteaError, Chunk[Byte]] =
    if response.isSuccess then Right(Chunk.fromArray(response.body))
    else Left(bytesToError(response, Instant.now()))

  /** Maps a failed binary response, decoding at most [[errorBodyLimitBytes]] of its body as UTF-8.
    *
    * A relative `Retry-After` delay is anchored to `now`.
    */
  private[gitea4s] def bytesToError(response: Response[Array[Byte]], now: Instant): GiteaError =
    toError(bytesResponseAsString(response), now)

  /** A listed status that is also a 2xx; an endpoint's promise never turns a non-2xx into success. */
  private def isAcceptedAt(response: Response[?], accepted: Set[StatusCode]): Boolean =
    accepted.contains(response.code) && response.isSuccess

  /** Runs `onAccepted` for an accepted response; any other response becomes its `toError` value. */
  private def accepting[A](response: Response[String], isAccepted: Boolean)(
      onAccepted: => Either[GiteaError, A]
  ): Either[GiteaError, A] =
    if isAccepted then onAccepted else Left(toError(response))

  /** The body decoded as JSON; a decode failure keeps the raw body under the error cap. */
  private def decodeBody[A: JsonDecoder](response: Response[String]): Either[GiteaError, A] =
    response.body.fromJson[A].left.map(message => GiteaError.DecodeError(message, truncate(response.body)))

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
    val totalCount = longHeader(response, totalCountHeader).filter(_ >= 0L)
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
    val body = truncate(response.body)
    // Lazy: 429 and the ServerError fallback carry no message, so they skip the JSON parse.
    lazy val message = errorMessage(response)

    response.code.code match
      case 400 => GiteaError.BadRequest(message, body)
      case 401 => GiteaError.Unauthorized(message, body)
      case 403 => GiteaError.Forbidden(message, body)
      case 404 => GiteaError.NotFound(message, body)
      case 405 => GiteaError.MethodNotAllowed(message, body)
      case 409 => GiteaError.Conflict(message, body)
      case 412 => GiteaError.PreconditionFailed(message, body)
      case 422 => GiteaError.UnprocessableEntity(message, body)
      case 423 => GiteaError.Locked(message, body)
      case 429 => GiteaError.RateLimited(retryAtFromHeaders(response, now()), body)
      case status => GiteaError.ServerError(status, body)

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
    retryAfter(response, now).orElse(rateLimitReset(response))

  private def retryAfter(response: HasHeaders, now: Instant): Option[Instant] =
    response.header(HeaderNames.RetryAfter).flatMap { raw =>
      val value = raw.trim
      retryAfterDelay(value, now).orElse(parseHttpDate(value))
    }

  private def retryAfterDelay(value: String, now: Instant): Option[Instant] =
    // RFC 9110's delay-seconds is one or more decimal digits, without a sign.
    Option.when(value.nonEmpty && value.forall(character => character >= '0' && character <= '9'))(value)
      .flatMap(_.toLongOption)
      .flatMap(seconds => Try(now.plusSeconds(seconds)).toOption)

  /** RFC 9110 HTTP-date: IMF-fixdate first, then the obsolete rfc850 and asctime forms recipients must accept.
    *
    * The fallbacks use `Locale.US` because the JDK root locale abbreviates full day names.
    */
  private def parseHttpDate(value: String): Option[Instant] =
    Try(ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant).toOption
      .orElse(parseUtcDateTime(value, rfc850DateFormat))
      .orElse(parseUtcDateTime(value, asctimeDateFormat))

  private def parseUtcDateTime(value: String, format: DateTimeFormatter): Option[Instant] =
    Try(LocalDateTime.parse(value, format).toInstant(ZoneOffset.UTC)).toOption

  /** `Sunday, 06-Nov-94 08:49:37 GMT`; two-digit years 70-99 read as 19xx, 00-69 as 20xx. */
  private val rfc850DateFormat: DateTimeFormatter =
    DateTimeFormatterBuilder()
      .appendPattern("EEEE, dd-MMM-")
      .appendValueReduced(ChronoField.YEAR, 2, 2, LocalDate.of(1970, 1, 1))
      .appendPattern(" HH:mm:ss 'GMT'")
      .toFormatter(Locale.US)

  /** `Sun Nov  6 08:49:37 1994`, always UTC. */
  private val asctimeDateFormat: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEE MMM ppd HH:mm:ss uuuu", Locale.US)

  /** The server's explanation of a failure, bounded like the body it came from.
    *
    * Every source here is server-controlled, so the result is truncated too;
    * otherwise a huge JSON `message` would bypass the body ceiling.
    */
  private def errorMessage(response: Response[String]): String =
    truncate(
      nonBlank(response.body.fromJson[GiteaErrorPayload].toOption.flatMap(_.message))
        .orElse(nonBlank(response.header("message")))
        // The JDK backend leaves statusText empty, so the status code is the last resort.
        .orElse(nonBlank(Option(response.statusText)))
        .getOrElse(s"HTTP ${response.code.code}")
    )

  private def nonBlank(candidate: Option[String]): Option[String] =
    candidate.filter(_.trim.nonEmpty)

  /** Cuts at the limit, never between the two halves of a surrogate pair. */
  private def truncate(body: String): String =
    if body.length <= errorBodyLimitChars then body
    else
      val splitsSurrogatePair = Character.isHighSurrogate(body.charAt(errorBodyLimitChars - 1))
      body.substring(0, if splitsSurrogatePair then errorBodyLimitChars - 1 else errorBodyLimitChars)

  private def bytesResponseAsString(response: Response[Array[Byte]]): Response[String] =
    // Decode only as much of a binary error body as will be kept, so a failed
    // archive download does not materialise a second full copy as a String.
    val bytes = response.body
    val keptLength =
      if bytes.length <= errorBodyLimitBytes then bytes.length
      else utf8BoundaryAtOrBefore(bytes, errorBodyLimitBytes)
    response.copy(body = String(bytes, 0, keptLength, StandardCharsets.UTF_8))

  /** The largest index `<= limit` that does not split a UTF-8 sequence; `bytes` must be longer than `limit`.
    *
    * A valid UTF-8 code point has at most 3 continuation bytes, so the scan is
    * bounded to `limit - 3`; on non-UTF-8 binary bodies containing long runs of
    * `0x80..0xBF` bytes it keeps the prefix up to `limit` instead of discarding it.
    */
  private def utf8BoundaryAtOrBefore(bytes: Array[Byte], limit: Int): Int =
    val floor = math.max(0, limit - 3)
    @tailrec
    def loop(index: Int): Int =
      if index == 0 || !isUtf8Continuation(bytes(index)) then index
      else if index <= floor then limit
      else loop(index - 1)
    loop(limit)

  private def isUtf8Continuation(byte: Byte): Boolean =
    (byte & 0xc0) == 0x80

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

  private def rateLimitReset(response: HasHeaders): Option[Instant] =
    rateLimitResetHeaders.iterator.flatMap(epochHeader(response, _)).nextOption()

  private def epochHeader(response: HasHeaders, name: String): Option[Instant] =
    longHeader(response, name).flatMap(epochSeconds => Try(Instant.ofEpochSecond(epochSeconds)).toOption)

  private def longHeader(response: HasHeaders, name: String): Option[Long] =
    response.header(name).flatMap(_.trim.toLongOption)

  private final case class UserSearchResults(
      data: Option[Chunk[User]] = None,
      // Unread, but its accessors are in the bytecode API baseline, so it stays.
      ok: Option[Boolean] = None
  )

  private object UserSearchResults:
    given JsonDecoder[UserSearchResults] = DeriveJsonDecoder.gen[UserSearchResults]
