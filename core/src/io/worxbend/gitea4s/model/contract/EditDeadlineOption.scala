package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** EditDeadlineOption options for creating a deadline
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.EditDeadlineOption`.
  *
  * Required on the wire: `dueDate`. Construct with named arguments; optional fields default to `None` and are omitted
  * from the JSON.
  */
final case class EditDeadlineOption(
    @jsonField("due_date") dueDate: Instant
)

object EditDeadlineOption:
  given JsonCodec[EditDeadlineOption] = DeriveJsonCodec.gen[EditDeadlineOption]
