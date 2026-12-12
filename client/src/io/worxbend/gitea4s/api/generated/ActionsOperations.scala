package io.worxbend.gitea4s.api.generated

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

/** Generated Gitea Actions operations, also reached through `client.actions`, whose `ActionsApi` extends this trait.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a non-success status, on a
  * transport failure or timeout, and on a body that does not decode. A GET or HEAD that fails with a retryable error is
  * retried up to `GiteaConfig.maxRetries` times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set:
  * a transient transport failure, a 429, or a 500/502/503/504. Other methods are sent once. An idempotent write opts in
  * by taking its request from `GeneratedActionsRequests`, calling `copy(retryable = true)` and running it with
  * [[io.worxbend.gitea4s.http.GiteaRequestRunner]]: `GiteaRequestRunner.fromConfig(config, backend).send(...)`.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a `GiteaError`.
  *
  * Methods returning `Chunk` issue one request and return that single response; they do not follow further pages, even
  * when they take `page` and `limit`.
  *
  * Implement this trait for test doubles only; see the implementation policy in [[io.worxbend.gitea4s.GiteaClient]].
  */
trait ActionsOperations:
  /** Lists all jobs. `GET /admin/actions/jobs`.
    *
    * @param status workflow status (pending, queued, in_progress, failure, success, skipped)
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    * @param sort sort jobs by attribute. Supported values are "id". Default is "id"
    * @param order sort order, either "asc" (ascending) or "desc" (descending). Default is "asc"
    */
  def listAdminWorkflowJobs(
      status: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None,
      sort: Option[String] = None,
      order: Option[String] = None
  ): IO[GiteaError, contract.ActionWorkflowJobsResponse]

  /** Get all runners. `GET /admin/actions/runners`.
    *
    * @param disabled filter by disabled status (true or false)
    */
  def getAdminRunners(disabled: Option[Boolean] = None): IO[GiteaError, contract.ActionRunnersResponse]

  /** Get a global actions runner registration token. `POST /admin/actions/runners/registration-token`. Discards the
    * response body; prefer [[adminRunnerRegistrationToken]] to read the token.
    */
  def adminCreateRunnerRegistrationToken(): IO[GiteaError, Unit]

  /** Get a global runner. `GET /admin/actions/runners/{runner_id}`.
    *
    * @param runnerId id of the runner
    */
  def getAdminRunner(runnerId: String): IO[GiteaError, contract.ActionRunner]

  /** Delete a global runner. `DELETE /admin/actions/runners/{runner_id}`.
    *
    * @param runnerId id of the runner
    */
  def deleteAdminRunner(runnerId: String): IO[GiteaError, Unit]

  /** Update a global runner. `PATCH /admin/actions/runners/{runner_id}`.
    *
    * @param runnerId id of the runner
    */
  def updateAdminRunner(runnerId: String, body: contract.EditActionRunnerOption): IO[GiteaError, contract.ActionRunner]

  /** Lists all runs. `GET /admin/actions/runs`.
    *
    * @param event workflow event name
    * @param branch workflow branch
    * @param status workflow status (pending, queued, in_progress, failure, success, skipped)
    * @param actor triggered by user
    * @param headSha triggering sha of the workflow run
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def listAdminWorkflowRuns(
      event: Option[String] = None,
      branch: Option[String] = None,
      status: Option[String] = None,
      actor: Option[String] = None,
      headSha: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, contract.ActionWorkflowRunsResponse]

  /** Get org-level workflow jobs. `GET /orgs/{org}/actions/jobs`.
    *
    * @param org name of the organization
    * @param status workflow status (pending, queued, in_progress, failure, success, skipped)
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def getOrgWorkflowJobs(
      org: String,
      status: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, contract.ActionWorkflowJobsResponse]

  /** Get org-level runners. `GET /orgs/{org}/actions/runners`.
    *
    * @param org name of the organization
    * @param disabled filter by disabled status (true or false)
    */
  def getOrgRunners(org: String, disabled: Option[Boolean] = None): IO[GiteaError, contract.ActionRunnersResponse]

  /** Get an organization's actions runner registration token. `POST /orgs/{org}/actions/runners/registration-token`.
    * Discards the response body; prefer [[orgRunnerRegistrationToken]] to read the token.
    *
    * @param org name of the organization
    */
  def orgCreateRunnerRegistrationToken(org: String): IO[GiteaError, Unit]

  /** Get an org-level runner. `GET /orgs/{org}/actions/runners/{runner_id}`.
    *
    * @param org name of the organization
    * @param runnerId id of the runner
    */
  def getOrgRunner(org: String, runnerId: String): IO[GiteaError, contract.ActionRunner]

  /** Delete an org-level runner. `DELETE /orgs/{org}/actions/runners/{runner_id}`.
    *
    * @param org name of the organization
    * @param runnerId id of the runner
    */
  def deleteOrgRunner(org: String, runnerId: String): IO[GiteaError, Unit]

  /** Update an org-level runner. `PATCH /orgs/{org}/actions/runners/{runner_id}`.
    *
    * @param org name of the organization
    * @param runnerId id of the runner
    */
  def updateOrgRunner(
      org: String,
      runnerId: String,
      body: contract.EditActionRunnerOption
  ): IO[GiteaError, contract.ActionRunner]

  /** Get org-level workflow runs. `GET /orgs/{org}/actions/runs`.
    *
    * @param org name of the organization
    * @param event workflow event name
    * @param branch workflow branch
    * @param status workflow status (pending, queued, in_progress, failure, success, skipped)
    * @param actor triggered by user
    * @param headSha triggering sha of the workflow run
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def getOrgWorkflowRuns(
      org: String,
      event: Option[String] = None,
      branch: Option[String] = None,
      status: Option[String] = None,
      actor: Option[String] = None,
      headSha: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, contract.ActionWorkflowRunsResponse]

  /** List an organization's actions secrets. `GET /orgs/{org}/actions/secrets`.
    *
    * @param org name of the organization
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def orgListActionsSecrets(
      org: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Secret]]

  /** Create or Update a secret value in an organization. `PUT /orgs/{org}/actions/secrets/{secretname}`.
    *
    * @param org name of organization
    * @param secretname name of the secret
    */
  def updateOrgSecret(org: String, secretname: String, body: contract.CreateOrUpdateSecretOption): IO[GiteaError, Unit]

  /** Delete a secret in an organization. `DELETE /orgs/{org}/actions/secrets/{secretname}`.
    *
    * @param org name of organization
    * @param secretname name of the secret
    */
  def deleteOrgSecret(org: String, secretname: String): IO[GiteaError, Unit]

  /** Get an org-level variables list. `GET /orgs/{org}/actions/variables`.
    *
    * @param org name of the organization
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def getOrgVariablesList(
      org: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.ActionVariable]]

  /** Get an org-level variable. `GET /orgs/{org}/actions/variables/{variablename}`.
    *
    * @param org name of the organization
    * @param variablename name of the variable
    */
  def getOrgVariable(org: String, variablename: String): IO[GiteaError, contract.ActionVariable]

  /** Update an org-level variable. `PUT /orgs/{org}/actions/variables/{variablename}`.
    *
    * @param org name of the organization
    * @param variablename name of the variable
    */
  def updateOrgVariable(org: String, variablename: String, body: contract.UpdateVariableOption): IO[GiteaError, Unit]

  /** Create an org-level variable. `POST /orgs/{org}/actions/variables/{variablename}`.
    *
    * @param org name of the organization
    * @param variablename name of the variable
    */
  def createOrgVariable(org: String, variablename: String, body: contract.CreateVariableOption): IO[GiteaError, Unit]

  /** Delete an org-level variable. `DELETE /orgs/{org}/actions/variables/{variablename}`. `None` when the server
    * answers 201 or 204 with no body; `Some` for 200.
    *
    * @param org name of the organization
    * @param variablename name of the variable
    */
  def deleteOrgVariable(org: String, variablename: String): IO[GiteaError, Option[contract.ActionVariable]]

  /** Lists all artifacts for a repository. `GET /repos/{owner}/{repo}/actions/artifacts`.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param name name of the artifact
    */
  def getArtifacts(
      owner: String,
      repo: String,
      name: Option[String] = None
  ): IO[GiteaError, contract.ActionArtifactsResponse]

  /** Gets a specific artifact for a workflow run. `GET /repos/{owner}/{repo}/actions/artifacts/{artifact_id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param artifactId id of the artifact
    */
  def getArtifact(owner: String, repo: String, artifactId: String): IO[GiteaError, contract.ActionArtifact]

  /** Deletes a specific artifact for a workflow run. `DELETE /repos/{owner}/{repo}/actions/artifacts/{artifact_id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param artifactId id of the artifact
    */
  def deleteArtifact(owner: String, repo: String, artifactId: String): IO[GiteaError, Unit]

  /** Lists all jobs for a repository. `GET /repos/{owner}/{repo}/actions/jobs`.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param status workflow status (pending, queued, in_progress, failure, success, skipped)
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    * @param sort sort jobs by attribute. Supported values are "id". Default is "id"
    * @param order sort order, either "asc" (ascending) or "desc" (descending). Default is "asc"
    */
  def listWorkflowJobs(
      owner: String,
      repo: String,
      status: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None,
      sort: Option[String] = None,
      order: Option[String] = None
  ): IO[GiteaError, contract.ActionWorkflowJobsResponse]

  /** Gets a specific workflow job for a workflow run. `GET /repos/{owner}/{repo}/actions/jobs/{job_id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param jobId id of the job
    */
  def getWorkflowJob(owner: String, repo: String, jobId: String): IO[GiteaError, contract.ActionWorkflowJob]

  /** Downloads the job logs for a workflow run. `GET /repos/{owner}/{repo}/actions/jobs/{job_id}/logs`. Buffers the
    * full binary body in memory. Follows redirects without forwarding `Authorization`; when `GiteaConfig.otp` is set,
    * redirects are not followed and a 3xx fails with `GiteaError.ServerError`.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param jobId id of the job
    */
  def downloadActionsRunJobLogs(owner: String, repo: String, jobId: Int): IO[GiteaError, Chunk[Byte]]

  /** Get repo-level runners. `GET /repos/{owner}/{repo}/actions/runners`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param disabled filter by disabled status (true or false)
    */
  def getRepoRunners(
      owner: String,
      repo: String,
      disabled: Option[Boolean] = None
  ): IO[GiteaError, contract.ActionRunnersResponse]

  /** Get a repository's actions runner registration token. `POST
    * /repos/{owner}/{repo}/actions/runners/registration-token`. Discards the response body; prefer
    * [[repoRunnerRegistrationToken]] to read the token.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def repoCreateRunnerRegistrationToken(owner: String, repo: String): IO[GiteaError, Unit]

  /** Get a repo-level runner. `GET /repos/{owner}/{repo}/actions/runners/{runner_id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param runnerId id of the runner
    */
  def getRepoRunner(owner: String, repo: String, runnerId: String): IO[GiteaError, contract.ActionRunner]

  /** Delete a repo-level runner. `DELETE /repos/{owner}/{repo}/actions/runners/{runner_id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param runnerId id of the runner
    */
  def deleteRepoRunner(owner: String, repo: String, runnerId: String): IO[GiteaError, Unit]

  /** Update a repo-level runner. `PATCH /repos/{owner}/{repo}/actions/runners/{runner_id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param runnerId id of the runner
    */
  def updateRepoRunner(
      owner: String,
      repo: String,
      runnerId: String,
      body: contract.EditActionRunnerOption
  ): IO[GiteaError, contract.ActionRunner]

  /** Lists all runs for a repository run. `GET /repos/{owner}/{repo}/actions/runs`.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param event workflow event name
    * @param branch workflow branch
    * @param status workflow status (pending, queued, in_progress, failure, success, skipped)
    * @param actor triggered by user
    * @param headSha triggering sha of the workflow run
    * @param excludePullRequests if true, the `pull_requests` field on each returned run is emptied
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def getWorkflowRuns(
      owner: String,
      repo: String,
      event: Option[String] = None,
      branch: Option[String] = None,
      status: Option[String] = None,
      actor: Option[String] = None,
      headSha: Option[String] = None,
      excludePullRequests: Option[Boolean] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, contract.ActionWorkflowRunsResponse]

  /** Gets a specific workflow run. `GET /repos/{owner}/{repo}/actions/runs/{run}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param run id of the run
    */
  def GetWorkflowRun(owner: String, repo: String, run: Int): IO[GiteaError, contract.ActionWorkflowRun]

  /** Delete a workflow run. `DELETE /repos/{owner}/{repo}/actions/runs/{run}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param run runid of the workflow run
    */
  def deleteActionRun(owner: String, repo: String, run: Int): IO[GiteaError, Unit]

  /** Lists all artifacts for a repository run. `GET /repos/{owner}/{repo}/actions/runs/{run}/artifacts`.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param run runid of the workflow run
    * @param name name of the artifact
    */
  def getArtifactsOfRun(
      owner: String,
      repo: String,
      run: Int,
      name: Option[String] = None
  ): IO[GiteaError, contract.ActionArtifactsResponse]

  /** Lists all jobs for a workflow run. `GET /repos/{owner}/{repo}/actions/runs/{run}/jobs`.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param run runid of the workflow run
    * @param status workflow status (pending, queued, in_progress, failure, success, skipped)
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    * @param sort sort jobs by attribute. Supported values are "id". Default is "id"
    * @param order sort order, either "asc" (ascending) or "desc" (descending). Default is "asc"
    */
  def listWorkflowRunJobs(
      owner: String,
      repo: String,
      run: Int,
      status: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None,
      sort: Option[String] = None,
      order: Option[String] = None
  ): IO[GiteaError, contract.ActionWorkflowJobsResponse]

  /** Reruns a specific workflow job in a run. `POST /repos/{owner}/{repo}/actions/runs/{run}/jobs/{job_id}/rerun`.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param run id of the run
    * @param jobId id of the job
    */
  def rerunWorkflowJob(owner: String, repo: String, run: Int, jobId: Int): IO[GiteaError, contract.ActionWorkflowJob]

  /** Reruns an entire workflow run. `POST /repos/{owner}/{repo}/actions/runs/{run}/rerun`.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param run id of the run
    */
  def rerunWorkflowRun(owner: String, repo: String, run: Int): IO[GiteaError, contract.ActionWorkflowRun]

  /** Reruns all failed jobs in a workflow run. `POST /repos/{owner}/{repo}/actions/runs/{run}/rerun-failed-jobs`.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param run id of the run
    */
  def rerunFailedWorkflowRun(owner: String, repo: String, run: Int): IO[GiteaError, Unit]

  /** List an repo's actions secrets. `GET /repos/{owner}/{repo}/actions/secrets`.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def repoListActionsSecrets(
      owner: String,
      repo: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Secret]]

  /** Create or Update a secret value in a repository. `PUT /repos/{owner}/{repo}/actions/secrets/{secretname}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param secretname name of the secret
    */
  def updateRepoSecret(
      owner: String,
      repo: String,
      secretname: String,
      body: contract.CreateOrUpdateSecretOption
  ): IO[GiteaError, Unit]

  /** Delete a secret in a repository. `DELETE /repos/{owner}/{repo}/actions/secrets/{secretname}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param secretname name of the secret
    */
  def deleteRepoSecret(owner: String, repo: String, secretname: String): IO[GiteaError, Unit]

  /** List a repository's action tasks. `GET /repos/{owner}/{repo}/actions/tasks`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param page page number of results to return (1-based)
    * @param limit page size of results, default maximum page size is 50
    */
  def ListActionTasks(
      owner: String,
      repo: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, contract.ActionTaskResponse]

  /** Get repo-level variables list. `GET /repos/{owner}/{repo}/actions/variables`.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def getRepoVariablesList(
      owner: String,
      repo: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.ActionVariable]]

  /** Get a repo-level variable. `GET /repos/{owner}/{repo}/actions/variables/{variablename}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param variablename name of the variable
    */
  def getRepoVariable(owner: String, repo: String, variablename: String): IO[GiteaError, contract.ActionVariable]

  /** Update a repo-level variable. `PUT /repos/{owner}/{repo}/actions/variables/{variablename}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param variablename name of the variable
    */
  def updateRepoVariable(
      owner: String,
      repo: String,
      variablename: String,
      body: contract.UpdateVariableOption
  ): IO[GiteaError, Unit]

  /** Create a repo-level variable. `POST /repos/{owner}/{repo}/actions/variables/{variablename}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param variablename name of the variable
    */
  def createRepoVariable(
      owner: String,
      repo: String,
      variablename: String,
      body: contract.CreateVariableOption
  ): IO[GiteaError, Unit]

  /** Delete a repo-level variable. `DELETE /repos/{owner}/{repo}/actions/variables/{variablename}`. `None` when the
    * server answers 201 or 204 with no body; `Some` for 200.
    *
    * @param owner owner of the repo
    * @param repo name of the repository
    * @param variablename name of the variable
    */
  def deleteRepoVariable(
      owner: String,
      repo: String,
      variablename: String
  ): IO[GiteaError, Option[contract.ActionVariable]]

  /** List repository workflows. `GET /repos/{owner}/{repo}/actions/workflows`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def ActionsListRepositoryWorkflows(owner: String, repo: String): IO[GiteaError, contract.ActionWorkflowResponse]

  /** Get a workflow. `GET /repos/{owner}/{repo}/actions/workflows/{workflow_id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param workflowId id of the workflow
    */
  def ActionsGetWorkflow(owner: String, repo: String, workflowId: String): IO[GiteaError, contract.ActionWorkflow]

  /** Disable a workflow. `PUT /repos/{owner}/{repo}/actions/workflows/{workflow_id}/disable`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param workflowId id of the workflow
    */
  def ActionsDisableWorkflow(owner: String, repo: String, workflowId: String): IO[GiteaError, Unit]

  /** Create a workflow dispatch event. `POST /repos/{owner}/{repo}/actions/workflows/{workflow_id}/dispatches`. `None`
    * when the server answers 204 with no body; `Some` for 200.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param workflowId id of the workflow
    * @param returnRunDetails Whether the response should include the workflow run ID and URLs.
    * @param scopedWorkflowSourceRepoId For a scoped workflow, the ID of the source repository providing it; omit or 0
    *   for a repo-level workflow.
    */
  def ActionsDispatchWorkflow(
      owner: String,
      repo: String,
      workflowId: String,
      body: contract.CreateActionWorkflowDispatch,
      returnRunDetails: Option[Boolean] = None,
      scopedWorkflowSourceRepoId: Option[Long] = None
  ): IO[GiteaError, Option[contract.RunDetails]]

  /** Enable a workflow. `PUT /repos/{owner}/{repo}/actions/workflows/{workflow_id}/enable`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param workflowId id of the workflow
    */
  def ActionsEnableWorkflow(owner: String, repo: String, workflowId: String): IO[GiteaError, Unit]

  /** Get workflow jobs. `GET /user/actions/jobs`.
    *
    * @param status workflow status (pending, queued, in_progress, failure, success, skipped)
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    * @param sort sort jobs by attribute. Supported values are "id". Default is "id"
    * @param order sort order, either "asc" (ascending) or "desc" (descending). Default is "asc"
    */
  def getUserWorkflowJobs(
      status: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None,
      sort: Option[String] = None,
      order: Option[String] = None
  ): IO[GiteaError, contract.ActionWorkflowJobsResponse]

  /** Get user-level runners. `GET /user/actions/runners`.
    *
    * @param disabled filter by disabled status (true or false)
    */
  def getUserRunners(disabled: Option[Boolean] = None): IO[GiteaError, contract.ActionRunnersResponse]

  /** Get a user's actions runner registration token. `POST /user/actions/runners/registration-token`. Discards the
    * response body; prefer [[userRunnerRegistrationToken]] to read the token.
    */
  def userCreateRunnerRegistrationToken(): IO[GiteaError, Unit]

  /** Get a user-level runner. `GET /user/actions/runners/{runner_id}`.
    *
    * @param runnerId id of the runner
    */
  def getUserRunner(runnerId: String): IO[GiteaError, contract.ActionRunner]

  /** Delete a user-level runner. `DELETE /user/actions/runners/{runner_id}`.
    *
    * @param runnerId id of the runner
    */
  def deleteUserRunner(runnerId: String): IO[GiteaError, Unit]

  /** Update a user-level runner. `PATCH /user/actions/runners/{runner_id}`.
    *
    * @param runnerId id of the runner
    */
  def updateUserRunner(runnerId: String, body: contract.EditActionRunnerOption): IO[GiteaError, contract.ActionRunner]

  /** Get workflow runs. `GET /user/actions/runs`.
    *
    * @param event workflow event name
    * @param branch workflow branch
    * @param status workflow status (pending, queued, in_progress, failure, success, skipped)
    * @param actor triggered by user
    * @param headSha triggering sha of the workflow run
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def getUserWorkflowRuns(
      event: Option[String] = None,
      branch: Option[String] = None,
      status: Option[String] = None,
      actor: Option[String] = None,
      headSha: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, contract.ActionWorkflowRunsResponse]

  /** Create or Update a secret value in a user scope. `PUT /user/actions/secrets/{secretname}`.
    *
    * @param secretname name of the secret
    */
  def updateUserSecret(secretname: String, body: contract.CreateOrUpdateSecretOption): IO[GiteaError, Unit]

  /** Delete a secret in a user scope. `DELETE /user/actions/secrets/{secretname}`.
    *
    * @param secretname name of the secret
    */
  def deleteUserSecret(secretname: String): IO[GiteaError, Unit]

  /** Get the user-level list of variables which is created by current doer. `GET /user/actions/variables`.
    *
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def getUserVariablesList(
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.ActionVariable]]

  /** Get a user-level variable which is created by current doer. `GET /user/actions/variables/{variablename}`.
    *
    * @param variablename name of the variable
    */
  def getUserVariable(variablename: String): IO[GiteaError, contract.ActionVariable]

  /** Update a user-level variable which is created by current doer. `PUT /user/actions/variables/{variablename}`.
    *
    * @param variablename name of the variable
    */
  def updateUserVariable(variablename: String, body: contract.UpdateVariableOption): IO[GiteaError, Unit]

  /** Create a user-level variable. `POST /user/actions/variables/{variablename}`.
    *
    * @param variablename name of the variable
    */
  def createUserVariable(variablename: String, body: contract.CreateVariableOption): IO[GiteaError, Unit]

  /** Delete a user-level variable which is created by current doer. `DELETE /user/actions/variables/{variablename}`.
    *
    * @param variablename name of the variable
    */
  def deleteUserVariable(variablename: String): IO[GiteaError, Unit]

  /** Get a global actions runner registration token, returning the token. `POST
    * /admin/actions/runners/registration-token`.
    */
  def adminRunnerRegistrationToken(): IO[GiteaError, contract.RunnerRegistrationToken]

  /** Get an organization's actions runner registration token, returning the token. `POST
    * /orgs/{org}/actions/runners/registration-token`.
    *
    * @param org name of the organization
    */
  def orgRunnerRegistrationToken(org: String): IO[GiteaError, contract.RunnerRegistrationToken]

  /** Get a repository's actions runner registration token, returning the token. `POST
    * /repos/{owner}/{repo}/actions/runners/registration-token`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def repoRunnerRegistrationToken(owner: String, repo: String): IO[GiteaError, contract.RunnerRegistrationToken]

  /** Get a user's actions runner registration token, returning the token. `POST
    * /user/actions/runners/registration-token`.
    */
  def userRunnerRegistrationToken(): IO[GiteaError, contract.RunnerRegistrationToken]
