package io.worxbend.gitea4s.http

/** Options for `GET /repos/{owner}/{repo}/pulls/{index}/commits`.
  *
  * @param verification include signature verification, sent as `verification`; absent lets Gitea apply its default
  * @param files include the changed files, sent as `files`; absent lets Gitea apply its default
  * @param page 1-based page, sent as `page`; absent means page 1
  * @param limit items per page, sent as `limit`; absent means `GiteaConfig.pageSize`
  */
final case class PullRequestCommitsParams(
    verification: Option[Boolean] = None,
    files: Option[Boolean] = None,
    page: Option[Int] = None,
    limit: Option[Int] = None
)

object PullRequestCommitsParams:
  val default: PullRequestCommitsParams = PullRequestCommitsParams()
