package io.worxbend.gitea4s.api.generated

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
trait PackagesOperations:
  /** Gets all packages of an owner. `GET /packages/{owner}`. */
  def listPackages(
      owner: String,
      page: Option[Int] = None,
      limit: Option[Int] = None,
      `type`: Option[contract.PackageType] = None,
      q: Option[String] = None
  ): IO[GiteaError, Chunk[contract.Package]]
  /** Gets all versions of a package. `GET /packages/{owner}/{type}/{name}`. */
  def listPackageVersions(
      owner: String,
      `type`: String,
      name: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Package]]
  /** Delete a package. `DELETE /packages/{owner}/{type}/{name}`. */
  def deletePackage(owner: String, `type`: String, name: String): IO[GiteaError, Unit]
  /** Gets the latest version of a package. `GET /packages/{owner}/{type}/{name}/-/latest`. */
  def getLatestPackageVersion(owner: String, `type`: String, name: String): IO[GiteaError, contract.Package]
  /** Link a package to a repository. `POST /packages/{owner}/{type}/{name}/-/link/{repo_name}`. */
  def linkPackage(owner: String, `type`: String, name: String, repoName: String): IO[GiteaError, Unit]
  /** Unlink a package from a repository. `POST /packages/{owner}/{type}/{name}/-/unlink`. */
  def unlinkPackage(owner: String, `type`: String, name: String): IO[GiteaError, Unit]
  /** Gets a package. `GET /packages/{owner}/{type}/{name}/{version}`. */
  def getPackage(owner: String, `type`: String, name: String, version: String): IO[GiteaError, contract.Package]
  /** Delete a package version. `DELETE /packages/{owner}/{type}/{name}/{version}`. */
  def deletePackageVersion(owner: String, `type`: String, name: String, version: String): IO[GiteaError, Unit]
  /** Gets all files of a package. `GET /packages/{owner}/{type}/{name}/{version}/files`. */
  def listPackageFiles(
      owner: String,
      `type`: String,
      name: String,
      version: String
  ): IO[GiteaError, Chunk[contract.PackageFile]]
