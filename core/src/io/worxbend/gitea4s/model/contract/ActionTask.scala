package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** ActionTask represents a ActionTask
  *
  * @param displayTitle DisplayTitle is the display title for the workflow run
  * @param event Event is the type of event that triggered the workflow
  * @param headBranch HeadBranch is the branch that triggered the workflow
  * @param headSha HeadSHA is the commit SHA that triggered the workflow
  * @param id ID is the unique identifier for the action task
  * @param name Name is the name of the workflow
  * @param runNumber RunNumber is the sequential number of the workflow run
  * @param status Status indicates the current status of the workflow run
  * @param url URL is the API URL for this workflow run
  * @param workflowId WorkflowID is the identifier of the workflow
  */
final case class ActionTask(
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("display_title") displayTitle: Option[String] = None,
    @jsonField("event") event: Option[String] = None,
    @jsonField("head_branch") headBranch: Option[String] = None,
    @jsonField("head_sha") headSha: Option[String] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("run_number") runNumber: Option[Long] = None,
    @jsonField("run_started_at") runStartedAt: Option[Instant] = None,
    @jsonField("status") status: Option[String] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    @jsonField("url") url: Option[String] = None,
    @jsonField("workflow_id") workflowId: Option[String] = None
)

object ActionTask:
  given JsonCodec[ActionTask] = DeriveJsonCodec.gen[ActionTask]
