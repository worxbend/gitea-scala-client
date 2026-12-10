package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.internal.http.PaginationLinks
import io.worxbend.gitea4s.model.{GiteaErrorPayload, Page, TopicNames, User}
import sttp.client4.Response
import sttp.model.StatusCode
import zio.Chunk
import zio.json.*

import java.nio.charset.StandardCharsets
import java.time.format.DateTimeFormatter
import java.time.{Instant, ZonedDateTime}
import scala.util.Try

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
  private val errorBodyLimitBytes: Int = 8 * 1024

  def decodeJson[A: JsonDecoder](response: Response[String]): Either[GiteaError, A] =
    if response.isSuccess then
      response.body.fromJson[A].left.map(message => GiteaError.DecodeError(message, truncate(response.body)))
    else Left(toError(response))

  /** A write only succeeds with the status its endpoint promises. */
  def decodeJsonAt[A: JsonDecoder](response: Response[String], status: StatusCode): Either[GiteaError, A] =
    if response.code == status then decodeJson[A](response) else Left(toError(response))

  def decodeUnit(response: Response[String]): Either[GiteaError, Unit] =
    if response.isSuccess then Right(()) else Left(toError(response))

  /** Destructive endpoints must not accept an unrelated 200 login page as success. */
  def decodeNoContent(response: Response[String]): Either[GiteaError, Unit] =
    decodeUnitAt(response, Set(StatusCode.NoContent))

  def decodeAcceptedOrNoContent(response: Response[String]): Either[GiteaError, Unit] =
    decodeUnitAt(response, Set(StatusCode.Accepted, StatusCode.NoContent))

  /** Succeeds only with one of the statuses the endpoint promises; any other status is an error. */
  private[gitea4s] def decodeUnitAt(response: Response[String], accepted: Set[StatusCode]): Either[GiteaError, Unit] =
    if accepted.contains(response.code) then Right(()) else Left(toError(response))

  /** The raw body, only when the response carries exactly `status`. */
  private[gitea4s] def decodeStringAt(response: Response[String], status: StatusCode): Either[GiteaError, String] =
    if response.code == status then Right(response.body) else Left(toError(response))

  def decodeString(response: Response[String]): Either[GiteaError, String] =
    if response.isSuccess then Right(response.body) else Left(toError(response))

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

  def decodeChunk[A: JsonDecoder](response: Response[String]): Either[GiteaError, Chunk[A]] =
    // Decoding straight into a Chunk rather than via List: zio-json builds a
    // List through a ListBuffer, and Chunk.fromIterable then walks all n cons
    // cells a second time into a builder, because List has no known size. The
    // Chunk decoder drives a ChunkBuilder directly and reports identical error
    // spans, both going through the same JsonDecoder.builder helper.
    decodeJson[Chunk[A]](response)

  def decodePage[A: JsonDecoder](
      response: Response[String],
      page: Int,
      pageSize: Int
  ): Either[GiteaError, Page[A]] =
    decodeJson[Chunk[A]](response).map(toPage(response, page, pageSize, _))

  def decodeTopicNamesPage(
      response: Response[String],
      page: Int,
      pageSize: Int
  ): Either[GiteaError, Page[String]] =
    decodeJson[TopicNames](response).map { value =>
      toPage(response, page, pageSize, Chunk.fromIterable(value.topics.getOrElse(Nil)))
    }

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

  def toError(response: Response[String]): GiteaError =
    toError(response, Instant.now())

  /** Maps a failed response, anchoring any relative `Retry-After` delay to `now`. */
  private[gitea4s] def toError(response: Response[String], now: Instant): GiteaError =
    val body = truncate(response.body)
    val message = errorMessage(response)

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
      // Every status without a dedicated case maps to ServerError.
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
    retryAfter(response, now).orElse(rateLimitReset(response))

  private def retryAfter(response: Response[String], now: Instant): Option[Instant] =
    response.header("retry-after").flatMap { raw =>
      val value = raw.trim
      retryAfterDelay(value, now).orElse(parseHttpDate(value))
    }

  private def retryAfterDelay(value: String, now: Instant): Option[Instant] =
    // RFC 9110's delay-seconds is one or more decimal digits, without a sign.
    Option.when(value.nonEmpty && value.forall(character => character >= '0' && character <= '9'))(value)
      .flatMap(_.toLongOption)
      .flatMap(seconds => Try(now.plusSeconds(seconds)).toOption)

  private def parseHttpDate(value: String): Option[Instant] =
    Try(ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant).toOption

  /** The server's explanation of a failure, bounded like the body it came from.
    *
    * Every source here is server-controlled, so the result is truncated too;
    * otherwise a huge JSON `message` would bypass the body ceiling.
    */
  private def errorMessage(response: Response[String]): String =
    truncate(
      response.body.fromJson[GiteaErrorPayload].toOption.flatMap(_.message)
        .orElse(response.header("message"))
        .getOrElse(response.statusText)
    )

  private def truncate(body: String): String =
    if body.length <= errorBodyLimitChars then body else body.take(errorBodyLimitChars)

  private def bytesResponseAsString(response: Response[Array[Byte]]): Response[String] =
    // Decode only as much of a binary error body as will be kept, so a failed
    // archive download does not materialise a second full copy as a String.
    val bytes = response.body
    val kept = if bytes.length <= errorBodyLimitBytes then bytes else bytes.take(errorBodyLimitBytes)
    response.copy(body = String(kept, StandardCharsets.UTF_8))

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

  private def rateLimitReset(response: Response[String]): Option[Instant] =
    epochHeader(response, "x-ratelimit-reset")
      .orElse(epochHeader(response, "x-rate-limit-reset"))

  private def epochHeader(response: Response[String], name: String): Option[Instant] =
    longHeader(response, name).flatMap(epochSeconds => Try(Instant.ofEpochSecond(epochSeconds)).toOption)

  private def longHeader(response: Response[String], name: String): Option[Long] =
    response.header(name).flatMap(_.trim.toLongOption)

  private final case class UserSearchResults(
      data: Option[Chunk[User]] = None,
      ok: Option[Boolean] = None
  )

  private object UserSearchResults:
    given JsonDecoder[UserSearchResults] = DeriveJsonDecoder.gen[UserSearchResults]
