package io.worxbend.gitea4s.model.contract

import zio.json.*
import zio.test.*

object ContractEnumsAndSearchSpec extends ZIOSpecDefault:
  def spec: Spec[Any, Any] =
    suite("Contract query enums and TeamSearchResult")(
      test("query enums expose non-empty distinct wire values matching queryValue") {
        val groups: List[List[(String, String)]] = List(
          AdminHookType.values.toList.map(v => v.value -> v.queryValue),
          PackageType.values.toList.map(v => v.value -> v.queryValue),
          IssueSearchState.values.toList.map(v => v.value -> v.queryValue),
          IssueSearchType.values.toList.map(v => v.value -> v.queryValue),
          NotificationSubjectType.values.toList.map(v => v.value -> v.queryValue),
          CompareOutput.values.toList.map(v => v.value -> v.queryValue)
        )
        assertTrue(
          groups.forall(_.nonEmpty),
          groups.forall(entries => entries.forall((value, queryValue) => value.nonEmpty && value == queryValue)),
          groups.forall(entries => entries.map(_._1).distinct.size == entries.size)
        )
      },
      test("TeamSearchResult round-trips populated, empty, null-optional, and unknown-field payloads") {
        val populated = TeamSearchResult(data = Some(List(Team(id = Some(7L), name = Some("devs")))), ok = Some(true))
        assertTrue(
          populated.toJson.fromJson[TeamSearchResult] == Right(populated),
          "{}".fromJson[TeamSearchResult] == Right(TeamSearchResult()),
          """{"data":null,"ok":null,"__unknown":1}""".fromJson[TeamSearchResult] == Right(TeamSearchResult())
        )
      }
    )
