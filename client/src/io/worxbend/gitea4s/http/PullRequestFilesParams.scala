package io.worxbend.gitea4s.http

final case class PullRequestFilesParams(
    skipTo: Option[String] = None,
    whitespace: Option[PullRequestFileWhitespace] = None,
    page: Option[Int] = None,
    limit: Option[Int] = None
)

object PullRequestFilesParams:
  val default: PullRequestFilesParams = PullRequestFilesParams()
