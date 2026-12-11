package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** PullRequestMeta PR info if an issue is a PR
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.PullRequestMeta`.
  */
final case class PullRequestMeta(
    draft: Option[Boolean] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    merged: Option[Boolean] = None,
    @jsonField("merged_at") mergedAt: Option[Instant] = None
)

object PullRequestMeta:
  given JsonCodec[PullRequestMeta] = DeriveJsonCodec.gen[PullRequestMeta]
