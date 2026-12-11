package io.worxbend.gitea4s.http

import java.time.Instant

/** Filters for `GET /repos/{owner}/{repo}/issues/{index}/times`.
  *
  * @param user only entries of this username, sent as `user`; absent returns every user
  * @param since only items updated at or after this instant, sent as `since` in ISO-8601
  * @param before only items updated at or before this instant, sent as `before` in ISO-8601
  * @param page 1-based page, sent as `page`; absent means page 1
  * @param limit items per page, sent as `limit`; absent means `GiteaConfig.pageSize`
  */
final case class IssueTrackedTimeListParams(
    user: Option[String] = None,
    since: Option[Instant] = None,
    before: Option[Instant] = None,
    page: Option[Int] = None,
    limit: Option[Int] = None
)

object IssueTrackedTimeListParams:
  val default: IssueTrackedTimeListParams = IssueTrackedTimeListParams()
