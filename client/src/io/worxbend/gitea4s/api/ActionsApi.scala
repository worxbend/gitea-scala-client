package io.worxbend.gitea4s.api

import io.worxbend.gitea4s.api.generated.ActionsOperations
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.{WorkflowAttemptJobsParams, WorkflowRunsParams}
import io.worxbend.gitea4s.model.{ActionWorkflowJobsResponse, ActionWorkflowRun, ActionWorkflowRunsResponse}
import zio.{Chunk, IO}

/** Action workflow operations, reached through `client.actions`; list responses expose their total count and one
  * requested page.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a
  * non-success status, on a transport failure or timeout, and on a body that does not decode.
  * A GET or HEAD that fails with a retryable error is retried up to `GiteaConfig.maxRetries`
  * times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set: a transient
  * transport failure, a 429, or a 500/502/503/504. Other methods are sent once.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a
  * `GiteaError`.
  *
  * Methods returning `Chunk` issue one request and return that single response; they do not follow further pages, even
  * when they take `page` and `limit`.
  *
  * Implement this trait for test doubles only; see the implementation policy in [[io.worxbend.gitea4s.GiteaClient]].
  */
trait ActionsApi extends ActionsOperations:

  /** Downloads an artifact's zip archive, buffering the whole body in memory.
    * `GET /repos/{owner}/{repo}/actions/artifacts/{artifact_id}/zip`.
    *
    * Gitea answers with a 302 redirect to blob storage, which the backend
    * follows; sttp drops the `Authorization` header on every redirect, so the
    * token is not sent to the storage host.
    *
    * When [[io.worxbend.gitea4s.GiteaConfig.otp]] is set, redirects are not
    * followed, so that the one-time password is never replayed to another host,
    * and the effect fails with [[GiteaError.ServerError]] carrying status 302
    * and the response body.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param artifactId ID of the artifact (`artifact_id` in the path)
    */
  def downloadArtifact(owner: String, repo: String, artifactId: String): IO[GiteaError, Chunk[Byte]]

  /** Lists runs for a workflow. `GET /repos/{owner}/{repo}/actions/workflows/{workflow_id}/runs`.
    *
    * Issues one request and returns a single-page [[ActionWorkflowRunsResponse]] carrying `totalCount` and the
    * requested page of `workflowRuns` (controlled by `params.page` and `params.limit`); it does not follow further
    * pages.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param workflowId workflow filename (for example `"build.yml"`) or numeric workflow ID
    * @param params optional event, branch, status, actor, commit, pull-request, scoped-repo, and page filters
    */
  def workflowRuns(
      owner: String,
      repo: String,
      workflowId: String,
      params: WorkflowRunsParams = WorkflowRunsParams.default
  ): IO[GiteaError, ActionWorkflowRunsResponse]

  /** Fetches a single attempt of a workflow run. `GET /repos/{owner}/{repo}/actions/runs/{run}/attempts/{attempt}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param run numeric workflow run ID
    * @param attempt 1-based run attempt number
    */
  def runAttempt(owner: String, repo: String, run: Long, attempt: Long): IO[GiteaError, ActionWorkflowRun]

  /** Lists jobs for a workflow run attempt. `GET /repos/{owner}/{repo}/actions/runs/{run}/attempts/{attempt}/jobs`.
    *
    * Issues one request and returns a single-page [[ActionWorkflowJobsResponse]] carrying `totalCount` and the
    * requested page of `jobs` (controlled by `params.page` and `params.limit`); it does not follow further pages.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param run numeric workflow run ID
    * @param attempt 1-based run attempt number
    * @param params optional status and page filters
    */
  def runAttemptJobs(
      owner: String,
      repo: String,
      run: Long,
      attempt: Long,
      params: WorkflowAttemptJobsParams = WorkflowAttemptJobsParams.default
  ): IO[GiteaError, ActionWorkflowJobsResponse]
