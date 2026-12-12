package io.worxbend.gitea4s.http

/** Filters for `GET /repos/{owner}/{repo}/actions/runs/{run}/attempts/{attempt}/jobs`.
  *
  * The reply is an envelope, so only the values set here are sent.
  *
  * @param status only jobs with this status, sent as `status`; documented values are `pending`, `queued`,
  *   `in_progress`, `failure`, `success`, and `skipped`
  * @param page 1-based page, sent as `page`; absent sends none and Gitea applies its default
  * @param limit items per page, sent as `limit`; absent sends none and Gitea applies its default
  */
final case class WorkflowAttemptJobsParams(
    status: Option[String] = None,
    page: Option[Int] = None,
    limit: Option[Int] = None
)

object WorkflowAttemptJobsParams:
  val default: WorkflowAttemptJobsParams = WorkflowAttemptJobsParams()
