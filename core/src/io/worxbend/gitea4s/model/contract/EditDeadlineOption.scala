package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** EditDeadlineOption options for creating a deadline
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.EditDeadlineOption`.
  */
final case class EditDeadlineOption(
    @jsonField("due_date") dueDate: Instant
)

object EditDeadlineOption:
  given JsonCodec[EditDeadlineOption] = DeriveJsonCodec.gen[EditDeadlineOption]
