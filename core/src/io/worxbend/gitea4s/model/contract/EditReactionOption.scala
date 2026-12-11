package io.worxbend.gitea4s.model.contract

import zio.json.*

/** EditReactionOption contain the reaction type
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.EditReactionOption`.
  *
  * @param content The reaction content (e.g., emoji or reaction type)
  */
final case class EditReactionOption(
    @jsonField("content") content: Option[String] = None
)

object EditReactionOption:
  given JsonCodec[EditReactionOption] = DeriveJsonCodec.gen[EditReactionOption]
