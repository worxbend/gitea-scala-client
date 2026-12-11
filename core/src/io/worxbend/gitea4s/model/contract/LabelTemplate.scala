package io.worxbend.gitea4s.model.contract

import zio.json.*

/** LabelTemplate info of a Label template
  *
  * @param description Description provides additional context about the label template's purpose
  * @param name Name is the display name of the label template
  */
final case class LabelTemplate(
    color: Option[String] = None,
    description: Option[String] = None,
    exclusive: Option[Boolean] = None,
    name: Option[String] = None
)

object LabelTemplate:
  given JsonCodec[LabelTemplate] = DeriveJsonCodec.gen[LabelTemplate]
