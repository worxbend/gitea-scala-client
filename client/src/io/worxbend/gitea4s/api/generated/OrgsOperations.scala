package io.worxbend.gitea4s.api.generated

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

/** Generated Gitea Orgs operations, also reached through `client.orgs`, whose `OrgsApi` extends this trait.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a non-success status, on a
  * transport failure or timeout, and on a body that does not decode. A GET or HEAD that fails with a retryable error is
  * retried up to `GiteaConfig.maxRetries` times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set:
  * a transient transport failure, a 429, or a 500/502/503/504. Other methods are sent once. An idempotent write opts in
  * by taking its request from `GeneratedOrgsRequests`, calling `copy(retryable = true)` and running it with
  * [[io.worxbend.gitea4s.http.GiteaRequestRunner]]: `GiteaRequestRunner.fromConfig(config, backend).send(...)`.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a `GiteaError`.
  *
  * Methods returning `Chunk` issue one request and return that single response; they do not follow further pages, even
  * when they take `page` and `limit`.
  *
  * Implement this trait for test doubles only; see the implementation policy in [[io.worxbend.gitea4s.GiteaClient]].
  */
trait OrgsOperations:
  /** Get list of organizations. `GET /orgs`.
    *
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def orgGetAll(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, Chunk[contract.Organization]]

  /** Create an organization. `POST /orgs`. */
  def orgCreate(body: contract.CreateOrgOption): IO[GiteaError, contract.Organization]

  /** Delete an organization. `DELETE /orgs/{org}`.
    *
    * @param org organization that is to be deleted
    */
  def orgDelete(org: String): IO[GiteaError, Unit]

  /** Edit an organization. `PATCH /orgs/{org}`.
    *
    * @param org name of the organization to edit
    */
  def orgEdit(org: String, body: contract.EditOrgOption): IO[GiteaError, contract.Organization]

  /** List an organization's activity feeds. `GET /orgs/{org}/activities/feeds`.
    *
    * @param org name of the org
    * @param date the date of the activities to be found
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def orgListActivityFeeds(
      org: String,
      date: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Activity]]

  /** Update Avatar. `POST /orgs/{org}/avatar`.
    *
    * @param org name of the organization
    */
  def orgUpdateAvatar(org: String, body: contract.UpdateUserAvatarOption): IO[GiteaError, Unit]

  /** Delete Avatar. `DELETE /orgs/{org}/avatar`.
    *
    * @param org name of the organization
    */
  def orgDeleteAvatar(org: String): IO[GiteaError, Unit]

  /** List users blocked by the organization. `GET /orgs/{org}/blocks`.
    *
    * @param org name of the organization
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def organizationListBlocks(
      org: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.User]]

  /** Check if a user is blocked by the organization. `GET /orgs/{org}/blocks/{username}`. Succeeds with `()` on 204 and
    * fails with `GiteaError.NotFound` on 404.
    *
    * @param org name of the organization
    * @param username username of the user to check
    */
  def organizationCheckUserBlock(org: String, username: String): IO[GiteaError, Unit]

  /** Block a user. `PUT /orgs/{org}/blocks/{username}`.
    *
    * @param org name of the organization
    * @param username username of the user to block
    * @param note optional note for the block
    */
  def organizationBlockUser(org: String, username: String, note: Option[String] = None): IO[GiteaError, Unit]

  /** Unblock a user. `DELETE /orgs/{org}/blocks/{username}`.
    *
    * @param org name of the organization
    * @param username username of the user to unblock
    */
  def organizationUnblockUser(org: String, username: String): IO[GiteaError, Unit]

  /** List an organization's webhooks. `GET /orgs/{org}/hooks`.
    *
    * @param org name of the organization
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def orgListHooks(
      org: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Hook]]

  /** Create a hook. `POST /orgs/{org}/hooks`.
    *
    * @param org name of the organization
    */
  def orgCreateHook(org: String, body: contract.CreateHookOption): IO[GiteaError, contract.Hook]

  /** Get a hook. `GET /orgs/{org}/hooks/{id}`.
    *
    * @param org name of the organization
    * @param id id of the hook to get
    */
  def orgGetHook(org: String, id: Long): IO[GiteaError, contract.Hook]

  /** Delete a hook. `DELETE /orgs/{org}/hooks/{id}`.
    *
    * @param org name of the organization
    * @param id id of the hook to delete
    */
  def orgDeleteHook(org: String, id: Long): IO[GiteaError, Unit]

  /** Update a hook. `PATCH /orgs/{org}/hooks/{id}`.
    *
    * @param org name of the organization
    * @param id id of the hook to update
    */
  def orgEditHook(org: String, id: Long, body: contract.EditHookOption): IO[GiteaError, contract.Hook]

  /** List an organization's labels. `GET /orgs/{org}/labels`.
    *
    * @param org name of the organization
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def orgListLabels(
      org: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Label]]

  /** Create a label for an organization. `POST /orgs/{org}/labels`.
    *
    * @param org name of the organization
    */
  def orgCreateLabel(org: String, body: contract.CreateLabelOption): IO[GiteaError, contract.Label]

  /** Get a single label. `GET /orgs/{org}/labels/{id}`.
    *
    * @param org name of the organization
    * @param id id of the label to get
    */
  def orgGetLabel(org: String, id: Long): IO[GiteaError, contract.Label]

  /** Delete a label. `DELETE /orgs/{org}/labels/{id}`.
    *
    * @param org name of the organization
    * @param id id of the label to delete
    */
  def orgDeleteLabel(org: String, id: Long): IO[GiteaError, Unit]

  /** Update a label. `PATCH /orgs/{org}/labels/{id}`.
    *
    * @param org name of the organization
    * @param id id of the label to edit
    */
  def orgEditLabel(org: String, id: Long, body: contract.EditLabelOption): IO[GiteaError, contract.Label]

  /** Check if a user is a member of an organization. `GET /orgs/{org}/members/{username}`. Succeeds with `()` on 204
    * and fails with `GiteaError.NotFound` on 404. A 303 redirects to public membership (or fails with
    * `GiteaError.ServerError` carrying status 303 when `GiteaConfig.otp` is set).
    *
    * @param org name of the organization
    * @param username username of the user to check for an organization membership
    */
  def orgIsMember(org: String, username: String): IO[GiteaError, Unit]

  /** Remove a member from an organization. `DELETE /orgs/{org}/members/{username}`.
    *
    * @param org name of the organization
    * @param username username of the user to remove from the organization
    */
  def orgDeleteMember(org: String, username: String): IO[GiteaError, Unit]

  /** Check if a user is a public member of an organization. `GET /orgs/{org}/public_members/{username}`. Succeeds with
    * `()` on 204 and fails with `GiteaError.NotFound` on 404.
    *
    * @param org name of the organization
    * @param username username of the user to check for a public organization membership
    */
  def orgIsPublicMember(org: String, username: String): IO[GiteaError, Unit]

  /** Publicize a user's membership. `PUT /orgs/{org}/public_members/{username}`.
    *
    * @param org name of the organization
    * @param username username of the user whose membership is to be publicized
    */
  def orgPublicizeMember(org: String, username: String): IO[GiteaError, Unit]

  /** Conceal a user's membership. `DELETE /orgs/{org}/public_members/{username}`.
    *
    * @param org name of the organization
    * @param username username of the user whose membership is to be concealed
    */
  def orgConcealMember(org: String, username: String): IO[GiteaError, Unit]

  /** Rename an organization. `POST /orgs/{org}/rename`.
    *
    * @param org existing org name
    */
  def renameOrg(org: String, body: contract.RenameOrgOption): IO[GiteaError, Unit]

  /** List an organization's teams. `GET /orgs/{org}/teams`.
    *
    * @param org name of the organization
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def orgListTeams(
      org: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Team]]

  /** Create a team. `POST /orgs/{org}/teams`.
    *
    * @param org name of the organization
    */
  def orgCreateTeam(org: String, body: contract.CreateTeamOption): IO[GiteaError, contract.Team]

  /** Search for teams within an organization. `GET /orgs/{org}/teams/search`.
    *
    * @param org name of the organization
    * @param q keywords to search
    * @param includeDesc include search within team description (defaults to true)
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def teamSearch(
      org: String,
      q: Option[String] = None,
      includeDesc: Option[Boolean] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, contract.TeamSearchResult]
