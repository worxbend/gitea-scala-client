package io.worxbend.gitea4s.http

import zio.Chunk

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
