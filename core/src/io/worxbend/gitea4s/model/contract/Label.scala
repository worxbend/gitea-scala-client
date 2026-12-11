package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Label a label to an issue or a pr
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.Label`.
  *
  * @param description Description provides additional context about the label's purpose
  * @param id ID is the unique identifier for the label
  * @param name Name is the display name of the label
  * @param url URL is the API endpoint for accessing this label
  */
final case class Label(
    color: Option[String] = None,
    description: Option[String] = None,
    exclusive: Option[Boolean] = None,
    id: Option[Long] = None,
    @jsonField("is_archived") isArchived: Option[Boolean] = None,
    name: Option[String] = None,
    url: Option[String] = None
)

object Label:
  given JsonCodec[Label] = DeriveJsonCodec.gen[Label]
