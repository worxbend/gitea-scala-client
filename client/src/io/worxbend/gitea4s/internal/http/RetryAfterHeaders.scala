package io.worxbend.gitea4s.internal.http

import sttp.model.{HasHeaders, HeaderNames}

import java.time.format.{DateTimeFormatter, DateTimeFormatterBuilder}
import java.time.temporal.ChronoField
import java.time.{Instant, LocalDate, LocalDateTime, ZoneOffset, ZonedDateTime}
import java.util.Locale
import scala.util.Try

/** Parses `Retry-After` and `x-ratelimit-reset` headers into target instants. */
private[gitea4s] object RetryAfterHeaders:
  private val rateLimitResetHeaders: List[String] = List("x-ratelimit-reset", "x-rate-limit-reset")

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

  def retryAtFromHeaders(response: HasHeaders, now: Instant): Option[Instant] =
    retryAfter(response, now).orElse(rateLimitReset(response))

  def nonNegativeLongHeader(response: HasHeaders, name: String): Option[Long] =
    response.headers(name).iterator.flatMap(_.trim.toLongOption.filter(_ >= 0L)).nextOption()

  private def retryAfter(response: HasHeaders, now: Instant): Option[Instant] =
    response.headers(HeaderNames.RetryAfter).iterator
      .flatMap { raw =>
        val value = raw.trim
        retryAfterDelay(value, now).orElse(parseHttpDate(value))
      }
      .nextOption()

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

  private def rateLimitReset(response: HasHeaders): Option[Instant] =
    rateLimitResetHeaders.iterator.flatMap(epochHeader(response, _)).nextOption()

  private def epochHeader(response: HasHeaders, name: String): Option[Instant] =
    response
      .headers(name)
      .iterator
      .flatMap(_.trim.toLongOption.filter(_ >= 0L).flatMap(epochSeconds => Try(Instant.ofEpochSecond(epochSeconds)).toOption))
      .nextOption()
