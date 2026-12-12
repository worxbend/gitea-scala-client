package io.worxbend.gitea4s.api.generated

import java.time.Instant

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

/** Generated Gitea Issues operations, also reached through `client.issues`, whose `IssuesApi` extends this trait.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a non-success status, on a
  * transport failure or timeout, and on a body that does not decode. A GET or HEAD that fails with a retryable error is
  * retried up to `GiteaConfig.maxRetries` times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set:
  * a transient transport failure, a 429, or a 500/502/503/504. Other methods are sent once. An idempotent write opts in
  * by taking its request from `GeneratedIssuesRequests`, calling `copy(retryable = true)` and running it with
  * [[io.worxbend.gitea4s.http.GiteaRequestRunner]]: `GiteaRequestRunner.fromConfig(config, backend).send(...)`.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a `GiteaError`.
  *
  * Methods returning `Chunk` issue one request and return that single response; they do not follow further pages, even
  * when they take `page` and `limit`.
  *
  * Implement this trait for test doubles only; see the implementation policy in [[io.worxbend.gitea4s.GiteaClient]].
  */
trait IssuesOperations:
  /** Search for issues across the repositories that the user has access to. `GET /repos/issues/search`.
    *
    * @param state State of the issue. Allowed values: `open`, `closed`, `all`.
    * @param labels Comma-separated list of label names. Fetch only issues that have any of these labels. Non existent
    *   labels are discarded.
    * @param milestones Comma-separated list of milestone names. Fetch only issues that have any of these milestones.
    *   Non existent milestones are discarded.
    * @param q Search string
    * @param type Filter by issue type. Allowed values: `issues`, `pulls`.
    * @param since Only show issues updated after the given time (RFC 3339 format)
    * @param before Only show issues updated before the given time (RFC 3339 format)
    * @param assigned Filter issues or pulls assigned to the authenticated user
    * @param created Filter issues or pulls created by the authenticated user
    * @param mentioned Filter issues or pulls mentioning the authenticated user
    * @param reviewRequested Filter pull requests where the authenticated user's review was requested
    * @param reviewed Filter pull requests reviewed by the authenticated user
    * @param owner Filter by repository owner
    * @param createdBy Only show items which were created by the given user
    * @param team Filter by team (requires organization owner parameter)
    * @param page Page number of results to return (1-based)
    * @param limit Number of items per page
    */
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

  /** List comment's attachments. `GET /repos/{owner}/{repo}/issues/comments/{id}/assets`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id id of the comment
    */
  def issueListIssueCommentAttachments(
      owner: String,
      repo: String,
      id: Long
  ): IO[GiteaError, Chunk[contract.Attachment]]

  /** Get a comment attachment. `GET /repos/{owner}/{repo}/issues/comments/{id}/assets/{attachment_id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id id of the comment
    * @param attachmentId id of the attachment to get
    */
  def issueGetIssueCommentAttachment(
      owner: String,
      repo: String,
      id: Long,
      attachmentId: Long
  ): IO[GiteaError, contract.Attachment]

  /** Delete a comment attachment. `DELETE /repos/{owner}/{repo}/issues/comments/{id}/assets/{attachment_id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id id of the comment
    * @param attachmentId id of the attachment to delete
    */
  def issueDeleteIssueCommentAttachment(owner: String, repo: String, id: Long, attachmentId: Long): IO[GiteaError, Unit]

  /** Edit a comment attachment. `PATCH /repos/{owner}/{repo}/issues/comments/{id}/assets/{attachment_id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id id of the comment
    * @param attachmentId id of the attachment to edit
    */
  def issueEditIssueCommentAttachment(
      owner: String,
      repo: String,
      id: Long,
      attachmentId: Long,
      body: contract.EditAttachmentOptions
  ): IO[GiteaError, contract.Attachment]

  /** List issue's attachments. `GET /repos/{owner}/{repo}/issues/{index}/assets`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param index index of the issue
    */
  def issueListIssueAttachments(owner: String, repo: String, index: Long): IO[GiteaError, Chunk[contract.Attachment]]

  /** Get an issue attachment. `GET /repos/{owner}/{repo}/issues/{index}/assets/{attachment_id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param index index of the issue
    * @param attachmentId id of the attachment to get
    */
  def issueGetIssueAttachment(
      owner: String,
      repo: String,
      index: Long,
      attachmentId: Long
  ): IO[GiteaError, contract.Attachment]

  /** Delete an issue attachment. `DELETE /repos/{owner}/{repo}/issues/{index}/assets/{attachment_id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param index index of the issue
    * @param attachmentId id of the attachment to delete
    */
  def issueDeleteIssueAttachment(owner: String, repo: String, index: Long, attachmentId: Long): IO[GiteaError, Unit]

  /** Edit an issue attachment. `PATCH /repos/{owner}/{repo}/issues/{index}/assets/{attachment_id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param index index of the issue
    * @param attachmentId id of the attachment to edit
    */
  def issueEditIssueAttachment(
      owner: String,
      repo: String,
      index: Long,
      attachmentId: Long,
      body: contract.EditAttachmentOptions
  ): IO[GiteaError, contract.Attachment]

  /** Delete a comment. `DELETE /repos/{owner}/{repo}/issues/{index}/comments/{id}`. Deprecated in Gitea's API.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param index this parameter is ignored
    * @param id id of comment to delete
    */
  def issueDeleteCommentDeprecated(owner: String, repo: String, index: Int, id: Long): IO[GiteaError, Unit]

  /** Edit a comment. `PATCH /repos/{owner}/{repo}/issues/{index}/comments/{id}`. `None` when the server answers 204
    * with no body; `Some` for 200. Deprecated in Gitea's API.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param index this parameter is ignored
    * @param id id of the comment to edit
    */
  def issueEditCommentDeprecated(
      owner: String,
      repo: String,
      index: Int,
      id: Long,
      body: contract.EditIssueCommentOption
  ): IO[GiteaError, Option[contract.Comment]]

  /** List all comments and events on an issue. `GET /repos/{owner}/{repo}/issues/{index}/timeline`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param index index of the issue
    * @param since if provided, only comments updated since the specified time are returned.
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    * @param before if provided, only comments updated before the provided time are returned.
    */
  def issueGetCommentsAndTimeline(
      owner: String,
      repo: String,
      index: Long,
      since: Option[Instant] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None,
      before: Option[Instant] = None
  ): IO[GiteaError, Chunk[contract.TimelineComment]]
