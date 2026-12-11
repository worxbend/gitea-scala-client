package io.worxbend.gitea4s.http

/** Options for the contents, raw-file and media-file endpoints under `/repos/{owner}/{repo}`.
  *
  * @param ref branch, tag or commit to read, sent as `ref`; absent means the default branch
  */
final case class ContentsParams(
    ref: Option[String] = None
)

object ContentsParams:
  val default: ContentsParams = ContentsParams()
