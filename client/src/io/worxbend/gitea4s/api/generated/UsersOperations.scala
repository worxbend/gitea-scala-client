package io.worxbend.gitea4s.api.generated

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.IO

trait UsersOperations:
  /** List the authenticated user's oauth2 applications. `GET /user/applications/oauth2`; fails with GiteaError on a non-success status. */
  def userGetOauth2Application(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.OAuth2Application]]
  /** creates a new OAuth2 application. `POST /user/applications/oauth2`; fails with GiteaError on a non-success status. */
  def userCreateOAuth2Application(body: contract.CreateOAuth2ApplicationOptions): IO[GiteaError, contract.OAuth2Application]
  /** get an OAuth2 Application. `GET /user/applications/oauth2/{id}`; fails with GiteaError on a non-success status. */
  def userGetOAuth2Application(id: Long): IO[GiteaError, contract.OAuth2Application]
  /** delete an OAuth2 Application. `DELETE /user/applications/oauth2/{id}`; fails with GiteaError on a non-success status. */
  def userDeleteOAuth2Application(id: Long): IO[GiteaError, Unit]
  /** update an OAuth2 Application, this includes regenerating the client secret. `PATCH /user/applications/oauth2/{id}`; fails with GiteaError on a non-success status. */
  def userUpdateOAuth2Application(id: Long, body: contract.CreateOAuth2ApplicationOptions): IO[GiteaError, contract.OAuth2Application]
  /** Update Avatar. `POST /user/avatar`; fails with GiteaError on a non-success status. */
  def userUpdateAvatar(body: contract.UpdateUserAvatarOption): IO[GiteaError, Unit]
  /** Delete Avatar. `DELETE /user/avatar`; fails with GiteaError on a non-success status. */
  def userDeleteAvatar(): IO[GiteaError, Unit]
  /** List users blocked by the authenticated user. `GET /user/blocks`; fails with GiteaError on a non-success status. */
  def userListBlocks(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.User]]
  /** Check if a user is blocked by the authenticated user. `GET /user/blocks/{username}`; fails with GiteaError on a non-success status. */
  def userCheckUserBlock(username: String): IO[GiteaError, Unit]
  /** Block a user. `PUT /user/blocks/{username}`; fails with GiteaError on a non-success status. */
  def userBlockUser(username: String, note: Option[String] = None): IO[GiteaError, Unit]
  /** Unblock a user. `DELETE /user/blocks/{username}`; fails with GiteaError on a non-success status. */
  def userUnblockUser(username: String): IO[GiteaError, Unit]
  /** List the authenticated user's email addresses. `GET /user/emails`; fails with GiteaError on a non-success status. */
  def userListEmails(): IO[GiteaError, zio.Chunk[contract.Email]]
  /** Add email addresses. `POST /user/emails`; fails with GiteaError on a non-success status. */
  def userAddEmail(body: contract.CreateEmailOption): IO[GiteaError, zio.Chunk[contract.Email]]
  /** Delete email addresses. `DELETE /user/emails`; fails with GiteaError on a non-success status. */
  def userDeleteEmail(body: contract.DeleteEmailOption): IO[GiteaError, Unit]
  /** List the authenticated user's followers. `GET /user/followers`; fails with GiteaError on a non-success status. */
  def userCurrentListFollowers(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.User]]
  /** List the users that the authenticated user is following. `GET /user/following`; fails with GiteaError on a non-success status. */
  def userCurrentListFollowing(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.User]]
  /** Check whether a user is followed by the authenticated user. `GET /user/following/{username}`; fails with GiteaError on a non-success status. */
  def userCurrentCheckFollowing(username: String): IO[GiteaError, Unit]
  /** Follow a user. `PUT /user/following/{username}`; fails with GiteaError on a non-success status. */
  def userCurrentPutFollow(username: String): IO[GiteaError, Unit]
  /** Unfollow a user. `DELETE /user/following/{username}`; fails with GiteaError on a non-success status. */
  def userCurrentDeleteFollow(username: String): IO[GiteaError, Unit]
  /** Get a Token to verify. `GET /user/gpg_key_token`; fails with GiteaError on a non-success status. */
  def getVerificationToken(): IO[GiteaError, String]
  /** Verify a GPG key. `POST /user/gpg_key_verify`; fails with GiteaError on a non-success status. */
  def userVerifyGPGKey(): IO[GiteaError, contract.GPGKey]
  /** List the authenticated user's GPG keys. `GET /user/gpg_keys`; fails with GiteaError on a non-success status. */
  def userCurrentListGPGKeys(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.GPGKey]]
  /** Create a GPG key. `POST /user/gpg_keys`; fails with GiteaError on a non-success status. */
  def userCurrentPostGPGKey(body: contract.CreateGPGKeyOption): IO[GiteaError, contract.GPGKey]
  /** Get a GPG key. `GET /user/gpg_keys/{id}`; fails with GiteaError on a non-success status. */
  def userCurrentGetGPGKey(id: Long): IO[GiteaError, contract.GPGKey]
  /** Remove a GPG key. `DELETE /user/gpg_keys/{id}`; fails with GiteaError on a non-success status. */
  def userCurrentDeleteGPGKey(id: Long): IO[GiteaError, Unit]
  /** List the authenticated user's webhooks. `GET /user/hooks`; fails with GiteaError on a non-success status. */
  def userListHooks(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Hook]]
  /** Create a hook. `POST /user/hooks`; fails with GiteaError on a non-success status. */
  def userCreateHook(body: contract.CreateHookOption): IO[GiteaError, contract.Hook]
  /** Get a hook. `GET /user/hooks/{id}`; fails with GiteaError on a non-success status. */
  def userGetHook(id: Long): IO[GiteaError, contract.Hook]
  /** Delete a hook. `DELETE /user/hooks/{id}`; fails with GiteaError on a non-success status. */
  def userDeleteHook(id: Long): IO[GiteaError, Unit]
  /** Update a hook. `PATCH /user/hooks/{id}`; fails with GiteaError on a non-success status. */
  def userEditHook(id: Long, body: contract.EditHookOption): IO[GiteaError, contract.Hook]
  /** List the authenticated user's public keys. `GET /user/keys`; fails with GiteaError on a non-success status. */
  def userCurrentListKeys(fingerprint: Option[String] = None, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.PublicKey]]
  /** Create a public key. `POST /user/keys`; fails with GiteaError on a non-success status. */
  def userCurrentPostKey(body: contract.CreateKeyOption): IO[GiteaError, contract.PublicKey]
  /** Get a public key. `GET /user/keys/{id}`; fails with GiteaError on a non-success status. */
  def userCurrentGetKey(id: Long): IO[GiteaError, contract.PublicKey]
  /** Delete a public key. `DELETE /user/keys/{id}`; fails with GiteaError on a non-success status. */
  def userCurrentDeleteKey(id: Long): IO[GiteaError, Unit]
  /** List the current user's organizations. `GET /user/orgs`; fails with GiteaError on a non-success status. */
  def orgListCurrentUserOrgs(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Organization]]
  /** List the repos that the authenticated user owns. `GET /user/repos`; fails with GiteaError on a non-success status. */
  def userCurrentListRepos(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Repository]]
  /** Get user settings. `GET /user/settings`; fails with GiteaError on a non-success status. */
  def getUserSettings(): IO[GiteaError, contract.UserSettings]
  /** Update user settings. `PATCH /user/settings`; fails with GiteaError on a non-success status. */
  def updateUserSettings(body: contract.UserSettingsOptions): IO[GiteaError, contract.UserSettings]
  /** The repos that the authenticated user has starred. `GET /user/starred`; fails with GiteaError on a non-success status. */
  def userCurrentListStarred(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Repository]]
  /** Whether the authenticated is starring the repo. `GET /user/starred/{owner}/{repo}`; fails with GiteaError on a non-success status. */
  def userCurrentCheckStarring(owner: String, repo: String): IO[GiteaError, Unit]
  /** Star the given repo. `PUT /user/starred/{owner}/{repo}`; fails with GiteaError on a non-success status. */
  def userCurrentPutStar(owner: String, repo: String): IO[GiteaError, Unit]
  /** Unstar the given repo. `DELETE /user/starred/{owner}/{repo}`; fails with GiteaError on a non-success status. */
  def userCurrentDeleteStar(owner: String, repo: String): IO[GiteaError, Unit]
  /** List repositories watched by the authenticated user. `GET /user/subscriptions`; fails with GiteaError on a non-success status. */
  def userCurrentListSubscriptions(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Repository]]
  /** List all the teams a user belongs to. `GET /user/teams`; fails with GiteaError on a non-success status. */
  def userListTeams(page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Team]]
  /** List the current user's tracked times. `GET /user/times`; fails with GiteaError on a non-success status. */
  def userCurrentTrackedTimes(page: Option[Int] = None, limit: Option[Int] = None, since: Option[java.time.Instant] = None, before: Option[java.time.Instant] = None): IO[GiteaError, zio.Chunk[contract.TrackedTime]]
  /** List a user's activity feeds. `GET /users/{username}/activities/feeds`; fails with GiteaError on a non-success status. */
  def userListActivityFeeds(username: String, onlyPerformedBy: Option[Boolean] = None, date: Option[String] = None, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Activity]]
  /** Check if one user is following another user. `GET /users/{username}/following/{target}`; fails with GiteaError on a non-success status. */
  def userCheckFollowing(username: String, target: String): IO[GiteaError, Unit]
  /** List the given user's GPG keys. `GET /users/{username}/gpg_keys`; fails with GiteaError on a non-success status. */
  def userListGPGKeys(username: String, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.GPGKey]]
  /** Get a user's heatmap. `GET /users/{username}/heatmap`; fails with GiteaError on a non-success status. */
  def userGetHeatmapData(username: String): IO[GiteaError, zio.Chunk[contract.UserHeatmapData]]
  /** List the given user's public keys. `GET /users/{username}/keys`; fails with GiteaError on a non-success status. */
  def userListKeys(username: String, fingerprint: Option[String] = None, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.PublicKey]]
  /** List a user's organizations. `GET /users/{username}/orgs`; fails with GiteaError on a non-success status. */
  def orgListUserOrgs(username: String, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Organization]]
  /** Get user permissions in organization. `GET /users/{username}/orgs/{org}/permissions`; fails with GiteaError on a non-success status. */
  def orgGetUserPermissions(username: String, org: String): IO[GiteaError, contract.OrganizationPermissions]
  /** The repos that the given user has starred. `GET /users/{username}/starred`; fails with GiteaError on a non-success status. */
  def userListStarred(username: String, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Repository]]
  /** List the repositories watched by a user. `GET /users/{username}/subscriptions`; fails with GiteaError on a non-success status. */
  def userListSubscriptions(username: String, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Repository]]
  /** List the authenticated user's access tokens. `GET /users/{username}/tokens`; fails with GiteaError on a non-success status. */
  def userGetTokens(username: String, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.AccessToken]]
  /** Create an access token. `POST /users/{username}/tokens`; fails with GiteaError on a non-success status. */
  def userCreateToken(username: String, body: contract.CreateAccessTokenOption): IO[GiteaError, contract.AccessToken]
  /** delete an access token. `DELETE /users/{username}/tokens/{token}`; fails with GiteaError on a non-success status. */
  def userDeleteAccessToken(username: String, token: String): IO[GiteaError, Unit]
