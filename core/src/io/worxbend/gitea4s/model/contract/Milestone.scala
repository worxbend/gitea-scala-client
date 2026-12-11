package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** Milestone milestone is a collection of issues on one repository
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.Milestone`.
  *
  * @param closedIssues ClosedIssues is the number of closed issues in this milestone
  * @param description Description provides details about the milestone
  * @param id ID is the unique identifier for the milestone
  * @param openIssues OpenIssues is the number of open issues in this milestone
  * @param state State indicates if the milestone is open or closed open StateOpen pr is opened closed StateClosed pr is
  *   closed
  * @param title Title is the title of the milestone
  */
final case class Milestone(
    @jsonField("closed_at") closedAt: Option[Instant] = None,
    @jsonField("closed_issues") closedIssues: Option[Long] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("description") description: Option[String] = None,
    @jsonField("due_on") dueOn: Option[Instant] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("open_issues") openIssues: Option[Long] = None,
    @jsonField("state") state: Option[String] = None,
    @jsonField("title") title: Option[String] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None
)

object Milestone:
  given JsonCodec[Milestone] = DeriveJsonCodec.gen[Milestone]
