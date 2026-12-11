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
trait OrgsOperations:
  /** Get list of organizations. `GET /orgs`. */
  def orgGetAll(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, Chunk[contract.Organization]]
  /** Create an organization. `POST /orgs`. */
  def orgCreate(body: contract.CreateOrgOption): IO[GiteaError, contract.Organization]
  /** Delete an organization. `DELETE /orgs/{org}`. */
  def orgDelete(org: String): IO[GiteaError, Unit]
  /** Edit an organization. `PATCH /orgs/{org}`. */
  def orgEdit(org: String, body: contract.EditOrgOption): IO[GiteaError, contract.Organization]
  /** List an organization's activity feeds. `GET /orgs/{org}/activities/feeds`. */
  def orgListActivityFeeds(
      org: String,
      date: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Activity]]
  /** Update Avatar. `POST /orgs/{org}/avatar`. */
  def orgUpdateAvatar(org: String, body: contract.UpdateUserAvatarOption): IO[GiteaError, Unit]
  /** Delete Avatar. `DELETE /orgs/{org}/avatar`. */
  def orgDeleteAvatar(org: String): IO[GiteaError, Unit]
  /** List users blocked by the organization. `GET /orgs/{org}/blocks`. */
  def organizationListBlocks(
      org: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.User]]
  /** Check if a user is blocked by the organization. `GET /orgs/{org}/blocks/{username}`. */
  def organizationCheckUserBlock(org: String, username: String): IO[GiteaError, Unit]
  /** Block a user. `PUT /orgs/{org}/blocks/{username}`. */
  def organizationBlockUser(org: String, username: String, note: Option[String] = None): IO[GiteaError, Unit]
  /** Unblock a user. `DELETE /orgs/{org}/blocks/{username}`. */
  def organizationUnblockUser(org: String, username: String): IO[GiteaError, Unit]
  /** List an organization's webhooks. `GET /orgs/{org}/hooks`. */
  def orgListHooks(
      org: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Hook]]
  /** Create a hook. `POST /orgs/{org}/hooks`. */
  def orgCreateHook(org: String, body: contract.CreateHookOption): IO[GiteaError, contract.Hook]
  /** Get a hook. `GET /orgs/{org}/hooks/{id}`. */
  def orgGetHook(org: String, id: Long): IO[GiteaError, contract.Hook]
  /** Delete a hook. `DELETE /orgs/{org}/hooks/{id}`. */
  def orgDeleteHook(org: String, id: Long): IO[GiteaError, Unit]
  /** Update a hook. `PATCH /orgs/{org}/hooks/{id}`. */
  def orgEditHook(org: String, id: Long, body: contract.EditHookOption): IO[GiteaError, contract.Hook]
  /** List an organization's labels. `GET /orgs/{org}/labels`. */
  def orgListLabels(
      org: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Label]]
  /** Create a label for an organization. `POST /orgs/{org}/labels`. */
  def orgCreateLabel(org: String, body: contract.CreateLabelOption): IO[GiteaError, contract.Label]
  /** Get a single label. `GET /orgs/{org}/labels/{id}`. */
  def orgGetLabel(org: String, id: Long): IO[GiteaError, contract.Label]
  /** Delete a label. `DELETE /orgs/{org}/labels/{id}`. */
  def orgDeleteLabel(org: String, id: Long): IO[GiteaError, Unit]
  /** Update a label. `PATCH /orgs/{org}/labels/{id}`. */
  def orgEditLabel(org: String, id: Long, body: contract.EditLabelOption): IO[GiteaError, contract.Label]
  /** Check if a user is a member of an organization. `GET /orgs/{org}/members/{username}`. */
  def orgIsMember(org: String, username: String): IO[GiteaError, Unit]
  /** Remove a member from an organization. `DELETE /orgs/{org}/members/{username}`. */
  def orgDeleteMember(org: String, username: String): IO[GiteaError, Unit]
  /** Check if a user is a public member of an organization. `GET /orgs/{org}/public_members/{username}`. */
  def orgIsPublicMember(org: String, username: String): IO[GiteaError, Unit]
  /** Publicize a user's membership. `PUT /orgs/{org}/public_members/{username}`. */
  def orgPublicizeMember(org: String, username: String): IO[GiteaError, Unit]
  /** Conceal a user's membership. `DELETE /orgs/{org}/public_members/{username}`. */
  def orgConcealMember(org: String, username: String): IO[GiteaError, Unit]
  /** Rename an organization. `POST /orgs/{org}/rename`. */
  def renameOrg(org: String, body: contract.RenameOrgOption): IO[GiteaError, Unit]
  /** List an organization's teams. `GET /orgs/{org}/teams`. */
  def orgListTeams(
      org: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Team]]
  /** Create a team. `POST /orgs/{org}/teams`. */
  def orgCreateTeam(org: String, body: contract.CreateTeamOption): IO[GiteaError, contract.Team]
  /** Search for teams within an organization. `GET /orgs/{org}/teams/search`. */
  def teamSearch(
      org: String,
      q: Option[String] = None,
      includeDesc: Option[Boolean] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, contract.TeamSearchResult]
