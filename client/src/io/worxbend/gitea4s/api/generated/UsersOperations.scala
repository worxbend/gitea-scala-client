package io.worxbend.gitea4s.api.generated

import java.time.Instant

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
trait UsersOperations:
  /** List the authenticated user's oauth2 applications. `GET /user/applications/oauth2`. */
  def userGetOauth2Application(
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.OAuth2Application]]
  /** creates a new OAuth2 application. `POST /user/applications/oauth2`. */
  def userCreateOAuth2Application(
      body: contract.CreateOAuth2ApplicationOptions
  ): IO[GiteaError, contract.OAuth2Application]
  /** get an OAuth2 Application. `GET /user/applications/oauth2/{id}`. */
  def userGetOAuth2Application(id: Long): IO[GiteaError, contract.OAuth2Application]
  /** delete an OAuth2 Application. `DELETE /user/applications/oauth2/{id}`. */
  def userDeleteOAuth2Application(id: Long): IO[GiteaError, Unit]
  /** update an OAuth2 Application, this includes regenerating the client secret. `PATCH
    * /user/applications/oauth2/{id}`.
    */
  def userUpdateOAuth2Application(
      id: Long,
      body: contract.CreateOAuth2ApplicationOptions
  ): IO[GiteaError, contract.OAuth2Application]
  /** Update Avatar. `POST /user/avatar`. */
  def userUpdateAvatar(body: contract.UpdateUserAvatarOption): IO[GiteaError, Unit]
  /** Delete Avatar. `DELETE /user/avatar`. */
  def userDeleteAvatar(): IO[GiteaError, Unit]
  /** List users blocked by the authenticated user. `GET /user/blocks`. */
  def userListBlocks(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, Chunk[contract.User]]
  /** Check if a user is blocked by the authenticated user. `GET /user/blocks/{username}`. */
  def userCheckUserBlock(username: String): IO[GiteaError, Unit]
  /** Block a user. `PUT /user/blocks/{username}`. */
  def userBlockUser(username: String, note: Option[String] = None): IO[GiteaError, Unit]
  /** Unblock a user. `DELETE /user/blocks/{username}`. */
  def userUnblockUser(username: String): IO[GiteaError, Unit]
  /** List the authenticated user's email addresses. `GET /user/emails`. */
  def userListEmails(): IO[GiteaError, Chunk[contract.Email]]
  /** Add email addresses. `POST /user/emails`. */
  def userAddEmail(body: contract.CreateEmailOption): IO[GiteaError, Chunk[contract.Email]]
  /** Delete email addresses. `DELETE /user/emails`. */
  def userDeleteEmail(body: contract.DeleteEmailOption): IO[GiteaError, Unit]
  /** List the authenticated user's followers. `GET /user/followers`. */
  def userCurrentListFollowers(
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.User]]
  /** List the users that the authenticated user is following. `GET /user/following`. */
  def userCurrentListFollowing(
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.User]]
  /** Check whether a user is followed by the authenticated user. `GET /user/following/{username}`. */
  def userCurrentCheckFollowing(username: String): IO[GiteaError, Unit]
  /** Follow a user. `PUT /user/following/{username}`. */
  def userCurrentPutFollow(username: String): IO[GiteaError, Unit]
  /** Unfollow a user. `DELETE /user/following/{username}`. */
  def userCurrentDeleteFollow(username: String): IO[GiteaError, Unit]
  /** Get a Token to verify. `GET /user/gpg_key_token`. */
  def getVerificationToken(): IO[GiteaError, String]
  /** Verify a GPG key. `POST /user/gpg_key_verify`. */
  def userVerifyGPGKey(): IO[GiteaError, contract.GPGKey]
  /** List the authenticated user's GPG keys. `GET /user/gpg_keys`. */
  def userCurrentListGPGKeys(
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.GPGKey]]
  /** Create a GPG key. `POST /user/gpg_keys`. */
  def userCurrentPostGPGKey(body: contract.CreateGPGKeyOption): IO[GiteaError, contract.GPGKey]
  /** Get a GPG key. `GET /user/gpg_keys/{id}`. */
  def userCurrentGetGPGKey(id: Long): IO[GiteaError, contract.GPGKey]
  /** Remove a GPG key. `DELETE /user/gpg_keys/{id}`. */
  def userCurrentDeleteGPGKey(id: Long): IO[GiteaError, Unit]
  /** List the authenticated user's webhooks. `GET /user/hooks`. */
  def userListHooks(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, Chunk[contract.Hook]]
  /** Create a hook. `POST /user/hooks`. */
  def userCreateHook(body: contract.CreateHookOption): IO[GiteaError, contract.Hook]
  /** Get a hook. `GET /user/hooks/{id}`. */
  def userGetHook(id: Long): IO[GiteaError, contract.Hook]
  /** Delete a hook. `DELETE /user/hooks/{id}`. */
  def userDeleteHook(id: Long): IO[GiteaError, Unit]
  /** Update a hook. `PATCH /user/hooks/{id}`. */
  def userEditHook(id: Long, body: contract.EditHookOption): IO[GiteaError, contract.Hook]
  /** List the authenticated user's public keys. `GET /user/keys`. */
  def userCurrentListKeys(
      fingerprint: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.PublicKey]]
  /** Create a public key. `POST /user/keys`. */
  def userCurrentPostKey(body: contract.CreateKeyOption): IO[GiteaError, contract.PublicKey]
  /** Get a public key. `GET /user/keys/{id}`. */
  def userCurrentGetKey(id: Long): IO[GiteaError, contract.PublicKey]
  /** Delete a public key. `DELETE /user/keys/{id}`. */
  def userCurrentDeleteKey(id: Long): IO[GiteaError, Unit]
  /** List the current user's organizations. `GET /user/orgs`. */
  def orgListCurrentUserOrgs(
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Organization]]
  /** List the repos that the authenticated user owns. `GET /user/repos`. */
  def userCurrentListRepos(
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Repository]]
  /** Get user settings. `GET /user/settings`. */
  def getUserSettings(): IO[GiteaError, contract.UserSettings]
  /** Update user settings. `PATCH /user/settings`. */
  def updateUserSettings(body: contract.UserSettingsOptions): IO[GiteaError, contract.UserSettings]
  /** The repos that the authenticated user has starred. `GET /user/starred`. */
  def userCurrentListStarred(
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Repository]]
  /** Whether the authenticated is starring the repo. `GET /user/starred/{owner}/{repo}`. */
  def userCurrentCheckStarring(owner: String, repo: String): IO[GiteaError, Unit]
  /** Star the given repo. `PUT /user/starred/{owner}/{repo}`. */
  def userCurrentPutStar(owner: String, repo: String): IO[GiteaError, Unit]
  /** Unstar the given repo. `DELETE /user/starred/{owner}/{repo}`. */
  def userCurrentDeleteStar(owner: String, repo: String): IO[GiteaError, Unit]
  /** List repositories watched by the authenticated user. `GET /user/subscriptions`. */
  def userCurrentListSubscriptions(
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Repository]]
  /** List all the teams a user belongs to. `GET /user/teams`. */
  def userListTeams(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, Chunk[contract.Team]]
  /** List the current user's tracked times. `GET /user/times`. */
  def userCurrentTrackedTimes(
      page: Option[Int] = None,
      limit: Option[Int] = None,
      since: Option[Instant] = None,
      before: Option[Instant] = None
  ): IO[GiteaError, Chunk[contract.TrackedTime]]
  /** List a user's activity feeds. `GET /users/{username}/activities/feeds`. */
  def userListActivityFeeds(
      username: String,
      onlyPerformedBy: Option[Boolean] = None,
      date: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Activity]]
  /** Check if one user is following another user. `GET /users/{username}/following/{target}`. */
  def userCheckFollowing(username: String, target: String): IO[GiteaError, Unit]
  /** List the given user's GPG keys. `GET /users/{username}/gpg_keys`. */
  def userListGPGKeys(
      username: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.GPGKey]]
  /** Get a user's heatmap. `GET /users/{username}/heatmap`. */
  def userGetHeatmapData(username: String): IO[GiteaError, Chunk[contract.UserHeatmapData]]
  /** List the given user's public keys. `GET /users/{username}/keys`. */
  def userListKeys(
      username: String,
      fingerprint: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.PublicKey]]
  /** List a user's organizations. `GET /users/{username}/orgs`. */
  def orgListUserOrgs(
      username: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Organization]]
  /** Get user permissions in organization. `GET /users/{username}/orgs/{org}/permissions`. */
  def orgGetUserPermissions(username: String, org: String): IO[GiteaError, contract.OrganizationPermissions]
  /** The repos that the given user has starred. `GET /users/{username}/starred`. */
  def userListStarred(
      username: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Repository]]
  /** List the repositories watched by a user. `GET /users/{username}/subscriptions`. */
  def userListSubscriptions(
      username: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Repository]]
  /** List the authenticated user's access tokens. `GET /users/{username}/tokens`. */
  def userGetTokens(
      username: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.AccessToken]]
  /** Create an access token. `POST /users/{username}/tokens`. */
  def userCreateToken(username: String, body: contract.CreateAccessTokenOption): IO[GiteaError, contract.AccessToken]
  /** delete an access token. `DELETE /users/{username}/tokens/{token}`. */
  def userDeleteAccessToken(username: String, token: String): IO[GiteaError, Unit]
