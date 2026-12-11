package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** TimelineComment represents a timeline comment (comment of any type) on a commit or issue
  *
  * @param body Body contains the timeline event content
  * @param htmlUrl HTMLURL is the web URL for viewing the comment
  * @param id ID is the unique identifier for the timeline comment
  * @param issueUrl IssueURL is the API URL for the issue
  * @param pullRequestUrl PRURL is the API URL for the pull request (if applicable)
  * @param refCommitSha commit SHA where issue/PR was referenced
  * @param removedAssignee whether the assignees were removed or added
  * @param type Type indicates the type of timeline event
  */
final case class TimelineComment(
    @jsonField("assignee") assignee: Option[User] = None,
    @jsonField("assignee_team") assigneeTeam: Option[Team] = None,
    @jsonField("body") body: Option[String] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("dependent_issue") dependentIssue: Option[Issue] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("issue_url") issueUrl: Option[String] = None,
    @jsonField("label") label: Option[Label] = None,
    @jsonField("milestone") milestone: Option[Milestone] = None,
    @jsonField("new_ref") newRef: Option[String] = None,
    @jsonField("new_title") newTitle: Option[String] = None,
    @jsonField("old_milestone") oldMilestone: Option[Milestone] = None,
    @jsonField("old_project_id") oldProjectId: Option[Long] = None,
    @jsonField("old_ref") oldRef: Option[String] = None,
    @jsonField("old_title") oldTitle: Option[String] = None,
    @jsonField("project_id") projectId: Option[Long] = None,
    @jsonField("pull_request_url") pullRequestUrl: Option[String] = None,
    @jsonField("ref_action") refAction: Option[String] = None,
    @jsonField("ref_comment") refComment: Option[Comment] = None,
    @jsonField("ref_commit_sha") refCommitSha: Option[String] = None,
    @jsonField("ref_issue") refIssue: Option[Issue] = None,
    @jsonField("removed_assignee") removedAssignee: Option[Boolean] = None,
    @jsonField("resolve_doer") resolveDoer: Option[User] = None,
    @jsonField("review_id") reviewId: Option[Long] = None,
    @jsonField("tracked_time") trackedTime: Option[TrackedTime] = None,
    @jsonField("type") `type`: Option[String] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    @jsonField("user") user: Option[User] = None
)

object TimelineComment:
  given JsonCodec[TimelineComment] = DeriveJsonCodec.gen[TimelineComment]
