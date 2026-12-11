package io.worxbend.gitea4s.model.contract

import zio.json.*

/** EditAttachmentOptions options for editing attachments
  *
  * @param name Name is the new filename for the attachment
  */
final case class EditAttachmentOptions(
    @jsonField("name") name: Option[String] = None
)

object EditAttachmentOptions:
  given JsonCodec[EditAttachmentOptions] = DeriveJsonCodec.gen[EditAttachmentOptions]
