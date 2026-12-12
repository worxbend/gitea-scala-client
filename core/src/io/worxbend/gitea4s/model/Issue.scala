package io.worxbend.gitea4s.model

import java.time.Instant

import zio.json.*

final case class Issue(
    id: Option[Long] = None,
    number: Option[Long] = None,
    title: Option[String] = None,
    body: Option[String] = None,
    state: Option[IssueState] = None,
    user: Option[User] = None,
    assignee: Option[User] = None,
    assignees: Option[List[User]] = None,
    labels: Option[List[Label]] = None,
    milestone: Option[Milestone] = None,
    comments: Option[Long] = None,
    @jsonField("is_locked") isLocked: Option[Boolean] = None,
    @jsonField("pull_request") pullRequest: Option[PullRequestMeta] = None,
    repository: Option[RepositoryMeta] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    @jsonField("closed_at") closedAt: Option[Instant] = None,
    @jsonField("due_date") dueDate: Option[Instant] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    url: Option[String] = None,
    assets: Option[List[contract.Attachment]] = None,
    @jsonField("content_version") contentVersion: Option[Long] = None,
    @jsonField("original_author") originalAuthor: Option[String] = None,
    @jsonField("original_author_id") originalAuthorId: Option[Long] = None,
    @jsonField("pin_order") pinOrder: Option[Long] = None,
    projects: Option[List[contract.Project]] = None,
    ref: Option[String] = None,
    @jsonField("time_estimate") timeEstimate: Option[Long] = None
)

object Issue:
  given JsonCodec[Issue] = DeriveJsonCodec.gen[Issue]

final case class CreateIssue(
    title: String,
    assignee: Option[String] = None,
    assignees: Option[List[String]] = None,
    body: Option[String] = None,
    closed: Option[Boolean] = None,
    @jsonField("due_date") dueDate: Option[Instant] = None,
    labels: Option[List[Long]] = None,
    milestone: Option[Long] = None,
    ref: Option[String] = None,
    projects: Option[List[Long]] = None
):
  // Preserve the signatures emitted for the nine-field case class in 1.0.0.
  def this(
      title: String,
      assignee: Option[String],
      assignees: Option[List[String]],
      body: Option[String],
      closed: Option[Boolean],
      dueDate: Option[Instant],
      labels: Option[List[Long]],
      milestone: Option[Long],
      ref: Option[String]
  ) =
    this(title, assignee, assignees, body, closed, dueDate, labels, milestone, ref, None)

  def copy(
      title: String,
      assignee: Option[String],
      assignees: Option[List[String]],
      body: Option[String],
      closed: Option[Boolean],
      dueDate: Option[Instant],
      labels: Option[List[Long]],
      milestone: Option[Long],
      ref: Option[String]
  ): CreateIssue =
    new CreateIssue(title, assignee, assignees, body, closed, dueDate, labels, milestone, ref, projects)

object CreateIssue:
  given JsonCodec[CreateIssue] = DeriveJsonCodec.gen[CreateIssue]

  def apply(
      title: String,
      assignee: Option[String],
      assignees: Option[List[String]],
      body: Option[String],
      closed: Option[Boolean],
      dueDate: Option[Instant],
      labels: Option[List[Long]],
      milestone: Option[Long],
      ref: Option[String]
  ): CreateIssue =
    new CreateIssue(title, assignee, assignees, body, closed, dueDate, labels, milestone, ref, None)

/** A partial update to an issue.
  *
  * A `None` field is omitted from the JSON and leaves that value unchanged. `None` cannot clear the deadline: to
  * remove it, set `unsetDueDate` to `true`, or send an [[EditDeadlineOption]].
  */
