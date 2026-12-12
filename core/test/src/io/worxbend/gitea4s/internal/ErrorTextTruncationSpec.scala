package io.worxbend.gitea4s.internal

import zio.test.*

object ErrorTextTruncationSpec extends ZIOSpecDefault:
  def spec =
    suite("ErrorTextTruncation.truncate")(
      test("returns empty string for non-positive limits") {
        assertTrue(
          ErrorTextTruncation.truncate("abc", 0) == "",
          ErrorTextTruncation.truncate("abc", -1) == "",
          ErrorTextTruncation.truncate("", 0) == ""
        )
      },
      test("keeps text within or exactly at maxChars unchanged") {
        assertTrue(
          ErrorTextTruncation.truncate("", 4) == "",
          ErrorTextTruncation.truncate("abc", 4) == "abc",
          ErrorTextTruncation.truncate("abcd", 4) == "abcd",
          ErrorTextTruncation.truncate("ab\uD83D\uDE00", 4) == "ab\uD83D\uDE00"
        )
      },
      test("truncates at maxChars when the boundary does not split a surrogate pair") {
        assertTrue(
          ErrorTextTruncation.truncate("abcdef", 4) == "abcd",
          ErrorTextTruncation.truncate("\uD83D\uDE00tail", 2) == "\uD83D\uDE00"
        )
      },
      test("backs up one code unit when maxChars would split a surrogate pair") {
        assertTrue(
          ErrorTextTruncation.truncate("a\uD83D\uDE00tail", 2) == "a",
          ErrorTextTruncation.truncate("\uD83D\uDE00tail", 1) == ""
        )
      }
    )
