package io.worxbend.gitea4s.api.generated

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.IO

trait OrgsOperations:
  /** Get list of organizations. `GET /orgs`; fails with GiteaError on a non-success status. */
  def orgGetAll(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Organization]]
  /** Create an organization. `POST /orgs`; fails with GiteaError on a non-success status. */
  def orgCreate(body: contract.CreateOrgOption): IO[GiteaError, contract.Organization]
  /** Delete an organization. `DELETE /orgs/{org}`; fails with GiteaError on a non-success status. */
  def orgDelete(org: String): IO[GiteaError, Unit]
  /** Edit an organization. `PATCH /orgs/{org}`; fails with GiteaError on a non-success status. */
  def orgEdit(org: String, body: contract.EditOrgOption): IO[GiteaError, contract.Organization]
  /** List an organization's activity feeds. `GET /orgs/{org}/activities/feeds`; fails with GiteaError on a non-success status. */
  def orgListActivityFeeds(org: String, date: Option[String] = None, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Activity]]
  /** Update Avatar. `POST /orgs/{org}/avatar`; fails with GiteaError on a non-success status. */
  def orgUpdateAvatar(org: String, body: contract.UpdateUserAvatarOption): IO[GiteaError, Unit]
  /** Delete Avatar. `DELETE /orgs/{org}/avatar`; fails with GiteaError on a non-success status. */
  def orgDeleteAvatar(org: String): IO[GiteaError, Unit]
  /** List users blocked by the organization. `GET /orgs/{org}/blocks`; fails with GiteaError on a non-success status. */
  def organizationListBlocks(org: String, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.User]]
  /** Check if a user is blocked by the organization. `GET /orgs/{org}/blocks/{username}`; fails with GiteaError on a non-success status. */
  def organizationCheckUserBlock(org: String, username: String): IO[GiteaError, Unit]
  /** Block a user. `PUT /orgs/{org}/blocks/{username}`; fails with GiteaError on a non-success status. */
  def organizationBlockUser(org: String, username: String, note: Option[String] = None): IO[GiteaError, Unit]
  /** Unblock a user. `DELETE /orgs/{org}/blocks/{username}`; fails with GiteaError on a non-success status. */
  def organizationUnblockUser(org: String, username: String): IO[GiteaError, Unit]
  /** List an organization's webhooks. `GET /orgs/{org}/hooks`; fails with GiteaError on a non-success status. */
  def orgListHooks(org: String, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Hook]]
  /** Create a hook. `POST /orgs/{org}/hooks`; fails with GiteaError on a non-success status. */
  def orgCreateHook(org: String, body: contract.CreateHookOption): IO[GiteaError, contract.Hook]
  /** Get a hook. `GET /orgs/{org}/hooks/{id}`; fails with GiteaError on a non-success status. */
  def orgGetHook(org: String, id: Long): IO[GiteaError, contract.Hook]
  /** Delete a hook. `DELETE /orgs/{org}/hooks/{id}`; fails with GiteaError on a non-success status. */
  def orgDeleteHook(org: String, id: Long): IO[GiteaError, Unit]
  /** Update a hook. `PATCH /orgs/{org}/hooks/{id}`; fails with GiteaError on a non-success status. */
  def orgEditHook(org: String, id: Long, body: contract.EditHookOption): IO[GiteaError, contract.Hook]
  /** List an organization's labels. `GET /orgs/{org}/labels`; fails with GiteaError on a non-success status. */
  def orgListLabels(org: String, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Label]]
  /** Create a label for an organization. `POST /orgs/{org}/labels`; fails with GiteaError on a non-success status. */
  def orgCreateLabel(org: String, body: contract.CreateLabelOption): IO[GiteaError, contract.Label]
  /** Get a single label. `GET /orgs/{org}/labels/{id}`; fails with GiteaError on a non-success status. */
  def orgGetLabel(org: String, id: Long): IO[GiteaError, contract.Label]
  /** Delete a label. `DELETE /orgs/{org}/labels/{id}`; fails with GiteaError on a non-success status. */
  def orgDeleteLabel(org: String, id: Long): IO[GiteaError, Unit]
  /** Update a label. `PATCH /orgs/{org}/labels/{id}`; fails with GiteaError on a non-success status. */
  def orgEditLabel(org: String, id: Long, body: contract.EditLabelOption): IO[GiteaError, contract.Label]
  /** Check if a user is a member of an organization. `GET /orgs/{org}/members/{username}`; fails with GiteaError on a non-success status. */
  def orgIsMember(org: String, username: String): IO[GiteaError, Unit]
  /** Remove a member from an organization. `DELETE /orgs/{org}/members/{username}`; fails with GiteaError on a non-success status. */
  def orgDeleteMember(org: String, username: String): IO[GiteaError, Unit]
  /** Check if a user is a public member of an organization. `GET /orgs/{org}/public_members/{username}`; fails with GiteaError on a non-success status. */
  def orgIsPublicMember(org: String, username: String): IO[GiteaError, Unit]
  /** Publicize a user's membership. `PUT /orgs/{org}/public_members/{username}`; fails with GiteaError on a non-success status. */
  def orgPublicizeMember(org: String, username: String): IO[GiteaError, Unit]
  /** Conceal a user's membership. `DELETE /orgs/{org}/public_members/{username}`; fails with GiteaError on a non-success status. */
  def orgConcealMember(org: String, username: String): IO[GiteaError, Unit]
  /** Rename an organization. `POST /orgs/{org}/rename`; fails with GiteaError on a non-success status. */
  def renameOrg(org: String, body: contract.RenameOrgOption): IO[GiteaError, Unit]
  /** List an organization's teams. `GET /orgs/{org}/teams`; fails with GiteaError on a non-success status. */
  def orgListTeams(org: String, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Team]]
  /** Create a team. `POST /orgs/{org}/teams`; fails with GiteaError on a non-success status. */
  def orgCreateTeam(org: String, body: contract.CreateTeamOption): IO[GiteaError, contract.Team]
  /** Search for teams within an organization. `GET /orgs/{org}/teams/search`; fails with GiteaError on a non-success status. */
  def teamSearch(org: String, q: Option[String] = None, includeDesc: Option[Boolean] = None, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, contract.TeamSearchResult]
