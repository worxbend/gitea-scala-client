package io.worxbend.gitea4s.internal.generated

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.api.generated.PackagesOperations
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.GeneratedPackagesRequests
import io.worxbend.gitea4s.internal.GiteaRequestExecutor
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

private[gitea4s] trait LivePackagesOperations extends PackagesOperations:
  protected def config: GiteaConfig
  protected def executor: GiteaRequestExecutor

  override def listPackages(
      owner: String,
      page: Option[Int],
      limit: Option[Int],
      `type`: Option[contract.PackageType],
      q: Option[String]
  ): IO[GiteaError, Chunk[contract.Package]] =
    executor.send(
      GeneratedPackagesRequests.listPackages(config, owner = owner, page = page, limit = limit, `type` = `type`, q = q)
    )

  override def listPackageVersions(
      owner: String,
      `type`: String,
      name: String,
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.Package]] =
    executor.send(
      GeneratedPackagesRequests.listPackageVersions(
        config,
        owner = owner,
        `type` = `type`,
        name = name,
        page = page,
        limit = limit
      )
    )

  override def deletePackage(owner: String, `type`: String, name: String): IO[GiteaError, Unit] =
    executor.send(GeneratedPackagesRequests.deletePackage(config, owner = owner, `type` = `type`, name = name))

  override def getLatestPackageVersion(owner: String, `type`: String, name: String): IO[GiteaError, contract.Package] =
    executor.send(
      GeneratedPackagesRequests.getLatestPackageVersion(config, owner = owner, `type` = `type`, name = name)
    )

  override def linkPackage(owner: String, `type`: String, name: String, repoName: String): IO[GiteaError, Unit] =
    executor.send(
      GeneratedPackagesRequests.linkPackage(config, owner = owner, `type` = `type`, name = name, repoName = repoName)
    )

  override def unlinkPackage(owner: String, `type`: String, name: String): IO[GiteaError, Unit] =
    executor.send(GeneratedPackagesRequests.unlinkPackage(config, owner = owner, `type` = `type`, name = name))

  override def getPackage(
      owner: String,
      `type`: String,
      name: String,
      version: String
  ): IO[GiteaError, contract.Package] =
    executor.send(
      GeneratedPackagesRequests.getPackage(config, owner = owner, `type` = `type`, name = name, version = version)
    )

  override def deletePackageVersion(
      owner: String,
      `type`: String,
      name: String,
      version: String
  ): IO[GiteaError, Unit] =
    executor.send(
      GeneratedPackagesRequests.deletePackageVersion(
        config,
        owner = owner,
        `type` = `type`,
        name = name,
        version = version
      )
    )

  override def listPackageFiles(
      owner: String,
      `type`: String,
      name: String,
      version: String
  ): IO[GiteaError, Chunk[contract.PackageFile]] =
    executor.send(
      GeneratedPackagesRequests.listPackageFiles(config, owner = owner, `type` = `type`, name = name, version = version)
    )
