package io.worxbend.gitea4s.http

import zio.Chunk

/** Filters for `GET /repos/{owner}/{repo}/pulls`.
  *
  * @param baseBranch only pull requests into this branch, sent as `base_branch`
  * @param state open, closed or all, sent as `state`; absent lets Gitea apply its default
  * @param sort result order, sent as `sort`; absent lets Gitea apply its default
  * @param milestone milestone id, sent as `milestone`
  * @param labels label ids, each sent as a repeated `labels` value (unlike the comma-separated issue
  *   filter); empty sends none
  * @param poster username of the author, sent as `poster`
  * @param page 1-based page, sent as `page`; absent means page 1
  * @param limit items per page, sent as `limit`; absent means `GiteaConfig.pageSize`
  */
final case class PullRequestListParams(
    baseBranch: Option[String] = None,
    state: Option[PullRequestListState] = None,
    sort: Option[PullRequestSort] = None,
    milestone: Option[Long] = None,
    labels: Chunk[Long] = Chunk.empty,
    poster: Option[String] = None,
    page: Option[Int] = None,
    limit: Option[Int] = None
)

object PullRequestListParams:
  val default: PullRequestListParams = PullRequestListParams()
