package io.worxbend.gitea4s.internal.generated

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.api.generated.NotificationsOperations
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.GeneratedNotificationsRequests
import io.worxbend.gitea4s.internal.GiteaRequestExecutor
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

trait LiveNotificationsOperations extends NotificationsOperations:
  protected def config: GiteaConfig
  protected def executor: GiteaRequestExecutor

  override def notifyReadList(
      lastReadAt: Option[java.time.Instant],
      all: Option[String],
      statusTypes: Option[List[String]],
      toStatus: Option[String]
  ): IO[GiteaError, Chunk[contract.NotificationThread]] =
    executor.send(GeneratedNotificationsRequests.notifyReadList(config, lastReadAt, all, statusTypes, toStatus))

  override def notifyReadThread(id: String, toStatus: Option[String]): IO[GiteaError, contract.NotificationThread] =
    executor.send(GeneratedNotificationsRequests.notifyReadThread(config, id, toStatus))

  override def notifyGetRepoList(
      owner: String,
      repo: String,
      all: Option[Boolean],
      statusTypes: Option[List[String]],
      subjectType: Option[List[contract.NotificationSubjectType]],
      since: Option[java.time.Instant],
      before: Option[java.time.Instant],
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.NotificationThread]] =
    executor.send(
      GeneratedNotificationsRequests.notifyGetRepoList(
        config,
        owner,
        repo,
        all,
        statusTypes,
        subjectType,
        since,
        before,
        page,
        limit
      )
    )

  override def notifyReadRepoList(
      owner: String,
      repo: String,
      all: Option[String],
      statusTypes: Option[List[String]],
      toStatus: Option[String],
      lastReadAt: Option[java.time.Instant]
  ): IO[GiteaError, Chunk[contract.NotificationThread]] =
    executor.send(
      GeneratedNotificationsRequests.notifyReadRepoList(config, owner, repo, all, statusTypes, toStatus, lastReadAt)
    )
