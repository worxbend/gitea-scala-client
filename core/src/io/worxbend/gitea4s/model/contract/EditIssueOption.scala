package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** EditIssueOption options for editing an issue
  *
  * @param assignee deprecated
  * @param contentVersion The current version of the issue content to detect conflicts during editing
  * @param projects list of project ids to set (replaces existing projects)
  */
final case class EditIssueOption(
    assignee: Option[String] = None,
    assignees: Option[List[String]] = None,
    body: Option[String] = None,
    @jsonField("content_version") contentVersion: Option[Long] = None,
    @jsonField("due_date") dueDate: Option[Instant] = None,
    milestone: Option[Long] = None,
    projects: Option[List[Long]] = None,
    ref: Option[String] = None,
    state: Option[String] = None,
    title: Option[String] = None,
    @jsonField("unset_due_date") unsetDueDate: Option[Boolean] = None
)

object EditIssueOption:
  given JsonCodec[EditIssueOption] = DeriveJsonCodec.gen[EditIssueOption]
