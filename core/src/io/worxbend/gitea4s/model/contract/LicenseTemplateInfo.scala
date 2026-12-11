package io.worxbend.gitea4s.model.contract

import zio.json.*

/** LicensesInfo contains information about a License
  *
  * @param body Body contains the full text of the license
  * @param implementation Implementation contains license implementation details
  * @param key Key is the unique identifier for the license template
  * @param name Name is the display name of the license
  * @param url URL is the reference URL for the license
  */
final case class LicenseTemplateInfo(
    @jsonField("body") body: Option[String] = None,
    @jsonField("implementation") implementation: Option[String] = None,
    @jsonField("key") key: Option[String] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("url") url: Option[String] = None
)

object LicenseTemplateInfo:
  given JsonCodec[LicenseTemplateInfo] = DeriveJsonCodec.gen[LicenseTemplateInfo]
