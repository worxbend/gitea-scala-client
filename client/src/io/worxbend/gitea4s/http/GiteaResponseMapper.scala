package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.internal.http.PaginationLinks
import io.worxbend.gitea4s.model.{GiteaErrorPayload, Page, TopicNames, User}
import sttp.client4.Response
import sttp.model.{HasHeaders, StatusCode}
import zio.Chunk
import zio.json.*

import java.nio.charset.StandardCharsets
import java.time.format.{DateTimeFormatter, DateTimeFormatterBuilder}
import java.time.temporal.ChronoField
import java.time.{Instant, LocalDate, LocalDateTime, ZoneOffset, ZonedDateTime}
import java.util.Locale
import scala.util.Try

/** Turns sttp responses into `Either[GiteaError, A]`.
  *
  * Each decoder accepts a fixed set of statuses; any other status goes through
  * [[toError]]. Server-supplied text kept on an error is capped at 8 KiB. A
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
  private val errorBodyLimitChars: Int = 8 * 1024

  /** How much of a binary error body is decoded before `errorBodyLimitChars` applies.
    *
    * UTF-8 never yields more chars than bytes, so this many bytes always covers the kept text.
    */
  private val errorBodyLimitBytes: Int = errorBodyLimitChars

  /** Decodes the JSON body of any 2xx response. */
  def decodeJson[A: JsonDecoder](response: Response[String]): Either[GiteaError, A] =
    if response.isSuccess then
      response.body.fromJson[A].left.map(message => GiteaError.DecodeError(message, truncate(response.body)))
    else Left(toError(response))

  /** Decodes the JSON body only when the status is exactly `status`; a write only succeeds with the status its
    * endpoint promises.
    */
  def decodeJsonAt[A: JsonDecoder](response: Response[String], status: StatusCode): Either[GiteaError, A] =
    if response.code == status then decodeJson[A](response) else Left(toError(response))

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
    if response.isSuccess then Right(()) else Left(toError(response))

  /** Accepts only 204; destructive endpoints must not accept an unrelated 200 login page as success. */
  def decodeNoContent(response: Response[String]): Either[GiteaError, Unit] =
    decodeUnitAt(response, Set(StatusCode.NoContent))

  /** Accepts only 202 or 204, discarding the body. */
  def decodeAcceptedOrNoContent(response: Response[String]): Either[GiteaError, Unit] =
    decodeUnitAt(response, Set(StatusCode.Accepted, StatusCode.NoContent))

  /** Succeeds only with one of the statuses the endpoint promises; any other status is an error. */
  private[gitea4s] def decodeUnitAt(response: Response[String], accepted: Set[StatusCode]): Either[GiteaError, Unit] =
    if accepted.contains(response.code) then Right(()) else Left(toError(response))

  /** The raw body, only when the response carries exactly `status`. */
  private[gitea4s] def decodeStringAt(response: Response[String], status: StatusCode): Either[GiteaError, String] =
    if response.code == status then Right(response.body) else Left(toError(response))

  /** The raw body of any 2xx response. */
  def decodeString(response: Response[String]): Either[GiteaError, String] =
    if response.isSuccess then Right(response.body) else Left(toError(response))

  /** The raw bytes of any 2xx response; an error body is decoded as UTF-8 up to the cap. */
  def decodeBytes(response: Response[Array[Byte]]): Either[GiteaError, Chunk[Byte]] =
    if response.isSuccess then Right(Chunk.fromArray(response.body))
    else Left(toError(bytesResponseAsString(response)))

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
    // Decoding straight into a Chunk rather than via List: zio-json builds a
    // List through a ListBuffer, and Chunk.fromIterable then walks all n cons
    // cells a second time into a builder, because List has no known size. The
    // Chunk decoder drives a ChunkBuilder directly and reports identical error
    // spans, both going through the same JsonDecoder.builder helper.
    decodeJson[Chunk[A]](response)

  /** Decodes a JSON array from any 2xx response into one `Page`, reading `Link` and `x-total-count`. */
  def decodePage[A: JsonDecoder](
      response: Response[String],
      page: Int,
      pageSize: Int
  ): Either[GiteaError, Page[A]] =
    decodeJson[Chunk[A]](response).map(toPage(response, page, pageSize, _))

  /** `decodePage` for the `{"topics": [...]}` envelope; an absent list is an empty page. */
  def decodeTopicNamesPage(
      response: Response[String],
      page: Int,
      pageSize: Int
  ): Either[GiteaError, Page[String]] =
    decodeJson[TopicNames](response).map { value =>
      toPage(response, page, pageSize, Chunk.fromIterable(value.topics.getOrElse(Nil)))
    }

  /** `decodePage` for the `{"data": [...]}` user-search envelope; an absent list is an empty page. */
  def decodeUserSearchPage(
      response: Response[String],
      page: Int,
      pageSize: Int
  ): Either[GiteaError, Page[User]] =
    decodeJson[UserSearchResults](response).map { value =>
      toPage(response, page, pageSize, value.data.getOrElse(Chunk.empty))
    }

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
    val totalCount = longHeader(response, "x-total-count")
    Page(
      data = values,
      totalCount = totalCount,
      page = page,
      pageSize = pageSize,
      hasNext = hasNextPage(response, page, values.size, totalCount)
    )

  /** Maps a failed response to its `GiteaError`; a relative `Retry-After` delay is anchored to `Instant.now()`. */
  def toError(response: Response[String]): GiteaError =
    toError(response, Instant.now())

  /** Maps a failed response, anchoring any relative `Retry-After` delay to `now`. */
  private[gitea4s] def toError(response: Response[String], now: Instant): GiteaError =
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
      case 429 => GiteaError.RateLimited(retryAt(response, now), body)
      case status => GiteaError.ServerError(status, body)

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
    * A delay-seconds value is anchored to `Instant.now()`; use the overload
    * taking `now` to supply the instant explicitly.
    */
  private[gitea4s] def retryAt(response: Response[String]): Option[Instant] =
    retryAt(response, Instant.now())

  /** `retryAt`, with a relative `Retry-After` delay counted from `now`. */
  private[gitea4s] def retryAt(response: Response[String], now: Instant): Option[Instant] =
    retryAtFromHeaders(response, now)

  /** `retryAt` for a response of any body type, read from its headers alone. */
  private[gitea4s] def retryAtFromHeaders(response: HasHeaders, now: Instant): Option[Instant] =
    retryAfter(response, now).orElse(rateLimitReset(response))

  private def retryAfter(response: HasHeaders, now: Instant): Option[Instant] =
    response.header("retry-after").flatMap { raw =>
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

  /** The largest index `<= limit` that does not split a UTF-8 sequence; `bytes` must be longer than `limit`. */
  private def utf8BoundaryAtOrBefore(bytes: Array[Byte], limit: Int): Int =
    Iterator.iterate(limit)(_ - 1).find(index => index == 0 || !isUtf8Continuation(bytes(index))).getOrElse(0)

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
    * A response carrying neither a `Link` header nor a total count says nothing
    * about further pages, and is treated as the end of the collection — the
    * behaviour such an endpoint has always had. Continuing on no evidence would
    * add a request to every such stream, and against a server that keeps
    * answering with a full page it would never terminate at all.
    */
  private def hasNextPage(
      response: Response[String],
      page: Int,
      received: Int,
      totalCount: Option[Long]
  ): Boolean =
    PaginationLinks.hasNext(response.headers("link")) ||
      (received > 0 && totalCount.exists(total => page.toLong * received.toLong < total))

  private def rateLimitReset(response: HasHeaders): Option[Instant] =
    epochHeader(response, "x-ratelimit-reset")
      .orElse(epochHeader(response, "x-rate-limit-reset"))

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
