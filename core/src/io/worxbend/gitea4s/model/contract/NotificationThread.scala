package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** NotificationThread expose Notification on API
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.NotificationThread`.
  *
  * @param id ID is the unique identifier for the notification thread
  * @param pinned Pinned indicates if the notification is pinned
  * @param unread Unread indicates if the notification has been read
  * @param updatedAt UpdatedAt is the time when the notification was last updated
  * @param url URL is the API URL for this notification thread
  */
final case class NotificationThread(
    @jsonField("id") id: Option[Long] = None,
    @jsonField("pinned") pinned: Option[Boolean] = None,
    @jsonField("repository") repository: Option[Repository] = None,
    @jsonField("subject") subject: Option[NotificationSubject] = None,
    @jsonField("unread") unread: Option[Boolean] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    @jsonField("url") url: Option[String] = None
)

object NotificationThread:
  given JsonCodec[NotificationThread] = DeriveJsonCodec.gen[NotificationThread]
