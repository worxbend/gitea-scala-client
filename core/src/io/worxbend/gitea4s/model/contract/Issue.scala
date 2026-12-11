package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** Issue represents an issue in a repository
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.Issue`.
  *
  * @param contentVersion The version of the issue content for optimistic locking
  * @param state Allowed values: `open`, `closed`.
  */
final case class Issue(
    assets: Option[List[Attachment]] = None,
    assignee: Option[User] = None,
    assignees: Option[List[User]] = None,
    body: Option[String] = None,
    @jsonField("closed_at") closedAt: Option[Instant] = None,
    comments: Option[Long] = None,
    @jsonField("content_version") contentVersion: Option[Long] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("due_date") dueDate: Option[Instant] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    id: Option[Long] = None,
    @jsonField("is_locked") isLocked: Option[Boolean] = None,
    labels: Option[List[Label]] = None,
    milestone: Option[Milestone] = None,
    number: Option[Long] = None,
    @jsonField("original_author") originalAuthor: Option[String] = None,
    @jsonField("original_author_id") originalAuthorId: Option[Long] = None,
    @jsonField("pin_order") pinOrder: Option[Long] = None,
    projects: Option[List[Project]] = None,
    @jsonField("pull_request") pullRequest: Option[PullRequestMeta] = None,
    ref: Option[String] = None,
    repository: Option[RepositoryMeta] = None,
    state: Option[String] = None,
    @jsonField("time_estimate") timeEstimate: Option[Long] = None,
    title: Option[String] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    url: Option[String] = None,
    user: Option[User] = None
)

object Issue:
  given JsonCodec[Issue] = DeriveJsonCodec.gen[Issue]
