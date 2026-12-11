package io.worxbend.gitea4s.http

/** Options for `GET /repos/{owner}/{repo}/git/notes/{sha}`.
  *
  * @param verification include signature verification, sent as `verification`; absent lets Gitea apply its default
  * @param files include the changed files, sent as `files`; absent lets Gitea apply its default
  */
final case class CommitNoteParams(
    verification: Option[Boolean] = None,
    files: Option[Boolean] = None
)

object CommitNoteParams:
  val default: CommitNoteParams = CommitNoteParams()
