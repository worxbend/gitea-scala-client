package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** IssueDeadline represents an issue deadline
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.IssueDeadline`.
  */
final case class IssueDeadline(
    @jsonField("due_date") dueDate: Option[Instant] = None
)

object IssueDeadline:
  given JsonCodec[IssueDeadline] = DeriveJsonCodec.gen[IssueDeadline]
