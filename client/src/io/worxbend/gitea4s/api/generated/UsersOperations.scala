package io.worxbend.gitea4s.api.generated

import java.time.Instant

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

/** Generated Gitea Users operations, also reached through `client.users`, whose `UsersApi` extends this trait.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a non-success status, on a
  * transport failure or timeout, and on a body that does not decode. A GET or HEAD that fails with a retryable error is
  * retried up to `GiteaConfig.maxRetries` times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set:
  * a transient transport failure, a 429, or a 500/502/503/504. Other methods are sent once. An idempotent write opts in
  * by taking its request from `GeneratedUsersRequests`, calling `copy(retryable = true)` and running it with
  * [[io.worxbend.gitea4s.http.GiteaRequestRunner]]: `GiteaRequestRunner.fromConfig(config, backend).send(...)`.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a `GiteaError`.
  *
  * Methods returning `Chunk` issue one request and return that single response; they do not follow further pages, even
  * when they take `page` and `limit`.
  *
  * Implement this trait for test doubles only; see the implementation policy in [[io.worxbend.gitea4s.GiteaClient]].
  */
trait UsersOperations:
  /** List the authenticated user's oauth2 applications. `GET /user/applications/oauth2`.
    *
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def userGetOauth2Application(
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.OAuth2Application]]

  /** creates a new OAuth2 application. `POST /user/applications/oauth2`. */
  def userCreateOAuth2Application(
      body: contract.CreateOAuth2ApplicationOptions
  ): IO[GiteaError, contract.OAuth2Application]

  /** get an OAuth2 Application. `GET /user/applications/oauth2/{id}`.
    *
    * @param id Application ID to be found
    */
  def userGetOAuth2Application(id: Long): IO[GiteaError, contract.OAuth2Application]

  /** delete an OAuth2 Application. `DELETE /user/applications/oauth2/{id}`.
    *
    * @param id token to be deleted
    */
  def userDeleteOAuth2Application(id: Long): IO[GiteaError, Unit]

  /** update an OAuth2 Application, this includes regenerating the client secret. `PATCH
    * /user/applications/oauth2/{id}`.
    *
    * @param id application to be updated
    */
  def userUpdateOAuth2Application(
      id: Long,
      body: contract.CreateOAuth2ApplicationOptions
  ): IO[GiteaError, contract.OAuth2Application]

  /** Update Avatar. `POST /user/avatar`. */
  def userUpdateAvatar(body: contract.UpdateUserAvatarOption): IO[GiteaError, Unit]

  /** Delete Avatar. `DELETE /user/avatar`. */
  def userDeleteAvatar(): IO[GiteaError, Unit]

  /** List users blocked by the authenticated user. `GET /user/blocks`.
    *
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def userListBlocks(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, Chunk[contract.User]]

  /** Check if a user is blocked by the authenticated user. `GET /user/blocks/{username}`. Succeeds with `()` on 204 and
    * fails with `GiteaError.NotFound` on 404.
    *
    * @param username username of the user to check
    */
  def userCheckUserBlock(username: String): IO[GiteaError, Unit]

  /** Block a user. `PUT /user/blocks/{username}`.
    *
    * @param username username of the user to block
    * @param note optional note for the block
    */
  def userBlockUser(username: String, note: Option[String] = None): IO[GiteaError, Unit]

  /** Unblock a user. `DELETE /user/blocks/{username}`.
    *
    * @param username username of the user to unblock
    */
  def userUnblockUser(username: String): IO[GiteaError, Unit]

  /** List the authenticated user's email addresses. `GET /user/emails`. */
  def userListEmails(): IO[GiteaError, Chunk[contract.Email]]

  /** Add email addresses. `POST /user/emails`. */
  def userAddEmail(body: contract.CreateEmailOption): IO[GiteaError, Chunk[contract.Email]]

  /** Delete email addresses. `DELETE /user/emails`. */
  def userDeleteEmail(body: contract.DeleteEmailOption): IO[GiteaError, Unit]

  /** List the authenticated user's followers. `GET /user/followers`.
    *
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def userCurrentListFollowers(
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.User]]

  /** List the users that the authenticated user is following. `GET /user/following`.
    *
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def userCurrentListFollowing(
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.User]]

  /** Check whether a user is followed by the authenticated user. `GET /user/following/{username}`. Succeeds with `()`
    * on 204 and fails with `GiteaError.NotFound` on 404.
    *
    * @param username username of the user to check for authenticated followers
    */
  def userCurrentCheckFollowing(username: String): IO[GiteaError, Unit]

  /** Follow a user. `PUT /user/following/{username}`.
    *
    * @param username username of the user to follow
    */
  def userCurrentPutFollow(username: String): IO[GiteaError, Unit]

  /** Unfollow a user. `DELETE /user/following/{username}`.
    *
    * @param username username of the user to unfollow
    */
  def userCurrentDeleteFollow(username: String): IO[GiteaError, Unit]

  /** Get a Token to verify. `GET /user/gpg_key_token`. */
  def getVerificationToken(): IO[GiteaError, String]

  /** Verify a GPG key. `POST /user/gpg_key_verify`. */
  def userVerifyGPGKey(): IO[GiteaError, contract.GPGKey]

  /** List the authenticated user's GPG keys. `GET /user/gpg_keys`.
    *
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def userCurrentListGPGKeys(
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.GPGKey]]

  /** Create a GPG key. `POST /user/gpg_keys`. */
  def userCurrentPostGPGKey(body: contract.CreateGPGKeyOption): IO[GiteaError, contract.GPGKey]

  /** Get a GPG key. `GET /user/gpg_keys/{id}`.
    *
    * @param id id of key to get
    */
  def userCurrentGetGPGKey(id: Long): IO[GiteaError, contract.GPGKey]

  /** Remove a GPG key. `DELETE /user/gpg_keys/{id}`.
    *
    * @param id id of key to delete
    */
  def userCurrentDeleteGPGKey(id: Long): IO[GiteaError, Unit]

  /** List the authenticated user's webhooks. `GET /user/hooks`.
    *
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def userListHooks(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, Chunk[contract.Hook]]

  /** Create a hook. `POST /user/hooks`. */
  def userCreateHook(body: contract.CreateHookOption): IO[GiteaError, contract.Hook]

  /** Get a hook. `GET /user/hooks/{id}`.
    *
    * @param id id of the hook to get
    */
  def userGetHook(id: Long): IO[GiteaError, contract.Hook]

  /** Delete a hook. `DELETE /user/hooks/{id}`.
    *
    * @param id id of the hook to delete
    */
  def userDeleteHook(id: Long): IO[GiteaError, Unit]

  /** Update a hook. `PATCH /user/hooks/{id}`.
    *
    * @param id id of the hook to update
    */
  def userEditHook(id: Long, body: contract.EditHookOption): IO[GiteaError, contract.Hook]

  /** List the authenticated user's public keys. `GET /user/keys`.
    *
    * @param fingerprint fingerprint of the key
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def userCurrentListKeys(
      fingerprint: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.PublicKey]]

  /** Create a public key. `POST /user/keys`. */
  def userCurrentPostKey(body: contract.CreateKeyOption): IO[GiteaError, contract.PublicKey]

  /** Get a public key. `GET /user/keys/{id}`.
    *
    * @param id id of key to get
    */
  def userCurrentGetKey(id: Long): IO[GiteaError, contract.PublicKey]

  /** Delete a public key. `DELETE /user/keys/{id}`.
    *
    * @param id id of key to delete
    */
  def userCurrentDeleteKey(id: Long): IO[GiteaError, Unit]

  /** List the current user's organizations. `GET /user/orgs`.
    *
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def orgListCurrentUserOrgs(
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Organization]]

  /** List the repos that the authenticated user owns. `GET /user/repos`.
    *
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def userCurrentListRepos(
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Repository]]

  /** Get user settings. `GET /user/settings`. */
  def getUserSettings(): IO[GiteaError, contract.UserSettings]

  /** Update user settings. `PATCH /user/settings`. */
  def updateUserSettings(body: contract.UserSettingsOptions): IO[GiteaError, contract.UserSettings]

  /** The repos that the authenticated user has starred. `GET /user/starred`.
    *
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def userCurrentListStarred(
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Repository]]

  /** Whether the authenticated is starring the repo. `GET /user/starred/{owner}/{repo}`. Succeeds with `()` on 204 and
    * fails with `GiteaError.NotFound` on 404.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def userCurrentCheckStarring(owner: String, repo: String): IO[GiteaError, Unit]

  /** Star the given repo. `PUT /user/starred/{owner}/{repo}`.
    *
    * @param owner owner of the repo to star
    * @param repo name of the repo to star
    */
  def userCurrentPutStar(owner: String, repo: String): IO[GiteaError, Unit]

  /** Unstar the given repo. `DELETE /user/starred/{owner}/{repo}`.
    *
    * @param owner owner of the repo to unstar
    * @param repo name of the repo to unstar
    */
  def userCurrentDeleteStar(owner: String, repo: String): IO[GiteaError, Unit]

  /** List repositories watched by the authenticated user. `GET /user/subscriptions`.
    *
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def userCurrentListSubscriptions(
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Repository]]

  /** List all the teams a user belongs to. `GET /user/teams`.
    *
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def userListTeams(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, Chunk[contract.Team]]

  /** List the current user's tracked times. `GET /user/times`.
    *
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    * @param since Only show times updated after the given time. This is a timestamp in RFC 3339 format
    * @param before Only show times updated before the given time. This is a timestamp in RFC 3339 format
    */
  def userCurrentTrackedTimes(
      page: Option[Int] = None,
      limit: Option[Int] = None,
      since: Option[Instant] = None,
      before: Option[Instant] = None
  ): IO[GiteaError, Chunk[contract.TrackedTime]]

  /** List a user's activity feeds. `GET /users/{username}/activities/feeds`.
    *
    * @param username username of the user whose activity feeds are to be listed
    * @param onlyPerformedBy if true, only show actions performed by the requested user
    * @param date the date of the activities to be found
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def userListActivityFeeds(
      username: String,
      onlyPerformedBy: Option[Boolean] = None,
      date: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Activity]]

  /** Check if one user is following another user. `GET /users/{username}/following/{target}`. Succeeds with `()` on 204
    * and fails with `GiteaError.NotFound` on 404.
    *
    * @param username username of the following user
    * @param target username of the followed user
    */
  def userCheckFollowing(username: String, target: String): IO[GiteaError, Unit]

  /** List the given user's GPG keys. `GET /users/{username}/gpg_keys`.
    *
    * @param username username of the user whose GPG key list is to be obtained
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def userListGPGKeys(
      username: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.GPGKey]]

  /** Get a user's heatmap. `GET /users/{username}/heatmap`.
    *
    * @param username username of the user whose heatmap is to be obtained
    */
  def userGetHeatmapData(username: String): IO[GiteaError, Chunk[contract.UserHeatmapData]]

  /** List the given user's public keys. `GET /users/{username}/keys`.
    *
    * @param username username of the user whose public keys are to be listed
    * @param fingerprint fingerprint of the key
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def userListKeys(
      username: String,
      fingerprint: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.PublicKey]]

  /** List a user's organizations. `GET /users/{username}/orgs`.
    *
    * @param username username of the user whose organizations are to be listed
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def orgListUserOrgs(
      username: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Organization]]

  /** Get user permissions in organization. `GET /users/{username}/orgs/{org}/permissions`.
    *
    * @param username username of the user whose permissions are to be obtained
    * @param org name of the organization
    */
  def orgGetUserPermissions(username: String, org: String): IO[GiteaError, contract.OrganizationPermissions]

  /** The repos that the given user has starred. `GET /users/{username}/starred`.
    *
    * @param username username of the user whose starred repos are to be listed
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def userListStarred(
      username: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Repository]]

  /** List the repositories watched by a user. `GET /users/{username}/subscriptions`.
    *
    * @param username username of the user whose watched repos are to be listed
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def userListSubscriptions(
      username: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Repository]]

  /** List the authenticated user's access tokens. `GET /users/{username}/tokens`.
    *
    * @param username username of to user whose access tokens are to be listed
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def userGetTokens(
      username: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.AccessToken]]

  /** Create an access token. `POST /users/{username}/tokens`.
    *
    * @param username username of the user whose token is to be created
    */
  def userCreateToken(username: String, body: contract.CreateAccessTokenOption): IO[GiteaError, contract.AccessToken]

  /** delete an access token. `DELETE /users/{username}/tokens/{token}`.
    *
    * @param username username of the user whose token is to be deleted
    * @param token token to be deleted, identified by ID and if not available by name
    */
  def userDeleteAccessToken(username: String, token: String): IO[GiteaError, Unit]
