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
    @jsonField("color") color: Option[String] = None,
    @jsonField("description") description: Option[String] = None,
    @jsonField("exclusive") exclusive: Option[Boolean] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("is_archived") isArchived: Option[Boolean] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("url") url: Option[String] = None
)

object Label:
  given JsonCodec[Label] = DeriveJsonCodec.gen[Label]
