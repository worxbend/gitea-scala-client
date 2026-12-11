package io.worxbend.gitea4s.model.contract

import zio.json.*

/** GeneralAttachmentSettings contains global Attachment settings exposed by API
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.GeneralAttachmentSettings`.
  *
  * @param allowedTypes AllowedTypes contains the allowed file types for attachments
  * @param enabled Enabled indicates if file attachments are enabled
  * @param maxFiles MaxFiles is the maximum number of files per attachment
  * @param maxSize MaxSize is the maximum size for individual attachments
  */
final case class GeneralAttachmentSettings(
    @jsonField("allowed_types") allowedTypes: Option[String] = None,
    @jsonField("enabled") enabled: Option[Boolean] = None,
    @jsonField("max_files") maxFiles: Option[Long] = None,
    @jsonField("max_size") maxSize: Option[Long] = None
)

object GeneralAttachmentSettings:
  given JsonCodec[GeneralAttachmentSettings] = DeriveJsonCodec.gen[GeneralAttachmentSettings]
