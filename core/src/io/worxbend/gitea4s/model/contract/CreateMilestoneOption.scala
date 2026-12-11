package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** CreateMilestoneOption options for creating a milestone
  *
  * @param description Description provides details about the milestone
  * @param title Title is the title of the new milestone
  */
final case class CreateMilestoneOption(
    @jsonField("description") description: Option[String] = None,
    @jsonField("due_on") dueOn: Option[Instant] = None,
    @jsonField("state") state: Option[String] = None,
    @jsonField("title") title: Option[String] = None
)

object CreateMilestoneOption:
  given JsonCodec[CreateMilestoneOption] = DeriveJsonCodec.gen[CreateMilestoneOption]
