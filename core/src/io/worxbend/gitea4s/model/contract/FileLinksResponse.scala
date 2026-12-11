package io.worxbend.gitea4s.model.contract

import zio.json.*

/** FileLinksResponse contains the links for a repo's file
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.FileLinksResponse`.
  *
  * @param git GitURL is the Git API URL for this file
  * @param html HTMLURL is the web URL for this file
  * @param self Self is the API URL for this file
  */
final case class FileLinksResponse(
    @jsonField("git") git: Option[String] = None,
    @jsonField("html") html: Option[String] = None,
    @jsonField("self") self: Option[String] = None
)

object FileLinksResponse:
  given JsonCodec[FileLinksResponse] = DeriveJsonCodec.gen[FileLinksResponse]
