package io.worxbend.gitea4s.model.contract

import zio.json.*

/** LabelTemplate info of a Label template
  *
  * @param description Description provides additional context about the label template's purpose
  * @param name Name is the display name of the label template
  */
final case class LabelTemplate(
    @jsonField("color") color: Option[String] = None,
    @jsonField("description") description: Option[String] = None,
    @jsonField("exclusive") exclusive: Option[Boolean] = None,
    @jsonField("name") name: Option[String] = None
)

object LabelTemplate:
  given JsonCodec[LabelTemplate] = DeriveJsonCodec.gen[LabelTemplate]
