package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.model.contract
import sttp.model.StatusCode
import zio.Chunk
import zio.json.*

/** Request builders for the generated Teams operations. Each method returns a lazy, immutable `GiteaRequest` that sends
  * nothing by itself; the client facades run it through the executor.
  */
object GeneratedTeamsRequests:
  def orgGetTeam(config: GiteaConfig, id: Long): GiteaRequest[contract.Team] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgGetTeam,
      List("teams", id.toString),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.Team](response, StatusCode(200))
    )

  def orgDeleteTeam(config: GiteaConfig, id: Long): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgDeleteTeam,
      List("teams", id.toString),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def orgEditTeam(config: GiteaConfig, id: Int, body: contract.EditTeamOption): GiteaRequest[contract.Team] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgEditTeam,
      List("teams", id.toString),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Team](response, StatusCode(200))
    )

  def orgListTeamActivityFeeds(
      config: GiteaConfig,
      id: Long,
      date: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.Activity]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgListTeamActivityFeeds,
      List("teams", id.toString, "activities", "feeds"),
      List(
        date.map(value => ("date", value)),
        page.map(value => ("page", value.toString)),
        limit.map(value => ("limit", value.toString))
      ).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Activity]](response, StatusCode(200))
    )

  def orgListTeamMembers(
      config: GiteaConfig,
      id: Long,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.User]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgListTeamMembers,
      List("teams", id.toString, "members"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.User]](response, StatusCode(200))
    )

  def orgListTeamMember(config: GiteaConfig, id: Long, username: String): GiteaRequest[contract.User] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgListTeamMember,
      List("teams", id.toString, "members", username),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.User](response, StatusCode(200))
    )

  def orgAddTeamMember(config: GiteaConfig, id: Long, username: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgAddTeamMember,
      List("teams", id.toString, "members", username),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def orgRemoveTeamMember(config: GiteaConfig, id: Long, username: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgRemoveTeamMember,
      List("teams", id.toString, "members", username),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def orgListTeamRepos(
      config: GiteaConfig,
      id: Long,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.Repository]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgListTeamRepos,
      List("teams", id.toString, "repos"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Repository]](response, StatusCode(200))
    )

  def orgListTeamRepo(config: GiteaConfig, id: Long, org: String, repo: String): GiteaRequest[contract.Repository] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgListTeamRepo,
      List("teams", id.toString, "repos", org, repo),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.Repository](response, StatusCode(200))
    )

  def orgAddTeamRepository(config: GiteaConfig, id: Long, org: String, repo: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgAddTeamRepository,
      List("teams", id.toString, "repos", org, repo),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def orgRemoveTeamRepository(config: GiteaConfig, id: Long, org: String, repo: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgRemoveTeamRepository,
      List("teams", id.toString, "repos", org, repo),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )
