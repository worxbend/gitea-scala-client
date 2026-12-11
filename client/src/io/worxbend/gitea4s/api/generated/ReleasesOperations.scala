package io.worxbend.gitea4s.api.generated

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.IO

/** Generated Gitea Releases operations, also reached through `client.releases`, whose `ReleasesApi` extends this trait.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a non-success status, on a
  * transport failure or timeout, and on a body that does not decode. A GET or HEAD that fails with a retryable error is
  * retried up to `GiteaConfig.maxRetries` times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set:
  * a transient transport failure, a 429, or a 500/502/503/504. Other methods are sent once. An idempotent write opts in
  * by taking its request from `GeneratedReleasesRequests`, calling `copy(retryable = true)` and running it with
  * [[io.worxbend.gitea4s.http.GiteaRequestRunner]]: `GiteaRequestRunner.fromConfig(config, backend).send(...)`.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a `GiteaError`.
  *
  * Methods returning `Chunk` issue one request and return that single response; they do not follow further pages, even
  * when they take `page` and `limit`.
  *
  * Implement this trait for test doubles only; see the implementation policy in [[io.worxbend.gitea4s.GiteaClient]].
  */
trait ReleasesOperations:
  /** Create a release. `POST /repos/{owner}/{repo}/releases`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def repoCreateRelease(
      owner: String,
      repo: String,
      body: contract.CreateReleaseOption
  ): IO[GiteaError, contract.Release]
  /** Delete a release by tag name. `DELETE /repos/{owner}/{repo}/releases/tags/{tag}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param tag tag name of the release to delete
    */
  def repoDeleteReleaseByTag(owner: String, repo: String, tag: String): IO[GiteaError, Unit]
  /** Delete a release. `DELETE /repos/{owner}/{repo}/releases/{id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id id of the release to delete
    */
  def repoDeleteRelease(owner: String, repo: String, id: Long): IO[GiteaError, Unit]
  /** Update a release. `PATCH /repos/{owner}/{repo}/releases/{id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id id of the release to edit
    */
  def repoEditRelease(
      owner: String,
      repo: String,
      id: Long,
      body: contract.EditReleaseOption
  ): IO[GiteaError, contract.Release]
  /** Delete a release attachment. `DELETE /repos/{owner}/{repo}/releases/{id}/assets/{attachment_id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id id of the release
    * @param attachmentId id of the attachment to delete
    */
  def repoDeleteReleaseAttachment(owner: String, repo: String, id: Long, attachmentId: Long): IO[GiteaError, Unit]
  /** Edit a release attachment. `PATCH /repos/{owner}/{repo}/releases/{id}/assets/{attachment_id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id id of the release
    * @param attachmentId id of the attachment to edit
    */
  def repoEditReleaseAttachment(
      owner: String,
      repo: String,
      id: Long,
      attachmentId: Long,
      body: contract.EditAttachmentOptions
  ): IO[GiteaError, contract.Attachment]
