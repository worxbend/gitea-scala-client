package io.worxbend.gitea4s.http

import java.time.Instant

import io.worxbend.gitea4s.{Accept, GiteaConfig}
import io.worxbend.gitea4s.model.contract
import sttp.model.StatusCode
import zio.Chunk
import zio.json.*

/** Request builders for the generated Users operations. Each method returns a lazy, immutable `GiteaRequest` that sends
  * nothing by itself; the client facades run it through the executor.
  */
object GeneratedUsersRequests:
  def userGetOauth2Application(
      config: GiteaConfig,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.OAuth2Application]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userGetOauth2Application,
      List("user", "applications", "oauth2"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAtRedacted[Chunk[contract.OAuth2Application]](response, StatusCode(200))
    )

  def userCreateOAuth2Application(
      config: GiteaConfig,
      body: contract.CreateOAuth2ApplicationOptions
  ): GiteaRequest[contract.OAuth2Application] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCreateOAuth2Application,
      List("user", "applications", "oauth2"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAtRedacted[contract.OAuth2Application](response, StatusCode(201))
    )

  def userGetOAuth2Application(config: GiteaConfig, id: Long): GiteaRequest[contract.OAuth2Application] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userGetOAuth2Application,
      List("user", "applications", "oauth2", id.toString),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAtRedacted[contract.OAuth2Application](response, StatusCode(200))
    )

  def userDeleteOAuth2Application(config: GiteaConfig, id: Long): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userDeleteOAuth2Application,
      List("user", "applications", "oauth2", id.toString),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def userUpdateOAuth2Application(
      config: GiteaConfig,
      id: Long,
      body: contract.CreateOAuth2ApplicationOptions
  ): GiteaRequest[contract.OAuth2Application] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userUpdateOAuth2Application,
      List("user", "applications", "oauth2", id.toString),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAtRedacted[contract.OAuth2Application](response, StatusCode(200))
    )

  def userUpdateAvatar(config: GiteaConfig, body: contract.UpdateUserAvatarOption): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userUpdateAvatar,
      List("user", "avatar"),
      Nil,
      Some(body.toJson),
      GiteaResponseMapper.decodeNoContent
    )

  def userDeleteAvatar(config: GiteaConfig): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userDeleteAvatar,
      List("user", "avatar"),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def userListBlocks(
      config: GiteaConfig,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.User]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userListBlocks,
      List("user", "blocks"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.User]](response, StatusCode(200))
    )

  def userCheckUserBlock(config: GiteaConfig, username: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCheckUserBlock,
      List("user", "blocks", username),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def userBlockUser(config: GiteaConfig, username: String, note: Option[String] = None): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userBlockUser,
      List("user", "blocks", username),
      List(note.map(value => ("note", value))).flatten,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def userUnblockUser(config: GiteaConfig, username: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userUnblockUser,
      List("user", "blocks", username),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def userListEmails(config: GiteaConfig): GiteaRequest[Chunk[contract.Email]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userListEmails,
      List("user", "emails"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Email]](response, StatusCode(200))
    )

  def userAddEmail(config: GiteaConfig, body: contract.CreateEmailOption): GiteaRequest[Chunk[contract.Email]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userAddEmail,
      List("user", "emails"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Email]](response, StatusCode(201))
    )

  def userDeleteEmail(config: GiteaConfig, body: contract.DeleteEmailOption): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userDeleteEmail,
      List("user", "emails"),
      Nil,
      Some(body.toJson),
      GiteaResponseMapper.decodeNoContent
    )

  def userCurrentListFollowers(
      config: GiteaConfig,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.User]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentListFollowers,
      List("user", "followers"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.User]](response, StatusCode(200))
    )

  def userCurrentListFollowing(
      config: GiteaConfig,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.User]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentListFollowing,
      List("user", "following"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.User]](response, StatusCode(200))
    )

  def userCurrentCheckFollowing(config: GiteaConfig, username: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentCheckFollowing,
      List("user", "following", username),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def userCurrentPutFollow(config: GiteaConfig, username: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentPutFollow,
      List("user", "following", username),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def userCurrentDeleteFollow(config: GiteaConfig, username: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentDeleteFollow,
      List("user", "following", username),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def getVerificationToken(config: GiteaConfig): GiteaRequest[String] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.getVerificationToken,
      List("user", "gpg_key_token"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeStringAt(response, StatusCode(200)),
      accept = Accept.TextPlain
    )

  def userVerifyGPGKey(config: GiteaConfig): GiteaRequest[contract.GPGKey] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userVerifyGPGKey,
      List("user", "gpg_key_verify"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.GPGKey](response, StatusCode(201))
    )

  def userCurrentListGPGKeys(
      config: GiteaConfig,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.GPGKey]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentListGPGKeys,
      List("user", "gpg_keys"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.GPGKey]](response, StatusCode(200))
    )

  def userCurrentPostGPGKey(config: GiteaConfig, body: contract.CreateGPGKeyOption): GiteaRequest[contract.GPGKey] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentPostGPGKey,
      List("user", "gpg_keys"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.GPGKey](response, StatusCode(201))
    )

  def userCurrentGetGPGKey(config: GiteaConfig, id: Long): GiteaRequest[contract.GPGKey] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentGetGPGKey,
      List("user", "gpg_keys", id.toString),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.GPGKey](response, StatusCode(200))
    )

  def userCurrentDeleteGPGKey(config: GiteaConfig, id: Long): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentDeleteGPGKey,
      List("user", "gpg_keys", id.toString),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def userListHooks(
      config: GiteaConfig,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.Hook]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userListHooks,
      List("user", "hooks"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAtRedacted[Chunk[contract.Hook]](response, StatusCode(200))
    )

  def userCreateHook(config: GiteaConfig, body: contract.CreateHookOption): GiteaRequest[contract.Hook] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCreateHook,
      List("user", "hooks"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAtRedacted[contract.Hook](response, StatusCode(201))
    )

  def userGetHook(config: GiteaConfig, id: Long): GiteaRequest[contract.Hook] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userGetHook,
      List("user", "hooks", id.toString),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAtRedacted[contract.Hook](response, StatusCode(200))
    )

  def userDeleteHook(config: GiteaConfig, id: Long): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userDeleteHook,
      List("user", "hooks", id.toString),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def userEditHook(config: GiteaConfig, id: Long, body: contract.EditHookOption): GiteaRequest[contract.Hook] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userEditHook,
      List("user", "hooks", id.toString),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAtRedacted[contract.Hook](response, StatusCode(200))
    )

  def userCurrentListKeys(
      config: GiteaConfig,
      fingerprint: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.PublicKey]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentListKeys,
      List("user", "keys"),
      List(
        fingerprint.map(value => ("fingerprint", value)),
        page.map(value => ("page", value.toString)),
        limit.map(value => ("limit", value.toString))
      ).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.PublicKey]](response, StatusCode(200))
    )

  def userCurrentPostKey(config: GiteaConfig, body: contract.CreateKeyOption): GiteaRequest[contract.PublicKey] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentPostKey,
      List("user", "keys"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.PublicKey](response, StatusCode(201))
    )

  def userCurrentGetKey(config: GiteaConfig, id: Long): GiteaRequest[contract.PublicKey] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentGetKey,
      List("user", "keys", id.toString),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.PublicKey](response, StatusCode(200))
    )

  def userCurrentDeleteKey(config: GiteaConfig, id: Long): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentDeleteKey,
      List("user", "keys", id.toString),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def orgListCurrentUserOrgs(
      config: GiteaConfig,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.Organization]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgListCurrentUserOrgs,
      List("user", "orgs"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Organization]](response, StatusCode(200))
    )

  def userCurrentListRepos(
      config: GiteaConfig,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.Repository]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentListRepos,
      List("user", "repos"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Repository]](response, StatusCode(200))
    )

  def getUserSettings(config: GiteaConfig): GiteaRequest[contract.UserSettings] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.getUserSettings,
      List("user", "settings"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.UserSettings](response, StatusCode(200))
    )

  def updateUserSettings(config: GiteaConfig, body: contract.UserSettingsOptions): GiteaRequest[contract.UserSettings] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.updateUserSettings,
      List("user", "settings"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.UserSettings](response, StatusCode(200))
    )

  def userCurrentListStarred(
      config: GiteaConfig,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.Repository]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentListStarred,
      List("user", "starred"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Repository]](response, StatusCode(200))
    )

  def userCurrentCheckStarring(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentCheckStarring,
      List("user", "starred", owner, repo),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def userCurrentPutStar(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentPutStar,
      List("user", "starred", owner, repo),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def userCurrentDeleteStar(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentDeleteStar,
      List("user", "starred", owner, repo),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def userCurrentListSubscriptions(
      config: GiteaConfig,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.Repository]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentListSubscriptions,
      List("user", "subscriptions"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Repository]](response, StatusCode(200))
    )

  def userListTeams(
      config: GiteaConfig,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.Team]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userListTeams,
      List("user", "teams"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Team]](response, StatusCode(200))
    )

  def userCurrentTrackedTimes(
      config: GiteaConfig,
      page: Option[Int] = None,
      limit: Option[Int] = None,
      since: Option[Instant] = None,
      before: Option[Instant] = None
  ): GiteaRequest[Chunk[contract.TrackedTime]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentTrackedTimes,
      List("user", "times"),
      List(
        page.map(value => ("page", value.toString)),
        limit.map(value => ("limit", value.toString)),
        since.map(value => ("since", value.toString)),
        before.map(value => ("before", value.toString))
      ).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.TrackedTime]](response, StatusCode(200))
    )

  def userListActivityFeeds(
      config: GiteaConfig,
      username: String,
      onlyPerformedBy: Option[Boolean] = None,
      date: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.Activity]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userListActivityFeeds,
      List("users", username, "activities", "feeds"),
      List(
        onlyPerformedBy.map(value => ("only-performed-by", value.toString)),
        date.map(value => ("date", value)),
        page.map(value => ("page", value.toString)),
        limit.map(value => ("limit", value.toString))
      ).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Activity]](response, StatusCode(200))
    )

  def userCheckFollowing(config: GiteaConfig, username: String, target: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCheckFollowing,
      List("users", username, "following", target),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def userListGPGKeys(
      config: GiteaConfig,
      username: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.GPGKey]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userListGPGKeys,
      List("users", username, "gpg_keys"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.GPGKey]](response, StatusCode(200))
    )

  def userGetHeatmapData(config: GiteaConfig, username: String): GiteaRequest[Chunk[contract.UserHeatmapData]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userGetHeatmapData,
      List("users", username, "heatmap"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.UserHeatmapData]](response, StatusCode(200))
    )

  def userListKeys(
      config: GiteaConfig,
      username: String,
      fingerprint: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.PublicKey]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userListKeys,
      List("users", username, "keys"),
      List(
        fingerprint.map(value => ("fingerprint", value)),
        page.map(value => ("page", value.toString)),
        limit.map(value => ("limit", value.toString))
      ).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.PublicKey]](response, StatusCode(200))
    )

  def orgListUserOrgs(
      config: GiteaConfig,
      username: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.Organization]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgListUserOrgs,
      List("users", username, "orgs"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Organization]](response, StatusCode(200))
    )

  def orgGetUserPermissions(
      config: GiteaConfig,
      username: String,
      org: String
  ): GiteaRequest[contract.OrganizationPermissions] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgGetUserPermissions,
      List("users", username, "orgs", org, "permissions"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.OrganizationPermissions](response, StatusCode(200))
    )

  def userListStarred(
      config: GiteaConfig,
      username: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.Repository]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userListStarred,
      List("users", username, "starred"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Repository]](response, StatusCode(200))
    )

  def userListSubscriptions(
      config: GiteaConfig,
      username: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.Repository]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userListSubscriptions,
      List("users", username, "subscriptions"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Repository]](response, StatusCode(200))
    )

  def userGetTokens(
      config: GiteaConfig,
      username: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.AccessToken]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userGetTokens,
      List("users", username, "tokens"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAtRedacted[Chunk[contract.AccessToken]](response, StatusCode(200))
    )

  def userCreateToken(
      config: GiteaConfig,
      username: String,
      body: contract.CreateAccessTokenOption
  ): GiteaRequest[contract.AccessToken] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCreateToken,
      List("users", username, "tokens"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAtRedacted[contract.AccessToken](response, StatusCode(201))
    )

  def userDeleteAccessToken(config: GiteaConfig, username: String, token: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userDeleteAccessToken,
      List("users", username, "tokens", token),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )
