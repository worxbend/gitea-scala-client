package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Read or sent by `repoMergeUpstream`. */
final case class MergeUpstreamRequest(
    branch: Option[String] = None,
    @jsonField("ff_only") ffOnly: Option[Boolean] = None
)

object MergeUpstreamRequest:
  given JsonCodec[MergeUpstreamRequest] = DeriveJsonCodec.gen[MergeUpstreamRequest]
