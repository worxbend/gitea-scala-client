package io.worxbend.gitea4s.internal.generated

import java.time.Instant

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.api.generated.IssuesOperations
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.GeneratedIssuesRequests
import io.worxbend.gitea4s.internal.GiteaRequestExecutor
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

private[gitea4s] trait LiveIssuesOperations extends IssuesOperations:
  protected def config: GiteaConfig
  protected def executor: GiteaRequestExecutor

  override def issueSearchIssues(
      state: Option[contract.IssueSearchState],
      labels: Option[String],
      milestones: Option[String],
      q: Option[String],
      `type`: Option[contract.IssueSearchType],
      since: Option[Instant],
      before: Option[Instant],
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
        state = state,
        labels = labels,
        milestones = milestones,
        q = q,
        `type` = `type`,
        since = since,
        before = before,
        assigned = assigned,
        created = created,
        mentioned = mentioned,
        reviewRequested = reviewRequested,
        reviewed = reviewed,
        owner = owner,
        createdBy = createdBy,
        team = team,
        page = page,
        limit = limit
      )
    )

  override def issueListIssueCommentAttachments(
      owner: String,
      repo: String,
      id: Long
  ): IO[GiteaError, Chunk[contract.Attachment]] =
    executor.send(GeneratedIssuesRequests.issueListIssueCommentAttachments(config, owner = owner, repo = repo, id = id))

  override def issueGetIssueCommentAttachment(
      owner: String,
      repo: String,
      id: Long,
      attachmentId: Long
  ): IO[GiteaError, contract.Attachment] =
    executor.send(
      GeneratedIssuesRequests.issueGetIssueCommentAttachment(
        config,
        owner = owner,
        repo = repo,
        id = id,
        attachmentId = attachmentId
      )
    )

  override def issueDeleteIssueCommentAttachment(
      owner: String,
      repo: String,
      id: Long,
      attachmentId: Long
  ): IO[GiteaError, Unit] =
    executor.send(
      GeneratedIssuesRequests.issueDeleteIssueCommentAttachment(
        config,
        owner = owner,
        repo = repo,
        id = id,
        attachmentId = attachmentId
      )
    )

  override def issueEditIssueCommentAttachment(
      owner: String,
      repo: String,
      id: Long,
      attachmentId: Long,
      body: contract.EditAttachmentOptions
  ): IO[GiteaError, contract.Attachment] =
    executor.send(
      GeneratedIssuesRequests.issueEditIssueCommentAttachment(
        config,
        owner = owner,
        repo = repo,
        id = id,
        attachmentId = attachmentId,
        body = body
      )
    )

  override def issueListIssueAttachments(
      owner: String,
      repo: String,
      index: Long
  ): IO[GiteaError, Chunk[contract.Attachment]] =
    executor.send(GeneratedIssuesRequests.issueListIssueAttachments(config, owner = owner, repo = repo, index = index))

  override def issueGetIssueAttachment(
      owner: String,
      repo: String,
      index: Long,
      attachmentId: Long
  ): IO[GiteaError, contract.Attachment] =
    executor.send(
      GeneratedIssuesRequests.issueGetIssueAttachment(
        config,
        owner = owner,
        repo = repo,
        index = index,
        attachmentId = attachmentId
      )
    )

  override def issueDeleteIssueAttachment(
      owner: String,
      repo: String,
      index: Long,
      attachmentId: Long
  ): IO[GiteaError, Unit] =
    executor.send(
      GeneratedIssuesRequests.issueDeleteIssueAttachment(
        config,
        owner = owner,
        repo = repo,
        index = index,
        attachmentId = attachmentId
      )
    )

  override def issueEditIssueAttachment(
      owner: String,
      repo: String,
      index: Long,
      attachmentId: Long,
      body: contract.EditAttachmentOptions
  ): IO[GiteaError, contract.Attachment] =
    executor.send(
      GeneratedIssuesRequests.issueEditIssueAttachment(
        config,
        owner = owner,
        repo = repo,
        index = index,
        attachmentId = attachmentId,
        body = body
      )
    )

  override def issueDeleteCommentDeprecated(owner: String, repo: String, index: Int, id: Long): IO[GiteaError, Unit] =
    executor.send(
      GeneratedIssuesRequests.issueDeleteCommentDeprecated(config, owner = owner, repo = repo, index = index, id = id)
    )

  override def issueEditCommentDeprecated(
      owner: String,
      repo: String,
      index: Int,
      id: Long,
      body: contract.EditIssueCommentOption
  ): IO[GiteaError, Option[contract.Comment]] =
    executor.send(
      GeneratedIssuesRequests.issueEditCommentDeprecated(
        config,
        owner = owner,
        repo = repo,
        index = index,
        id = id,
        body = body
      )
    )

  override def issueGetCommentsAndTimeline(
      owner: String,
      repo: String,
      index: Long,
      since: Option[Instant],
      page: Option[Int],
      limit: Option[Int],
      before: Option[Instant]
  ): IO[GiteaError, Chunk[contract.TimelineComment]] =
    executor.send(
      GeneratedIssuesRequests.issueGetCommentsAndTimeline(
        config,
        owner = owner,
        repo = repo,
        index = index,
        since = since,
        page = page,
        limit = limit,
        before = before
      )
    )
