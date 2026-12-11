package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** ActionWorkflowJob represents a WorkflowJob
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.ActionWorkflowJob`.
  */
final case class ActionWorkflowJob(
    @jsonField("completed_at") completedAt: Option[Instant] = None,
    conclusion: Option[String] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("head_branch") headBranch: Option[String] = None,
    @jsonField("head_sha") headSha: Option[String] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    id: Option[Long] = None,
    labels: Option[List[String]] = None,
    name: Option[String] = None,
    @jsonField("run_attempt") runAttempt: Option[Long] = None,
    @jsonField("run_id") runId: Option[Long] = None,
    @jsonField("run_url") runUrl: Option[String] = None,
    @jsonField("runner_id") runnerId: Option[Long] = None,
    @jsonField("runner_name") runnerName: Option[String] = None,
    @jsonField("started_at") startedAt: Option[Instant] = None,
    status: Option[String] = None,
    steps: Option[List[ActionWorkflowStep]] = None,
    url: Option[String] = None
)

object ActionWorkflowJob:
  given JsonCodec[ActionWorkflowJob] = DeriveJsonCodec.gen[ActionWorkflowJob]
