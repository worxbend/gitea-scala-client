package io.worxbend.gitea4s.api

import io.worxbend.gitea4s.api.generated.ReleasesOperations
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.ReleaseListParams
import io.worxbend.gitea4s.model.{AttachmentUpload, Release, ReleaseAsset, contract}
import zio.{Chunk, IO}
import zio.stream.ZStream

/** Release and release-asset operations, reached through `client.releases`.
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
  * Methods returning `Chunk` issue one request and return that single
  * response; they do not follow further pages.
  *
  * Implement this trait for test doubles only; see the implementation policy in [[io.worxbend.gitea4s.GiteaClient]].
  */
trait ReleasesApi extends ReleasesOperations:
  /** Uploads an attachment to release `id`. `POST /repos/{owner}/{repo}/releases/{id}/assets`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param id numeric release ID (corresponding to `releaseId` on [[assets]] and [[asset]])
    * @param upload attachment file name and byte payload
    * @param name optional attachment name overriding `upload.fileName`
    */
  def createAttachment(
      owner: String,
      repo: String,
      id: Long,
      upload: AttachmentUpload,
      name: Option[String] = None
  ): IO[GiteaError, contract.Attachment]

  /** Streams releases for a repository. `GET /repos/{owner}/{repo}/releases`.
    *
    * Pages lazily starting at `params.page` (page 1 when absent), stopping on an empty page or when the server reports
    * no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param params optional draft, pre-release, and page filters
    */
  def list(
      owner: String,
      repo: String,
      params: ReleaseListParams = ReleaseListParams.default
  ): ZStream[Any, GiteaError, Release]

  /** Fetches a release by ID. `GET /repos/{owner}/{repo}/releases/{id}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param id numeric release ID
    */
  def get(owner: String, repo: String, id: Long): IO[GiteaError, Release]

  /** Fetches the latest release of a repository. `GET /repos/{owner}/{repo}/releases/latest`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def latest(owner: String, repo: String): IO[GiteaError, Release]

  /** Fetches a release by tag name. `GET /repos/{owner}/{repo}/releases/tags/{tag}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param tag Git tag name of the release
    */
  def byTag(owner: String, repo: String, tag: String): IO[GiteaError, Release]

  /** Lists all attachments for a release. `GET /repos/{owner}/{repo}/releases/{id}/assets`.
    *
    * Issues one request and returns a `Chunk` of all attachments on the release (the endpoint is not paginated).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param releaseId numeric release ID (`id` in the path; see `id` on [[createAttachment]])
    */
  def assets(owner: String, repo: String, releaseId: Long): IO[GiteaError, Chunk[ReleaseAsset]]

  /** Fetches a single release attachment. `GET /repos/{owner}/{repo}/releases/{id}/assets/{attachment_id}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param releaseId numeric release ID (`id` in the path)
    * @param assetId numeric attachment ID (`attachment_id` in the path)
    */
  def asset(owner: String, repo: String, releaseId: Long, assetId: Long): IO[GiteaError, ReleaseAsset]
