package io.worxbend.gitea4s.model.contract

import zio.json.*

/** NotificationCount number of unread notifications
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.NotificationCount`.
  *
  * @param new New is the number of unread notifications
  */
final case class NotificationCount(
    @jsonField("new") `new`: Option[Long] = None
)

object NotificationCount:
  given JsonCodec[NotificationCount] = DeriveJsonCodec.gen[NotificationCount]
