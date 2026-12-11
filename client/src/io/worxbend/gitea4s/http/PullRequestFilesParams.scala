package io.worxbend.gitea4s.http

/** Options for `GET /repos/{owner}/{repo}/pulls/{index}/files`.
  *
  * @param skipTo file name to start after, sent as `skip-to`
  * @param whitespace whitespace handling of the diff, sent as `whitespace`; absent lets Gitea apply its default
  * @param page 1-based page, sent as `page`; absent means page 1
  * @param limit items per page, sent as `limit`; absent means `GiteaConfig.pageSize`
  */
final case class PullRequestFilesParams(
    skipTo: Option[String] = None,
    whitespace: Option[PullRequestFileWhitespace] = None,
    page: Option[Int] = None,
    limit: Option[Int] = None
)

object PullRequestFilesParams:
  val default: PullRequestFilesParams = PullRequestFilesParams()
