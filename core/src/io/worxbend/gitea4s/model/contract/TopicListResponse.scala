package io.worxbend.gitea4s.model.contract

import zio.json.*

/** TopicListResponse returns a list of TopicResponse */
final case class TopicListResponse(
    @jsonField("topics") topics: Option[List[TopicResponse]] = None
)

object TopicListResponse:
  given JsonCodec[TopicListResponse] = DeriveJsonCodec.gen[TopicListResponse]
