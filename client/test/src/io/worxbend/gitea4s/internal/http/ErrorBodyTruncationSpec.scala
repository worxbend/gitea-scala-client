package io.worxbend.gitea4s.internal.http

import sttp.client4.testing.ResponseStub
import sttp.model.StatusCode
import zio.test.*

import java.nio.charset.StandardCharsets

object ErrorBodyTruncationSpec extends ZIOSpecDefault:
  private val threeByteUtf8 = "\u20AC".getBytes(StandardCharsets.UTF_8)
  private val fourByteUtf8 = "\uD83D\uDE00".getBytes(StandardCharsets.UTF_8)

  private def decode(bytes: Array[Byte]): String =
    ErrorBodyTruncation.bytesResponseAsString(ResponseStub(bytes, StatusCode.InternalServerError)).body

  def spec: Spec[Any, Any] =
    suite("ErrorBodyTruncation.bytesResponseAsString")(
      test("decodes an empty body and a UTF-8 body ending at errorBodyLimitBytes intact") {
        val exactPrefix = Array.fill[Byte](ErrorBodyTruncation.errorBodyLimitBytes - threeByteUtf8.length)('a'.toByte)
        val exactBody = exactPrefix ++ threeByteUtf8

        assertTrue(
          decode(Array.emptyByteArray) == "",
          decode(exactBody) == ("a" * exactPrefix.length) + "\u20AC"
        )
      },
      test("backs up before a multi-byte UTF-8 sequence split across errorBodyLimitBytes without emitting U+FFFD") {
        val straddlingPrefix = Array.fill[Byte](ErrorBodyTruncation.errorBodyLimitBytes - 2)('a'.toByte)
        val splitThreeByte = straddlingPrefix ++ threeByteUtf8.take(2) ++ threeByteUtf8.drop(2)
        val decodedThreeByte = decode(splitThreeByte)

        val oneLeadPrefix = Array.fill[Byte](ErrorBodyTruncation.errorBodyLimitBytes - 1)('a'.toByte)
        val splitOneLead = decode(oneLeadPrefix ++ threeByteUtf8)

        val fourBytePrefix = Array.fill[Byte](ErrorBodyTruncation.errorBodyLimitBytes - 3)('a'.toByte)
        val splitFourByte = decode(fourBytePrefix ++ fourByteUtf8)

        assertTrue(
          !decodedThreeByte.contains('\uFFFD'),
          decodedThreeByte == "a" * straddlingPrefix.length,
          !splitOneLead.contains('\uFFFD'),
          splitOneLead == "a" * oneLeadPrefix.length,
          !splitFourByte.contains('\uFFFD'),
          splitFourByte == "a" * fourBytePrefix.length
        )
      },
      test("keeps a complete multi-byte UTF-8 character ending right at errorBodyLimitBytes when trailing bytes follow") {
        val prefix = Array.fill[Byte](ErrorBodyTruncation.errorBodyLimitBytes - threeByteUtf8.length)('a'.toByte)
        val body = prefix ++ threeByteUtf8 ++ Array('b'.toByte)
        val decoded = decode(body)

        assertTrue(
          !decoded.contains('\uFFFD'),
          decoded == ("a" * prefix.length) + "\u20AC"
        )
      },
      test("keeps errorBodyLimitBytes when binary continuation bytes span beyond 3 bytes before the limit") {
        val bytes = Array.fill[Byte](ErrorBodyTruncation.errorBodyLimitBytes + 8)(0x80.toByte)
        val decoded = decode(bytes)

        assertTrue(decoded.length == ErrorBodyTruncation.errorBodyLimitBytes)
      }
    )
