package io.worxbend.gitea4s.api.generated

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.IO

trait IssuesOperations:
  /** Search for issues across the repositories that the user has access to. `GET /repos/issues/search`; fails with GiteaError on a non-success status. */
  def issueSearchIssues(state: Option[contract.IssueSearchState] = None, labels: Option[String] = None, milestones: Option[String] = None, q: Option[String] = None, `type`: Option[contract.IssueSearchType] = None, since: Option[java.time.Instant] = None, before: Option[java.time.Instant] = None, assigned: Option[Boolean] = None, created: Option[Boolean] = None, mentioned: Option[Boolean] = None, reviewRequested: Option[Boolean] = None, reviewed: Option[Boolean] = None, owner: Option[String] = None, createdBy: Option[String] = None, team: Option[String] = None, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Issue]]
  /** List comment's attachments. `GET /repos/{owner}/{repo}/issues/comments/{id}/assets`; fails with GiteaError on a non-success status. */
  def issueListIssueCommentAttachments(owner: String, repo: String, id: Long): IO[GiteaError, zio.Chunk[contract.Attachment]]
  /** Get a comment attachment. `GET /repos/{owner}/{repo}/issues/comments/{id}/assets/{attachment_id}`; fails with GiteaError on a non-success status. */
  def issueGetIssueCommentAttachment(owner: String, repo: String, id: Long, attachmentId: Long): IO[GiteaError, contract.Attachment]
  /** Delete a comment attachment. `DELETE /repos/{owner}/{repo}/issues/comments/{id}/assets/{attachment_id}`; fails with GiteaError on a non-success status. */
  def issueDeleteIssueCommentAttachment(owner: String, repo: String, id: Long, attachmentId: Long): IO[GiteaError, Unit]
  /** Edit a comment attachment. `PATCH /repos/{owner}/{repo}/issues/comments/{id}/assets/{attachment_id}`; fails with GiteaError on a non-success status. */
  def issueEditIssueCommentAttachment(owner: String, repo: String, id: Long, attachmentId: Long, body: contract.EditAttachmentOptions): IO[GiteaError, contract.Attachment]
  /** List issue's attachments. `GET /repos/{owner}/{repo}/issues/{index}/assets`; fails with GiteaError on a non-success status. */
  def issueListIssueAttachments(owner: String, repo: String, index: Long): IO[GiteaError, zio.Chunk[contract.Attachment]]
  /** Get an issue attachment. `GET /repos/{owner}/{repo}/issues/{index}/assets/{attachment_id}`; fails with GiteaError on a non-success status. */
  def issueGetIssueAttachment(owner: String, repo: String, index: Long, attachmentId: Long): IO[GiteaError, contract.Attachment]
  /** Delete an issue attachment. `DELETE /repos/{owner}/{repo}/issues/{index}/assets/{attachment_id}`; fails with GiteaError on a non-success status. */
  def issueDeleteIssueAttachment(owner: String, repo: String, index: Long, attachmentId: Long): IO[GiteaError, Unit]
  /** Edit an issue attachment. `PATCH /repos/{owner}/{repo}/issues/{index}/assets/{attachment_id}`; fails with GiteaError on a non-success status. */
  def issueEditIssueAttachment(owner: String, repo: String, index: Long, attachmentId: Long, body: contract.EditAttachmentOptions): IO[GiteaError, contract.Attachment]
  /** Delete a comment. `DELETE /repos/{owner}/{repo}/issues/{index}/comments/{id}`; fails with GiteaError on a non-success status. */
  def issueDeleteCommentDeprecated(owner: String, repo: String, index: Int, id: Long): IO[GiteaError, Unit]
  /** Edit a comment. `PATCH /repos/{owner}/{repo}/issues/{index}/comments/{id}`; fails with GiteaError on a non-success status. */
  def issueEditCommentDeprecated(owner: String, repo: String, index: Int, id: Long, body: contract.EditIssueCommentOption): IO[GiteaError, Option[contract.Comment]]
  /** List all comments and events on an issue. `GET /repos/{owner}/{repo}/issues/{index}/timeline`; fails with GiteaError on a non-success status. */
  def issueGetCommentsAndTimeline(owner: String, repo: String, index: Long, since: Option[java.time.Instant] = None, page: Option[Int] = None, limit: Option[Int] = None, before: Option[java.time.Instant] = None): IO[GiteaError, zio.Chunk[contract.TimelineComment]]
