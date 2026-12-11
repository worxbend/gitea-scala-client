package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Hand-written counterpart: `io.worxbend.gitea4s.model.PullRequestMinimalHead`. */
final case class PullRequestMinimalHead(
    ref: Option[String] = None,
    repo: Option[PullRequestMinimalHeadRepo] = None,
    sha: Option[String] = None
)

object PullRequestMinimalHead:
  given JsonCodec[PullRequestMinimalHead] = DeriveJsonCodec.gen[PullRequestMinimalHead]
