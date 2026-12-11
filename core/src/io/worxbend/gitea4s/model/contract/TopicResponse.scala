package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** TopicResponse for returning topics
  *
  * @param created The date and time when the topic was created
  * @param id The unique identifier of the topic
  * @param repoCount The number of repositories using this topic
  * @param topicName The name of the topic
  * @param updated The date and time when the topic was last updated
  */
final case class TopicResponse(
    @jsonField("created") created: Option[Instant] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("repo_count") repoCount: Option[Long] = None,
    @jsonField("topic_name") topicName: Option[String] = None,
    @jsonField("updated") updated: Option[Instant] = None
)

object TopicResponse:
  given JsonCodec[TopicResponse] = DeriveJsonCodec.gen[TopicResponse]