final case class EditIssue(
    assignee: Option[String] = None,
    assignees: Option[List[String]] = None,
    body: Option[String] = None,
    @jsonField("content_version") contentVersion: Option[Long] = None,
    @jsonField("due_date") dueDate: Option[Instant] = None,
    milestone: Option[Long] = None,
    ref: Option[String] = None,
    state: Option[IssueState] = None,
    title: Option[String] = None,
    @jsonField("unset_due_date") unsetDueDate: Option[Boolean] = None,
    projects: Option[List[Long]] = None
):
  // Preserve the signatures emitted for the ten-field case class in 1.0.0.
  def this(
      assignee: Option[String],
      assignees: Option[List[String]],
      body: Option[String],
      contentVersion: Option[Long],
      dueDate: Option[Instant],
      milestone: Option[Long],
      ref: Option[String],
      state: Option[IssueState],
      title: Option[String],
      unsetDueDate: Option[Boolean]
  ) =
    this(assignee, assignees, body, contentVersion, dueDate, milestone, ref, state, title, unsetDueDate, None)

  def copy(
      assignee: Option[String],
      assignees: Option[List[String]],
      body: Option[String],
      contentVersion: Option[Long],
      dueDate: Option[Instant],
      milestone: Option[Long],
      ref: Option[String],
      state: Option[IssueState],
      title: Option[String],
      unsetDueDate: Option[Boolean]
  ): EditIssue =
    new EditIssue(
      assignee,
      assignees,
      body,
      contentVersion,
      dueDate,
      milestone,
      ref,
      state,
      title,
      unsetDueDate,
      projects
    )

object EditIssue:
  given JsonCodec[EditIssue] = DeriveJsonCodec.gen[EditIssue]

  def apply(
      assignee: Option[String],
      assignees: Option[List[String]],
      body: Option[String],
      contentVersion: Option[Long],
      dueDate: Option[Instant],
      milestone: Option[Long],
      ref: Option[String],
      state: Option[IssueState],
      title: Option[String],
      unsetDueDate: Option[Boolean]
  ): EditIssue =
    new EditIssue(
      assignee,
      assignees,
      body,
      contentVersion,
      dueDate,
      milestone,
      ref,
      state,
      title,
      unsetDueDate,
      None
    )

final case class NewIssuePinsAllowed(
    issues: Option[Boolean] = None,
    @jsonField("pull_requests") pullRequests: Option[Boolean] = None
)

object NewIssuePinsAllowed:
  given JsonCodec[NewIssuePinsAllowed] = DeriveJsonCodec.gen[NewIssuePinsAllowed]

final case class IssueMeta(
    index: Long,
    owner: Option[String] = None,
    repo: Option[String] = None
)

object IssueMeta:
  given JsonCodec[IssueMeta] = DeriveJsonCodec.gen[IssueMeta]

final case class IssueLabelsOption(
    labels: List[Long]
)

object IssueLabelsOption:
  given JsonCodec[IssueLabelsOption] = DeriveJsonCodec.gen[IssueLabelsOption]

final case class LockIssueOption(
    @jsonField("lock_reason") lockReason: Option[String] = None
)

object LockIssueOption:
  given JsonCodec[LockIssueOption] = DeriveJsonCodec.gen[LockIssueOption]

/** Sets or clears an issue deadline; `None` is sent as an explicit `null` so Gitea clears it. */
final case class EditDeadlineOption(
    @jsonExplicitNull @jsonField("due_date") dueDate: Option[Instant]
)

object EditDeadlineOption:
  given JsonCodec[EditDeadlineOption] = DeriveJsonCodec.gen[EditDeadlineOption]

final case class IssueDeadline(
    @jsonField("due_date") dueDate: Option[Instant] = None
)

object IssueDeadline:
  given JsonCodec[IssueDeadline] = DeriveJsonCodec.gen[IssueDeadline]

/** Open or closed: Gitea's shared `StateType`, used by issues, pull requests and milestones alike.
  *
  * A merged pull request reads as [[IssueState.Closed]] with `PullRequest.merged = Some(true)`. In `Option` fields
  * an unknown wire value decodes to `None`.
  */
enum IssueState(val jsonValue: String):
  case Open extends IssueState("open")
  case Closed extends IssueState("closed")

  /** The `state` query value; Gitea's query form equals the JSON form. */
  def queryValue: String = jsonValue

object IssueState:
  private val json = JsonValueLookup(IssueState.values, "issue state", _.jsonValue)

  /** Strict: an unknown value is a `Left` naming the label, for write positions; `Option` fields read it as `None`. */
  def fromString(value: String): Either[String, IssueState] = json.fromString(value)

  given JsonCodec[IssueState] = json.codec

  /** Unknown values read as `None` so new server values do not fail decoding. */
  given JsonDecoder[Option[IssueState]] = json.lenientOptionDecoder
