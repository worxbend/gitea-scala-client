package io.worxbend.gitea4s.model.contract

import zio.json.*

/** LicensesListEntry is used for the API
  *
  * @param key Key is the unique identifier for the license template
  * @param name Name is the display name of the license
  * @param url URL is the reference URL for the license
  */
final case class LicensesTemplateListEntry(
    @jsonField("key") key: Option[String] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("url") url: Option[String] = None
)

object LicensesTemplateListEntry:
  given JsonCodec[LicensesTemplateListEntry] = DeriveJsonCodec.gen[LicensesTemplateListEntry]
