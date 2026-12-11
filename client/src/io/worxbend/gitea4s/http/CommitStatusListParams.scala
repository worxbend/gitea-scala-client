package io.worxbend.gitea4s.http

final case class CommitStatusListParams(
    sort: Option[CommitStatusSort] = None,
    state: Option[CommitStatusListState] = None,
    page: Option[Int] = None,
    limit: Option[Int] = None
)

object CommitStatusListParams:
  val default: CommitStatusListParams = CommitStatusListParams()
