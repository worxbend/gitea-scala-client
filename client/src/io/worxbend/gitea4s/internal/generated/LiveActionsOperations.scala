package io.worxbend.gitea4s.internal.generated

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.api.generated.ActionsOperations
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.GeneratedActionsRequests
import io.worxbend.gitea4s.internal.GiteaRequestExecutor
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

private[gitea4s] trait LiveActionsOperations extends ActionsOperations:
  protected def config: GiteaConfig
  protected def executor: GiteaRequestExecutor

  override def listAdminWorkflowJobs(
      status: Option[String],
      page: Option[Int],
      limit: Option[Int],
      sort: Option[String],
      order: Option[String]
  ): IO[GiteaError, contract.ActionWorkflowJobsResponse] =
    executor.send(
      GeneratedActionsRequests.listAdminWorkflowJobs(
        config,
        status = status,
        page = page,
        limit = limit,
        sort = sort,
        order = order
      )
    )

  override def getAdminRunners(disabled: Option[Boolean]): IO[GiteaError, contract.ActionRunnersResponse] =
    executor.send(GeneratedActionsRequests.getAdminRunners(config, disabled = disabled))

  override def adminCreateRunnerRegistrationToken(): IO[GiteaError, Unit] =
    executor.send(GeneratedActionsRequests.adminCreateRunnerRegistrationToken(config))

  override def getAdminRunner(runnerId: String): IO[GiteaError, contract.ActionRunner] =
    executor.send(GeneratedActionsRequests.getAdminRunner(config, runnerId = runnerId))

  override def deleteAdminRunner(runnerId: String): IO[GiteaError, Unit] =
    executor.send(GeneratedActionsRequests.deleteAdminRunner(config, runnerId = runnerId))

  override def updateAdminRunner(
      runnerId: String,
      body: contract.EditActionRunnerOption
  ): IO[GiteaError, contract.ActionRunner] =
    executor.send(GeneratedActionsRequests.updateAdminRunner(config, runnerId = runnerId, body = body))

  override def listAdminWorkflowRuns(
      event: Option[String],
      branch: Option[String],
      status: Option[String],
      actor: Option[String],
      headSha: Option[String],
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, contract.ActionWorkflowRunsResponse] =
    executor.send(
      GeneratedActionsRequests.listAdminWorkflowRuns(
        config,
        event = event,
        branch = branch,
        status = status,
        actor = actor,
        headSha = headSha,
        page = page,
        limit = limit
      )
    )

  override def getOrgWorkflowJobs(
      org: String,
      status: Option[String],
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, contract.ActionWorkflowJobsResponse] =
    executor.send(
      GeneratedActionsRequests.getOrgWorkflowJobs(config, org = org, status = status, page = page, limit = limit)
    )

  override def getOrgRunners(org: String, disabled: Option[Boolean]): IO[GiteaError, contract.ActionRunnersResponse] =
    executor.send(GeneratedActionsRequests.getOrgRunners(config, org = org, disabled = disabled))

  override def orgCreateRunnerRegistrationToken(org: String): IO[GiteaError, Unit] =
    executor.send(GeneratedActionsRequests.orgCreateRunnerRegistrationToken(config, org = org))

  override def getOrgRunner(org: String, runnerId: String): IO[GiteaError, contract.ActionRunner] =
    executor.send(GeneratedActionsRequests.getOrgRunner(config, org = org, runnerId = runnerId))

  override def deleteOrgRunner(org: String, runnerId: String): IO[GiteaError, Unit] =
    executor.send(GeneratedActionsRequests.deleteOrgRunner(config, org = org, runnerId = runnerId))

  override def updateOrgRunner(
      org: String,
      runnerId: String,
      body: contract.EditActionRunnerOption
  ): IO[GiteaError, contract.ActionRunner] =
    executor.send(GeneratedActionsRequests.updateOrgRunner(config, org = org, runnerId = runnerId, body = body))

  override def getOrgWorkflowRuns(
      org: String,
      event: Option[String],
      branch: Option[String],
      status: Option[String],
      actor: Option[String],
      headSha: Option[String],
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, contract.ActionWorkflowRunsResponse] =
    executor.send(
      GeneratedActionsRequests.getOrgWorkflowRuns(
        config,
        org = org,
        event = event,
        branch = branch,
        status = status,
        actor = actor,
        headSha = headSha,
        page = page,
        limit = limit
      )
    )

  override def orgListActionsSecrets(
      org: String,
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.Secret]] =
    executor.send(GeneratedActionsRequests.orgListActionsSecrets(config, org = org, page = page, limit = limit))

  override def updateOrgSecret(
      org: String,
      secretname: String,
      body: contract.CreateOrUpdateSecretOption
  ): IO[GiteaError, Unit] =
    executor.send(GeneratedActionsRequests.updateOrgSecret(config, org = org, secretname = secretname, body = body))

  override def deleteOrgSecret(org: String, secretname: String): IO[GiteaError, Unit] =
    executor.send(GeneratedActionsRequests.deleteOrgSecret(config, org = org, secretname = secretname))

  override def getOrgVariablesList(
      org: String,
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.ActionVariable]] =
    executor.send(GeneratedActionsRequests.getOrgVariablesList(config, org = org, page = page, limit = limit))

  override def getOrgVariable(org: String, variablename: String): IO[GiteaError, contract.ActionVariable] =
    executor.send(GeneratedActionsRequests.getOrgVariable(config, org = org, variablename = variablename))

  override def updateOrgVariable(
      org: String,
      variablename: String,
      body: contract.UpdateVariableOption
  ): IO[GiteaError, Unit] =
    executor.send(
      GeneratedActionsRequests.updateOrgVariable(config, org = org, variablename = variablename, body = body)
    )

  override def createOrgVariable(
      org: String,
      variablename: String,
      body: contract.CreateVariableOption
  ): IO[GiteaError, Unit] =
    executor.send(
      GeneratedActionsRequests.createOrgVariable(config, org = org, variablename = variablename, body = body)
    )

  override def deleteOrgVariable(org: String, variablename: String): IO[GiteaError, Option[contract.ActionVariable]] =
    executor.send(GeneratedActionsRequests.deleteOrgVariable(config, org = org, variablename = variablename))

  override def getArtifacts(
      owner: String,
      repo: String,
      name: Option[String]
  ): IO[GiteaError, contract.ActionArtifactsResponse] =
    executor.send(GeneratedActionsRequests.getArtifacts(config, owner = owner, repo = repo, name = name))

  override def getArtifact(owner: String, repo: String, artifactId: String): IO[GiteaError, contract.ActionArtifact] =
    executor.send(GeneratedActionsRequests.getArtifact(config, owner = owner, repo = repo, artifactId = artifactId))

  override def deleteArtifact(owner: String, repo: String, artifactId: String): IO[GiteaError, Unit] =
    executor.send(GeneratedActionsRequests.deleteArtifact(config, owner = owner, repo = repo, artifactId = artifactId))

  override def listWorkflowJobs(
      owner: String,
      repo: String,
      status: Option[String],
      page: Option[Int],
      limit: Option[Int],
      sort: Option[String],
      order: Option[String]
  ): IO[GiteaError, contract.ActionWorkflowJobsResponse] =
    executor.send(
      GeneratedActionsRequests.listWorkflowJobs(
        config,
        owner = owner,
        repo = repo,
        status = status,
        page = page,
        limit = limit,
        sort = sort,
        order = order
      )
    )

  override def getWorkflowJob(owner: String, repo: String, jobId: String): IO[GiteaError, contract.ActionWorkflowJob] =
    executor.send(GeneratedActionsRequests.getWorkflowJob(config, owner = owner, repo = repo, jobId = jobId))

  override def downloadActionsRunJobLogs(owner: String, repo: String, jobId: Int): IO[GiteaError, Chunk[Byte]] =
    executor.send(GeneratedActionsRequests.downloadActionsRunJobLogs(config, owner = owner, repo = repo, jobId = jobId))

  override def getRepoRunners(
      owner: String,
      repo: String,
      disabled: Option[Boolean]
  ): IO[GiteaError, contract.ActionRunnersResponse] =
    executor.send(GeneratedActionsRequests.getRepoRunners(config, owner = owner, repo = repo, disabled = disabled))

  override def repoCreateRunnerRegistrationToken(owner: String, repo: String): IO[GiteaError, Unit] =
    executor.send(GeneratedActionsRequests.repoCreateRunnerRegistrationToken(config, owner = owner, repo = repo))

  override def getRepoRunner(owner: String, repo: String, runnerId: String): IO[GiteaError, contract.ActionRunner] =
    executor.send(GeneratedActionsRequests.getRepoRunner(config, owner = owner, repo = repo, runnerId = runnerId))

  override def deleteRepoRunner(owner: String, repo: String, runnerId: String): IO[GiteaError, Unit] =
    executor.send(GeneratedActionsRequests.deleteRepoRunner(config, owner = owner, repo = repo, runnerId = runnerId))

  override def updateRepoRunner(
      owner: String,
      repo: String,
      runnerId: String,
      body: contract.EditActionRunnerOption
  ): IO[GiteaError, contract.ActionRunner] =
    executor.send(
      GeneratedActionsRequests.updateRepoRunner(config, owner = owner, repo = repo, runnerId = runnerId, body = body)
    )

  override def getWorkflowRuns(
      owner: String,
      repo: String,
      event: Option[String],
      branch: Option[String],
      status: Option[String],
      actor: Option[String],
      headSha: Option[String],
      excludePullRequests: Option[Boolean],
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, contract.ActionWorkflowRunsResponse] =
    executor.send(
      GeneratedActionsRequests.getWorkflowRuns(
        config,
        owner = owner,
        repo = repo,
        event = event,
        branch = branch,
        status = status,
        actor = actor,
        headSha = headSha,
        excludePullRequests = excludePullRequests,
        page = page,
        limit = limit
      )
    )

  override def GetWorkflowRun(owner: String, repo: String, run: Int): IO[GiteaError, contract.ActionWorkflowRun] =
    executor.send(GeneratedActionsRequests.GetWorkflowRun(config, owner = owner, repo = repo, run = run))

  override def deleteActionRun(owner: String, repo: String, run: Int): IO[GiteaError, Unit] =
    executor.send(GeneratedActionsRequests.deleteActionRun(config, owner = owner, repo = repo, run = run))

  override def getArtifactsOfRun(
      owner: String,
      repo: String,
      run: Int,
      name: Option[String]
  ): IO[GiteaError, contract.ActionArtifactsResponse] =
    executor.send(
      GeneratedActionsRequests.getArtifactsOfRun(config, owner = owner, repo = repo, run = run, name = name)
    )

  override def listWorkflowRunJobs(
      owner: String,
      repo: String,
      run: Int,
      status: Option[String],
      page: Option[Int],
      limit: Option[Int],
      sort: Option[String],
      order: Option[String]
  ): IO[GiteaError, contract.ActionWorkflowJobsResponse] =
    executor.send(
      GeneratedActionsRequests.listWorkflowRunJobs(
        config,
        owner = owner,
        repo = repo,
        run = run,
        status = status,
        page = page,
        limit = limit,
        sort = sort,
        order = order
      )
    )

  override def rerunWorkflowJob(
      owner: String,
      repo: String,
      run: Int,
      jobId: Int
  ): IO[GiteaError, contract.ActionWorkflowJob] =
    executor.send(
      GeneratedActionsRequests.rerunWorkflowJob(config, owner = owner, repo = repo, run = run, jobId = jobId)
    )

  override def rerunWorkflowRun(owner: String, repo: String, run: Int): IO[GiteaError, contract.ActionWorkflowRun] =
    executor.send(GeneratedActionsRequests.rerunWorkflowRun(config, owner = owner, repo = repo, run = run))

  override def rerunFailedWorkflowRun(owner: String, repo: String, run: Int): IO[GiteaError, Unit] =
    executor.send(GeneratedActionsRequests.rerunFailedWorkflowRun(config, owner = owner, repo = repo, run = run))

  override def repoListActionsSecrets(
      owner: String,
      repo: String,
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.Secret]] =
    executor.send(
      GeneratedActionsRequests.repoListActionsSecrets(config, owner = owner, repo = repo, page = page, limit = limit)
    )

  override def updateRepoSecret(
      owner: String,
      repo: String,
      secretname: String,
      body: contract.CreateOrUpdateSecretOption
  ): IO[GiteaError, Unit] =
    executor.send(
      GeneratedActionsRequests.updateRepoSecret(
        config,
        owner = owner,
        repo = repo,
        secretname = secretname,
        body = body
      )
    )

  override def deleteRepoSecret(owner: String, repo: String, secretname: String): IO[GiteaError, Unit] =
    executor.send(
      GeneratedActionsRequests.deleteRepoSecret(config, owner = owner, repo = repo, secretname = secretname)
    )

  override def ListActionTasks(
      owner: String,
      repo: String,
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, contract.ActionTaskResponse] =
    executor.send(
      GeneratedActionsRequests.ListActionTasks(config, owner = owner, repo = repo, page = page, limit = limit)
    )

  override def getRepoVariablesList(
      owner: String,
      repo: String,
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.ActionVariable]] =
    executor.send(
      GeneratedActionsRequests.getRepoVariablesList(config, owner = owner, repo = repo, page = page, limit = limit)
    )

  override def getRepoVariable(
      owner: String,
      repo: String,
      variablename: String
  ): IO[GiteaError, contract.ActionVariable] =
    executor.send(
      GeneratedActionsRequests.getRepoVariable(config, owner = owner, repo = repo, variablename = variablename)
    )

  override def updateRepoVariable(
      owner: String,
      repo: String,
      variablename: String,
      body: contract.UpdateVariableOption
  ): IO[GiteaError, Unit] =
    executor.send(
      GeneratedActionsRequests.updateRepoVariable(
        config,
        owner = owner,
        repo = repo,
        variablename = variablename,
        body = body
      )
    )

  override def createRepoVariable(
      owner: String,
      repo: String,
      variablename: String,
      body: contract.CreateVariableOption
  ): IO[GiteaError, Unit] =
    executor.send(
      GeneratedActionsRequests.createRepoVariable(
        config,
        owner = owner,
        repo = repo,
        variablename = variablename,
        body = body
      )
    )

  override def deleteRepoVariable(
      owner: String,
      repo: String,
      variablename: String
  ): IO[GiteaError, Option[contract.ActionVariable]] =
    executor.send(
      GeneratedActionsRequests.deleteRepoVariable(config, owner = owner, repo = repo, variablename = variablename)
    )

  override def ActionsListRepositoryWorkflows(
      owner: String,
      repo: String
  ): IO[GiteaError, contract.ActionWorkflowResponse] =
    executor.send(GeneratedActionsRequests.ActionsListRepositoryWorkflows(config, owner = owner, repo = repo))

  override def ActionsGetWorkflow(
      owner: String,
      repo: String,
      workflowId: String
  ): IO[GiteaError, contract.ActionWorkflow] =
    executor.send(
      GeneratedActionsRequests.ActionsGetWorkflow(config, owner = owner, repo = repo, workflowId = workflowId)
    )

  override def ActionsDisableWorkflow(owner: String, repo: String, workflowId: String): IO[GiteaError, Unit] =
    executor.send(
      GeneratedActionsRequests.ActionsDisableWorkflow(config, owner = owner, repo = repo, workflowId = workflowId)
    )

  override def ActionsDispatchWorkflow(
      owner: String,
      repo: String,
      workflowId: String,
      body: contract.CreateActionWorkflowDispatch,
      returnRunDetails: Option[Boolean],
      scopedWorkflowSourceRepoId: Option[Long]
  ): IO[GiteaError, Option[contract.RunDetails]] =
    executor.send(
      GeneratedActionsRequests.ActionsDispatchWorkflow(
        config,
        owner = owner,
        repo = repo,
        workflowId = workflowId,
        body = body,
        returnRunDetails = returnRunDetails,
        scopedWorkflowSourceRepoId = scopedWorkflowSourceRepoId
      )
    )

  override def ActionsEnableWorkflow(owner: String, repo: String, workflowId: String): IO[GiteaError, Unit] =
    executor.send(
      GeneratedActionsRequests.ActionsEnableWorkflow(config, owner = owner, repo = repo, workflowId = workflowId)
    )

  override def getUserWorkflowJobs(
      status: Option[String],
      page: Option[Int],
      limit: Option[Int],
      sort: Option[String],
      order: Option[String]
  ): IO[GiteaError, contract.ActionWorkflowJobsResponse] =
    executor.send(
      GeneratedActionsRequests.getUserWorkflowJobs(
        config,
        status = status,
        page = page,
        limit = limit,
        sort = sort,
        order = order
      )
    )

  override def getUserRunners(disabled: Option[Boolean]): IO[GiteaError, contract.ActionRunnersResponse] =
    executor.send(GeneratedActionsRequests.getUserRunners(config, disabled = disabled))

  override def userCreateRunnerRegistrationToken(): IO[GiteaError, Unit] =
    executor.send(GeneratedActionsRequests.userCreateRunnerRegistrationToken(config))

  override def getUserRunner(runnerId: String): IO[GiteaError, contract.ActionRunner] =
    executor.send(GeneratedActionsRequests.getUserRunner(config, runnerId = runnerId))

  override def deleteUserRunner(runnerId: String): IO[GiteaError, Unit] =
    executor.send(GeneratedActionsRequests.deleteUserRunner(config, runnerId = runnerId))

  override def updateUserRunner(
      runnerId: String,
      body: contract.EditActionRunnerOption
  ): IO[GiteaError, contract.ActionRunner] =
    executor.send(GeneratedActionsRequests.updateUserRunner(config, runnerId = runnerId, body = body))

  override def getUserWorkflowRuns(
      event: Option[String],
      branch: Option[String],
      status: Option[String],
      actor: Option[String],
      headSha: Option[String],
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, contract.ActionWorkflowRunsResponse] =
    executor.send(
      GeneratedActionsRequests.getUserWorkflowRuns(
        config,
        event = event,
        branch = branch,
        status = status,
        actor = actor,
        headSha = headSha,
        page = page,
        limit = limit
      )
    )

  override def updateUserSecret(secretname: String, body: contract.CreateOrUpdateSecretOption): IO[GiteaError, Unit] =
    executor.send(GeneratedActionsRequests.updateUserSecret(config, secretname = secretname, body = body))

  override def deleteUserSecret(secretname: String): IO[GiteaError, Unit] =
    executor.send(GeneratedActionsRequests.deleteUserSecret(config, secretname = secretname))

  override def getUserVariablesList(
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.ActionVariable]] =
    executor.send(GeneratedActionsRequests.getUserVariablesList(config, page = page, limit = limit))

  override def getUserVariable(variablename: String): IO[GiteaError, contract.ActionVariable] =
    executor.send(GeneratedActionsRequests.getUserVariable(config, variablename = variablename))

  override def updateUserVariable(variablename: String, body: contract.UpdateVariableOption): IO[GiteaError, Unit] =
    executor.send(GeneratedActionsRequests.updateUserVariable(config, variablename = variablename, body = body))

  override def createUserVariable(variablename: String, body: contract.CreateVariableOption): IO[GiteaError, Unit] =
    executor.send(GeneratedActionsRequests.createUserVariable(config, variablename = variablename, body = body))

  override def deleteUserVariable(variablename: String): IO[GiteaError, Unit] =
    executor.send(GeneratedActionsRequests.deleteUserVariable(config, variablename = variablename))

  override def adminRunnerRegistrationToken(): IO[GiteaError, contract.RunnerRegistrationToken] =
    executor.send(GeneratedActionsRequests.adminRunnerRegistrationToken(config))

  override def orgRunnerRegistrationToken(org: String): IO[GiteaError, contract.RunnerRegistrationToken] =
    executor.send(GeneratedActionsRequests.orgRunnerRegistrationToken(config, org = org))

  override def repoRunnerRegistrationToken(
      owner: String,
      repo: String
  ): IO[GiteaError, contract.RunnerRegistrationToken] =
    executor.send(GeneratedActionsRequests.repoRunnerRegistrationToken(config, owner = owner, repo = repo))

  override def userRunnerRegistrationToken(): IO[GiteaError, contract.RunnerRegistrationToken] =
    executor.send(GeneratedActionsRequests.userRunnerRegistrationToken(config))
