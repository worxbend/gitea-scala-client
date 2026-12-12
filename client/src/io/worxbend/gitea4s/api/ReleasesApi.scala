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
  */
trait ReleasesApi extends ReleasesOperations:
  /** Uploads an attachment to release `id` (`id` is the release ID, corresponding to `releaseId` on [[assets]] and
    * [[asset]]).
    */
  def createAttachment(
      owner: String,
      repo: String,
      id: Long,
      upload: AttachmentUpload,
      name: Option[String] = None
  ): IO[GiteaError, contract.Attachment]

  def list(
      owner: String,
      repo: String,
      params: ReleaseListParams = ReleaseListParams.default
  ): ZStream[Any, GiteaError, Release]

  def get(owner: String, repo: String, id: Long): IO[GiteaError, Release]

  def latest(owner: String, repo: String): IO[GiteaError, Release]

  def byTag(owner: String, repo: String, tag: String): IO[GiteaError, Release]

  def assets(owner: String, repo: String, releaseId: Long): IO[GiteaError, Chunk[ReleaseAsset]]

  def asset(owner: String, repo: String, releaseId: Long, assetId: Long): IO[GiteaError, ReleaseAsset]
