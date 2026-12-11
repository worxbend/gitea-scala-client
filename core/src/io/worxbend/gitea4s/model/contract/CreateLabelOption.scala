package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateLabelOption options for creating a label
  *
  * Required on the wire: `color`, `name`. Construct with named arguments; optional fields default to `None` and are
  * omitted from the JSON.
  *
  * @param description Description provides additional context about the label's purpose
  */
final case class CreateLabelOption(
    color: String,
    description: Option[String] = None,
    exclusive: Option[Boolean] = None,
    @jsonField("is_archived") isArchived: Option[Boolean] = None,
    name: String
)

object CreateLabelOption:
  given JsonCodec[CreateLabelOption] = DeriveJsonCodec.gen[CreateLabelOption]
