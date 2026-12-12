package io.worxbend.gitea4s.api

import io.worxbend.gitea4s.api.generated.ActionsOperations
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.{WorkflowAttemptJobsParams, WorkflowRunsParams}
import io.worxbend.gitea4s.model.{ActionWorkflowJobsResponse, ActionWorkflowRun, ActionWorkflowRunsResponse}
import zio.{Chunk, IO}

/** Action workflow operations, reached through `client.actions`; list responses expose their total count and one requested page.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a
  * non-success status, on a transport failure or timeout, and on a body that does not decode.
  * A GET or HEAD that fails with a retryable error is retried up to `GiteaConfig.maxRetries`
  * times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set: a transient
  * transport failure, a 429, or a 500/502/503/504. Other methods are sent once.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a
  * `GiteaError`.
  */
trait ActionsApi extends ActionsOperations:

  /** Downloads an artifact's zip archive, buffering the whole body in memory.
    *
    * Gitea answers with a 302 redirect to blob storage, which the backend
    * follows; sttp drops the `Authorization` header on every redirect, so the
    * token is not sent to the storage host.
    *
    * When [[io.worxbend.gitea4s.GiteaConfig.otp]] is set, redirects are not
    * followed, so that the one-time password is never replayed to another host,
    * and the effect fails with [[GiteaError.ServerError]] carrying status 302
    * and the response body.
    */
  def downloadArtifact(owner: String, repo: String, artifactId: String): IO[GiteaError, Chunk[Byte]]

  def workflowRuns(
      owner: String,
      repo: String,
      workflowId: String,
      params: WorkflowRunsParams = WorkflowRunsParams.default
  ): IO[GiteaError, ActionWorkflowRunsResponse]

  def runAttempt(owner: String, repo: String, run: Long, attempt: Long): IO[GiteaError, ActionWorkflowRun]

  def runAttemptJobs(
      owner: String,
      repo: String,
      run: Long,
      attempt: Long,
      params: WorkflowAttemptJobsParams = WorkflowAttemptJobsParams.default
  ): IO[GiteaError, ActionWorkflowJobsResponse]
