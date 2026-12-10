package io.worxbend.gitea4s.examples

import io.worxbend.gitea4s.examples.ExampleSupport.ExampleFailure
import io.worxbend.gitea4s.http.{NotificationListParams, NotificationStatusType}
import zio.{Chunk, ZIO}

object ListNotifications extends ExampleApp:
  private val notificationSampleSize = 20

  private val params =
    NotificationListParams(
      statusTypes = Chunk(NotificationStatusType.Unread),
      limit = Some(notificationSampleSize)
    )

  def run: ZIO[Any, ExampleFailure, Unit] =
    ExampleSupport.runExample("Reading notifications") { client =>
      for
        count <- client.notifications.unreadCount
        threads <- client.notifications.list(params).take(notificationSampleSize).runCollect
      yield s"Unread notifications: ${count.unread.getOrElse(0L)}" +:
        threads.map(thread => s"- ${ExampleSupport.notificationSummary(thread)}")
    }
