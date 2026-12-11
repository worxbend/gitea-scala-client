package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** CreateMilestoneOption options for creating a milestone
  *
  * @param description Description provides details about the milestone
  * @param state Allowed values: `open`, `closed`.
  * @param title Title is the title of the new milestone
  */
final case class CreateMilestoneOption(
    description: Option[String] = None,
    @jsonField("due_on") dueOn: Option[Instant] = None,
    state: Option[String] = None,
    title: Option[String] = None
)

object CreateMilestoneOption:
  given JsonCodec[CreateMilestoneOption] = DeriveJsonCodec.gen[CreateMilestoneOption]
