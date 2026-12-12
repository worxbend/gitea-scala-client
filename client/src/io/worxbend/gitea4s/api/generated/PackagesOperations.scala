package io.worxbend.gitea4s.api.generated

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

/** Generated Gitea Packages operations, served as `client.packages`.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a non-success status, on a
  * transport failure or timeout, and on a body that does not decode. A GET or HEAD that fails with a retryable error is
  * retried up to `GiteaConfig.maxRetries` times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set:
  * a transient transport failure, a 429, or a 500/502/503/504. Other methods are sent once. An idempotent write opts in
  * by taking its request from `GeneratedPackagesRequests`, calling `copy(retryable = true)` and running it with
  * [[io.worxbend.gitea4s.http.GiteaRequestRunner]]: `GiteaRequestRunner.fromConfig(config, backend).send(...)`.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a `GiteaError`.
  *
  * Methods returning `Chunk` issue one request and return that single response; they do not follow further pages, even
  * when they take `page` and `limit`.
  *
  * Implement this trait for test doubles only; see the implementation policy in [[io.worxbend.gitea4s.GiteaClient]].
  */
trait PackagesOperations:
  /** Gets all packages of an owner. `GET /packages/{owner}`.
    *
    * @param owner owner of the packages
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    * @param type package type filter. Allowed values: `alpine`, `cargo`, `chef`, `composer`, `conan`, `conda`,
    *   `container`, `cran`, `debian`, `generic`, `go`, `helm`, `maven`, `npm`, `nuget`, `pub`, `pypi`, `rpm`,
    *   `rubygems`, `swift`, `terraform`, `vagrant`.
    * @param q name filter
    */
  def listPackages(
      owner: String,
      page: Option[Int] = None,
      limit: Option[Int] = None,
      `type`: Option[contract.PackageType] = None,
      q: Option[String] = None
  ): IO[GiteaError, Chunk[contract.Package]]

  /** Gets all versions of a package. `GET /packages/{owner}/{type}/{name}`.
    *
    * @param owner owner of the package
    * @param type type of the package
    * @param name name of the package
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def listPackageVersions(
      owner: String,
      `type`: String,
      name: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Package]]

  /** Delete a package. `DELETE /packages/{owner}/{type}/{name}`.
    *
    * @param owner owner of the package
    * @param type type of the package
    * @param name name of the package
    */
  def deletePackage(owner: String, `type`: String, name: String): IO[GiteaError, Unit]

  /** Gets the latest version of a package. `GET /packages/{owner}/{type}/{name}/-/latest`.
    *
    * @param owner owner of the package
    * @param type type of the package
    * @param name name of the package
    */
  def getLatestPackageVersion(owner: String, `type`: String, name: String): IO[GiteaError, contract.Package]

  /** Link a package to a repository. `POST /packages/{owner}/{type}/{name}/-/link/{repo_name}`.
    *
    * @param owner owner of the package
    * @param type type of the package
    * @param name name of the package
    * @param repoName name of the repository to link.
    */
  def linkPackage(owner: String, `type`: String, name: String, repoName: String): IO[GiteaError, Unit]

  /** Unlink a package from a repository. `POST /packages/{owner}/{type}/{name}/-/unlink`.
    *
    * @param owner owner of the package
    * @param type type of the package
    * @param name name of the package
    */
  def unlinkPackage(owner: String, `type`: String, name: String): IO[GiteaError, Unit]

  /** Gets a package. `GET /packages/{owner}/{type}/{name}/{version}`.
    *
    * @param owner owner of the package
    * @param type type of the package
    * @param name name of the package
    * @param version version of the package
    */
  def getPackage(owner: String, `type`: String, name: String, version: String): IO[GiteaError, contract.Package]

  /** Delete a package version. `DELETE /packages/{owner}/{type}/{name}/{version}`.
    *
    * @param owner owner of the package
    * @param type type of the package
    * @param name name of the package
    * @param version version of the package
    */
  def deletePackageVersion(owner: String, `type`: String, name: String, version: String): IO[GiteaError, Unit]

  /** Gets all files of a package. `GET /packages/{owner}/{type}/{name}/{version}/files`.
    *
    * @param owner owner of the package
    * @param type type of the package
    * @param name name of the package
    * @param version version of the package
    */
  def listPackageFiles(
      owner: String,
      `type`: String,
      name: String,
      version: String
  ): IO[GiteaError, Chunk[contract.PackageFile]]
