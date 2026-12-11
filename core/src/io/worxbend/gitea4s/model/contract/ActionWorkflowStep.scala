package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** ActionWorkflowStep represents a step of a WorkflowJob
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.ActionWorkflowStep`.
  */
final case class ActionWorkflowStep(
    @jsonField("completed_at") completedAt: Option[Instant] = None,
    @jsonField("conclusion") conclusion: Option[String] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("number") number: Option[Long] = None,
    @jsonField("started_at") startedAt: Option[Instant] = None,
    @jsonField("status") status: Option[String] = None
)

object ActionWorkflowStep:
  given JsonCodec[ActionWorkflowStep] = DeriveJsonCodec.gen[ActionWorkflowStep]
