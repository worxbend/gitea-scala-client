package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** CreateIssueOption options to create one issue
  *
  * Required on the wire: `title`. Construct with named arguments; optional fields default to `None` and are omitted
  * from the JSON.
  *
  * @param assignee deprecated
  * @param labels list of label ids
  * @param milestone milestone id
  * @param projects list of project ids
  */
final case class CreateIssueOption(
    assignee: Option[String] = None,
    assignees: Option[List[String]] = None,
    body: Option[String] = None,
    closed: Option[Boolean] = None,
    @jsonField("due_date") dueDate: Option[Instant] = None,
    labels: Option[List[Long]] = None,
    milestone: Option[Long] = None,
    projects: Option[List[Long]] = None,
    ref: Option[String] = None,
    title: String
)

object CreateIssueOption:
  given JsonCodec[CreateIssueOption] = DeriveJsonCodec.gen[CreateIssueOption]
