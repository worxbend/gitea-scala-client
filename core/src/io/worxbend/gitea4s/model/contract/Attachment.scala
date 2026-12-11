package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** Attachment a generic attachment
  *
  * @param browserDownloadUrl DownloadURL is the URL to download the attachment
  * @param downloadCount DownloadCount is the number of times the attachment has been downloaded
  * @param id ID is the unique identifier for the attachment
  * @param name Name is the filename of the attachment
  * @param size Size is the file size in bytes
  * @param uuid UUID is the unique identifier for the attachment file
  */
final case class Attachment(
    @jsonField("browser_download_url") browserDownloadUrl: Option[String] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("download_count") downloadCount: Option[Long] = None,
    id: Option[Long] = None,
    name: Option[String] = None,
    size: Option[Long] = None,
    uuid: Option[String] = None
)

object Attachment:
  given JsonCodec[Attachment] = DeriveJsonCodec.gen[Attachment]
