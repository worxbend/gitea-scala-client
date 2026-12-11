package io.worxbend.gitea4s.model.contract

import zio.json.*

/** UserHeatmapData represents the data needed to create a heatmap */
final case class UserHeatmapData(
    contributions: Option[Long] = None,
    timestamp: Option[TimeStamp] = None
)

object UserHeatmapData:
  given JsonCodec[UserHeatmapData] = DeriveJsonCodec.gen[UserHeatmapData]
