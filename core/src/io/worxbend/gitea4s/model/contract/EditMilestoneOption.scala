package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** EditMilestoneOption options for editing a milestone
  *
  * @param description Description provides updated details about the milestone
  * @param dueOn Deadline is the updated due date for the milestone
  * @param state State indicates the updated state of the milestone
  * @param title Title is the updated title of the milestone
  */
final case class EditMilestoneOption(
    @jsonField("description") description: Option[String] = None,
    @jsonField("due_on") dueOn: Option[Instant] = None,
    @jsonField("state") state: Option[String] = None,
    @jsonField("title") title: Option[String] = None
)

object EditMilestoneOption:
  given JsonCodec[EditMilestoneOption] = DeriveJsonCodec.gen[EditMilestoneOption]
