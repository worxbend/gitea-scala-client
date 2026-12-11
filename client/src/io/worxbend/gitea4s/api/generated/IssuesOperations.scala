package io.worxbend.gitea4s.api.generated

import java.time.Instant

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
trait IssuesOperations:
  /** Search for issues across the repositories that the user has access to. `GET /repos/issues/search`. */
  def issueSearchIssues(
      state: Option[contract.IssueSearchState] = None,
      labels: Option[String] = None,
      milestones: Option[String] = None,
      q: Option[String] = None,
      `type`: Option[contract.IssueSearchType] = None,
      since: Option[Instant] = None,
      before: Option[Instant] = None,
      assigned: Option[Boolean] = None,
      created: Option[Boolean] = None,
      mentioned: Option[Boolean] = None,
      reviewRequested: Option[Boolean] = None,
      reviewed: Option[Boolean] = None,
      owner: Option[String] = None,
      createdBy: Option[String] = None,
      team: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Issue]]
  /** List comment's attachments. `GET /repos/{owner}/{repo}/issues/comments/{id}/assets`. */
  def issueListIssueCommentAttachments(
      owner: String,
      repo: String,
      id: Long
  ): IO[GiteaError, Chunk[contract.Attachment]]
  /** Get a comment attachment. `GET /repos/{owner}/{repo}/issues/comments/{id}/assets/{attachment_id}`. */
  def issueGetIssueCommentAttachment(
      owner: String,
      repo: String,
      id: Long,
      attachmentId: Long
  ): IO[GiteaError, contract.Attachment]
  /** Delete a comment attachment. `DELETE /repos/{owner}/{repo}/issues/comments/{id}/assets/{attachment_id}`. */
  def issueDeleteIssueCommentAttachment(owner: String, repo: String, id: Long, attachmentId: Long): IO[GiteaError, Unit]
  /** Edit a comment attachment. `PATCH /repos/{owner}/{repo}/issues/comments/{id}/assets/{attachment_id}`. */
  def issueEditIssueCommentAttachment(
      owner: String,
      repo: String,
      id: Long,
      attachmentId: Long,
      body: contract.EditAttachmentOptions
  ): IO[GiteaError, contract.Attachment]
  /** List issue's attachments. `GET /repos/{owner}/{repo}/issues/{index}/assets`. */
  def issueListIssueAttachments(owner: String, repo: String, index: Long): IO[GiteaError, Chunk[contract.Attachment]]
  /** Get an issue attachment. `GET /repos/{owner}/{repo}/issues/{index}/assets/{attachment_id}`. */
  def issueGetIssueAttachment(
      owner: String,
      repo: String,
      index: Long,
      attachmentId: Long
  ): IO[GiteaError, contract.Attachment]
  /** Delete an issue attachment. `DELETE /repos/{owner}/{repo}/issues/{index}/assets/{attachment_id}`. */
  def issueDeleteIssueAttachment(owner: String, repo: String, index: Long, attachmentId: Long): IO[GiteaError, Unit]
  /** Edit an issue attachment. `PATCH /repos/{owner}/{repo}/issues/{index}/assets/{attachment_id}`. */
  def issueEditIssueAttachment(
      owner: String,
      repo: String,
      index: Long,
      attachmentId: Long,
      body: contract.EditAttachmentOptions
  ): IO[GiteaError, contract.Attachment]
  /** Delete a comment. `DELETE /repos/{owner}/{repo}/issues/{index}/comments/{id}`. */
  def issueDeleteCommentDeprecated(owner: String, repo: String, index: Int, id: Long): IO[GiteaError, Unit]
  /** Edit a comment. `PATCH /repos/{owner}/{repo}/issues/{index}/comments/{id}`. `None` when the server answers 204
    * with no body; `Some` for 200.
    */
  def issueEditCommentDeprecated(
      owner: String,
      repo: String,
      index: Int,
      id: Long,
      body: contract.EditIssueCommentOption
  ): IO[GiteaError, Option[contract.Comment]]
  /** List all comments and events on an issue. `GET /repos/{owner}/{repo}/issues/{index}/timeline`. */
  def issueGetCommentsAndTimeline(
      owner: String,
      repo: String,
      index: Long,
      since: Option[Instant] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None,
      before: Option[Instant] = None
  ): IO[GiteaError, Chunk[contract.TimelineComment]]
