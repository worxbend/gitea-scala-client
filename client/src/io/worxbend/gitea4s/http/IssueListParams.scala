package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.model.IssueState
import zio.Chunk

import java.time.Instant

enum IssueListType(val queryValue: String):
  case Issues extends IssueListType("issues")
  case Pulls extends IssueListType("pulls")

/** Filters for `GET /repos/{owner}/{repo}/issues`.
  *
  * @param state open or closed; absent lets Gitea apply its default
  * @param labels label names, sent as one comma-separated `labels` value; empty sends none
  * @param q free-text search
  * @param issueType restrict to issues or to pull requests, sent as `type`
  * @param milestones milestone names or ids, sent as one comma-separated `milestones` value
  * @param since only items updated at or after this instant, sent in ISO-8601
  * @param before only items updated at or before this instant, sent in ISO-8601
  * @param createdBy username of the creator, sent as `created_by`
  * @param assignedBy username of an assignee, sent as `assigned_by`
  * @param mentionedBy username mentioned in the item, sent as `mentioned_by`
  * @param page 1-based page to start from; the default `Some(1)` behaves exactly like `None`
  * @param limit items per page; absent means `GiteaConfig.pageSize`, and Gitea clamps it to its own maximum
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
    limit: Option[Int] = None
)

object IssueListParams:
  val default: IssueListParams = IssueListParams()
