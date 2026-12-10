package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.{Accept, GiteaConfig}
import io.worxbend.gitea4s.model.contract
import sttp.model.{MediaType, StatusCode}
import zio.json.*

object GeneratedReleasesRequests:
  def repoCreateRelease(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: contract.CreateReleaseOption
  ): GiteaRequest[contract.Release] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoCreateRelease,
      List("repos", owner, repo, "releases"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Release](response, StatusCode(201)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def repoDeleteReleaseByTag(config: GiteaConfig, owner: String, repo: String, tag: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoDeleteReleaseByTag,
      List("repos", owner, repo, "releases", "tags", tag),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent,
      MediaType.ApplicationJson,
      Accept.Json
    )

  def repoDeleteRelease(config: GiteaConfig, owner: String, repo: String, id: Long): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoDeleteRelease,
      List("repos", owner, repo, "releases", id.toString),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent,
      MediaType.ApplicationJson,
      Accept.Json
    )

  def repoEditRelease(
      config: GiteaConfig,
      owner: String,
      repo: String,
      id: Long,
      body: contract.EditReleaseOption
  ): GiteaRequest[contract.Release] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoEditRelease,
      List("repos", owner, repo, "releases", id.toString),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Release](response, StatusCode(200)),
      MediaType.ApplicationJson,
      Accept.Json
    )

  def repoDeleteReleaseAttachment(
      config: GiteaConfig,
      owner: String,
      repo: String,
      id: Long,
      attachmentId: Long
  ): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoDeleteReleaseAttachment,
      List("repos", owner, repo, "releases", id.toString, "assets", attachmentId.toString),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent,
      MediaType.ApplicationJson,
      Accept.Json
    )

  def repoEditReleaseAttachment(
      config: GiteaConfig,
      owner: String,
      repo: String,
      id: Long,
      attachmentId: Long,
      body: contract.EditAttachmentOptions
  ): GiteaRequest[contract.Attachment] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoEditReleaseAttachment,
      List("repos", owner, repo, "releases", id.toString, "assets", attachmentId.toString),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Attachment](response, StatusCode(201)),
      MediaType.ApplicationJson,
      Accept.Json
    )
