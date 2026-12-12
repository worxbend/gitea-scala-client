package io.worxbend.gitea4s.model.contract

import zio.json.*
import zio.test.*

object ContractEnumsAndSearchSpec extends ZIOSpecDefault:
  private def checkEnum[E](name: String, values: Array[E], wire: E => String, query: E => String, parse: String => Either[String, E]): Spec[Any, Nothing] =
    test(s"$name exposes distinct wire values and round-trips via fromString") {
      assertTrue(
        values.nonEmpty,
        values.forall(v => wire(v).nonEmpty && wire(v) == query(v)),
        values.map(wire).distinct.length == values.length,
        values.forall(v => parse(wire(v)) == Right(v)),
        parse("").isLeft,
        parse("unknown-value").isLeft,
        values.forall(v => parse(wire(v).toUpperCase(java.util.Locale.ROOT)).isLeft)
      )
    }

  def spec: Spec[Any, Any] =
    suite("Contract query enums, TeamSearchResult, and alias wrappers")(
      checkEnum("AdminHookType", AdminHookType.values, _.value, _.queryValue, AdminHookType.fromString),
      checkEnum("PackageType", PackageType.values, _.value, _.queryValue, PackageType.fromString),
      checkEnum("IssueSearchState", IssueSearchState.values, _.value, _.queryValue, IssueSearchState.fromString),
      checkEnum("IssueSearchType", IssueSearchType.values, _.value, _.queryValue, IssueSearchType.fromString),
      checkEnum("NotificationSubjectType", NotificationSubjectType.values, _.value, _.queryValue, NotificationSubjectType.fromString),
      checkEnum("CompareOutput", CompareOutput.values, _.value, _.queryValue, CompareOutput.fromString),
      test("TeamSearchResult round-trips populated, empty-list, empty, null-optional, and unknown-field payloads") {
        val populated = TeamSearchResult(data = Some(List(Team(id = Some(7L), name = Some("devs")))), ok = Some(true))
        val emptyList = TeamSearchResult(data = Some(Nil), ok = Some(true))
        assertTrue(
          populated.toJson.fromJson[TeamSearchResult] == Right(populated),
          """{"data":[],"ok":true}""".fromJson[TeamSearchResult] == Right(emptyList),
          emptyList.toJson.contains("\"data\":[]"),
          "{}".fromJson[TeamSearchResult] == Right(TeamSearchResult()),
          """{"data":null,"ok":null,"__unknown":1}""".fromJson[TeamSearchResult] == Right(TeamSearchResult())
        )
      },
      test("alias wrappers round-trip bare empty collections and reject wrapped objects or null") {
        val slice = IssueTemplateStringSlice(Nil)
        val hookConfig = CreateHookOptionConfig(Map.empty)
        val timestamp = TimeStamp(3000000000L)
        assertTrue(
          "[]".fromJson[IssueTemplateStringSlice] == Right(slice),
          slice.toJson == "[]",
          """{"value":[]}""".fromJson[IssueTemplateStringSlice].isLeft,
          "null".fromJson[IssueTemplateStringSlice].isLeft,
          "{}".fromJson[CreateHookOptionConfig] == Right(hookConfig),
          hookConfig.toJson == "{}",
          """{"value":{"a":"b"}}""".fromJson[CreateHookOptionConfig].isLeft,
          "null".fromJson[CreateHookOptionConfig].isLeft,
          "[]".fromJson[CreateHookOptionConfig].isLeft,
          "3000000000".fromJson[TimeStamp] == Right(timestamp),
          timestamp.toJson == "3000000000",
          """{"value":3}""".fromJson[TimeStamp].isLeft,
          "null".fromJson[TimeStamp].isLeft
        )
      }
    )
