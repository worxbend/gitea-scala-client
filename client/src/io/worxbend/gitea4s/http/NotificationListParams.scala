package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.model.NotificationSubjectType
import zio.Chunk

import java.time.Instant

/** Filters for `GET /notifications`.
  *
  * @param all include read notifications, sent as `all`; absent lets Gitea apply its default
  * @param statusTypes statuses to include, each sent as a repeated `status-types` value; empty sends none
  * @param subjectTypes subject kinds to include, each sent as a repeated `subject-type` value; empty sends none
  * @param since only items updated at or after this instant, sent as `since` in ISO-8601
  * @param before only items updated at or before this instant, sent as `before` in ISO-8601
  * @param page 1-based page, sent as `page`; absent means page 1
  * @param limit items per page, sent as `limit`; absent means `GiteaConfig.pageSize`
  */
final case class NotificationListParams(
    all: Option[Boolean] = None,
    statusTypes: Chunk[NotificationStatusType] = Chunk.empty,
    subjectTypes: Chunk[NotificationSubjectType] = Chunk.empty,
    since: Option[Instant] = None,
    before: Option[Instant] = None,
    page: Option[Int] = None,
    limit: Option[Int] = None
)

object NotificationListParams:
  val default: NotificationListParams = NotificationListParams()
