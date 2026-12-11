package io.worxbend.gitea4s.http

/** Paging for `GET /orgs/{org}/repos` and `GET /users/{username}/repos`.
  *
  * @param page 1-based page, sent as `page`; absent means page 1
  * @param limit items per page, sent as `limit`; absent means `GiteaConfig.pageSize`
  */
final case class RepoListParams(
    page: Option[Int] = None,
    limit: Option[Int] = None
)

object RepoListParams:
  val default: RepoListParams = RepoListParams()
