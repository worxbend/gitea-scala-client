package io.worxbend.gitea4s.internal.http

import io.worxbend.gitea4s.error.GiteaError
import sttp.client4.Response

import java.nio.charset.StandardCharsets
import scala.annotation.tailrec

/** Bounds server-controlled error text and binary error bodies safely at UTF-16 / UTF-8 boundaries. */
private[gitea4s] object ErrorBodyTruncation:
  val errorBodyLimitChars: Int = GiteaError.maxBodyChars

  /** Upper bound on UTF-8 bytes decoded from a failed binary response (up to 4 bytes per UTF-16 code unit). */
  val errorBodyLimitBytes: Int = errorBodyLimitChars * 4

  /** Stream cap plus one lookahead byte so truncation past [[errorBodyLimitBytes]] is observable. */
  val errorBodyStreamLimitBytes: Long = errorBodyLimitBytes.toLong + 1L

  /** Cuts at the limit, never between the two halves of a surrogate pair. */
  def truncate(body: String): String =
    if body.length <= errorBodyLimitChars then body
    else
      val splitsSurrogatePair = Character.isHighSurrogate(body.charAt(errorBodyLimitChars - 1))
      body.substring(0, if splitsSurrogatePair then errorBodyLimitChars - 1 else errorBodyLimitChars)

  def bytesResponseAsString(response: Response[Array[Byte]]): Response[String] =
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
