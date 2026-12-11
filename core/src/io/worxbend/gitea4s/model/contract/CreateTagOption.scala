package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateTagOption options when creating a tag
  *
  * Required on the wire: `tagName`. Construct with named arguments; optional fields default to `None` and are omitted
  * from the JSON.
  *
  * @param message The message to associate with the tag
  * @param target The target commit SHA or branch name for the tag
  */
final case class CreateTagOption(
    message: Option[String] = None,
    @jsonField("tag_name") tagName: String,
    target: Option[String] = None
)

object CreateTagOption:
  given JsonCodec[CreateTagOption] = DeriveJsonCodec.gen[CreateTagOption]
