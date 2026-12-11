package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Hand-written counterpart: `io.worxbend.gitea4s.model.PullRequestMinimalHeadRepo`. */
final case class PullRequestMinimalHeadRepo(
    id: Option[Long] = None,
    name: Option[String] = None,
    url: Option[String] = None
)

object PullRequestMinimalHeadRepo:
  given JsonCodec[PullRequestMinimalHeadRepo] = DeriveJsonCodec.gen[PullRequestMinimalHeadRepo]
