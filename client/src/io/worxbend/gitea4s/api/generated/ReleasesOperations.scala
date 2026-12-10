package io.worxbend.gitea4s.api.generated

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.IO

trait ReleasesOperations:
  /** Create a release. `POST /repos/{owner}/{repo}/releases`; fails with GiteaError on a non-success status. */
  def repoCreateRelease(owner: String, repo: String, body: contract.CreateReleaseOption): IO[GiteaError, contract.Release]
  /** Delete a release by tag name. `DELETE /repos/{owner}/{repo}/releases/tags/{tag}`; fails with GiteaError on a non-success status. */
  def repoDeleteReleaseByTag(owner: String, repo: String, tag: String): IO[GiteaError, Unit]
  /** Delete a release. `DELETE /repos/{owner}/{repo}/releases/{id}`; fails with GiteaError on a non-success status. */
  def repoDeleteRelease(owner: String, repo: String, id: Long): IO[GiteaError, Unit]
  /** Update a release. `PATCH /repos/{owner}/{repo}/releases/{id}`; fails with GiteaError on a non-success status. */
  def repoEditRelease(owner: String, repo: String, id: Long, body: contract.EditReleaseOption): IO[GiteaError, contract.Release]
  /** Delete a release attachment. `DELETE /repos/{owner}/{repo}/releases/{id}/assets/{attachment_id}`; fails with GiteaError on a non-success status. */
  def repoDeleteReleaseAttachment(owner: String, repo: String, id: Long, attachmentId: Long): IO[GiteaError, Unit]
  /** Edit a release attachment. `PATCH /repos/{owner}/{repo}/releases/{id}/assets/{attachment_id}`; fails with GiteaError on a non-success status. */
  def repoEditReleaseAttachment(owner: String, repo: String, id: Long, attachmentId: Long, body: contract.EditAttachmentOptions): IO[GiteaError, contract.Attachment]
