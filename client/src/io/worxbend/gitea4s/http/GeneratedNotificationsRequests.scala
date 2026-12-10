package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.{Accept, GiteaConfig}
import io.worxbend.gitea4s.model.contract
import sttp.model.{MediaType, StatusCode}
import zio.json.*

object GeneratedNotificationsRequests:
  def notifyReadList(
      config: GiteaConfig,
      lastReadAt: Option[java.time.Instant] = None,
      all: Option[String] = None,
      statusTypes: Option[List[String]] = None,
      toStatus: Option[String] = None
  ): GiteaRequest[zio.Chunk[contract.NotificationThread]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.notifyReadList,
      List("notifications"),
      List.concat(
        List(lastReadAt.map(value => ("last_read_at", value.toString)), all.map(value => ("all", value))).flatten,
        statusTypes.toList.flatMap(_.map(value => ("status-types", value))),
        List(toStatus.map(value => ("to-status", value))).flatten
      ),
      None,
      response => GiteaResponseMapper.decodeJsonAt[zio.Chunk[contract.NotificationThread]](response, StatusCode(205)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def notifyReadThread(
      config: GiteaConfig,
      id: String,
      toStatus: Option[String] = None
  ): GiteaRequest[contract.NotificationThread] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.notifyReadThread,
      List("notifications", "threads", id),
      List(toStatus.map(value => ("to-status", value))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.NotificationThread](response, StatusCode(205)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def notifyGetRepoList(
      config: GiteaConfig,
      owner: String,
      repo: String,
      all: Option[Boolean] = None,
      statusTypes: Option[List[String]] = None,
      subjectType: Option[List[contract.NotificationSubjectType]] = None,
      since: Option[java.time.Instant] = None,
      before: Option[java.time.Instant] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[zio.Chunk[contract.NotificationThread]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.notifyGetRepoList,
      List("repos", owner, repo, "notifications"),
      List.concat(
        List(all.map(value => ("all", value.toString))).flatten,
        statusTypes.toList.flatMap(_.map(value => ("status-types", value))),
        subjectType.toList.flatMap(_.map(value => ("subject-type", value.value))),
        List(
          since.map(value => ("since", value.toString)),
          before.map(value => ("before", value.toString)),
          page.map(value => ("page", value.toString)),
          limit.map(value => ("limit", value.toString))
        ).flatten
      ),
      None,
      response => GiteaResponseMapper.decodeJsonAt[zio.Chunk[contract.NotificationThread]](response, StatusCode(200)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def notifyReadRepoList(
      config: GiteaConfig,
      owner: String,
      repo: String,
      all: Option[String] = None,
      statusTypes: Option[List[String]] = None,
      toStatus: Option[String] = None,
      lastReadAt: Option[java.time.Instant] = None
  ): GiteaRequest[zio.Chunk[contract.NotificationThread]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.notifyReadRepoList,
      List("repos", owner, repo, "notifications"),
      List.concat(
        List(all.map(value => ("all", value))).flatten,
        statusTypes.toList.flatMap(_.map(value => ("status-types", value))),
        List(
          toStatus.map(value => ("to-status", value)),
          lastReadAt.map(value => ("last_read_at", value.toString))
        ).flatten
      ),
      None,
      response => GiteaResponseMapper.decodeJsonAt[zio.Chunk[contract.NotificationThread]](response, StatusCode(205)),
      MediaType.ApplicationJson,
      Accept.Json
    )
