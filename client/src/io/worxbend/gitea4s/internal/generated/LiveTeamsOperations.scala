package io.worxbend.gitea4s.internal.generated

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.api.generated.TeamsOperations
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.GeneratedTeamsRequests
import io.worxbend.gitea4s.internal.GiteaRequestExecutor
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

private[gitea4s] trait LiveTeamsOperations extends TeamsOperations:
  protected def config: GiteaConfig
  protected def executor: GiteaRequestExecutor

  override def orgGetTeam(id: Long): IO[GiteaError, contract.Team] =
    executor.send(GeneratedTeamsRequests.orgGetTeam(config, id = id))

  override def orgDeleteTeam(id: Long): IO[GiteaError, Unit] =
    executor.send(GeneratedTeamsRequests.orgDeleteTeam(config, id = id))

  override def orgEditTeam(id: Int, body: contract.EditTeamOption): IO[GiteaError, contract.Team] =
    executor.send(GeneratedTeamsRequests.orgEditTeam(config, id = id, body = body))

  override def orgListTeamActivityFeeds(
      id: Long,
      date: Option[String],
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.Activity]] =
    executor.send(
      GeneratedTeamsRequests.orgListTeamActivityFeeds(config, id = id, date = date, page = page, limit = limit)
    )

  override def orgListTeamMembers(
      id: Long,
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.User]] =
    executor.send(GeneratedTeamsRequests.orgListTeamMembers(config, id = id, page = page, limit = limit))

  override def orgListTeamMember(id: Long, username: String): IO[GiteaError, contract.User] =
    executor.send(GeneratedTeamsRequests.orgListTeamMember(config, id = id, username = username))

  override def orgAddTeamMember(id: Long, username: String): IO[GiteaError, Unit] =
    executor.send(GeneratedTeamsRequests.orgAddTeamMember(config, id = id, username = username))

  override def orgRemoveTeamMember(id: Long, username: String): IO[GiteaError, Unit] =
    executor.send(GeneratedTeamsRequests.orgRemoveTeamMember(config, id = id, username = username))

  override def orgListTeamRepos(
      id: Long,
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.Repository]] =
    executor.send(GeneratedTeamsRequests.orgListTeamRepos(config, id = id, page = page, limit = limit))

  override def orgListTeamRepo(id: Long, org: String, repo: String): IO[GiteaError, contract.Repository] =
    executor.send(GeneratedTeamsRequests.orgListTeamRepo(config, id = id, org = org, repo = repo))

  override def orgAddTeamRepository(id: Long, org: String, repo: String): IO[GiteaError, Unit] =
    executor.send(GeneratedTeamsRequests.orgAddTeamRepository(config, id = id, org = org, repo = repo))

  override def orgRemoveTeamRepository(id: Long, org: String, repo: String): IO[GiteaError, Unit] =
    executor.send(GeneratedTeamsRequests.orgRemoveTeamRepository(config, id = id, org = org, repo = repo))
