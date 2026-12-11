package io.worxbend.gitea4s.model

import java.time.Instant

import zio.json.*

final case class PullRequest(
    id: Option[Long] = None,
    number: Option[Long] = None,
    title: Option[String] = None,
    body: Option[String] = None,
    state: Option[IssueState] = None,
    draft: Option[Boolean] = None,
    user: Option[User] = None,
    assignee: Option[User] = None,
    assignees: Option[List[User]] = None,
    labels: Option[List[Label]] = None,
    milestone: Option[Milestone] = None,
    base: Option[PRBranchInfo] = None,
    head: Option[PRBranchInfo] = None,
    mergeable: Option[Boolean] = None,
    merged: Option[Boolean] = None,
    @jsonField("merged_at") mergedAt: Option[Instant] = None,
    @jsonField("merged_by") mergedBy: Option[User] = None,
    additions: Option[Long] = None,
    deletions: Option[Long] = None,
    @jsonField("changed_files") changedFiles: Option[Long] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("diff_url") diffUrl: Option[String] = None,
    @jsonField("patch_url") patchUrl: Option[String] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    @jsonField("closed_at") closedAt: Option[Instant] = None,
    url: Option[String] = None,
    @jsonField("allow_maintainer_edit") allowMaintainerEdit: Option[Boolean] = None,
    comments: Option[Long] = None,
    @jsonField("content_version") contentVersion: Option[Long] = None,
    @jsonField("due_date") dueDate: Option[Instant] = None,
    @jsonField("is_locked") isLocked: Option[Boolean] = None,
    @jsonField("merge_base") mergeBase: Option[String] = None,
    @jsonField("merge_commit_sha") mergeCommitSha: Option[String] = None,
    @jsonField("pin_order") pinOrder: Option[Long] = None,
    @jsonField("requested_reviewers") requestedReviewers: Option[List[User]] = None,
    @jsonField("requested_reviewers_teams") requestedReviewersTeams: Option[List[Team]] = None,
    @jsonField("review_comments") reviewComments: Option[Long] = None
)

object PullRequest:
  given JsonCodec[PullRequest] = DeriveJsonCodec.gen[PullRequest]

final case class CreatePullRequestOption(
    @jsonField("allow_maintainer_edit") allowMaintainerEdit: Option[Boolean] = None,
    assignee: Option[String] = None,
    assignees: Option[List[String]] = None,
    base: Option[String] = None,
    body: Option[String] = None,
    @jsonField("due_date") dueDate: Option[Instant] = None,
    head: Option[String] = None,
    labels: Option[List[Long]] = None,
    milestone: Option[Long] = None,
    reviewers: Option[List[String]] = None,
    @jsonField("team_reviewers") teamReviewers: Option[List[String]] = None,
    title: Option[String] = None
)

object CreatePullRequestOption:
  given JsonCodec[CreatePullRequestOption] = DeriveJsonCodec.gen[CreatePullRequestOption]

final case class EditPullRequestOption(
    @jsonField("allow_maintainer_edit") allowMaintainerEdit: Option[Boolean] = None,
    assignee: Option[String] = None,
    assignees: Option[List[String]] = None,
    base: Option[String] = None,
    body: Option[String] = None,
    @jsonField("content_version") contentVersion: Option[Long] = None,
    @jsonField("due_date") dueDate: Option[Instant] = None,
    labels: Option[List[Long]] = None,
    milestone: Option[Long] = None,
    state: Option[IssueState] = None,
    title: Option[String] = None,
    @jsonField("unset_due_date") unsetDueDate: Option[Boolean] = None
)

object EditPullRequestOption:
  given JsonCodec[EditPullRequestOption] = DeriveJsonCodec.gen[EditPullRequestOption]

/** How to merge a pull request.
  *
  * The PascalCase `@jsonAliases` (`Do`, `MergeCommitID`, …) are accepted only when decoding; the encoder always
  * writes the snake_case names. A `None` field is omitted from the JSON.
  */
final case class MergePullRequestOption(
    @jsonField("do") @jsonAliases("Do") mergeMethod: MergePullRequestMethod,
    @jsonField("merge_commit_id") @jsonAliases("MergeCommitID") mergeCommitId: Option[String] = None,
    @jsonField("merge_message_field") @jsonAliases("MergeMessageField") mergeMessageField: Option[String] = None,
    @jsonField("merge_title_field") @jsonAliases("MergeTitleField") mergeTitleField: Option[String] = None,
    @jsonField("delete_branch_after_merge") deleteBranchAfterMerge: Option[Boolean] = None,
    @jsonField("force_merge") forceMerge: Option[Boolean] = None,
    @jsonField("head_commit_id") headCommitId: Option[String] = None,
    @jsonField("merge_when_checks_succeed") mergeWhenChecksSucceed: Option[Boolean] = None
)

object MergePullRequestOption:
  given JsonCodec[MergePullRequestOption] = DeriveJsonCodec.gen[MergePullRequestOption]

final case class ChangedFile(
    additions: Option[Long] = None,
    changes: Option[Long] = None,
    @jsonField("contents_url") contentsUrl: Option[String] = None,
    deletions: Option[Long] = None,
    filename: Option[String] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("previous_filename") previousFilename: Option[String] = None,
    @jsonField("raw_url") rawUrl: Option[String] = None,
    status: Option[String] = None
)

object ChangedFile:
  given JsonCodec[ChangedFile] = DeriveJsonCodec.gen[ChangedFile]

final case class PullRequestMeta(
    draft: Option[Boolean] = None,
    merged: Option[Boolean] = None,
    @jsonField("merged_at") mergedAt: Option[Instant] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None
)

object PullRequestMeta:
  given JsonCodec[PullRequestMeta] = DeriveJsonCodec.gen[PullRequestMeta]

final case class PRBranchInfo(
    label: Option[String] = None,
    ref: Option[String] = None,
    sha: Option[String] = None,
    @jsonField("repo_id") repoId: Option[Long] = None,
    repo: Option[Repository] = None
)

object PRBranchInfo:
  given JsonCodec[PRBranchInfo] = DeriveJsonCodec.gen[PRBranchInfo]

/** Merge strategy sent as `do` in [[MergePullRequestOption]].
  *
  * The required `do` field decodes strictly, so an unknown value fails; `Option` fields read it as `None`.
  */
enum MergePullRequestMethod(val jsonValue: String):
  case Merge extends MergePullRequestMethod("merge")
  case Rebase extends MergePullRequestMethod("rebase")
  case RebaseMerge extends MergePullRequestMethod("rebase-merge")
  case Squash extends MergePullRequestMethod("squash")
  case FastForwardOnly extends MergePullRequestMethod("fast-forward-only")
  case ManuallyMerged extends MergePullRequestMethod("manually-merged")

object MergePullRequestMethod:
  private val json = JsonValueLookup(MergePullRequestMethod.values, "merge pull request method", _.jsonValue)

  /** Strict: an unknown value is a `Left` naming the label, for write positions; `Option` fields read it as `None`. */
  def fromString(value: String): Either[String, MergePullRequestMethod] = json.fromString(value)

  given JsonCodec[MergePullRequestMethod] = json.codec

  /** Unknown values read as `None`; see [[JsonValueLookup.lenientOptionDecoder]]. */
  given JsonDecoder[Option[MergePullRequestMethod]] = json.lenientOptionDecoder
