package io.worxbend.gitea4s.model.contract

import zio.json.*

/** LicensesListEntry is used for the API
  *
  * @param key Key is the unique identifier for the license template
  * @param name Name is the display name of the license
  * @param url URL is the reference URL for the license
  */
final case class LicensesTemplateListEntry(
    key: Option[String] = None,
    name: Option[String] = None,
    url: Option[String] = None
)

object LicensesTemplateListEntry:
  given JsonCodec[LicensesTemplateListEntry] = DeriveJsonCodec.gen[LicensesTemplateListEntry]
