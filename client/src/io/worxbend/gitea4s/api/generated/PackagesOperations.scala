package io.worxbend.gitea4s.api.generated

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.IO

trait PackagesOperations:
  /** Gets all packages of an owner. `GET /packages/{owner}`; fails with GiteaError on a non-success status. */
  def listPackages(owner: String, page: Option[Int] = None, limit: Option[Int] = None, `type`: Option[contract.PackageType] = None, q: Option[String] = None): IO[GiteaError, zio.Chunk[contract.Package]]
  /** Gets all versions of a package. `GET /packages/{owner}/{type}/{name}`; fails with GiteaError on a non-success status. */
  def listPackageVersions(owner: String, `type`: String, name: String, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Package]]
  /** Delete a package. `DELETE /packages/{owner}/{type}/{name}`; fails with GiteaError on a non-success status. */
  def deletePackage(owner: String, `type`: String, name: String): IO[GiteaError, Unit]
  /** Gets the latest version of a package. `GET /packages/{owner}/{type}/{name}/-/latest`; fails with GiteaError on a non-success status. */
  def getLatestPackageVersion(owner: String, `type`: String, name: String): IO[GiteaError, contract.Package]
  /** Link a package to a repository. `POST /packages/{owner}/{type}/{name}/-/link/{repo_name}`; fails with GiteaError on a non-success status. */
  def linkPackage(owner: String, `type`: String, name: String, repoName: String): IO[GiteaError, Unit]
  /** Unlink a package from a repository. `POST /packages/{owner}/{type}/{name}/-/unlink`; fails with GiteaError on a non-success status. */
  def unlinkPackage(owner: String, `type`: String, name: String): IO[GiteaError, Unit]
  /** Gets a package. `GET /packages/{owner}/{type}/{name}/{version}`; fails with GiteaError on a non-success status. */
  def getPackage(owner: String, `type`: String, name: String, version: String): IO[GiteaError, contract.Package]
  /** Delete a package version. `DELETE /packages/{owner}/{type}/{name}/{version}`; fails with GiteaError on a non-success status. */
  def deletePackageVersion(owner: String, `type`: String, name: String, version: String): IO[GiteaError, Unit]
  /** Gets all files of a package. `GET /packages/{owner}/{type}/{name}/{version}/files`; fails with GiteaError on a non-success status. */
  def listPackageFiles(owner: String, `type`: String, name: String, version: String): IO[GiteaError, zio.Chunk[contract.PackageFile]]
