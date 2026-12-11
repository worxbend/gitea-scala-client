package io.worxbend.gitea4s.http

import java.time.Instant

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.model.contract
import sttp.model.StatusCode
import zio.Chunk
import zio.json.*

/** Request builders for the generated Notifications operations. Each method returns a lazy, immutable `GiteaRequest`
  * that sends nothing by itself; the client facades run it through the executor.
  */
object GeneratedNotificationsRequests:
  def notifyReadList(
      config: GiteaConfig,
      lastReadAt: Option[Instant] = None,
      all: Option[String] = None,
      statusTypes: Option[List[String]] = None,
      toStatus: Option[String] = None
  ): GiteaRequest[Chunk[contract.NotificationThread]] =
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
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.NotificationThread]](response, StatusCode(205))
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
      response => GiteaResponseMapper.decodeJsonAt[contract.NotificationThread](response, StatusCode(205))
    )

  def notifyGetRepoList(
      config: GiteaConfig,
      owner: String,
      repo: String,
      all: Option[Boolean] = None,
      statusTypes: Option[List[String]] = None,
      subjectType: Option[List[contract.NotificationSubjectType]] = None,
      since: Option[Instant] = None,
      before: Option[Instant] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.NotificationThread]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.notifyGetRepoList,
      List("repos", owner, repo, "notifications"),
      List.concat(
        List(all.map(value => ("all", value.toString))).flatten,
        statusTypes.toList.flatMap(_.map(value => ("status-types", value))),
        subjectType.toList.flatMap(_.map(value => ("subject-type", value.queryValue))),
        List(
          since.map(value => ("since", value.toString)),
          before.map(value => ("before", value.toString)),
          page.map(value => ("page", value.toString)),
          limit.map(value => ("limit", value.toString))
        ).flatten
      ),
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.NotificationThread]](response, StatusCode(200))
    )

  def notifyReadRepoList(
      config: GiteaConfig,
      owner: String,
      repo: String,
      all: Option[String] = None,
      statusTypes: Option[List[String]] = None,
      toStatus: Option[String] = None,
      lastReadAt: Option[Instant] = None
  ): GiteaRequest[Chunk[contract.NotificationThread]] =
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
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.NotificationThread]](response, StatusCode(205))
    )
