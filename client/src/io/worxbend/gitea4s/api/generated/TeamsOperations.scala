package io.worxbend.gitea4s.api.generated

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.IO

trait TeamsOperations:
  /** Get a team. `GET /teams/{id}`; fails with GiteaError on a non-success status. */
  def orgGetTeam(id: Long): IO[GiteaError, contract.Team]
  /** Delete a team. `DELETE /teams/{id}`; fails with GiteaError on a non-success status. */
  def orgDeleteTeam(id: Long): IO[GiteaError, Unit]
  /** Edit a team. `PATCH /teams/{id}`; fails with GiteaError on a non-success status. */
  def orgEditTeam(id: Int, body: contract.EditTeamOption): IO[GiteaError, contract.Team]
  /** List a team's activity feeds. `GET /teams/{id}/activities/feeds`; fails with GiteaError on a non-success status. */
  def orgListTeamActivityFeeds(id: Long, date: Option[String] = None, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Activity]]
  /** List a team's members. `GET /teams/{id}/members`; fails with GiteaError on a non-success status. */
  def orgListTeamMembers(id: Long, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.User]]
  /** List a particular member of team. `GET /teams/{id}/members/{username}`; fails with GiteaError on a non-success status. */
  def orgListTeamMember(id: Long, username: String): IO[GiteaError, contract.User]
  /** Add a team member. `PUT /teams/{id}/members/{username}`; fails with GiteaError on a non-success status. */
  def orgAddTeamMember(id: Long, username: String): IO[GiteaError, Unit]
  /** Remove a team member. `DELETE /teams/{id}/members/{username}`; fails with GiteaError on a non-success status. */
  def orgRemoveTeamMember(id: Long, username: String): IO[GiteaError, Unit]
  /** List a team's repos. `GET /teams/{id}/repos`; fails with GiteaError on a non-success status. */
  def orgListTeamRepos(id: Long, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Repository]]
  /** List a particular repo of team. `GET /teams/{id}/repos/{org}/{repo}`; fails with GiteaError on a non-success status. */
  def orgListTeamRepo(id: Long, org: String, repo: String): IO[GiteaError, contract.Repository]
  /** Add a repository to a team. `PUT /teams/{id}/repos/{org}/{repo}`; fails with GiteaError on a non-success status. */
  def orgAddTeamRepository(id: Long, org: String, repo: String): IO[GiteaError, Unit]
  /** Remove a repository from a team. `DELETE /teams/{id}/repos/{org}/{repo}`; fails with GiteaError on a non-success status. */
  def orgRemoveTeamRepository(id: Long, org: String, repo: String): IO[GiteaError, Unit]
