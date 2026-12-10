package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.{Accept, GiteaConfig}
import io.worxbend.gitea4s.model.contract
import sttp.model.{MediaType, StatusCode}
import zio.json.*

object GeneratedOrgsRequests:
  def orgGetAll(
      config: GiteaConfig,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[zio.Chunk[contract.Organization]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgGetAll,
      List("orgs"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[zio.Chunk[contract.Organization]](response, StatusCode(200)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgCreate(config: GiteaConfig, body: contract.CreateOrgOption): GiteaRequest[contract.Organization] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgCreate,
      List("orgs"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Organization](response, StatusCode(201)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgDelete(config: GiteaConfig, org: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgDelete,
      List("orgs", org),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent,
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgEdit(config: GiteaConfig, org: String, body: contract.EditOrgOption): GiteaRequest[contract.Organization] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgEdit,
      List("orgs", org),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Organization](response, StatusCode(200)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgListActivityFeeds(
      config: GiteaConfig,
      org: String,
      date: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[zio.Chunk[contract.Activity]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgListActivityFeeds,
      List("orgs", org, "activities", "feeds"),
      List(
        date.map(value => ("date", value)),
        page.map(value => ("page", value.toString)),
        limit.map(value => ("limit", value.toString))
      ).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[zio.Chunk[contract.Activity]](response, StatusCode(200)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgUpdateAvatar(config: GiteaConfig, org: String, body: contract.UpdateUserAvatarOption): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgUpdateAvatar,
      List("orgs", org, "avatar"),
      Nil,
      Some(body.toJson),
      GiteaResponseMapper.decodeNoContent,
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgDeleteAvatar(config: GiteaConfig, org: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgDeleteAvatar,
      List("orgs", org, "avatar"),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent,
      MediaType.ApplicationJson,
      Accept.Json
    )

  def organizationListBlocks(
      config: GiteaConfig,
      org: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[zio.Chunk[contract.User]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.organizationListBlocks,
      List("orgs", org, "blocks"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[zio.Chunk[contract.User]](response, StatusCode(200)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def organizationCheckUserBlock(config: GiteaConfig, org: String, username: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.organizationCheckUserBlock,
      List("orgs", org, "blocks", username),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent,
      MediaType.ApplicationJson,
      Accept.Json
    )

  def organizationBlockUser(
      config: GiteaConfig,
      org: String,
      username: String,
      note: Option[String] = None
  ): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.organizationBlockUser,
      List("orgs", org, "blocks", username),
      List(note.map(value => ("note", value))).flatten,
      None,
      GiteaResponseMapper.decodeNoContent,
      MediaType.ApplicationJson,
      Accept.Json
    )

  def organizationUnblockUser(config: GiteaConfig, org: String, username: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.organizationUnblockUser,
      List("orgs", org, "blocks", username),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent,
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgListHooks(
      config: GiteaConfig,
      org: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[zio.Chunk[contract.Hook]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgListHooks,
      List("orgs", org, "hooks"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[zio.Chunk[contract.Hook]](response, StatusCode(200)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgCreateHook(config: GiteaConfig, org: String, body: contract.CreateHookOption): GiteaRequest[contract.Hook] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgCreateHook,
      List("orgs", org, "hooks"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Hook](response, StatusCode(201)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgGetHook(config: GiteaConfig, org: String, id: Long): GiteaRequest[contract.Hook] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgGetHook,
      List("orgs", org, "hooks", id.toString),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.Hook](response, StatusCode(200)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgDeleteHook(config: GiteaConfig, org: String, id: Long): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgDeleteHook,
      List("orgs", org, "hooks", id.toString),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent,
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgEditHook(
      config: GiteaConfig,
      org: String,
      id: Long,
      body: contract.EditHookOption
  ): GiteaRequest[contract.Hook] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgEditHook,
      List("orgs", org, "hooks", id.toString),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Hook](response, StatusCode(200)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgListLabels(
      config: GiteaConfig,
      org: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[zio.Chunk[contract.Label]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgListLabels,
      List("orgs", org, "labels"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[zio.Chunk[contract.Label]](response, StatusCode(200)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgCreateLabel(config: GiteaConfig, org: String, body: contract.CreateLabelOption): GiteaRequest[contract.Label] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgCreateLabel,
      List("orgs", org, "labels"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Label](response, StatusCode(201)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgGetLabel(config: GiteaConfig, org: String, id: Long): GiteaRequest[contract.Label] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgGetLabel,
      List("orgs", org, "labels", id.toString),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.Label](response, StatusCode(200)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgDeleteLabel(config: GiteaConfig, org: String, id: Long): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgDeleteLabel,
      List("orgs", org, "labels", id.toString),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent,
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgEditLabel(
      config: GiteaConfig,
      org: String,
      id: Long,
      body: contract.EditLabelOption
  ): GiteaRequest[contract.Label] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgEditLabel,
      List("orgs", org, "labels", id.toString),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Label](response, StatusCode(200)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgIsMember(config: GiteaConfig, org: String, username: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgIsMember,
      List("orgs", org, "members", username),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent,
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgDeleteMember(config: GiteaConfig, org: String, username: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgDeleteMember,
      List("orgs", org, "members", username),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent,
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgIsPublicMember(config: GiteaConfig, org: String, username: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgIsPublicMember,
      List("orgs", org, "public_members", username),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent,
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgPublicizeMember(config: GiteaConfig, org: String, username: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgPublicizeMember,
      List("orgs", org, "public_members", username),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent,
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgConcealMember(config: GiteaConfig, org: String, username: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgConcealMember,
      List("orgs", org, "public_members", username),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent,
      MediaType.ApplicationJson,
      Accept.Json
    )

  def renameOrg(config: GiteaConfig, org: String, body: contract.RenameOrgOption): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.renameOrg,
      List("orgs", org, "rename"),
      Nil,
      Some(body.toJson),
      GiteaResponseMapper.decodeNoContent,
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgListTeams(
      config: GiteaConfig,
      org: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[zio.Chunk[contract.Team]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgListTeams,
      List("orgs", org, "teams"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[zio.Chunk[contract.Team]](response, StatusCode(200)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def orgCreateTeam(config: GiteaConfig, org: String, body: contract.CreateTeamOption): GiteaRequest[contract.Team] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.orgCreateTeam,
      List("orgs", org, "teams"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Team](response, StatusCode(201)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def teamSearch(
      config: GiteaConfig,
      org: String,
      q: Option[String] = None,
      includeDesc: Option[Boolean] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[contract.TeamSearchResult] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.teamSearch,
      List("orgs", org, "teams", "search"),
      List(
        q.map(value => ("q", value)),
        includeDesc.map(value => ("include_desc", value.toString)),
        page.map(value => ("page", value.toString)),
        limit.map(value => ("limit", value.toString))
      ).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.TeamSearchResult](response, StatusCode.Ok),
      MediaType.ApplicationJson,
      Accept.Json
    )
