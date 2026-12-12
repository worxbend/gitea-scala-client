package io.worxbend.gitea4s.http

import zio.test.*

object HttpEnumsSpec extends ZIOSpecDefault:
  private def roundTripEnum[E](name: String, values: Array[E], wire: E => String, parse: String => Either[String, E]): Spec[Any, Nothing] =
    test(s"$name.fromString round-trips every member and rejects unknown values") {
      assertTrue(
        values.forall(v => parse(wire(v)) == Right(v)),
        parse("unknown-value").isLeft,
        parse(wire(values.head).toUpperCase(java.util.Locale.ROOT)).isLeft
      )
    }

  def spec: Spec[Any, Any] =
    suite("HTTP parameter enums")(
      roundTripEnum("CommitStatusListState", CommitStatusListState.values, _.queryValue, CommitStatusListState.fromString),
      roundTripEnum("CommitStatusSort", CommitStatusSort.values, _.queryValue, CommitStatusSort.fromString),
      roundTripEnum("IssueListState", IssueListState.values, _.queryValue, IssueListState.fromString),
      roundTripEnum("IssueListType", IssueListType.values, _.queryValue, IssueListType.fromString),
      roundTripEnum("NotificationStatusType", NotificationStatusType.values, _.queryValue, NotificationStatusType.fromString),
      roundTripEnum("PullRequestDiffType", PullRequestDiffType.values, _.pathValue, PullRequestDiffType.fromString),
      roundTripEnum("PullRequestFileWhitespace", PullRequestFileWhitespace.values, _.queryValue, PullRequestFileWhitespace.fromString),
      roundTripEnum("PullRequestListState", PullRequestListState.values, _.queryValue, PullRequestListState.fromString),
      roundTripEnum("PullRequestSort", PullRequestSort.values, _.queryValue, PullRequestSort.fromString),
      roundTripEnum("PullRequestUpdateStyle", PullRequestUpdateStyle.values, _.queryValue, PullRequestUpdateStyle.fromString)
    )
