package io.worxbend.gitea4s.model

import zio.json.*

final case class PullRequestMinimal(
    base: Option[PullRequestMinimalHead] = None,
    head: Option[PullRequestMinimalHead] = None,
    id: Option[Long] = None,
    number: Option[Long] = None,
    url: Option[String] = None
)
object PullRequestMinimal:
  given JsonCodec[PullRequestMinimal] = DeriveJsonCodec.gen[PullRequestMinimal]

final case class PullRequestMinimalHead(
    ref: Option[String] = None,
    repo: Option[PullRequestMinimalHeadRepo] = None,
    sha: Option[String] = None
)
object PullRequestMinimalHead:
  given JsonCodec[PullRequestMinimalHead] = DeriveJsonCodec.gen[PullRequestMinimalHead]

final case class PullRequestMinimalHeadRepo(
    id: Option[Long] = None,
    name: Option[String] = None,
    url: Option[String] = None
)
object PullRequestMinimalHeadRepo:
  given JsonCodec[PullRequestMinimalHeadRepo] = DeriveJsonCodec.gen[PullRequestMinimalHeadRepo]
