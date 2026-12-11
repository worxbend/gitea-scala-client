package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*
import zio.json.ast.Json

/** WatchInfo represents an API watch status of one repository
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.WatchInfo`.
  *
  * @param createdAt The timestamp when the watch status was created
  * @param ignored Whether notifications for the repository are ignored
  * @param reason The reason for the current watch status
  * @param repositoryUrl The URL of the repository being watched
  * @param subscribed Whether the repository is being watched for notifications
  * @param url The URL for managing the watch status
  */
final case class WatchInfo(
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("ignored") ignored: Option[Boolean] = None,
    @jsonField("reason") reason: Option[Json] = None,
    @jsonField("repository_url") repositoryUrl: Option[String] = None,
    @jsonField("subscribed") subscribed: Option[Boolean] = None,
    @jsonField("url") url: Option[String] = None
)

object WatchInfo:
  given JsonCodec[WatchInfo] = DeriveJsonCodec.gen[WatchInfo]
