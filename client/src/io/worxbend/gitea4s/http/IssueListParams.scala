package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.model.IssueState
import zio.Chunk

import java.time.Instant

/** Filters for `GET /repos/{owner}/{repo}/issues`.
  *
  * @param state open or closed, sent as `state`; absent lets Gitea apply its default
  * @param labels label names, sent as one comma-separated `labels` value; empty sends none
  * @param q free-text search, sent as `q`
  * @param issueType restrict to issues or to pull requests, sent as `type`
  * @param milestones milestone names or ids, sent as one comma-separated `milestones` value; empty sends none
  * @param since only items updated at or after this instant, sent as `since` in ISO-8601
  * @param before only items updated at or before this instant, sent as `before` in ISO-8601
  * @param createdBy username of the creator, sent as `created_by`
  * @param assignedBy username of an assignee, sent as `assigned_by`
  * @param mentionedBy username mentioned in the item, sent as `mentioned_by`
  * @param page 1-based page, sent as `page`; the default `Some(1)` behaves exactly like `None`
  * @param limit items per page, sent as `limit`; absent means `GiteaConfig.pageSize`, and Gitea clamps it to its own maximum
  * @param listState open, closed, or all, sent as `state`; takes precedence over `state` when both are set
  */
final case class IssueListParams(
    state: Option[IssueState] = None,
    labels: Chunk[String] = Chunk.empty,
    q: Option[String] = None,
    issueType: Option[IssueListType] = None,
    milestones: Chunk[String] = Chunk.empty,
    since: Option[Instant] = None,
    before: Option[Instant] = None,
    createdBy: Option[String] = None,
    assignedBy: Option[String] = None,
    mentionedBy: Option[String] = None,
    page: Option[Int] = Some(1),
    limit: Option[Int] = None,
    listState: Option[IssueListState] = None
):
  // Preserve the signatures emitted for the twelve-field case class before listState was added.
  def this(
      state: Option[IssueState],
      labels: Chunk[String],
      q: Option[String],
      issueType: Option[IssueListType],
      milestones: Chunk[String],
      since: Option[Instant],
      before: Option[Instant],
      createdBy: Option[String],
      assignedBy: Option[String],
      mentionedBy: Option[String],
      page: Option[Int],
      limit: Option[Int]
  ) =
    this(
      state,
      labels,
      q,
      issueType,
      milestones,
      since,
      before,
      createdBy,
      assignedBy,
      mentionedBy,
      page,
      limit,
      None
    )

  def copy(
      state: Option[IssueState],
      labels: Chunk[String],
      q: Option[String],
      issueType: Option[IssueListType],
      milestones: Chunk[String],
      since: Option[Instant],
      before: Option[Instant],
      createdBy: Option[String],
      assignedBy: Option[String],
      mentionedBy: Option[String],
      page: Option[Int],
      limit: Option[Int]
  ): IssueListParams =
    new IssueListParams(
      state,
      labels,
      q,
      issueType,
      milestones,
      since,
      before,
      createdBy,
      assignedBy,
      mentionedBy,
      page,
      limit,
      listState
    )

object IssueListParams:
  val default: IssueListParams = IssueListParams()

  def apply(
      state: Option[IssueState],
      labels: Chunk[String],
      q: Option[String],
      issueType: Option[IssueListType],
      milestones: Chunk[String],
      since: Option[Instant],
      before: Option[Instant],
      createdBy: Option[String],
      assignedBy: Option[String],
      mentionedBy: Option[String],
      page: Option[Int],
      limit: Option[Int]
  ): IssueListParams =
    new IssueListParams(
      state,
      labels,
      q,
      issueType,
      milestones,
      since,
      before,
      createdBy,
      assignedBy,
      mentionedBy,
      page,
      limit,
      None
    )
