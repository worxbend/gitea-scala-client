package io.worxbend.gitea4s.internal.generated

import java.time.Instant

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.api.generated.UsersOperations
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.GeneratedUsersRequests
import io.worxbend.gitea4s.internal.GiteaRequestExecutor
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

private[gitea4s] trait LiveUsersOperations extends UsersOperations:
  protected def config: GiteaConfig
  protected def executor: GiteaRequestExecutor

  override def userGetOauth2Application(
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.OAuth2Application]] =
    executor.send(GeneratedUsersRequests.userGetOauth2Application(config, page = page, limit = limit))

  override def userCreateOAuth2Application(
      body: contract.CreateOAuth2ApplicationOptions
  ): IO[GiteaError, contract.OAuth2Application] =
    executor.send(GeneratedUsersRequests.userCreateOAuth2Application(config, body = body))

  override def userGetOAuth2Application(id: Long): IO[GiteaError, contract.OAuth2Application] =
    executor.send(GeneratedUsersRequests.userGetOAuth2Application(config, id = id))

  override def userDeleteOAuth2Application(id: Long): IO[GiteaError, Unit] =
    executor.send(GeneratedUsersRequests.userDeleteOAuth2Application(config, id = id))

  override def userUpdateOAuth2Application(
      id: Long,
      body: contract.CreateOAuth2ApplicationOptions
  ): IO[GiteaError, contract.OAuth2Application] =
    executor.send(GeneratedUsersRequests.userUpdateOAuth2Application(config, id = id, body = body))

  override def userUpdateAvatar(body: contract.UpdateUserAvatarOption): IO[GiteaError, Unit] =
    executor.send(GeneratedUsersRequests.userUpdateAvatar(config, body = body))

  override def userDeleteAvatar(): IO[GiteaError, Unit] =
    executor.send(GeneratedUsersRequests.userDeleteAvatar(config))

  override def userListBlocks(page: Option[Int], limit: Option[Int]): IO[GiteaError, Chunk[contract.User]] =
    executor.send(GeneratedUsersRequests.userListBlocks(config, page = page, limit = limit))

  override def userCheckUserBlock(username: String): IO[GiteaError, Unit] =
    executor.send(GeneratedUsersRequests.userCheckUserBlock(config, username = username))

  override def userBlockUser(username: String, note: Option[String]): IO[GiteaError, Unit] =
    executor.send(GeneratedUsersRequests.userBlockUser(config, username = username, note = note))

  override def userUnblockUser(username: String): IO[GiteaError, Unit] =
    executor.send(GeneratedUsersRequests.userUnblockUser(config, username = username))

  override def userListEmails(): IO[GiteaError, Chunk[contract.Email]] =
    executor.send(GeneratedUsersRequests.userListEmails(config))

  override def userAddEmail(body: contract.CreateEmailOption): IO[GiteaError, Chunk[contract.Email]] =
    executor.send(GeneratedUsersRequests.userAddEmail(config, body = body))

  override def userDeleteEmail(body: contract.DeleteEmailOption): IO[GiteaError, Unit] =
    executor.send(GeneratedUsersRequests.userDeleteEmail(config, body = body))

  override def userCurrentListFollowers(page: Option[Int], limit: Option[Int]): IO[GiteaError, Chunk[contract.User]] =
    executor.send(GeneratedUsersRequests.userCurrentListFollowers(config, page = page, limit = limit))

  override def userCurrentListFollowing(page: Option[Int], limit: Option[Int]): IO[GiteaError, Chunk[contract.User]] =
    executor.send(GeneratedUsersRequests.userCurrentListFollowing(config, page = page, limit = limit))

  override def userCurrentCheckFollowing(username: String): IO[GiteaError, Unit] =
    executor.send(GeneratedUsersRequests.userCurrentCheckFollowing(config, username = username))

  override def userCurrentPutFollow(username: String): IO[GiteaError, Unit] =
    executor.send(GeneratedUsersRequests.userCurrentPutFollow(config, username = username))

  override def userCurrentDeleteFollow(username: String): IO[GiteaError, Unit] =
    executor.send(GeneratedUsersRequests.userCurrentDeleteFollow(config, username = username))

  override def getVerificationToken(): IO[GiteaError, String] =
    executor.send(GeneratedUsersRequests.getVerificationToken(config))

  override def userVerifyGPGKey(): IO[GiteaError, contract.GPGKey] =
    executor.send(GeneratedUsersRequests.userVerifyGPGKey(config))

  override def userCurrentListGPGKeys(page: Option[Int], limit: Option[Int]): IO[GiteaError, Chunk[contract.GPGKey]] =
    executor.send(GeneratedUsersRequests.userCurrentListGPGKeys(config, page = page, limit = limit))

  override def userCurrentPostGPGKey(body: contract.CreateGPGKeyOption): IO[GiteaError, contract.GPGKey] =
    executor.send(GeneratedUsersRequests.userCurrentPostGPGKey(config, body = body))

  override def userCurrentGetGPGKey(id: Long): IO[GiteaError, contract.GPGKey] =
    executor.send(GeneratedUsersRequests.userCurrentGetGPGKey(config, id = id))

  override def userCurrentDeleteGPGKey(id: Long): IO[GiteaError, Unit] =
    executor.send(GeneratedUsersRequests.userCurrentDeleteGPGKey(config, id = id))

  override def userListHooks(page: Option[Int], limit: Option[Int]): IO[GiteaError, Chunk[contract.Hook]] =
    executor.send(GeneratedUsersRequests.userListHooks(config, page = page, limit = limit))

  override def userCreateHook(body: contract.CreateHookOption): IO[GiteaError, contract.Hook] =
    executor.send(GeneratedUsersRequests.userCreateHook(config, body = body))

  override def userGetHook(id: Long): IO[GiteaError, contract.Hook] =
    executor.send(GeneratedUsersRequests.userGetHook(config, id = id))

  override def userDeleteHook(id: Long): IO[GiteaError, Unit] =
    executor.send(GeneratedUsersRequests.userDeleteHook(config, id = id))

  override def userEditHook(id: Long, body: contract.EditHookOption): IO[GiteaError, contract.Hook] =
    executor.send(GeneratedUsersRequests.userEditHook(config, id = id, body = body))

  override def userCurrentListKeys(
      fingerprint: Option[String],
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.PublicKey]] =
    executor.send(
      GeneratedUsersRequests.userCurrentListKeys(config, fingerprint = fingerprint, page = page, limit = limit)
    )

  override def userCurrentPostKey(body: contract.CreateKeyOption): IO[GiteaError, contract.PublicKey] =
    executor.send(GeneratedUsersRequests.userCurrentPostKey(config, body = body))

  override def userCurrentGetKey(id: Long): IO[GiteaError, contract.PublicKey] =
    executor.send(GeneratedUsersRequests.userCurrentGetKey(config, id = id))

  override def userCurrentDeleteKey(id: Long): IO[GiteaError, Unit] =
    executor.send(GeneratedUsersRequests.userCurrentDeleteKey(config, id = id))

  override def orgListCurrentUserOrgs(
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.Organization]] =
    executor.send(GeneratedUsersRequests.orgListCurrentUserOrgs(config, page = page, limit = limit))

  override def userCurrentListRepos(page: Option[Int], limit: Option[Int]): IO[GiteaError, Chunk[contract.Repository]] =
    executor.send(GeneratedUsersRequests.userCurrentListRepos(config, page = page, limit = limit))

  override def getUserSettings(): IO[GiteaError, contract.UserSettings] =
    executor.send(GeneratedUsersRequests.getUserSettings(config))

  override def updateUserSettings(body: contract.UserSettingsOptions): IO[GiteaError, contract.UserSettings] =
    executor.send(GeneratedUsersRequests.updateUserSettings(config, body = body))

  override def userCurrentListStarred(
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.Repository]] =
    executor.send(GeneratedUsersRequests.userCurrentListStarred(config, page = page, limit = limit))

  override def userCurrentCheckStarring(owner: String, repo: String): IO[GiteaError, Unit] =
    executor.send(GeneratedUsersRequests.userCurrentCheckStarring(config, owner = owner, repo = repo))

  override def userCurrentPutStar(owner: String, repo: String): IO[GiteaError, Unit] =
    executor.send(GeneratedUsersRequests.userCurrentPutStar(config, owner = owner, repo = repo))

  override def userCurrentDeleteStar(owner: String, repo: String): IO[GiteaError, Unit] =
    executor.send(GeneratedUsersRequests.userCurrentDeleteStar(config, owner = owner, repo = repo))

  override def userCurrentListSubscriptions(
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.Repository]] =
    executor.send(GeneratedUsersRequests.userCurrentListSubscriptions(config, page = page, limit = limit))

  override def userListTeams(page: Option[Int], limit: Option[Int]): IO[GiteaError, Chunk[contract.Team]] =
    executor.send(GeneratedUsersRequests.userListTeams(config, page = page, limit = limit))

  override def userCurrentTrackedTimes(
      page: Option[Int],
      limit: Option[Int],
      since: Option[Instant],
      before: Option[Instant]
  ): IO[GiteaError, Chunk[contract.TrackedTime]] =
    executor.send(
      GeneratedUsersRequests.userCurrentTrackedTimes(config, page = page, limit = limit, since = since, before = before)
    )

  override def userListActivityFeeds(
      username: String,
      onlyPerformedBy: Option[Boolean],
      date: Option[String],
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.Activity]] =
    executor.send(
      GeneratedUsersRequests.userListActivityFeeds(
        config,
        username = username,
        onlyPerformedBy = onlyPerformedBy,
        date = date,
        page = page,
        limit = limit
      )
    )

  override def userCheckFollowing(username: String, target: String): IO[GiteaError, Unit] =
    executor.send(GeneratedUsersRequests.userCheckFollowing(config, username = username, target = target))

  override def userListGPGKeys(
      username: String,
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.GPGKey]] =
    executor.send(GeneratedUsersRequests.userListGPGKeys(config, username = username, page = page, limit = limit))

  override def userGetHeatmapData(username: String): IO[GiteaError, Chunk[contract.UserHeatmapData]] =
    executor.send(GeneratedUsersRequests.userGetHeatmapData(config, username = username))

  override def userListKeys(
      username: String,
      fingerprint: Option[String],
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.PublicKey]] =
    executor.send(
      GeneratedUsersRequests.userListKeys(
        config,
        username = username,
        fingerprint = fingerprint,
        page = page,
        limit = limit
      )
    )

  override def orgListUserOrgs(
      username: String,
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.Organization]] =
    executor.send(GeneratedUsersRequests.orgListUserOrgs(config, username = username, page = page, limit = limit))

  override def orgGetUserPermissions(username: String, org: String): IO[GiteaError, contract.OrganizationPermissions] =
    executor.send(GeneratedUsersRequests.orgGetUserPermissions(config, username = username, org = org))

  override def userListStarred(
      username: String,
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.Repository]] =
    executor.send(GeneratedUsersRequests.userListStarred(config, username = username, page = page, limit = limit))

  override def userListSubscriptions(
      username: String,
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.Repository]] =
    executor.send(GeneratedUsersRequests.userListSubscriptions(config, username = username, page = page, limit = limit))

  override def userGetTokens(
      username: String,
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.AccessToken]] =
    executor.send(GeneratedUsersRequests.userGetTokens(config, username = username, page = page, limit = limit))

  override def userCreateToken(
      username: String,
      body: contract.CreateAccessTokenOption
  ): IO[GiteaError, contract.AccessToken] =
    executor.send(GeneratedUsersRequests.userCreateToken(config, username = username, body = body))

  override def userDeleteAccessToken(username: String, token: String): IO[GiteaError, Unit] =
    executor.send(GeneratedUsersRequests.userDeleteAccessToken(config, username = username, token = token))
