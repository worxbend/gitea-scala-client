package io.worxbend.gitea4s.api.generated

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

/** Generated Gitea Admin operations, served as `client.admin`.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a non-success status, on a
  * transport failure or timeout, and on a body that does not decode. A GET or HEAD that fails with a retryable error is
  * retried up to `GiteaConfig.maxRetries` times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set:
  * a transient transport failure, a 429, or a 500/502/503/504. Other methods are sent once. An idempotent write opts in
  * by taking its request from `GeneratedAdminRequests`, calling `copy(retryable = true)` and running it with
  * [[io.worxbend.gitea4s.http.GiteaRequestRunner]]: `GiteaRequestRunner.fromConfig(config, backend).send(...)`.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a `GiteaError`.
  *
  * Methods returning `Chunk` issue one request and return that single response; they do not follow further pages, even
  * when they take `page` and `limit`.
  *
  * Implement this trait for test doubles only; see the implementation policy in [[io.worxbend.gitea4s.GiteaClient]].
  */
trait AdminOperations:
  /** List cron tasks. `GET /admin/cron`.
    *
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def adminCronList(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, Chunk[contract.Cron]]

  /** Run cron task. `POST /admin/cron/{task}`.
    *
    * @param task task to run
    */
  def adminCronRun(task: String): IO[GiteaError, Unit]

  /** List all emails. `GET /admin/emails`.
    *
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def adminGetAllEmails(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, Chunk[contract.Email]]

  /** Search all emails. `GET /admin/emails/search`.
    *
    * @param q keyword
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def adminSearchEmails(
      q: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Email]]

  /** List system's webhooks. `GET /admin/hooks`.
    *
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    * @param type system, default or both kinds of webhooks. Allowed values: `system`, `default`, `all`.
    */
  def adminListHooks(
      page: Option[Int] = None,
      limit: Option[Int] = None,
      `type`: Option[contract.AdminHookType] = None
  ): IO[GiteaError, Chunk[contract.Hook]]

  /** Create a hook. `POST /admin/hooks`. */
  def adminCreateHook(body: contract.CreateHookOption): IO[GiteaError, contract.Hook]

  /** Get a hook. `GET /admin/hooks/{id}`.
    *
    * @param id id of the hook to get
    */
  def adminGetHook(id: Long): IO[GiteaError, contract.Hook]

  /** Delete a hook. `DELETE /admin/hooks/{id}`.
    *
    * @param id id of the hook to delete
    */
  def adminDeleteHook(id: Long): IO[GiteaError, Unit]

  /** Update a hook. `PATCH /admin/hooks/{id}`.
    *
    * @param id id of the hook to update
    */
  def adminEditHook(id: Long, body: contract.EditHookOption): IO[GiteaError, contract.Hook]

  /** List all organizations. `GET /admin/orgs`.
    *
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def adminGetAllOrgs(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, Chunk[contract.Organization]]

  /** List unadopted repositories. `GET /admin/unadopted`.
    *
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    * @param pattern pattern of repositories to search for
    */
  def adminUnadoptedList(
      page: Option[Int] = None,
      limit: Option[Int] = None,
      pattern: Option[String] = None
  ): IO[GiteaError, Chunk[String]]

  /** Adopt unadopted files as a repository. `POST /admin/unadopted/{owner}/{repo}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def adminAdoptRepository(owner: String, repo: String): IO[GiteaError, Unit]

  /** Delete unadopted files. `DELETE /admin/unadopted/{owner}/{repo}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def adminDeleteUnadoptedRepository(owner: String, repo: String): IO[GiteaError, Unit]

  /** Search users according filter conditions. `GET /admin/users`.
    *
    * @param sourceId ID of the user's login source to search for
    * @param loginName identifier of the user, provided by the external authenticator
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    * @param sort sort users by attribute. Supported values are "name", "created", "updated" and "id". Default is "name"
    * @param order sort order, either "asc" (ascending) or "desc" (descending). Default is "asc", ignored if "sort" is
    *   not specified.
    * @param q search term (username, full name, email)
    * @param visibility visibility filter. Supported values are "public", "limited" and "private".
    * @param isActive filter active users
    * @param isAdmin filter admin users
    * @param isRestricted filter restricted users
    * @param is2faEnabled filter 2FA enabled users
    * @param isProhibitLogin filter login prohibited users
    */
  def adminSearchUsers(
      sourceId: Option[Long] = None,
      loginName: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None,
      sort: Option[String] = None,
      order: Option[String] = None,
      q: Option[String] = None,
      visibility: Option[String] = None,
      isActive: Option[Boolean] = None,
      isAdmin: Option[Boolean] = None,
      isRestricted: Option[Boolean] = None,
      is2faEnabled: Option[Boolean] = None,
      isProhibitLogin: Option[Boolean] = None
  ): IO[GiteaError, Chunk[contract.User]]

  /** Create a user. `POST /admin/users`. */
  def adminCreateUser(body: contract.CreateUserOption): IO[GiteaError, contract.User]

  /** Delete a user. `DELETE /admin/users/{username}`.
    *
    * @param username username of the user to delete
    * @param purge purge the user from the system completely
    */
  def adminDeleteUser(username: String, purge: Option[Boolean] = None): IO[GiteaError, Unit]

  /** Edit an existing user. `PATCH /admin/users/{username}`.
    *
    * @param username username of the user whose data is to be edited
    */
  def adminEditUser(username: String, body: contract.EditUserOption): IO[GiteaError, contract.User]

  /** List a user's badges. `GET /admin/users/{username}/badges`.
    *
    * @param username username of the user whose badges are to be listed
    */
  def adminListUserBadges(username: String): IO[GiteaError, Chunk[contract.Badge]]

  /** Add a badge to a user. `POST /admin/users/{username}/badges`.
    *
    * @param username username of the user to whom a badge is to be added
    */
  def adminAddUserBadges(username: String, body: contract.UserBadgeOption): IO[GiteaError, Unit]

  /** Remove a badge from a user. `DELETE /admin/users/{username}/badges`.
    *
    * @param username username of the user whose badge is to be deleted
    */
  def adminDeleteUserBadges(username: String, body: contract.UserBadgeOption): IO[GiteaError, Unit]

  /** Add a public key on behalf of a user. `POST /admin/users/{username}/keys`.
    *
    * @param username username of the user who is to receive a public key
    */
  def adminCreatePublicKey(username: String, body: contract.CreateKeyOption): IO[GiteaError, contract.PublicKey]

  /** Delete a user's public key. `DELETE /admin/users/{username}/keys/{id}`.
    *
    * @param username username of the user whose public key is to be deleted
    * @param id id of the key to delete
    */
  def adminDeleteUserPublicKey(username: String, id: Long): IO[GiteaError, Unit]

  /** Create an organization. `POST /admin/users/{username}/orgs`.
    *
    * @param username username of the user who will own the created organization
    */
  def adminCreateOrg(username: String, body: contract.CreateOrgOption): IO[GiteaError, contract.Organization]

  /** Rename a user. `POST /admin/users/{username}/rename`.
    *
    * @param username current username of the user
    */
  def adminRenameUser(username: String, body: contract.RenameUserOption): IO[GiteaError, Unit]

  /** Create a repository on behalf of a user. `POST /admin/users/{username}/repos`.
    *
    * @param username username of the user who will own the created repository
    */
  def adminCreateRepo(username: String, body: contract.CreateRepoOption): IO[GiteaError, contract.Repository]
