package io.worxbend.gitea4s.internal.generated

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.api.generated.IssuesOperations
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.GeneratedIssuesRequests
import io.worxbend.gitea4s.internal.GiteaRequestExecutor
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

trait LiveIssuesOperations extends IssuesOperations:
  protected def config: GiteaConfig
  protected def executor: GiteaRequestExecutor

  override def issueSearchIssues(
      state: Option[contract.IssueSearchState],
      labels: Option[String],
      milestones: Option[String],
      q: Option[String],
      `type`: Option[contract.IssueSearchType],
      since: Option[java.time.Instant],
      before: Option[java.time.Instant],
      assigned: Option[Boolean],
      created: Option[Boolean],
      mentioned: Option[Boolean],
      reviewRequested: Option[Boolean],
      reviewed: Option[Boolean],
      owner: Option[String],
      createdBy: Option[String],
      team: Option[String],
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.Issue]] =
    executor.send(
      GeneratedIssuesRequests.issueSearchIssues(
        config,
        state,
        labels,
        milestones,
        q,
        `type`,
        since,
        before,
        assigned,
        created,
        mentioned,
        reviewRequested,
        reviewed,
        owner,
        createdBy,
        team,
        page,
        limit
      )
    )

  override def issueListIssueCommentAttachments(
      owner: String,
      repo: String,
      id: Long
  ): IO[GiteaError, Chunk[contract.Attachment]] =
    executor.send(GeneratedIssuesRequests.issueListIssueCommentAttachments(config, owner, repo, id))

  override def issueGetIssueCommentAttachment(
      owner: String,
      repo: String,
      id: Long,
      attachmentId: Long
  ): IO[GiteaError, contract.Attachment] =
    executor.send(GeneratedIssuesRequests.issueGetIssueCommentAttachment(config, owner, repo, id, attachmentId))

  override def issueDeleteIssueCommentAttachment(
      owner: String,
      repo: String,
      id: Long,
      attachmentId: Long
  ): IO[GiteaError, Unit] =
    executor.send(GeneratedIssuesRequests.issueDeleteIssueCommentAttachment(config, owner, repo, id, attachmentId))

  override def issueEditIssueCommentAttachment(
      owner: String,
      repo: String,
      id: Long,
      attachmentId: Long,
      body: contract.EditAttachmentOptions
  ): IO[GiteaError, contract.Attachment] =
    executor.send(GeneratedIssuesRequests.issueEditIssueCommentAttachment(config, owner, repo, id, attachmentId, body))

  override def issueListIssueAttachments(
      owner: String,
      repo: String,
      index: Long
  ): IO[GiteaError, Chunk[contract.Attachment]] =
    executor.send(GeneratedIssuesRequests.issueListIssueAttachments(config, owner, repo, index))

  override def issueGetIssueAttachment(
      owner: String,
      repo: String,
      index: Long,
      attachmentId: Long
  ): IO[GiteaError, contract.Attachment] =
    executor.send(GeneratedIssuesRequests.issueGetIssueAttachment(config, owner, repo, index, attachmentId))

  override def issueDeleteIssueAttachment(
      owner: String,
      repo: String,
      index: Long,
      attachmentId: Long
  ): IO[GiteaError, Unit] =
    executor.send(GeneratedIssuesRequests.issueDeleteIssueAttachment(config, owner, repo, index, attachmentId))

  override def issueEditIssueAttachment(
      owner: String,
      repo: String,
      index: Long,
      attachmentId: Long,
      body: contract.EditAttachmentOptions
  ): IO[GiteaError, contract.Attachment] =
    executor.send(GeneratedIssuesRequests.issueEditIssueAttachment(config, owner, repo, index, attachmentId, body))

  override def issueDeleteCommentDeprecated(owner: String, repo: String, index: Int, id: Long): IO[GiteaError, Unit] =
    executor.send(GeneratedIssuesRequests.issueDeleteCommentDeprecated(config, owner, repo, index, id))

  override def issueEditCommentDeprecated(
      owner: String,
      repo: String,
      index: Int,
      id: Long,
      body: contract.EditIssueCommentOption
  ): IO[GiteaError, Option[contract.Comment]] =
    executor.send(GeneratedIssuesRequests.issueEditCommentDeprecated(config, owner, repo, index, id, body))

  override def issueGetCommentsAndTimeline(
      owner: String,
      repo: String,
      index: Long,
      since: Option[java.time.Instant],
      page: Option[Int],
      limit: Option[Int],
      before: Option[java.time.Instant]
  ): IO[GiteaError, Chunk[contract.TimelineComment]] =
    executor.send(
      GeneratedIssuesRequests.issueGetCommentsAndTimeline(config, owner, repo, index, since, page, limit, before)
    )
