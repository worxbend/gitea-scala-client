package io.worxbend.gitea4s.api.generated

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

/** Generated Gitea Teams operations, served as `client.teams`.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a non-success status, on a
  * transport failure or timeout, and on a body that does not decode. A GET or HEAD that fails with a retryable error is
  * retried up to `GiteaConfig.maxRetries` times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set:
  * a transient transport failure, a 429, or a 500/502/503/504. Other methods are sent once. An idempotent write opts in
  * by taking its request from `GeneratedTeamsRequests`, calling `copy(retryable = true)` and running it with
  * [[io.worxbend.gitea4s.http.GiteaRequestRunner]]: `GiteaRequestRunner.fromConfig(config, backend).send(...)`.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a `GiteaError`.
  *
  * Methods returning `Chunk` issue one request and return that single response; they do not follow further pages, even
  * when they take `page` and `limit`.
  *
  * Implement this trait for test doubles only; see the implementation policy in [[io.worxbend.gitea4s.GiteaClient]].
  */
trait TeamsOperations:
  /** Get a team. `GET /teams/{id}`.
    *
    * @param id id of the team to get
    */
  def orgGetTeam(id: Long): IO[GiteaError, contract.Team]

  /** Delete a team. `DELETE /teams/{id}`.
    *
    * @param id id of the team to delete
    */
  def orgDeleteTeam(id: Long): IO[GiteaError, Unit]

  /** Edit a team. `PATCH /teams/{id}`.
    *
    * @param id id of the team to edit
    */
  def orgEditTeam(id: Int, body: contract.EditTeamOption): IO[GiteaError, contract.Team]

  /** List a team's activity feeds. `GET /teams/{id}/activities/feeds`.
    *
    * @param id id of the team
    * @param date the date of the activities to be found
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def orgListTeamActivityFeeds(
      id: Long,
      date: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Activity]]

  /** List a team's members. `GET /teams/{id}/members`.
    *
    * @param id id of the team
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def orgListTeamMembers(
      id: Long,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.User]]

  /** List a particular member of team. `GET /teams/{id}/members/{username}`.
    *
    * @param id id of the team
    * @param username username of the user whose data is to be listed
    */
  def orgListTeamMember(id: Long, username: String): IO[GiteaError, contract.User]

  /** Add a team member. `PUT /teams/{id}/members/{username}`.
    *
    * @param id id of the team
    * @param username username of the user to add to a team
    */
  def orgAddTeamMember(id: Long, username: String): IO[GiteaError, Unit]

  /** Remove a team member. `DELETE /teams/{id}/members/{username}`.
    *
    * @param id id of the team
    * @param username username of the user to remove from a team
    */
  def orgRemoveTeamMember(id: Long, username: String): IO[GiteaError, Unit]

  /** List a team's repos. `GET /teams/{id}/repos`.
    *
    * @param id id of the team
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def orgListTeamRepos(
      id: Long,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Repository]]

  /** List a particular repo of team. `GET /teams/{id}/repos/{org}/{repo}`.
    *
    * @param id id of the team
    * @param org organization that owns the repo to list
    * @param repo name of the repo to list
    */
  def orgListTeamRepo(id: Long, org: String, repo: String): IO[GiteaError, contract.Repository]

  /** Add a repository to a team. `PUT /teams/{id}/repos/{org}/{repo}`.
    *
    * @param id id of the team
    * @param org organization that owns the repo to add
    * @param repo name of the repo to add
    */
  def orgAddTeamRepository(id: Long, org: String, repo: String): IO[GiteaError, Unit]

  /** Remove a repository from a team. `DELETE /teams/{id}/repos/{org}/{repo}`.
    *
    * @param id id of the team
    * @param org organization that owns the repo to remove
    * @param repo name of the repo to remove
    */
  def orgRemoveTeamRepository(id: Long, org: String, repo: String): IO[GiteaError, Unit]
