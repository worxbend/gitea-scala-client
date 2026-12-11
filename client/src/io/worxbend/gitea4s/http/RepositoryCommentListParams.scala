package io.worxbend.gitea4s.http

import java.time.Instant

/** Filters for `GET /repos/{owner}/{repo}/issues/comments`.
  *
  * @param since only items updated at or after this instant, sent as `since` in ISO-8601
  * @param before only items updated at or before this instant, sent as `before` in ISO-8601
  * @param page 1-based page, sent as `page`; absent means page 1
  * @param limit items per page, sent as `limit`; absent means `GiteaConfig.pageSize`
  */
final case class RepositoryCommentListParams(
    since: Option[Instant] = None,
    before: Option[Instant] = None,
    page: Option[Int] = None,
    limit: Option[Int] = None
)

object RepositoryCommentListParams:
  val default: RepositoryCommentListParams = RepositoryCommentListParams()
