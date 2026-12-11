package io.worxbend.gitea4s.http

/** Options for `GET /repos/{owner}/{repo}/git/trees/{sha}`.
  *
  * The reply is an envelope, so only the values set here are sent.
  *
  * @param recursive list the whole tree instead of one level, sent as `recursive`; absent lets Gitea apply its default
  * @param page 1-based page, sent as `page`; absent sends none and Gitea applies its default
  * @param perPage entries per page, sent as `per_page` (not `limit`); absent sends none and Gitea applies its default
  */
final case class GitTreeParams(
    recursive: Option[Boolean] = None,
    page: Option[Int] = None,
    perPage: Option[Int] = None
)

object GitTreeParams:
  val default: GitTreeParams = GitTreeParams()
