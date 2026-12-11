package io.worxbend.gitea4s.model.contract

import zio.json.*

/** RepoTopicOptions a collection of repo topic names
  *
  * @param topics list of topic names
  */
final case class RepoTopicOptions(
    @jsonField("topics") topics: Option[List[String]] = None
)

object RepoTopicOptions:
  given JsonCodec[RepoTopicOptions] = DeriveJsonCodec.gen[RepoTopicOptions]
