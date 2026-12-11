package io.worxbend.gitea4s.model.contract

import zio.json.*

/** ActionTaskResponse returns a ActionTask
  *
  * @param totalCount TotalCount is the total number of workflow runs
  * @param workflowRuns Entries contains the list of workflow runs
  */
final case class ActionTaskResponse(
    @jsonField("total_count") totalCount: Option[Long] = None,
    @jsonField("workflow_runs") workflowRuns: Option[List[ActionTask]] = None
)

object ActionTaskResponse:
  given JsonCodec[ActionTaskResponse] = DeriveJsonCodec.gen[ActionTaskResponse]
