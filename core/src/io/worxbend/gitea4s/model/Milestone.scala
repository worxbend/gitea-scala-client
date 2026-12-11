package io.worxbend.gitea4s.model

import java.time.Instant

import zio.json.*

final case class Milestone(
    id: Option[Long] = None,
    title: Option[String] = None,
    description: Option[String] = None,
    state: Option[IssueState] = None,
    @jsonField("open_issues") openIssues: Option[Long] = None,
    @jsonField("closed_issues") closedIssues: Option[Long] = None,
    @jsonField("due_on") dueOn: Option[Instant] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    @jsonField("closed_at") closedAt: Option[Instant] = None
)

object Milestone:
  given JsonCodec[Milestone] = DeriveJsonCodec.gen[Milestone]
