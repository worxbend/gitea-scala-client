package io.worxbend.gitea4s.http

/** Filters for `GET /repos/{owner}/{repo}/statuses/{sha}` and `GET /repos/{owner}/{repo}/commits/{ref}/statuses`.
  *
  * @param sort result order, sent as `sort`; absent lets Gitea apply its default
  * @param state only statuses in this state, sent as `state`; absent returns every state
  * @param page 1-based page, sent as `page`; absent means page 1
  * @param limit items per page, sent as `limit`; absent means `GiteaConfig.pageSize`
  */
final case class CommitStatusListParams(
    sort: Option[CommitStatusSort] = None,
    state: Option[CommitStatusListState] = None,
    page: Option[Int] = None,
    limit: Option[Int] = None
)

object CommitStatusListParams:
  val default: CommitStatusListParams = CommitStatusListParams()
