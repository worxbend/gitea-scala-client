package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateTagOption options when creating a tag
  *
  * @param message The message to associate with the tag
  * @param target The target commit SHA or branch name for the tag
  */
final case class CreateTagOption(
    @jsonField("message") message: Option[String] = None,
    @jsonField("tag_name") tagName: String,
    @jsonField("target") target: Option[String] = None
)

object CreateTagOption:
  given JsonCodec[CreateTagOption] = DeriveJsonCodec.gen[CreateTagOption]
