package io.worxbend.gitea4s.model

import java.math.BigDecimal

import zio.json.*
import zio.json.ast.Json

/** Bytes of code per language in a repository.
  *
  * The wire value is a flat JSON object mapping each language name to its byte count. Decoding fails when a count
  * is not an integer or does not fit in a `Long`.
  */
final case class LanguageStatistics(bytesByLanguage: Map[String, Long] = Map.empty)

object LanguageStatistics:
  private val maxLongDigits: Int = 19
  private val longBits: Int = java.lang.Long.SIZE

  private val encoder: JsonEncoder[LanguageStatistics] =
    summon[JsonEncoder[Map[String, Long]]].contramap(_.bytesByLanguage)

  private val decoder: JsonDecoder[LanguageStatistics] =
    summon[JsonDecoder[Json]].mapOrFail {
      case Json.Obj(fields) =>
        fields
          .foldLeft[Either[String, Map[String, Long]]](Right(Map.empty)) {
            case (result, (language, value)) =>
              for
                bytesByLanguage <- result
                count <- byteCount(language, value)
              yield bytesByLanguage.updated(language, count)
          }
          .map(LanguageStatistics.apply)
      case _ =>
        Left("LanguageStatistics must be a JSON object")
    }

  private def byteCount(language: String, value: Json): Either[String, Long] =
    value match
      case Json.Num(number) => exactLong(language, number)
      case _ => Left(notAnInteger(language))

  private def exactLong(language: String, number: BigDecimal): Either[String, Long] =
    // Zero is exempt from the digit guard: 0e100 counts many digits but is still zero.
    if number.signum == 0 then Right(0L)
    else if !hasAtMostLongDigits(number) then Left(notInLongRange(language))
    else
      val canonical = number.stripTrailingZeros
      if canonical.scale > 0 then Left(notAnInteger(language))
      else if canonical.toBigInteger.bitLength >= longBits then Left(notInLongRange(language))
      else Right(canonical.longValue)

  // The digit-count guard runs before any BigInteger work, in Long arithmetic, so huge exponents such as
  // 1e2147483647 neither overflow the count nor expand into a BigInteger.
  private def hasAtMostLongDigits(number: BigDecimal): Boolean =
    number.precision.toLong - number.scale <= maxLongDigits

  private def notAnInteger(language: String): String =
    s"language byte count for '$language' must be a JSON integer"

  private def notInLongRange(language: String): String =
    s"language byte count for '$language' must fit in a 64-bit integer"

  given JsonCodec[LanguageStatistics] =
    JsonCodec(encoder, decoder)
