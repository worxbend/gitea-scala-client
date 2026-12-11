package io.worxbend.gitea4s.model.contract

import zio.json.*

/** IssueAssigneesOption options for adding/removing issue assignees
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.IssueAssigneesOption`.
  */
final case class IssueAssigneesOption(
    @jsonField("assignees") assignees: Option[List[String]] = None
)

object IssueAssigneesOption:
  given JsonCodec[IssueAssigneesOption] = DeriveJsonCodec.gen[IssueAssigneesOption]
