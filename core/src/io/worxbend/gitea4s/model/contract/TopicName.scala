package io.worxbend.gitea4s.model.contract

import zio.json.*

/** TopicName a list of repo topic names
  *
  * @param topics List of topic names
  */
final case class TopicName(
    topics: Option[List[String]] = None
)

object TopicName:
  given JsonCodec[TopicName] = DeriveJsonCodec.gen[TopicName]
