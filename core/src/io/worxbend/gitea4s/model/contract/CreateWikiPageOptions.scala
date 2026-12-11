package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateWikiPageOptions form for creating wiki
  *
  * @param contentBase64 content must be base64 encoded
  * @param message optional commit message summarizing the change
  * @param title page title. leave empty to keep unchanged
  */
final case class CreateWikiPageOptions(
    @jsonField("content_base64") contentBase64: Option[String] = None,
    @jsonField("message") message: Option[String] = None,
    @jsonField("title") title: Option[String] = None
)

object CreateWikiPageOptions:
  given JsonCodec[CreateWikiPageOptions] = DeriveJsonCodec.gen[CreateWikiPageOptions]
