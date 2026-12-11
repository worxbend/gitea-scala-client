package io.worxbend.gitea4s.http

import java.time.Instant

/** Filters for `GET /repos/{owner}/{repo}/issues/{index}/comments`. The endpoint is not paged.
  *
  * @param since only items updated at or after this instant, sent as `since` in ISO-8601
  * @param before only items updated at or before this instant, sent as `before` in ISO-8601
  */
final case class IssueCommentListParams(
    since: Option[Instant] = None,
    before: Option[Instant] = None
)

object IssueCommentListParams:
  val default: IssueCommentListParams = IssueCommentListParams()
