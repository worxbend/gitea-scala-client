package io.worxbend.gitea4s.internal

import zio.test.*

object WireEnumLookupSpec extends ZIOSpecDefault:
  private enum Sample(val wire: String):
    case First extends Sample("first")
    case Second extends Sample("second")

  def spec =
    suite("WireEnumLookup")(
      test("get and fromString resolve known wire values and reject unknown ones") {
        val lookup = WireEnumLookup(Sample.values, "sample value", _.wire)

        assertTrue(
          lookup.get("first").contains(Sample.First),
          lookup.get("missing").isEmpty,
          lookup.fromString("second") == Right(Sample.Second),
          lookup.fromString("missing") == Left("Unknown sample value: missing")
        )
      },
      test("rejects duplicate wire values at initialization") {
        val attempt = scala.util.Try(WireEnumLookup(Array("a", "b"), "sample", _ => "dup"))

        assertTrue(
          attempt.failed.toOption.map(_.getMessage) == Some("requirement failed: duplicate sample wire values")
        )
      }
    )
