package io.worxbend.gitea4s.model

import zio.json.*
import zio.test.*

import java.time.Instant

object TrackedTimeSecondsSpec extends ZIOSpecDefault:
  def spec =
    suite("tracked durations are seconds")(
      test("seconds factory writes time and the JSON name stays time") {
        val created = Instant.parse("2026-06-18T10:00:00Z")
        val payload = AddTimeOption.seconds(1800L).copy(created = Some(created), userName = Some("octo"))
        val json = payload.toJson

        assertTrue(
          payload.time == 1800L,
          payload.seconds == 1800L,
          AddTimeOption(time = 1800L).seconds == 1800L,
          json.contains(""""time":1800"""),
          !json.contains("seconds"),
          """{"time":1800}""".fromJson[AddTimeOption] == Right(AddTimeOption.seconds(1800L)),
          json.fromJson[AddTimeOption] == Right(payload)
        )
      },
      test("tracked time reader returns the time field, including when it is absent") {
        val present = """{"time":3600}""".fromJson[TrackedTime]
        val absent = "{}".fromJson[TrackedTime]
        val encoded = present.map(_.toJson)

        assertTrue(
          present.map(_.time) == Right(Some(3600L)),
          present.map(_.seconds) == Right(Some(3600L)),
          absent.map(_.seconds) == Right(None),
          encoded.map(json => json.contains(""""time":3600""") && !json.contains("seconds")) == Right(true)
        )
      }
    )
