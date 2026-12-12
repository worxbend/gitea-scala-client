package io.worxbend.gitea4s.internal.generated

import java.time.Instant

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.api.generated.NotificationsOperations
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.GeneratedNotificationsRequests
import io.worxbend.gitea4s.internal.GiteaRequestExecutor
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

private[gitea4s] trait LiveNotificationsOperations extends NotificationsOperations:
  protected def config: GiteaConfig
  protected def executor: GiteaRequestExecutor

  override def notifyReadList(
      lastReadAt: Option[Instant],
      all: Option[String],
      statusTypes: Option[List[String]],
      toStatus: Option[String]
  ): IO[GiteaError, Chunk[contract.NotificationThread]] =
    executor.send(
      GeneratedNotificationsRequests.notifyReadList(
        config,
        lastReadAt = lastReadAt,
        all = all,
        statusTypes = statusTypes,
        toStatus = toStatus
      )
    )

  override def notifyReadThread(id: String, toStatus: Option[String]): IO[GiteaError, contract.NotificationThread] =
    executor.send(GeneratedNotificationsRequests.notifyReadThread(config, id = id, toStatus = toStatus))

  override def notifyGetRepoList(
      owner: String,
      repo: String,
      all: Option[Boolean],
      statusTypes: Option[List[String]],
      subjectType: Option[List[contract.NotificationSubjectType]],
      since: Option[Instant],
      before: Option[Instant],
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.NotificationThread]] =
    executor.send(
      GeneratedNotificationsRequests.notifyGetRepoList(
        config,
        owner = owner,
        repo = repo,
        all = all,
        statusTypes = statusTypes,
        subjectType = subjectType,
        since = since,
        before = before,
        page = page,
        limit = limit
      )
    )

  override def notifyReadRepoList(
      owner: String,
      repo: String,
      all: Option[String],
      statusTypes: Option[List[String]],
      toStatus: Option[String],
      lastReadAt: Option[Instant]
  ): IO[GiteaError, Chunk[contract.NotificationThread]] =
    executor.send(
      GeneratedNotificationsRequests.notifyReadRepoList(
        config,
        owner = owner,
        repo = repo,
        all = all,
        statusTypes = statusTypes,
        toStatus = toStatus,
        lastReadAt = lastReadAt
      )
    )
