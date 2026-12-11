package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.model.contract
import sttp.model.StatusCode
import zio.Chunk
import zio.json.*

/** Request builders for the generated Packages operations. Each method returns a lazy, immutable `GiteaRequest` that
  * sends nothing by itself; the client facades run it through the executor.
  */
object GeneratedPackagesRequests:
  def listPackages(
      config: GiteaConfig,
      owner: String,
      page: Option[Int] = None,
      limit: Option[Int] = None,
      `type`: Option[contract.PackageType] = None,
      q: Option[String] = None
  ): GiteaRequest[Chunk[contract.Package]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.listPackages,
      List("packages", owner),
      List(
        page.map(value => ("page", value.toString)),
        limit.map(value => ("limit", value.toString)),
        `type`.map(value => ("type", value.queryValue)),
        q.map(value => ("q", value))
      ).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Package]](response, StatusCode(200))
    )

  def listPackageVersions(
      config: GiteaConfig,
      owner: String,
      `type`: String,
      name: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.Package]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.listPackageVersions,
      List("packages", owner, `type`, name),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Package]](response, StatusCode(200))
    )

  def deletePackage(config: GiteaConfig, owner: String, `type`: String, name: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.deletePackage,
      List("packages", owner, `type`, name),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def getLatestPackageVersion(
      config: GiteaConfig,
      owner: String,
      `type`: String,
      name: String
  ): GiteaRequest[contract.Package] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.getLatestPackageVersion,
      List("packages", owner, `type`, name, "-", "latest"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.Package](response, StatusCode(200))
    )

  def linkPackage(
      config: GiteaConfig,
      owner: String,
      `type`: String,
      name: String,
      repoName: String
  ): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.linkPackage,
      List("packages", owner, `type`, name, "-", "link", repoName),
      Nil,
      None,
      response => GiteaResponseMapper.decodeUnitAt(response, Set(StatusCode(201)))
    )

  def unlinkPackage(config: GiteaConfig, owner: String, `type`: String, name: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.unlinkPackage,
      List("packages", owner, `type`, name, "-", "unlink"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeUnitAt(response, Set(StatusCode(201)))
    )

  def getPackage(
      config: GiteaConfig,
      owner: String,
      `type`: String,
      name: String,
      version: String
  ): GiteaRequest[contract.Package] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.getPackage,
      List("packages", owner, `type`, name, version),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.Package](response, StatusCode(200))
    )

  def deletePackageVersion(
      config: GiteaConfig,
      owner: String,
      `type`: String,
      name: String,
      version: String
  ): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.deletePackageVersion,
      List("packages", owner, `type`, name, version),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def listPackageFiles(
      config: GiteaConfig,
      owner: String,
      `type`: String,
      name: String,
      version: String
  ): GiteaRequest[Chunk[contract.PackageFile]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.listPackageFiles,
      List("packages", owner, `type`, name, version, "files"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.PackageFile]](response, StatusCode(200))
    )
