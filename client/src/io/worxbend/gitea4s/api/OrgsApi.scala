package io.worxbend.gitea4s.api

import io.worxbend.gitea4s.api.generated.OrgsOperations
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.RepoListParams
import io.worxbend.gitea4s.model.{CreateRepoOption, Organization, Repository, User}
import zio.IO
import zio.stream.ZStream

/** Organization operations, reached through `client.orgs`: organization
  * metadata, members and public members, and organization repositories.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a
  * non-success status, on a transport failure or timeout, and on a body that does not decode.
  * A GET or HEAD that fails with a retryable error is retried up to `GiteaConfig.maxRetries`
  * times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set: a transient
  * transport failure, a 429, or a 500/502/503/504. Other methods are sent once.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a
  * `GiteaError`.
  *
  * Methods returning `ZStream` page through the collection lazily: one request
  * per page, starting at `params.page` (the first page when absent or when the
  * method takes no params), stopping on an empty page or when the server
  * reports no next page. Each page is a separate read of a live collection, so
  * concurrent writes can make an item repeat or be skipped.
  *
  * Methods returning `Chunk` issue one request and return that single response; they do not follow further pages, even
  * when they take `page` and `limit`.
  *
  * Implement this trait for test doubles only; see the implementation policy in [[io.worxbend.gitea4s.GiteaClient]].
  */
trait OrgsApi extends OrgsOperations:
  /** Creates a repository owned by the organization. `POST /orgs/{org}/repos`.
    *
    * @param org name of the organization
    * @param body repository creation options
    */
  def createRepository(org: String, body: CreateRepoOption): IO[GiteaError, Repository]

  /** Creates a repository via the legacy `POST /org/{org}/repos` route; prefer [[createRepository]].
    *
    * @param org name of the organization
    * @param body repository creation options
    */
  def createRepositoryLegacy(org: String, body: CreateRepoOption): IO[GiteaError, Repository]

  /** Deletes all repositories in the organization. `DELETE /orgs/{org}/repos`. This operation is irreversible.
    *
    * @param org name of the organization
    */
  def deleteAllRepositories(org: String): IO[GiteaError, Unit]

  /** Fetches organization metadata. `GET /orgs/{org}`.
    *
    * @param org name of the organization
    */
  def get(org: String): IO[GiteaError, Organization]

  /** Streams all visible members of the organization. `GET /orgs/{org}/members`.
    *
    * Pages lazily from page 1 using `GiteaConfig.pageSize` as `limit`, stopping on an empty page or when the server
    * reports no next page.
    *
    * @param org name of the organization
    */
  def members(org: String): ZStream[Any, GiteaError, User]

  /** Streams public members of the organization. `GET /orgs/{org}/public_members`.
    *
    * Pages lazily from page 1 using `GiteaConfig.pageSize` as `limit`, stopping on an empty page or when the server
    * reports no next page.
    *
    * @param org name of the organization
    */
  def publicMembers(org: String): ZStream[Any, GiteaError, User]

  /** Streams repositories owned by the organization. `GET /orgs/{org}/repos`.
    *
    * Pages lazily starting at `params.page` (page 1 when absent), stopping on an empty page or when the server reports
    * no next page.
    *
    * @param org name of the organization
    * @param params optional paging parameters
    */
  def repos(org: String, params: RepoListParams = RepoListParams.default): ZStream[Any, GiteaError, Repository]
