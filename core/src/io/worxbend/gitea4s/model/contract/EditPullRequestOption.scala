package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** EditPullRequestOption options when modify pull request
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.EditPullRequestOption`.
  *
  * @param allowMaintainerEdit Whether to allow maintainer edits
  * @param assignee The new primary assignee username
  * @param assignees The new list of assignee usernames
  * @param base The new base branch for the pull request
  * @param body The new description body for the pull request
  * @param contentVersion The current version of the pull request content to detect conflicts during editing
  * @param labels The new list of label IDs for the pull request
  * @param milestone The new milestone ID for the pull request
  * @param state The new state for the pull request
  * @param title The new title for the pull request
  * @param unsetDueDate Whether to remove the current deadline
  */
final case class EditPullRequestOption(
    @jsonField("allow_maintainer_edit") allowMaintainerEdit: Option[Boolean] = None,
    @jsonField("assignee") assignee: Option[String] = None,
    @jsonField("assignees") assignees: Option[List[String]] = None,
    @jsonField("base") base: Option[String] = None,
    @jsonField("body") body: Option[String] = None,
    @jsonField("content_version") contentVersion: Option[Long] = None,
    @jsonField("due_date") dueDate: Option[Instant] = None,
    @jsonField("labels") labels: Option[List[Long]] = None,
    @jsonField("milestone") milestone: Option[Long] = None,
    @jsonField("state") state: Option[String] = None,
    @jsonField("title") title: Option[String] = None,
    @jsonField("unset_due_date") unsetDueDate: Option[Boolean] = None
)

object EditPullRequestOption:
  given JsonCodec[EditPullRequestOption] = DeriveJsonCodec.gen[EditPullRequestOption]
