package io.worxbend.gitea4s.api.generated

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

/** Generated Gitea operations.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a
  * non-success status, on a transport failure or timeout, and on a body that does not decode.
  * A GET or HEAD that fails with a retryable error is retried up to `GiteaConfig.maxRetries`
  * times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set: a transient
  * transport failure, a 429, or a 500/502/503/504. Other methods are sent once. An idempotent
  * write opts in by taking its request from the matching `Generated*Requests` builder, calling
  * `copy(retryable = true)` and running it with `GiteaRequestExecutor.send`.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a
  * `GiteaError`.
  *
  * Methods returning `Chunk` issue one request and return that single response; they do not
  * follow further pages, even when they take `page` and `limit`.
  */
trait TeamsOperations:
  /** Get a team. `GET /teams/{id}`. */
  def orgGetTeam(id: Long): IO[GiteaError, contract.Team]
  /** Delete a team. `DELETE /teams/{id}`. */
  def orgDeleteTeam(id: Long): IO[GiteaError, Unit]
  /** Edit a team. `PATCH /teams/{id}`. */
  def orgEditTeam(id: Int, body: contract.EditTeamOption): IO[GiteaError, contract.Team]
  /** List a team's activity feeds. `GET /teams/{id}/activities/feeds`. */
  def orgListTeamActivityFeeds(
      id: Long,
      date: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Activity]]
  /** List a team's members. `GET /teams/{id}/members`. */
  def orgListTeamMembers(
      id: Long,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.User]]
  /** List a particular member of team. `GET /teams/{id}/members/{username}`. */
  def orgListTeamMember(id: Long, username: String): IO[GiteaError, contract.User]
  /** Add a team member. `PUT /teams/{id}/members/{username}`. */
  def orgAddTeamMember(id: Long, username: String): IO[GiteaError, Unit]
  /** Remove a team member. `DELETE /teams/{id}/members/{username}`. */
  def orgRemoveTeamMember(id: Long, username: String): IO[GiteaError, Unit]
  /** List a team's repos. `GET /teams/{id}/repos`. */
  def orgListTeamRepos(
      id: Long,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Repository]]
  /** List a particular repo of team. `GET /teams/{id}/repos/{org}/{repo}`. */
  def orgListTeamRepo(id: Long, org: String, repo: String): IO[GiteaError, contract.Repository]
  /** Add a repository to a team. `PUT /teams/{id}/repos/{org}/{repo}`. */
  def orgAddTeamRepository(id: Long, org: String, repo: String): IO[GiteaError, Unit]
  /** Remove a repository from a team. `DELETE /teams/{id}/repos/{org}/{repo}`. */
  def orgRemoveTeamRepository(id: Long, org: String, repo: String): IO[GiteaError, Unit]
