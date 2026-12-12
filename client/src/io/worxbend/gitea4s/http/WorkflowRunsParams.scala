package io.worxbend.gitea4s.http

/** Filters for `GET /repos/{owner}/{repo}/actions/workflows/{workflowId}/runs`.
  *
  * The reply is an envelope, so only the values set here are sent.
  *
  * @param event only runs triggered by this event, sent as `event`
  * @param branch only runs on this branch, sent as `branch`
  * @param status only runs with this status, sent as `status`; documented values are `pending`, `queued`,
  *   `in_progress`, `failure`, `success`, and `skipped`
  * @param actor only runs started by this username, sent as `actor`
  * @param headSha only runs for this commit, sent as `head_sha`
  * @param excludePullRequests if `Some(true)`, empties the `pull_requests` field on each returned run (it does not
  *   exclude PR-triggered runs), sent as `exclude_pull_requests`
  * @param scopedWorkflowSourceRepoId source repository id of a scoped workflow, sent as
  *   `scoped_workflow_source_repo_id`; `0` or `None` selects a repo-level workflow
  * @param page 1-based page, sent as `page`; absent sends none and Gitea applies its default
  * @param limit items per page, sent as `limit`; absent sends none and Gitea applies its default
  */
final case class WorkflowRunsParams(
    event: Option[String] = None,
    branch: Option[String] = None,
    status: Option[String] = None,
    actor: Option[String] = None,
    headSha: Option[String] = None,
    excludePullRequests: Option[Boolean] = None,
    scopedWorkflowSourceRepoId: Option[Long] = None,
    page: Option[Int] = None,
    limit: Option[Int] = None
)

object WorkflowRunsParams:
  val default: WorkflowRunsParams = WorkflowRunsParams()
