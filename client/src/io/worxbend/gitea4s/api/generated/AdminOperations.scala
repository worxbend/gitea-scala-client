package io.worxbend.gitea4s.api.generated

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.IO

trait AdminOperations:
  /** List cron tasks. `GET /admin/cron`; fails with GiteaError on a non-success status. */
  def adminCronList(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Cron]]
  /** Run cron task. `POST /admin/cron/{task}`; fails with GiteaError on a non-success status. */
  def adminCronRun(task: String): IO[GiteaError, Unit]
  /** List all emails. `GET /admin/emails`; fails with GiteaError on a non-success status. */
  def adminGetAllEmails(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Email]]
  /** Search all emails. `GET /admin/emails/search`; fails with GiteaError on a non-success status. */
  def adminSearchEmails(q: Option[String] = None, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Email]]
  /** List system's webhooks. `GET /admin/hooks`; fails with GiteaError on a non-success status. */
  def adminListHooks(page: Option[Int] = None, limit: Option[Int] = None, `type`: Option[contract.AdminHookType] = None): IO[GiteaError, zio.Chunk[contract.Hook]]
  /** Create a hook. `POST /admin/hooks`; fails with GiteaError on a non-success status. */
  def adminCreateHook(body: contract.CreateHookOption): IO[GiteaError, contract.Hook]
  /** Get a hook. `GET /admin/hooks/{id}`; fails with GiteaError on a non-success status. */
  def adminGetHook(id: Long): IO[GiteaError, contract.Hook]
  /** Delete a hook. `DELETE /admin/hooks/{id}`; fails with GiteaError on a non-success status. */
  def adminDeleteHook(id: Long): IO[GiteaError, Unit]
  /** Update a hook. `PATCH /admin/hooks/{id}`; fails with GiteaError on a non-success status. */
  def adminEditHook(id: Long, body: contract.EditHookOption): IO[GiteaError, contract.Hook]
  /** List all organizations. `GET /admin/orgs`; fails with GiteaError on a non-success status. */
  def adminGetAllOrgs(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Organization]]
  /** List unadopted repositories. `GET /admin/unadopted`; fails with GiteaError on a non-success status. */
  def adminUnadoptedList(page: Option[Int] = None, limit: Option[Int] = None, pattern: Option[String] = None): IO[GiteaError, zio.Chunk[String]]
  /** Adopt unadopted files as a repository. `POST /admin/unadopted/{owner}/{repo}`; fails with GiteaError on a non-success status. */
  def adminAdoptRepository(owner: String, repo: String): IO[GiteaError, Unit]
  /** Delete unadopted files. `DELETE /admin/unadopted/{owner}/{repo}`; fails with GiteaError on a non-success status. */
  def adminDeleteUnadoptedRepository(owner: String, repo: String): IO[GiteaError, Unit]
  /** Search users according filter conditions. `GET /admin/users`; fails with GiteaError on a non-success status. */
  def adminSearchUsers(sourceId: Option[Long] = None, loginName: Option[String] = None, page: Option[Int] = None, limit: Option[Int] = None, sort: Option[String] = None, order: Option[String] = None, q: Option[String] = None, visibility: Option[String] = None, isActive: Option[Boolean] = None, isAdmin: Option[Boolean] = None, isRestricted: Option[Boolean] = None, is2faEnabled: Option[Boolean] = None, isProhibitLogin: Option[Boolean] = None): IO[GiteaError, zio.Chunk[contract.User]]
  /** Create a user. `POST /admin/users`; fails with GiteaError on a non-success status. */
  def adminCreateUser(body: contract.CreateUserOption): IO[GiteaError, contract.User]
  /** Delete a user. `DELETE /admin/users/{username}`; fails with GiteaError on a non-success status. */
  def adminDeleteUser(username: String, purge: Option[Boolean] = None): IO[GiteaError, Unit]
  /** Edit an existing user. `PATCH /admin/users/{username}`; fails with GiteaError on a non-success status. */
  def adminEditUser(username: String, body: contract.EditUserOption): IO[GiteaError, contract.User]
  /** List a user's badges. `GET /admin/users/{username}/badges`; fails with GiteaError on a non-success status. */
  def adminListUserBadges(username: String): IO[GiteaError, zio.Chunk[contract.Badge]]
  /** Add a badge to a user. `POST /admin/users/{username}/badges`; fails with GiteaError on a non-success status. */
  def adminAddUserBadges(username: String, body: contract.UserBadgeOption): IO[GiteaError, Unit]
  /** Remove a badge from a user. `DELETE /admin/users/{username}/badges`; fails with GiteaError on a non-success status. */
  def adminDeleteUserBadges(username: String, body: contract.UserBadgeOption): IO[GiteaError, Unit]
  /** Add a public key on behalf of a user. `POST /admin/users/{username}/keys`; fails with GiteaError on a non-success status. */
  def adminCreatePublicKey(username: String, body: contract.CreateKeyOption): IO[GiteaError, contract.PublicKey]
  /** Delete a user's public key. `DELETE /admin/users/{username}/keys/{id}`; fails with GiteaError on a non-success status. */
  def adminDeleteUserPublicKey(username: String, id: Long): IO[GiteaError, Unit]
  /** Create an organization. `POST /admin/users/{username}/orgs`; fails with GiteaError on a non-success status. */
  def adminCreateOrg(username: String, body: contract.CreateOrgOption): IO[GiteaError, contract.Organization]
  /** Rename a user. `POST /admin/users/{username}/rename`; fails with GiteaError on a non-success status. */
  def adminRenameUser(username: String, body: contract.RenameUserOption): IO[GiteaError, Unit]
  /** Create a repository on behalf of a user. `POST /admin/users/{username}/repos`; fails with GiteaError on a non-success status. */
  def adminCreateRepo(username: String, body: contract.CreateRepoOption): IO[GiteaError, contract.Repository]
