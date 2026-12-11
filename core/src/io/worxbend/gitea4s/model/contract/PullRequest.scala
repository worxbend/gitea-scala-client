package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** PullRequest represents a pull request
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.PullRequest`.
  *
  * @param additions The number of lines added in the pull request
  * @param allowMaintainerEdit Whether maintainers can edit the pull request
  * @param assignees The list of users assigned to the pull request
  * @param body The description body of the pull request
  * @param changedFiles The number of files changed in the pull request
  * @param comments The number of comments on the pull request
  * @param contentVersion The version of the pull request content for optimistic locking
  * @param deletions The number of lines deleted in the pull request
  * @param diffUrl The URL to download the diff patch
  * @param draft Whether the pull request is a draft
  * @param htmlUrl The HTML URL to view the pull request
  * @param id The unique identifier of the pull request
  * @param isLocked Whether the pull request conversation is locked
  * @param labels The labels attached to the pull request
  * @param mergeBase The merge base commit SHA
  * @param mergeCommitSha The SHA of the merge commit
  * @param mergeable Whether the pull request can be merged
  * @param merged Whether the pull request has been merged
  * @param number The pull request number
  * @param patchUrl The URL to download the patch file
  * @param pinOrder The pin order for the pull request
  * @param requestedReviewers The users requested to review the pull request
  * @param requestedReviewersTeams The teams requested to review the pull request
  * @param reviewComments number of review comments made on the diff of a PR review (not including comments on commits
  *   or issues in a PR)
  * @param state The current state of the pull request open StateOpen pr is opened closed StateClosed pr is closed
  * @param title The title of the pull request
  * @param url The API URL of the pull request
  */
final case class PullRequest(
    @jsonField("additions") additions: Option[Long] = None,
    @jsonField("allow_maintainer_edit") allowMaintainerEdit: Option[Boolean] = None,
    @jsonField("assignee") assignee: Option[User] = None,
    @jsonField("assignees") assignees: Option[List[User]] = None,
    @jsonField("base") base: Option[PRBranchInfo] = None,
    @jsonField("body") body: Option[String] = None,
    @jsonField("changed_files") changedFiles: Option[Long] = None,
    @jsonField("closed_at") closedAt: Option[Instant] = None,
    @jsonField("comments") comments: Option[Long] = None,
    @jsonField("content_version") contentVersion: Option[Long] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("deletions") deletions: Option[Long] = None,
    @jsonField("diff_url") diffUrl: Option[String] = None,
    @jsonField("draft") draft: Option[Boolean] = None,
    @jsonField("due_date") dueDate: Option[Instant] = None,
    @jsonField("head") head: Option[PRBranchInfo] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("is_locked") isLocked: Option[Boolean] = None,
    @jsonField("labels") labels: Option[List[Label]] = None,
    @jsonField("merge_base") mergeBase: Option[String] = None,
    @jsonField("merge_commit_sha") mergeCommitSha: Option[String] = None,
    @jsonField("mergeable") mergeable: Option[Boolean] = None,
    @jsonField("merged") merged: Option[Boolean] = None,
    @jsonField("merged_at") mergedAt: Option[Instant] = None,
    @jsonField("merged_by") mergedBy: Option[User] = None,
    @jsonField("milestone") milestone: Option[Milestone] = None,
    @jsonField("number") number: Option[Long] = None,
    @jsonField("patch_url") patchUrl: Option[String] = None,
    @jsonField("pin_order") pinOrder: Option[Long] = None,
    @jsonField("requested_reviewers") requestedReviewers: Option[List[User]] = None,
    @jsonField("requested_reviewers_teams") requestedReviewersTeams: Option[List[Team]] = None,
    @jsonField("review_comments") reviewComments: Option[Long] = None,
    @jsonField("state") state: Option[String] = None,
    @jsonField("title") title: Option[String] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    @jsonField("url") url: Option[String] = None,
    @jsonField("user") user: Option[User] = None
)

object PullRequest:
  given JsonCodec[PullRequest] = DeriveJsonCodec.gen[PullRequest]
