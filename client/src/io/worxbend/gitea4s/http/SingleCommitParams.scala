package io.worxbend.gitea4s.http

/** Options for `GET /repos/{owner}/{repo}/git/commits/{sha}`.
  *
  * @param stat include diff statistics, sent as `stat`; absent lets Gitea apply its default
  * @param verification include signature verification, sent as `verification`; absent lets Gitea apply its default
  * @param files include the changed files, sent as `files`; absent lets Gitea apply its default
  */
final case class SingleCommitParams(
    stat: Option[Boolean] = None,
    verification: Option[Boolean] = None,
    files: Option[Boolean] = None
)

object SingleCommitParams:
  val default: SingleCommitParams = SingleCommitParams()
