package io.worxbend.gitea4s.api.generated

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

/** Generated Gitea operations.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a
  * non-success status, on a transport failure or timeout, and on a body that does not decode.
  * A GET or HEAD that fails with a retryable error is retried up to `GiteaConfig.maxRetries`
  * times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set: a transient
  * transport failure, a 429, or a 500/502/503/504. Other methods are sent once. An idempotent
  * write opts in by taking its request from the matching `Generated*Requests` builder, calling
  * `copy(retryable = true)` and running it with `GiteaRequestExecutor.send`.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a
  * `GiteaError`.
  *
  * Methods returning `Chunk` issue one request and return that single response; they do not
  * follow further pages, even when they take `page` and `limit`.
  */
trait ActionsOperations:
  /** Lists all jobs. `GET /admin/actions/jobs`. */
  def listAdminWorkflowJobs(
      status: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None,
      sort: Option[String] = None,
      order: Option[String] = None
  ): IO[GiteaError, contract.ActionWorkflowJobsResponse]
  /** Get all runners. `GET /admin/actions/runners`. */
  def getAdminRunners(disabled: Option[Boolean] = None): IO[GiteaError, contract.ActionRunnersResponse]
  /** Get a global actions runner registration token. `POST /admin/actions/runners/registration-token`. */
  def adminCreateRunnerRegistrationToken(): IO[GiteaError, Unit]
  /** Get a global runner. `GET /admin/actions/runners/{runner_id}`. */
  def getAdminRunner(runnerId: String): IO[GiteaError, contract.ActionRunner]
  /** Delete a global runner. `DELETE /admin/actions/runners/{runner_id}`. */
  def deleteAdminRunner(runnerId: String): IO[GiteaError, Unit]
  /** Update a global runner. `PATCH /admin/actions/runners/{runner_id}`. */
  def updateAdminRunner(runnerId: String, body: contract.EditActionRunnerOption): IO[GiteaError, contract.ActionRunner]
  /** Lists all runs. `GET /admin/actions/runs`. */
  def listAdminWorkflowRuns(
      event: Option[String] = None,
      branch: Option[String] = None,
      status: Option[String] = None,
      actor: Option[String] = None,
      headSha: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, contract.ActionWorkflowRunsResponse]
  /** Get org-level workflow jobs. `GET /orgs/{org}/actions/jobs`. */
  def getOrgWorkflowJobs(
      org: String,
      status: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, contract.ActionWorkflowJobsResponse]
  /** Get org-level runners. `GET /orgs/{org}/actions/runners`. */
  def getOrgRunners(org: String, disabled: Option[Boolean] = None): IO[GiteaError, contract.ActionRunnersResponse]
  /** Get an organization's actions runner registration token. `POST /orgs/{org}/actions/runners/registration-token`. */
  def orgCreateRunnerRegistrationToken(org: String): IO[GiteaError, Unit]
  /** Get an org-level runner. `GET /orgs/{org}/actions/runners/{runner_id}`. */
  def getOrgRunner(org: String, runnerId: String): IO[GiteaError, contract.ActionRunner]
  /** Delete an org-level runner. `DELETE /orgs/{org}/actions/runners/{runner_id}`. */
  def deleteOrgRunner(org: String, runnerId: String): IO[GiteaError, Unit]
  /** Update an org-level runner. `PATCH /orgs/{org}/actions/runners/{runner_id}`. */
  def updateOrgRunner(
      org: String,
      runnerId: String,
      body: contract.EditActionRunnerOption
  ): IO[GiteaError, contract.ActionRunner]
  /** Get org-level workflow runs. `GET /orgs/{org}/actions/runs`. */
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
  /** List an organization's actions secrets. `GET /orgs/{org}/actions/secrets`. */
  def orgListActionsSecrets(
      org: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Secret]]
  /** Create or Update a secret value in an organization. `PUT /orgs/{org}/actions/secrets/{secretname}`. */
  def updateOrgSecret(org: String, secretname: String, body: contract.CreateOrUpdateSecretOption): IO[GiteaError, Unit]
  /** Delete a secret in an organization. `DELETE /orgs/{org}/actions/secrets/{secretname}`. */
  def deleteOrgSecret(org: String, secretname: String): IO[GiteaError, Unit]
  /** Get an org-level variables list. `GET /orgs/{org}/actions/variables`. */
  def getOrgVariablesList(
      org: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.ActionVariable]]
  /** Get an org-level variable. `GET /orgs/{org}/actions/variables/{variablename}`. */
  def getOrgVariable(org: String, variablename: String): IO[GiteaError, contract.ActionVariable]
  /** Update an org-level variable. `PUT /orgs/{org}/actions/variables/{variablename}`. */
  def updateOrgVariable(org: String, variablename: String, body: contract.UpdateVariableOption): IO[GiteaError, Unit]
  /** Create an org-level variable. `POST /orgs/{org}/actions/variables/{variablename}`. */
  def createOrgVariable(org: String, variablename: String, body: contract.CreateVariableOption): IO[GiteaError, Unit]
  /** Delete an org-level variable. `DELETE /orgs/{org}/actions/variables/{variablename}`. `None` when the server
    * answers 201 or 204 with no body; `Some` for 200.
    */
  def deleteOrgVariable(org: String, variablename: String): IO[GiteaError, Option[contract.ActionVariable]]
  /** Lists all artifacts for a repository. `GET /repos/{owner}/{repo}/actions/artifacts`. */
  def getArtifacts(
      owner: String,
      repo: String,
      name: Option[String] = None
  ): IO[GiteaError, contract.ActionArtifactsResponse]
  /** Gets a specific artifact for a workflow run. `GET /repos/{owner}/{repo}/actions/artifacts/{artifact_id}`. */
  def getArtifact(owner: String, repo: String, artifactId: String): IO[GiteaError, contract.ActionArtifact]
  /** Deletes a specific artifact for a workflow run. `DELETE /repos/{owner}/{repo}/actions/artifacts/{artifact_id}`. */
  def deleteArtifact(owner: String, repo: String, artifactId: String): IO[GiteaError, Unit]
  /** Lists all jobs for a repository. `GET /repos/{owner}/{repo}/actions/jobs`. */
  def listWorkflowJobs(
      owner: String,
      repo: String,
      status: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None,
      sort: Option[String] = None,
      order: Option[String] = None
  ): IO[GiteaError, contract.ActionWorkflowJobsResponse]
  /** Gets a specific workflow job for a workflow run. `GET /repos/{owner}/{repo}/actions/jobs/{job_id}`. */
  def getWorkflowJob(owner: String, repo: String, jobId: String): IO[GiteaError, contract.ActionWorkflowJob]
  /** Downloads the job logs for a workflow run. `GET /repos/{owner}/{repo}/actions/jobs/{job_id}/logs`. */
  def downloadActionsRunJobLogs(owner: String, repo: String, jobId: Int): IO[GiteaError, Chunk[Byte]]
  /** Get repo-level runners. `GET /repos/{owner}/{repo}/actions/runners`. */
  def getRepoRunners(
      owner: String,
      repo: String,
      disabled: Option[Boolean] = None
  ): IO[GiteaError, contract.ActionRunnersResponse]
  /** Get a repository's actions runner registration token. `POST
    * /repos/{owner}/{repo}/actions/runners/registration-token`.
    */
  def repoCreateRunnerRegistrationToken(owner: String, repo: String): IO[GiteaError, Unit]
  /** Get a repo-level runner. `GET /repos/{owner}/{repo}/actions/runners/{runner_id}`. */
  def getRepoRunner(owner: String, repo: String, runnerId: String): IO[GiteaError, contract.ActionRunner]
  /** Delete a repo-level runner. `DELETE /repos/{owner}/{repo}/actions/runners/{runner_id}`. */
  def deleteRepoRunner(owner: String, repo: String, runnerId: String): IO[GiteaError, Unit]
  /** Update a repo-level runner. `PATCH /repos/{owner}/{repo}/actions/runners/{runner_id}`. */
  def updateRepoRunner(
      owner: String,
      repo: String,
      runnerId: String,
      body: contract.EditActionRunnerOption
  ): IO[GiteaError, contract.ActionRunner]
  /** Lists all runs for a repository run. `GET /repos/{owner}/{repo}/actions/runs`. */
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
  /** Gets a specific workflow run. `GET /repos/{owner}/{repo}/actions/runs/{run}`. */
  def GetWorkflowRun(owner: String, repo: String, run: Int): IO[GiteaError, contract.ActionWorkflowRun]
  /** Delete a workflow run. `DELETE /repos/{owner}/{repo}/actions/runs/{run}`. */
  def deleteActionRun(owner: String, repo: String, run: Int): IO[GiteaError, Unit]
  /** Lists all artifacts for a repository run. `GET /repos/{owner}/{repo}/actions/runs/{run}/artifacts`. */
  def getArtifactsOfRun(
      owner: String,
      repo: String,
      run: Int,
      name: Option[String] = None
  ): IO[GiteaError, contract.ActionArtifactsResponse]
  /** Lists all jobs for a workflow run. `GET /repos/{owner}/{repo}/actions/runs/{run}/jobs`. */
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
  /** Reruns a specific workflow job in a run. `POST /repos/{owner}/{repo}/actions/runs/{run}/jobs/{job_id}/rerun`. */
  def rerunWorkflowJob(owner: String, repo: String, run: Int, jobId: Int): IO[GiteaError, contract.ActionWorkflowJob]
  /** Reruns an entire workflow run. `POST /repos/{owner}/{repo}/actions/runs/{run}/rerun`. */
  def rerunWorkflowRun(owner: String, repo: String, run: Int): IO[GiteaError, contract.ActionWorkflowRun]
  /** Reruns all failed jobs in a workflow run. `POST /repos/{owner}/{repo}/actions/runs/{run}/rerun-failed-jobs`. */
  def rerunFailedWorkflowRun(owner: String, repo: String, run: Int): IO[GiteaError, Unit]
  /** List an repo's actions secrets. `GET /repos/{owner}/{repo}/actions/secrets`. */
  def repoListActionsSecrets(
      owner: String,
      repo: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Secret]]
  /** Create or Update a secret value in a repository. `PUT /repos/{owner}/{repo}/actions/secrets/{secretname}`. */
  def updateRepoSecret(
      owner: String,
      repo: String,
      secretname: String,
      body: contract.CreateOrUpdateSecretOption
  ): IO[GiteaError, Unit]
  /** Delete a secret in a repository. `DELETE /repos/{owner}/{repo}/actions/secrets/{secretname}`. */
  def deleteRepoSecret(owner: String, repo: String, secretname: String): IO[GiteaError, Unit]
  /** List a repository's action tasks. `GET /repos/{owner}/{repo}/actions/tasks`. */
  def ListActionTasks(
      owner: String,
      repo: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, contract.ActionTaskResponse]
  /** Get repo-level variables list. `GET /repos/{owner}/{repo}/actions/variables`. */
  def getRepoVariablesList(
      owner: String,
      repo: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.ActionVariable]]
  /** Get a repo-level variable. `GET /repos/{owner}/{repo}/actions/variables/{variablename}`. */
  def getRepoVariable(owner: String, repo: String, variablename: String): IO[GiteaError, contract.ActionVariable]
  /** Update a repo-level variable. `PUT /repos/{owner}/{repo}/actions/variables/{variablename}`. */
  def updateRepoVariable(
      owner: String,
      repo: String,
      variablename: String,
      body: contract.UpdateVariableOption
  ): IO[GiteaError, Unit]
  /** Create a repo-level variable. `POST /repos/{owner}/{repo}/actions/variables/{variablename}`. */
  def createRepoVariable(
      owner: String,
      repo: String,
      variablename: String,
      body: contract.CreateVariableOption
  ): IO[GiteaError, Unit]
  /** Delete a repo-level variable. `DELETE /repos/{owner}/{repo}/actions/variables/{variablename}`. `None` when the
    * server answers 201 or 204 with no body; `Some` for 200.
    */
  def deleteRepoVariable(
      owner: String,
      repo: String,
      variablename: String
  ): IO[GiteaError, Option[contract.ActionVariable]]
  /** List repository workflows. `GET /repos/{owner}/{repo}/actions/workflows`. */
  def ActionsListRepositoryWorkflows(owner: String, repo: String): IO[GiteaError, contract.ActionWorkflowResponse]
  /** Get a workflow. `GET /repos/{owner}/{repo}/actions/workflows/{workflow_id}`. */
  def ActionsGetWorkflow(owner: String, repo: String, workflowId: String): IO[GiteaError, contract.ActionWorkflow]
  /** Disable a workflow. `PUT /repos/{owner}/{repo}/actions/workflows/{workflow_id}/disable`. */
  def ActionsDisableWorkflow(owner: String, repo: String, workflowId: String): IO[GiteaError, Unit]
  /** Create a workflow dispatch event. `POST /repos/{owner}/{repo}/actions/workflows/{workflow_id}/dispatches`. `None`
    * when the server answers 204 with no body; `Some` for 200.
    */
  def ActionsDispatchWorkflow(
      owner: String,
      repo: String,
      workflowId: String,
      body: contract.CreateActionWorkflowDispatch,
      returnRunDetails: Option[Boolean] = None,
      scopedWorkflowSourceRepoId: Option[Long] = None
  ): IO[GiteaError, Option[contract.RunDetails]]
  /** Enable a workflow. `PUT /repos/{owner}/{repo}/actions/workflows/{workflow_id}/enable`. */
  def ActionsEnableWorkflow(owner: String, repo: String, workflowId: String): IO[GiteaError, Unit]
  /** Get workflow jobs. `GET /user/actions/jobs`. */
  def getUserWorkflowJobs(
      status: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None,
      sort: Option[String] = None,
      order: Option[String] = None
  ): IO[GiteaError, contract.ActionWorkflowJobsResponse]
  /** Get user-level runners. `GET /user/actions/runners`. */
  def getUserRunners(disabled: Option[Boolean] = None): IO[GiteaError, contract.ActionRunnersResponse]
  /** Get a user's actions runner registration token. `POST /user/actions/runners/registration-token`. */
  def userCreateRunnerRegistrationToken(): IO[GiteaError, Unit]
  /** Get a user-level runner. `GET /user/actions/runners/{runner_id}`. */
  def getUserRunner(runnerId: String): IO[GiteaError, contract.ActionRunner]
  /** Delete a user-level runner. `DELETE /user/actions/runners/{runner_id}`. */
  def deleteUserRunner(runnerId: String): IO[GiteaError, Unit]
  /** Update a user-level runner. `PATCH /user/actions/runners/{runner_id}`. */
  def updateUserRunner(runnerId: String, body: contract.EditActionRunnerOption): IO[GiteaError, contract.ActionRunner]
  /** Get workflow runs. `GET /user/actions/runs`. */
  def getUserWorkflowRuns(
      event: Option[String] = None,
      branch: Option[String] = None,
      status: Option[String] = None,
      actor: Option[String] = None,
      headSha: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, contract.ActionWorkflowRunsResponse]
  /** Create or Update a secret value in a user scope. `PUT /user/actions/secrets/{secretname}`. */
  def updateUserSecret(secretname: String, body: contract.CreateOrUpdateSecretOption): IO[GiteaError, Unit]
  /** Delete a secret in a user scope. `DELETE /user/actions/secrets/{secretname}`. */
  def deleteUserSecret(secretname: String): IO[GiteaError, Unit]
  /** Get the user-level list of variables which is created by current doer. `GET /user/actions/variables`. */
  def getUserVariablesList(
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.ActionVariable]]
  /** Get a user-level variable which is created by current doer. `GET /user/actions/variables/{variablename}`. */
  def getUserVariable(variablename: String): IO[GiteaError, contract.ActionVariable]
  /** Update a user-level variable which is created by current doer. `PUT /user/actions/variables/{variablename}`. */
  def updateUserVariable(variablename: String, body: contract.UpdateVariableOption): IO[GiteaError, Unit]
  /** Create a user-level variable. `POST /user/actions/variables/{variablename}`. */
  def createUserVariable(variablename: String, body: contract.CreateVariableOption): IO[GiteaError, Unit]
  /** Delete a user-level variable which is created by current doer. `DELETE /user/actions/variables/{variablename}`. */
  def deleteUserVariable(variablename: String): IO[GiteaError, Unit]
