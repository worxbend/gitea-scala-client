package io.worxbend.gitea4s.http

import java.time.Instant

import io.worxbend.gitea4s.{Accept, CredentialHeaders, GiteaConfig, GiteaConfigParsing}
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.internal.http.EndpointMethods.httpMethod
import io.worxbend.gitea4s.model.{
  ActionWorkflowJobsResponse,
  ActionWorkflowRun,
  ActionWorkflowRunsResponse,
  AddTimeOption,
  AnnotatedTag,
  AttachmentUpload,
  Branch,
  BranchProtection,
  ChangedFile,
  Comment,
  Commit,
  CommitDiffType,
  CommitStatus,
  CurrentAccessToken,
  CombinedStatus,
  ContentsResponse,
  CreateIssue,
  CreateIssueComment,
  CreateBranchRepoOption,
  CreateBranchProtectionOption,
  CreateForkOption,
  CreateRepoOption,
  CreatePullRequestOption,
  CreatePullReviewCommentReplyOptions,
  CreatePullReviewOptions,
  CreateStatusOption,
  CreateTagProtectionOption,
  DismissPullReviewOptions,
  EditDeadlineOption,
  EditGitHookOption,
  EditIssueComment,
  EditIssue,
  EditRepoOption,
  EditBranchProtectionOption,
  EditTagProtectionOption,
  EditPullRequestOption,
  EditReactionOption,
  GitBlobResponse,
  GitHook,
  GitTreeResponse,
  GeneralAPISettings,
  GeneralAttachmentSettings,
  GeneralRepoSettings,
  GeneralUISettings,
  Issue,
  IssueAssigneesOption,
  IssueDeadline,
  IssueLabelsOption,
  IssueMeta,
  Label,
  LanguageStatistics,
  LockIssueOption,
  MergePullRequestOption,
  NewIssuePinsAllowed,
  Note,
  NotificationCount,
  NotificationThread,
  Organization,
  Page,
  PullRequest,
  PullReview,
  PullReviewComment,
  PullReviewRequestOptions,
  Reaction,
  Reference,
  RenameBranchRepoOption,
  Release,
  ReleaseAsset,
  RepoCollaboratorPermission,
  Repository,
  StopWatch,
  SubmitPullReviewOptions,
  Tag,
  TagProtection,
  Team,
  TransferRepoOption,
  UpdateBranchRepoOption,
  UpdateBranchProtectionPriorities,
  TrackedTime,
  User,
  WatchInfo
}
import io.worxbend.gitea4s.model.contract.Attachment
import sttp.client4.*
import sttp.model.{MediaType, Method, StatusCode, Uri}
import zio.Chunk
import zio.json.*

/** Pure builders of [[GiteaRequest]] values: nothing here touches the network.
  *
  * A built request is sent by a
  * [[io.worxbend.gitea4s.internal.GiteaRequestExecutor GiteaRequestExecutor]],
  * which is what every [[io.worxbend.gitea4s.GiteaClient GiteaClient]] facade uses.
  *
  *  - Retries: a request is retryable by default exactly when its endpoint's
  *    verb is GET or HEAD.
  *  - Paging: on builders that return a `Page[A]`, a missing page means
  *    page 1 and a missing limit means `GiteaConfig.pageSize`. The envelope
  *    builders (workflow runs, attempt jobs, git tree) send only the
  *    page/limit/per_page the caller set.
  *  - Paging on other builders: the combined commit status, though not a
  *    `Page[A]`, also fills a missing page with 1 and a missing limit with
  *    `GiteaConfig.pageSize`, so both are always sent.
  *  - Body size: buffered JSON (and diff/patch) responses are capped at
  *    32 MiB on the wire, while binary downloads are deliberately uncapped.
  */
object GiteaRequests:
  private[http] def binaryFromContract(
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      query: List[(String, String)] = Nil
  ): GiteaRequest[Chunk[Byte]] =
    getBytes(config, BinaryTarget(endpoint, path, query))

  def downloadArtifact(
      config: GiteaConfig,
      owner: String,
      repo: String,
      artifactId: String
  ): GiteaRequest[Chunk[Byte]] =
    binaryFromContract(config, GiteaEndpoints.downloadArtifact,
      List("repos", owner, repo, "actions", "artifacts", artifactId, "zip"))

  private def uploadAttachment(
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      name: Option[String],
      upload: AttachmentUpload
  ): GiteaRequest[Attachment] =
    val query = name.toList.map("name" -> _)
    val request = jsonRequest(config)
      .method(endpoint.httpMethod, apiUri(config.baseUrl, path, query))
      .multipartBody(multipart("attachment", upload.content.toArray).fileName(dispositionSafeFileName(upload.fileName)))
    jsonCall(config, endpoint, request, response =>
      GiteaResponseMapper.decodeJsonAt[Attachment](response, StatusCode.Created))

  /** Percent-encodes control characters, double quotes and backslashes, as OkHttp and browsers do.
    *
    * sttp writes the file name into `Content-Disposition` verbatim, so a CR or
    * LF in it would start a new part header, a double quote would end the
    * quoted `filename` value early, and a backslash would escape the closing
    * quote for an RFC quoted-string parser.
    */
  private def dispositionSafeFileName(fileName: String): String =
    fileName.flatMap { character =>
      if Character.isISOControl(character) || character == '"' || character == '\\' then f"%%${character.toInt}%02X"
      else character.toString
    }

  def issueCreateIssueCommentAttachment(
      config: GiteaConfig, owner: String, repo: String, id: Long, upload: AttachmentUpload, name: Option[String] = None
  ): GiteaRequest[Attachment] =
    uploadAttachment(config, GiteaEndpoints.issueCreateIssueCommentAttachment,
      List("repos", owner, repo, "issues", "comments", id.toString, "assets"), name, upload)

  def issueCreateIssueAttachment(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      upload: AttachmentUpload,
      name: Option[String] = None
  ): GiteaRequest[Attachment] =
    uploadAttachment(config, GiteaEndpoints.issueCreateIssueAttachment,
      List("repos", owner, repo, "issues", index.toString, "assets"), name, upload)

  def repoCreateReleaseAttachment(
      config: GiteaConfig, owner: String, repo: String, id: Long, upload: AttachmentUpload, name: Option[String] = None
  ): GiteaRequest[Attachment] =
    uploadAttachment(config, GiteaEndpoints.repoCreateReleaseAttachment,
      List("repos", owner, repo, "releases", id.toString, "assets"), name, upload)

  private[http] def fromContract[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      query: List[(String, String)],
      body: Option[String],
      decode: Response[String] => Either[GiteaError, A],
      contentType: MediaType = MediaType.ApplicationJson,
      accept: Accept = Accept.Json
  ): GiteaRequest[A] =
    call(config, endpoint, path, query, body, decode, contentType, accept)

  def generalAPISettings(config: GiteaConfig): GiteaRequest[GeneralAPISettings] =
    get(config, GiteaEndpoints.getGeneralAPISettings, List("settings", "api"), Nil,
      GiteaResponseMapper.decodeJson[GeneralAPISettings])

  def generalAttachmentSettings(config: GiteaConfig): GiteaRequest[GeneralAttachmentSettings] =
    get(config, GiteaEndpoints.getGeneralAttachmentSettings, List("settings", "attachment"), Nil,
      GiteaResponseMapper.decodeJson[GeneralAttachmentSettings])

  def generalRepositorySettings(config: GiteaConfig): GiteaRequest[GeneralRepoSettings] =
    get(config, GiteaEndpoints.getGeneralRepositorySettings, List("settings", "repository"), Nil,
      GiteaResponseMapper.decodeJson[GeneralRepoSettings])

  def generalUISettings(config: GiteaConfig): GiteaRequest[GeneralUISettings] =
    get(config, GiteaEndpoints.getGeneralUISettings, List("settings", "ui"), Nil,
      GiteaResponseMapper.decodeJson[GeneralUISettings])

  def createBranchProtection(
      config: GiteaConfig, owner: String, repo: String, body: CreateBranchProtectionOption
  ): GiteaRequest[BranchProtection] =
    postJson(
      config,
      GiteaEndpoints.repoCreateBranchProtection,
      List("repos", owner, repo, "branch_protections"),
      body.toJsonBody,
      response => GiteaResponseMapper.decodeJsonAt[BranchProtection](response, StatusCode.Created)
    )

  def updateBranchProtectionPriorities(
      config: GiteaConfig, owner: String, repo: String, body: UpdateBranchProtectionPriorities
  ): GiteaRequest[Unit] =
    postJson(
      config,
      GiteaEndpoints.repoUpdateBranchProtectionPriories,
      List("repos", owner, repo, "branch_protections", "priority"),
      body.toJson,
      GiteaResponseMapper.decodeNoContent
    )

  def editBranchProtection(
      config: GiteaConfig, owner: String, repo: String, name: String, body: EditBranchProtectionOption
  ): GiteaRequest[BranchProtection] =
    patchJson(
      config, GiteaEndpoints.repoEditBranchProtection, List("repos", owner, repo, "branch_protections", name),
      body.toJsonBody, response => GiteaResponseMapper.decodeJsonAt[BranchProtection](response, StatusCode.Ok)
    )

  def deleteBranchProtection(config: GiteaConfig, owner: String, repo: String, name: String): GiteaRequest[Unit] =
    delete(
      config, GiteaEndpoints.repoDeleteBranchProtection, List("repos", owner, repo, "branch_protections", name),
      GiteaResponseMapper.decodeNoContent
    )

  def createCurrentUserRepo(config: GiteaConfig, body: CreateRepoOption): GiteaRequest[Repository] =
    postJson(
      config, GiteaEndpoints.createCurrentUserRepo, List("user", "repos"), body.toJson,
      response => GiteaResponseMapper.decodeJsonAt[Repository](response, StatusCode.Created)
    )

  def createOrgRepo(config: GiteaConfig, org: String, body: CreateRepoOption): GiteaRequest[Repository] =
    postJson(
      config, GiteaEndpoints.createOrgRepo, List("orgs", org, "repos"), body.toJson,
      response => GiteaResponseMapper.decodeJsonAt[Repository](response, StatusCode.Created)
    )

  def createOrgRepoDeprecated(config: GiteaConfig, org: String, body: CreateRepoOption): GiteaRequest[Repository] =
    postJson(
      config, GiteaEndpoints.createOrgRepoDeprecated, List("org", org, "repos"), body.toJson,
      response => GiteaResponseMapper.decodeJsonAt[Repository](response, StatusCode.Created)
    )

  def editRepository(config: GiteaConfig, owner: String, repo: String, body: EditRepoOption): GiteaRequest[Repository] =
    patchJson(
      config, GiteaEndpoints.repoEdit, List("repos", owner, repo), body.toJson,
      response => GiteaResponseMapper.decodeJsonAt[Repository](response, StatusCode.Ok)
    )

  def deleteRepository(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Unit] =
    delete(config, GiteaEndpoints.repoDelete, List("repos", owner, repo), GiteaResponseMapper.decodeNoContent)

  def createFork(config: GiteaConfig, owner: String, repo: String, body: CreateForkOption): GiteaRequest[Repository] =
    postJson(
      config, GiteaEndpoints.createFork, List("repos", owner, repo, "forks"), body.toJson,
      response => GiteaResponseMapper.decodeJsonAt[Repository](response, StatusCode.Accepted)
    )

  def createBranch(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: CreateBranchRepoOption
  ): GiteaRequest[Branch] =
    postJson(
      config, GiteaEndpoints.repoCreateBranch, List("repos", owner, repo, "branches"), body.toJson,
      response => GiteaResponseMapper.decodeJsonAt[Branch](response, StatusCode.Created)
    )

  def deleteBranch(config: GiteaConfig, owner: String, repo: String, branch: String): GiteaRequest[Unit] =
    delete(
      config, GiteaEndpoints.repoDeleteBranch, List("repos", owner, repo, "branches", branch),
      GiteaResponseMapper.decodeNoContent
    )

  def getBranch(config: GiteaConfig, owner: String, repo: String, branch: String): GiteaRequest[Branch] =
    get(
      config, GiteaEndpoints.repoGetBranch, List("repos", owner, repo, "branches", branch), Nil,
      GiteaResponseMapper.decodeJson[Branch]
    )

  def updateBranch(
      config: GiteaConfig,
      owner: String,
      repo: String,
      branch: String,
      body: UpdateBranchRepoOption
  ): GiteaRequest[Unit] =
    putJson(
      config, GiteaEndpoints.repoUpdateBranch, List("repos", owner, repo, "branches", branch), body.toJson,
      GiteaResponseMapper.decodeNoContent
    )

  def renameBranch(
      config: GiteaConfig,
      owner: String,
      repo: String,
      branch: String,
      body: RenameBranchRepoOption
  ): GiteaRequest[Unit] =
    patchJson(
      config, GiteaEndpoints.repoRenameBranch, List("repos", owner, repo, "branches", branch), body.toJson,
      GiteaResponseMapper.decodeNoContent
    )

  def listGitHooks(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Chunk[GitHook]] =
    get(
      config, GiteaEndpoints.repoListGitHooks, List("repos", owner, repo, "hooks", "git"), Nil,
      GiteaResponseMapper.decodeChunk[GitHook]
    )

  def getGitHook(config: GiteaConfig, owner: String, repo: String, id: String): GiteaRequest[GitHook] =
    get(
      config, GiteaEndpoints.repoGetGitHook, List("repos", owner, repo, "hooks", "git", id), Nil,
      GiteaResponseMapper.decodeJson[GitHook]
    )

  def deleteGitHook(config: GiteaConfig, owner: String, repo: String, id: String): GiteaRequest[Unit] =
    delete(
      config, GiteaEndpoints.repoDeleteGitHook, List("repos", owner, repo, "hooks", "git", id),
      GiteaResponseMapper.decodeNoContent
    )

  def editGitHook(
      config: GiteaConfig,
      owner: String,
      repo: String,
      id: String,
      body: EditGitHookOption
  ): GiteaRequest[GitHook] =
    patchJson(
      config, GiteaEndpoints.repoEditGitHook, List("repos", owner, repo, "hooks", "git", id), body.toJson,
      response => GiteaResponseMapper.decodeJsonAt[GitHook](response, StatusCode.Ok)
    )

  def createTagProtection(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: CreateTagProtectionOption
  ): GiteaRequest[TagProtection] =
    postJson(
      config, GiteaEndpoints.repoCreateTagProtection, List("repos", owner, repo, "tag_protections"), body.toJson,
      response => GiteaResponseMapper.decodeJsonAt[TagProtection](response, StatusCode.Created)
    )

  def deleteTagProtection(config: GiteaConfig, owner: String, repo: String, id: Long): GiteaRequest[Unit] =
    delete(
      config, GiteaEndpoints.repoDeleteTagProtection, List("repos", owner, repo, "tag_protections", id.toString),
      GiteaResponseMapper.decodeNoContent
    )

  def editTagProtection(
      config: GiteaConfig,
      owner: String,
      repo: String,
      id: Long,
      body: EditTagProtectionOption
  ): GiteaRequest[TagProtection] =
    patchJson(
      config, GiteaEndpoints.repoEditTagProtection, List("repos", owner, repo, "tag_protections", id.toString),
      body.toJson, response => GiteaResponseMapper.decodeJsonAt[TagProtection](response, StatusCode.Ok)
    )

  def transferRepository(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: TransferRepoOption
  ): GiteaRequest[Repository] =
    postJson(
      config, GiteaEndpoints.repoTransfer, List("repos", owner, repo, "transfer"), body.toJson,
      response => GiteaResponseMapper.decodeJsonAt[Repository](response, StatusCode.Accepted)
    )

  def acceptRepositoryTransfer(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Repository] =
    post(
      config, GiteaEndpoints.acceptRepoTransfer, List("repos", owner, repo, "transfer", "accept"),
      response => GiteaResponseMapper.decodeJsonAt[Repository](response, StatusCode.Accepted)
    )

  def rejectRepositoryTransfer(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Repository] =
    post(
      config, GiteaEndpoints.rejectRepoTransfer, List("repos", owner, repo, "transfer", "reject"),
      response => GiteaResponseMapper.decodeJsonAt[Repository](response, StatusCode.Ok)
    )

  def actionsListWorkflowRuns(
      config: GiteaConfig,
      owner: String,
      repo: String,
      workflowId: String,
      params: WorkflowRunsParams = WorkflowRunsParams.default
  ): GiteaRequest[ActionWorkflowRunsResponse] =
    get(
      config,
      GiteaEndpoints.actionsListWorkflowRuns,
      List("repos", owner, repo, "actions", "workflows", workflowId, "runs"),
      workflowRunsQuery(params),
      GiteaResponseMapper.decodeJson[ActionWorkflowRunsResponse]
    )

  def getWorkflowRunAttempt(
      config: GiteaConfig,
      owner: String,
      repo: String,
      run: Long,
      attempt: Long
  ): GiteaRequest[ActionWorkflowRun] =
    get(
      config,
      GiteaEndpoints.getWorkflowRunAttempt,
      List("repos", owner, repo, "actions", "runs", run.toString, "attempts", attempt.toString),
      Nil,
      GiteaResponseMapper.decodeJson[ActionWorkflowRun]
    )

  def listWorkflowRunAttemptJobs(
      config: GiteaConfig,
      owner: String,
      repo: String,
      run: Long,
      attempt: Long,
      params: WorkflowAttemptJobsParams = WorkflowAttemptJobsParams.default
  ): GiteaRequest[ActionWorkflowJobsResponse] =
    get(
      config,
      GiteaEndpoints.listWorkflowRunAttemptJobs,
      List("repos", owner, repo, "actions", "runs", run.toString, "attempts", attempt.toString, "jobs"),
      workflowAttemptJobsQuery(params),
      GiteaResponseMapper.decodeJson[ActionWorkflowJobsResponse]
    )

  def repoCreatePullReviewCommentReply(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      commentId: Long,
      body: String
  ): GiteaRequest[PullReviewComment] =
    postJson(
      config,
      GiteaEndpoints.repoCreatePullReviewCommentReply,
      List("repos", owner, repo, "pulls", index.toString, "comments", commentId.toString, "replies"),
      CreatePullReviewCommentReplyOptions(body).toJson,
      GiteaResponseMapper.decodeJson[PullReviewComment]
    )

  def orgDeleteRepos(config: GiteaConfig, org: String): GiteaRequest[Unit] =
    delete(
      config,
      GiteaEndpoints.orgDeleteRepos,
      List("orgs", org, "repos"),
      GiteaResponseMapper.decodeAcceptedOrNoContent
    )

  def repoCheckAssignee(config: GiteaConfig, owner: String, repo: String, assignee: String): GiteaRequest[Boolean] =
    get(
      config,
      GiteaEndpoints.repoCheckAssignee,
      List("repos", owner, repo, "assignees", assignee),
      Nil,
      GiteaResponseMapper.decodeNoContentOrNotFoundBoolean
    )

  def issueAddAssignees(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: IssueAssigneesOption
  ): GiteaRequest[Issue] =
    postJson(
      config,
      GiteaEndpoints.issueAddAssignees,
      List("repos", owner, repo, "issues", index.toString, "assignees"),
      body.toJson,
      GiteaResponseMapper.decodeJson[Issue]
    )

  def issueRemoveAssignees(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: IssueAssigneesOption
  ): GiteaRequest[Issue] =
    deleteJson(
      config,
      GiteaEndpoints.issueRemoveAssignees,
      List("repos", owner, repo, "issues", index.toString, "assignees"),
      body.toJson,
      GiteaResponseMapper.decodeJson[Issue]
    )

  def issueCheckAssignee(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      assignee: String
  ): GiteaRequest[Boolean] =
    get(
      config,
      GiteaEndpoints.issueCheckAssignee,
      List("repos", owner, repo, "issues", index.toString, "assignees", assignee),
      Nil,
      GiteaResponseMapper.decodeNoContentOrNotFoundBoolean
    )

  def currentToken(config: GiteaConfig): GiteaRequest[CurrentAccessToken] =
    get(config, GiteaEndpoints.getCurrentToken, List("token"), Nil, GiteaResponseMapper.decodeJson[CurrentAccessToken])

  def deleteCurrentToken(config: GiteaConfig): GiteaRequest[Unit] =
    delete(config, GiteaEndpoints.deleteCurrentToken, List("token"), GiteaResponseMapper.decodeNoContent)

  def currentUser(config: GiteaConfig): GiteaRequest[User] =
    get(config, GiteaEndpoints.userGetCurrent, List("user"), Nil, GiteaResponseMapper.decodeJson[User])

  def user(config: GiteaConfig, username: String): GiteaRequest[User] =
    get(config, GiteaEndpoints.userGet, List("users", username), Nil, GiteaResponseMapper.decodeJson[User])

  def userSearch(config: GiteaConfig, params: UserSearchParams = UserSearchParams.default): GiteaRequest[Page[User]] =
    pagedGet(
      config = config,
      endpoint = GiteaEndpoints.userSearch,
      path = List("users", "search"),
      requestedPage = params.page,
      requestedLimit = params.limit,
      query = userSearchQuery(params, _),
      decodePage = windowed(GiteaResponseMapper.decodeUserSearchPage)
    )

  def userStopwatches(config: GiteaConfig, page: Int = 1): GiteaRequest[Page[StopWatch]] =
    paginated[StopWatch](config, GiteaEndpoints.userGetStopWatches, List("user", "stopwatches"), page)

  def repository(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Repository] =
    get(
      config,
      GiteaEndpoints.repoGet,
      List("repos", owner, repo),
      Nil,
      GiteaResponseMapper.decodeJson[Repository]
    )

  def organization(config: GiteaConfig, org: String): GiteaRequest[Organization] =
    get(
      config,
      GiteaEndpoints.orgGet,
      List("orgs", org),
      Nil,
      GiteaResponseMapper.decodeJson[Organization]
    )

  def organizationMembers(config: GiteaConfig, org: String, page: Int = 1): GiteaRequest[Page[User]] =
    paginated[User](
      config = config,
      endpoint = GiteaEndpoints.orgListMembers,
      path = List("orgs", org, "members"),
      page = page
    )

  def organizationPublicMembers(config: GiteaConfig, org: String, page: Int = 1): GiteaRequest[Page[User]] =
    paginated[User](
      config = config,
      endpoint = GiteaEndpoints.orgListPublicMembers,
      path = List("orgs", org, "public_members"),
      page = page
    )

  def organizationRepos(config: GiteaConfig, org: String, params: RepoListParams = RepoListParams.default)
      : GiteaRequest[Page[Repository]] =
    paginatedWindow[Repository](
      config,
      GiteaEndpoints.orgListRepos,
      List("orgs", org, "repos"),
      params.page,
      params.limit
    )

  def userRepos(config: GiteaConfig, username: String, params: RepoListParams = RepoListParams.default)
      : GiteaRequest[Page[Repository]] =
    paginatedWindow[Repository](
      config,
      GiteaEndpoints.userListRepos,
      List("users", username, "repos"),
      params.page,
      params.limit
    )

  def repoTopics(config: GiteaConfig, owner: String, repo: String, page: Int = 1): GiteaRequest[Page[String]] =
    pagedGet(
      config = config,
      endpoint = GiteaEndpoints.repoListTopics,
      path = List("repos", owner, repo, "topics"),
      requestedPage = Some(page),
      requestedLimit = None,
      query = _.query,
      decodePage = windowed(GiteaResponseMapper.decodeTopicNamesPage)
    )

  def repoNewPinAllowed(config: GiteaConfig, owner: String, repo: String): GiteaRequest[NewIssuePinsAllowed] =
    get(
      config,
      GiteaEndpoints.repoNewPinAllowed,
      List("repos", owner, repo, "new_pin_allowed"),
      Nil,
      GiteaResponseMapper.decodeJson[NewIssuePinsAllowed]
    )

  def repoAssignees(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Chunk[User]] =
    get(
      config,
      GiteaEndpoints.repoGetAssignees,
      List("repos", owner, repo, "assignees"),
      Nil,
      GiteaResponseMapper.decodeChunk[User]
    )

  def repoReviewers(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Chunk[User]] =
    get(
      config,
      GiteaEndpoints.repoGetReviewers,
      List("repos", owner, repo, "reviewers"),
      Nil,
      GiteaResponseMapper.decodeChunk[User]
    )

  def repoStargazers(config: GiteaConfig, owner: String, repo: String, page: Int = 1): GiteaRequest[Page[User]] =
    paginated[User](
      config = config,
      endpoint = GiteaEndpoints.repoListStargazers,
      path = List("repos", owner, repo, "stargazers"),
      page = page
    )

  def repoSubscribers(config: GiteaConfig, owner: String, repo: String, page: Int = 1): GiteaRequest[Page[User]] =
    paginated[User](
      config = config,
      endpoint = GiteaEndpoints.repoListSubscribers,
      path = List("repos", owner, repo, "subscribers"),
      page = page
    )

  def repoBranches(config: GiteaConfig, owner: String, repo: String, page: Int = 1): GiteaRequest[Page[Branch]] =
    paginated[Branch](config, GiteaEndpoints.repoListBranches, List("repos", owner, repo, "branches"), page)

  def repoBranches(
      config: GiteaConfig,
      owner: String,
      repo: String,
      query: String,
      page: Int
  ): GiteaRequest[Page[Branch]] =
    paginatedWindow[Branch](
      config,
      GiteaEndpoints.repoListBranches,
      List("repos", owner, repo, "branches"),
      Some(page),
      None,
      window => window.query :+ ("q" -> query)
    )

  def repoTags(config: GiteaConfig, owner: String, repo: String, page: Int = 1): GiteaRequest[Page[Tag]] =
    paginated[Tag](config, GiteaEndpoints.repoListTags, List("repos", owner, repo, "tags"), page)

  def repoLanguages(config: GiteaConfig, owner: String, repo: String): GiteaRequest[LanguageStatistics] =
    get(
      config,
      GiteaEndpoints.repoGetLanguages,
      List("repos", owner, repo, "languages"),
      Nil,
      GiteaResponseMapper.decodeJson[LanguageStatistics]
    )

  def repoSigningKey(config: GiteaConfig, owner: String, repo: String): GiteaRequest[String] =
    get(
      config,
      GiteaEndpoints.repoSigningKey,
      List("repos", owner, repo, "signing-key.gpg"),
      Nil,
      GiteaResponseMapper.decodeString,
      accept = Accept.TextPlain
    )

  def repoTag(config: GiteaConfig, owner: String, repo: String, tag: String): GiteaRequest[Tag] =
    get(
      config,
      GiteaEndpoints.repoGetTag,
      List("repos", owner, repo, "tags", tag),
      Nil,
      GiteaResponseMapper.decodeJson[Tag]
    )

  def repoTagProtections(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Chunk[TagProtection]] =
    get(
      config,
      GiteaEndpoints.repoListTagProtection,
      List("repos", owner, repo, "tag_protections"),
      Nil,
      GiteaResponseMapper.decodeChunk[TagProtection]
    )

  def repoTagProtection(config: GiteaConfig, owner: String, repo: String, id: Long): GiteaRequest[TagProtection] =
    get(
      config,
      GiteaEndpoints.repoGetTagProtection,
      List("repos", owner, repo, "tag_protections", id.toString),
      Nil,
      GiteaResponseMapper.decodeJson[TagProtection]
    )

  def repoBranchProtections(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Chunk[BranchProtection]] =
    get(
      config,
      GiteaEndpoints.repoListBranchProtection,
      List("repos", owner, repo, "branch_protections"),
      Nil,
      GiteaResponseMapper.decodeChunk[BranchProtection]
    )

  def repoBranchProtection(config: GiteaConfig, owner: String, repo: String, name: String)
      : GiteaRequest[BranchProtection] =
    get(
      config,
      GiteaEndpoints.repoGetBranchProtection,
      List("repos", owner, repo, "branch_protections", name),
      Nil,
      GiteaResponseMapper.decodeJson[BranchProtection]
    )

  def repoReleases(
      config: GiteaConfig,
      owner: String,
      repo: String,
      params: ReleaseListParams = ReleaseListParams.default
  ): GiteaRequest[Page[Release]] =
    paginatedWindow[Release](
      config,
      GiteaEndpoints.repoListReleases,
      List("repos", owner, repo, "releases"),
      params.page,
      params.limit,
      releaseQuery(params, _)
    )

  def repoReleases(config: GiteaConfig, owner: String, repo: String, page: Int): GiteaRequest[Page[Release]] =
    repoReleases(config, owner, repo, ReleaseListParams(page = Some(page)))

  def repoRelease(config: GiteaConfig, owner: String, repo: String, id: Long): GiteaRequest[Release] =
    get(
      config,
      GiteaEndpoints.repoGetRelease,
      List("repos", owner, repo, "releases", id.toString),
      Nil,
      GiteaResponseMapper.decodeJson[Release]
    )

  def repoLatestRelease(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Release] =
    get(
      config,
      GiteaEndpoints.repoGetLatestRelease,
      List("repos", owner, repo, "releases", "latest"),
      Nil,
      GiteaResponseMapper.decodeJson[Release]
    )

  def repoReleaseByTag(config: GiteaConfig, owner: String, repo: String, tag: String): GiteaRequest[Release] =
    get(
      config,
      GiteaEndpoints.repoGetReleaseByTag,
      List("repos", owner, repo, "releases", "tags", tag),
      Nil,
      GiteaResponseMapper.decodeJson[Release]
    )

  def repoReleaseAssets(
      config: GiteaConfig,
      owner: String,
      repo: String,
      releaseId: Long
  ): GiteaRequest[Chunk[ReleaseAsset]] =
    get(
      config,
      GiteaEndpoints.repoListReleaseAttachments,
      List("repos", owner, repo, "releases", releaseId.toString, "assets"),
      Nil,
      GiteaResponseMapper.decodeChunk[ReleaseAsset]
    )

  def repoReleaseAsset(
      config: GiteaConfig,
      owner: String,
      repo: String,
      releaseId: Long,
      attachmentId: Long
  ): GiteaRequest[ReleaseAsset] =
    get(
      config,
      GiteaEndpoints.repoGetReleaseAttachment,
      List("repos", owner, repo, "releases", releaseId.toString, "assets", attachmentId.toString),
      Nil,
      GiteaResponseMapper.decodeJson[ReleaseAsset]
    )

  def repoCollaborators(config: GiteaConfig, owner: String, repo: String, page: Int = 1): GiteaRequest[Page[User]] =
    paginated[User](
      config = config,
      endpoint = GiteaEndpoints.repoListCollaborators,
      path = List("repos", owner, repo, "collaborators"),
      page = page
    )

  def repoCheckCollaborator(
      config: GiteaConfig,
      owner: String,
      repo: String,
      collaborator: String
  ): GiteaRequest[Boolean] =
    get(
      config,
      GiteaEndpoints.repoCheckCollaborator,
      List("repos", owner, repo, "collaborators", collaborator),
      Nil,
      GiteaResponseMapper.decodeNoContentOrNotFoundBoolean
    )

  def repoCollaboratorPermission(
      config: GiteaConfig,
      owner: String,
      repo: String,
      collaborator: String
  ): GiteaRequest[RepoCollaboratorPermission] =
    get(
      config,
      GiteaEndpoints.repoGetRepoPermissions,
      List("repos", owner, repo, "collaborators", collaborator, "permission"),
      Nil,
      GiteaResponseMapper.decodeJson[RepoCollaboratorPermission]
    )

  def repoTeams(config: GiteaConfig, owner: String, repo: String, page: Int = 1): GiteaRequest[Page[Team]] =
    paginated[Team](config, GiteaEndpoints.repoListTeams, List("repos", owner, repo, "teams"), page)

  def repoTeam(config: GiteaConfig, owner: String, repo: String, team: String): GiteaRequest[Team] =
    get(
      config,
      GiteaEndpoints.repoCheckTeam,
      List("repos", owner, repo, "teams", team),
      Nil,
      GiteaResponseMapper.decodeJson[Team]
    )

  def repoCombinedStatusByRef(
      config: GiteaConfig,
      owner: String,
      repo: String,
      ref: String,
      params: CombinedStatusParams = CombinedStatusParams.default
  ): GiteaRequest[CombinedStatus] =
    get(
      config,
      GiteaEndpoints.repoGetCombinedStatusByRef,
      List("repos", owner, repo, "commits", ref, "status"),
      resolvedPaging(config, params.page, params.limit).query,
      GiteaResponseMapper.decodeJson[CombinedStatus]
    )

  def repoStatusesByRef(
      config: GiteaConfig,
      owner: String,
      repo: String,
      ref: String,
      params: CommitStatusListParams = CommitStatusListParams.default
  ): GiteaRequest[Page[CommitStatus]] =
    paginatedWindow[CommitStatus](
      config,
      GiteaEndpoints.repoListStatusesByRef,
      List("repos", owner, repo, "commits", ref, "statuses"),
      params.page,
      params.limit,
      commitStatusQuery(params, _)
    )

  def repoStatuses(
      config: GiteaConfig,
      owner: String,
      repo: String,
      sha: String,
      params: CommitStatusListParams = CommitStatusListParams.default
  ): GiteaRequest[Page[CommitStatus]] =
    paginatedWindow[CommitStatus](
      config,
      GiteaEndpoints.repoListStatuses,
      List("repos", owner, repo, "statuses", sha),
      params.page,
      params.limit,
      commitStatusQuery(params, _)
    )

  def createStatus(
      config: GiteaConfig,
      owner: String,
      repo: String,
      sha: String,
      body: CreateStatusOption
  ): GiteaRequest[CommitStatus] =
    postJson(
      config,
      GiteaEndpoints.repoCreateStatus,
      List("repos", owner, repo, "statuses", sha),
      body.toJson,
      GiteaResponseMapper.decodeJson[CommitStatus]
    )

  def repoCommitPullRequest(config: GiteaConfig, owner: String, repo: String, sha: String): GiteaRequest[PullRequest] =
    get(
      config,
      GiteaEndpoints.repoGetCommitPullRequest,
      List("repos", owner, repo, "commits", sha, "pull"),
      Nil,
      GiteaResponseMapper.decodeJson[PullRequest]
    )

  def repoSingleCommit(
      config: GiteaConfig,
      owner: String,
      repo: String,
      sha: String,
      params: SingleCommitParams = SingleCommitParams.default
  ): GiteaRequest[Commit] =
    get(
      config,
      GiteaEndpoints.repoGetSingleCommit,
      List("repos", owner, repo, "git", "commits", sha),
      singleCommitQuery(params),
      GiteaResponseMapper.decodeJson[Commit]
    )

  def repoCommitDiffOrPatch(
      config: GiteaConfig,
      owner: String,
      repo: String,
      sha: String,
      diffType: CommitDiffType
  ): GiteaRequest[String] =
    get(
      config,
      GiteaEndpoints.repoDownloadCommitDiffOrPatch,
      List("repos", owner, repo, "git", "commits", s"$sha.${diffType.pathValue}"),
      Nil,
      GiteaResponseMapper.decodeString,
      accept = Accept.TextPlain
    )

  def repoCommitNote(
      config: GiteaConfig,
      owner: String,
      repo: String,
      sha: String,
      params: CommitNoteParams = CommitNoteParams.default
  ): GiteaRequest[Note] =
    get(
      config,
      GiteaEndpoints.repoGetNote,
      List("repos", owner, repo, "git", "notes", sha),
      commitNoteQuery(params),
      GiteaResponseMapper.decodeJson[Note]
    )

  def gitTree(
      config: GiteaConfig,
      owner: String,
      repo: String,
      sha: String,
      params: GitTreeParams = GitTreeParams.default
  ): GiteaRequest[GitTreeResponse] =
    get(
      config,
      GiteaEndpoints.getTree,
      List("repos", owner, repo, "git", "trees", sha),
      gitTreeQuery(params),
      GiteaResponseMapper.decodeJson[GitTreeResponse]
    )

  def gitBlob(config: GiteaConfig, owner: String, repo: String, sha: String): GiteaRequest[GitBlobResponse] =
    get(
      config,
      GiteaEndpoints.getBlob,
      List("repos", owner, repo, "git", "blobs", sha),
      Nil,
      GiteaResponseMapper.decodeJson[GitBlobResponse]
    )

  def annotatedTag(config: GiteaConfig, owner: String, repo: String, sha: String): GiteaRequest[AnnotatedTag] =
    get(
      config,
      GiteaEndpoints.getAnnotatedTag,
      List("repos", owner, repo, "git", "tags", sha),
      Nil,
      GiteaResponseMapper.decodeJson[AnnotatedTag]
    )

  def repoListAllGitRefs(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Chunk[Reference]] =
    get(
      config,
      GiteaEndpoints.repoListAllGitRefs,
      List("repos", owner, repo, "git", "refs"),
      Nil,
      GiteaResponseMapper.decodeChunk[Reference]
    )

  def repoListGitRefs(
      config: GiteaConfig,
      owner: String,
      repo: String,
      ref: String
  ): GiteaRequest[Chunk[Reference]] =
    get(
      config,
      GiteaEndpoints.repoListGitRefs,
      List("repos", owner, repo, "git", "refs", ref),
      Nil,
      GiteaResponseMapper.decodeChunk[Reference]
    )

  def repoContentsList(
      config: GiteaConfig,
      owner: String,
      repo: String,
      params: ContentsParams = ContentsParams.default
  ): GiteaRequest[Chunk[ContentsResponse]] =
    get(
      config,
      GiteaEndpoints.repoGetContentsList,
      List("repos", owner, repo, "contents"),
      contentsQuery(params),
      GiteaResponseMapper.decodeChunk[ContentsResponse]
    )

  def repoContents(
      config: GiteaConfig,
      owner: String,
      repo: String,
      filepath: String,
      params: ContentsParams = ContentsParams.default
  ): GiteaRequest[ContentsResponse] =
    get(
      config,
      GiteaEndpoints.repoGetContents,
      List("repos", owner, repo, "contents", filepath),
      contentsQuery(params),
      GiteaResponseMapper.decodeJson[ContentsResponse]
    )

  def repoRawFile(
      config: GiteaConfig,
      owner: String,
      repo: String,
      filepath: String,
      params: ContentsParams = ContentsParams.default
  ): GiteaRequest[Chunk[Byte]] =
    getBytes(config, rawFileTarget(owner, repo, filepath, params))

  def repoMediaFile(
      config: GiteaConfig,
      owner: String,
      repo: String,
      filepath: String,
      params: ContentsParams = ContentsParams.default
  ): GiteaRequest[Chunk[Byte]] =
    getBytes(config, mediaFileTarget(owner, repo, filepath, params))

  def repoGetArchive(
      config: GiteaConfig,
      owner: String,
      repo: String,
      archive: String,
      params: ArchiveParams = ArchiveParams.default
  ): GiteaRequest[Chunk[Byte]] =
    getBytes(config, archiveTarget(owner, repo, archive, params))

  // Streaming download descriptors. Each names the same target as its buffered
  // counterpart above and differs only in deferring the response shape to the
  // caller, so a ZioStreams-capable backend can stream the body instead of
  // buffering it.
  def rawFileDownload(
      config: GiteaConfig,
      owner: String,
      repo: String,
      filepath: String,
      params: ContentsParams = ContentsParams.default
  ): GiteaDownloadRequest =
    download(config, rawFileTarget(owner, repo, filepath, params))

  def mediaFileDownload(
      config: GiteaConfig,
      owner: String,
      repo: String,
      filepath: String,
      params: ContentsParams = ContentsParams.default
  ): GiteaDownloadRequest =
    download(config, mediaFileTarget(owner, repo, filepath, params))

  def archiveDownload(
      config: GiteaConfig,
      owner: String,
      repo: String,
      archive: String,
      params: ArchiveParams = ArchiveParams.default
  ): GiteaDownloadRequest =
    download(config, archiveTarget(owner, repo, archive, params))

  def repoPullRequests(
      config: GiteaConfig,
      owner: String,
      repo: String,
      params: PullRequestListParams = PullRequestListParams.default
  ): GiteaRequest[Page[PullRequest]] =
    paginatedWindow[PullRequest](
      config,
      GiteaEndpoints.repoListPullRequests,
      List("repos", owner, repo, "pulls"),
      params.page,
      params.limit,
      pullRequestQuery(params, _)
    )

  def createPullRequest(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: CreatePullRequestOption
  ): GiteaRequest[PullRequest] =
    postJson(
      config,
      GiteaEndpoints.repoCreatePullRequest,
      List("repos", owner, repo, "pulls"),
      body.toJson,
      GiteaResponseMapper.decodeJson[PullRequest]
    )

  def pinnedPullRequests(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Chunk[PullRequest]] =
    get(
      config,
      GiteaEndpoints.repoListPinnedPullRequests,
      List("repos", owner, repo, "pulls", "pinned"),
      Nil,
      GiteaResponseMapper.decodeChunk[PullRequest]
    )

  def repoPullRequestByBaseHead(
      config: GiteaConfig,
      owner: String,
      repo: String,
      base: String,
      head: String
  ): GiteaRequest[PullRequest] =
    get(
      config,
      GiteaEndpoints.repoGetPullRequestByBaseHead,
      List("repos", owner, repo, "pulls", base, head),
      Nil,
      GiteaResponseMapper.decodeJson[PullRequest]
    )

  def repoPullRequest(config: GiteaConfig, owner: String, repo: String, index: Long): GiteaRequest[PullRequest] =
    get(
      config,
      GiteaEndpoints.repoGetPullRequest,
      List("repos", owner, repo, "pulls", index.toString),
      Nil,
      GiteaResponseMapper.decodeJson[PullRequest]
    )

  def editPullRequest(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: EditPullRequestOption
  ): GiteaRequest[PullRequest] =
    patchJson(
      config,
      GiteaEndpoints.repoEditPullRequest,
      List("repos", owner, repo, "pulls", index.toString),
      body.toJson,
      GiteaResponseMapper.decodeJson[PullRequest]
    )

  def repoPullRequestIsMerged(config: GiteaConfig, owner: String, repo: String, index: Long): GiteaRequest[Boolean] =
    get(
      config,
      GiteaEndpoints.repoPullRequestIsMerged,
      List("repos", owner, repo, "pulls", index.toString, "merge"),
      Nil,
      GiteaResponseMapper.decodeNoContentOrNotFoundBoolean
    )

  def mergePullRequest(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: MergePullRequestOption
  ): GiteaRequest[Unit] =
    postJson(
      config,
      GiteaEndpoints.repoMergePullRequest,
      List("repos", owner, repo, "pulls", index.toString, "merge"),
      body.toJson,
      GiteaResponseMapper.decodeUnit
    )

  def cancelScheduledAutoMerge(config: GiteaConfig, owner: String, repo: String, index: Long): GiteaRequest[Unit] =
    delete(
      config,
      GiteaEndpoints.repoCancelScheduledAutoMerge,
      List("repos", owner, repo, "pulls", index.toString, "merge"),
      GiteaResponseMapper.decodeNoContent
    )

  def updatePullRequest(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      style: PullRequestUpdateStyle
  ): GiteaRequest[Unit] =
    post(
      config,
      GiteaEndpoints.repoUpdatePullRequest,
      List("repos", owner, repo, "pulls", index.toString, "update"),
      List("style" -> style.queryValue),
      GiteaResponseMapper.decodeUnit
    )

  def resolvePullReviewComment(config: GiteaConfig, owner: String, repo: String, id: Long): GiteaRequest[Unit] =
    post(
      config,
      GiteaEndpoints.repoResolvePullReviewComment,
      List("repos", owner, repo, "pulls", "comments", id.toString, "resolve"),
      GiteaResponseMapper.decodeNoContent
    )

  def unresolvePullReviewComment(config: GiteaConfig, owner: String, repo: String, id: Long): GiteaRequest[Unit] =
    post(
      config,
      GiteaEndpoints.repoUnresolvePullReviewComment,
      List("repos", owner, repo, "pulls", "comments", id.toString, "unresolve"),
      GiteaResponseMapper.decodeNoContent
    )

  def createPullReviewRequests(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: PullReviewRequestOptions
  ): GiteaRequest[Chunk[PullReview]] =
    postJson(
      config,
      GiteaEndpoints.repoCreatePullReviewRequests,
      List("repos", owner, repo, "pulls", index.toString, "requested_reviewers"),
      body.toJson,
      GiteaResponseMapper.decodeChunk[PullReview]
    )

  def deletePullReviewRequests(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: PullReviewRequestOptions
  ): GiteaRequest[Unit] =
    deleteJson(
      config,
      GiteaEndpoints.repoDeletePullReviewRequests,
      List("repos", owner, repo, "pulls", index.toString, "requested_reviewers"),
      body.toJson,
      GiteaResponseMapper.decodeNoContent
    )

  def repoPullReviews(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      page: Int = 1
  ): GiteaRequest[Page[PullReview]] =
    paginated[PullReview](
      config,
      GiteaEndpoints.repoListPullReviews,
      List("repos", owner, repo, "pulls", index.toString, "reviews"),
      page
    )

  def createPullReview(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: CreatePullReviewOptions
  ): GiteaRequest[PullReview] =
    postJson(
      config,
      GiteaEndpoints.repoCreatePullReview,
      List("repos", owner, repo, "pulls", index.toString, "reviews"),
      body.toJson,
      GiteaResponseMapper.decodeJson[PullReview]
    )

  def repoPullReview(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      id: Long
  ): GiteaRequest[PullReview] =
    get(
      config,
      GiteaEndpoints.repoGetPullReview,
      List("repos", owner, repo, "pulls", index.toString, "reviews", id.toString),
      Nil,
      GiteaResponseMapper.decodeJson[PullReview]
    )

  def submitPullReview(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      id: Long,
      body: SubmitPullReviewOptions
  ): GiteaRequest[PullReview] =
    postJson(
      config,
      GiteaEndpoints.repoSubmitPullReview,
      List("repos", owner, repo, "pulls", index.toString, "reviews", id.toString),
      body.toJson,
      GiteaResponseMapper.decodeJson[PullReview]
    )

  def deletePullReview(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      id: Long
  ): GiteaRequest[Unit] =
    delete(
      config,
      GiteaEndpoints.repoDeletePullReview,
      List("repos", owner, repo, "pulls", index.toString, "reviews", id.toString),
      GiteaResponseMapper.decodeNoContent
    )

  def dismissPullReview(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      id: Long,
      body: DismissPullReviewOptions
  ): GiteaRequest[PullReview] =
    postJson(
      config,
      GiteaEndpoints.repoDismissPullReview,
      List("repos", owner, repo, "pulls", index.toString, "reviews", id.toString, "dismissals"),
      body.toJson,
      GiteaResponseMapper.decodeJson[PullReview]
    )

  def undismissPullReview(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      id: Long
  ): GiteaRequest[PullReview] =
    post(
      config,
      GiteaEndpoints.repoUnDismissPullReview,
      List("repos", owner, repo, "pulls", index.toString, "reviews", id.toString, "undismissals"),
      GiteaResponseMapper.decodeJson[PullReview]
    )

  def repoPullReviewComments(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      id: Long
  ): GiteaRequest[Chunk[PullReviewComment]] =
    get(
      config,
      GiteaEndpoints.repoGetPullReviewComments,
      List("repos", owner, repo, "pulls", index.toString, "reviews", id.toString, "comments"),
      Nil,
      GiteaResponseMapper.decodeChunk[PullReviewComment]
    )

  def repoPullRequestDiffOrPatch(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      diffType: PullRequestDiffType,
      binary: Option[Boolean] = None
  ): GiteaRequest[String] =
    get(
      config,
      GiteaEndpoints.repoDownloadPullDiffOrPatch,
      List("repos", owner, repo, "pulls", s"$index.${diffType.pathValue}"),
      optionalParam("binary", binary).toList,
      GiteaResponseMapper.decodeString,
      accept = Accept.TextPlain
    )

  def repoPullRequestFiles(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      params: PullRequestFilesParams = PullRequestFilesParams.default
  ): GiteaRequest[Page[ChangedFile]] =
    paginatedWindow[ChangedFile](
      config,
      GiteaEndpoints.repoGetPullRequestFiles,
      List("repos", owner, repo, "pulls", index.toString, "files"),
      params.page,
      params.limit,
      pullRequestFilesQuery(params, _)
    )

  def repoPullRequestCommits(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      params: PullRequestCommitsParams = PullRequestCommitsParams.default
  ): GiteaRequest[Page[Commit]] =
    paginatedWindow[Commit](
      config,
      GiteaEndpoints.repoGetPullRequestCommits,
      List("repos", owner, repo, "pulls", index.toString, "commits"),
      params.page,
      params.limit,
      pullRequestCommitsQuery(params, _)
    )

  def issues(config: GiteaConfig, owner: String, repo: String, params: IssueListParams = IssueListParams.default)
      : GiteaRequest[Page[Issue]] =
    paginatedWindow[Issue](
      config,
      GiteaEndpoints.issueListIssues,
      List("repos", owner, repo, "issues"),
      params.page,
      params.limit,
      issueQuery(params, _)
    )

  def pinnedIssues(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Chunk[Issue]] =
    get(
      config,
      GiteaEndpoints.repoListPinnedIssues,
      List("repos", owner, repo, "issues", "pinned"),
      Nil,
      GiteaResponseMapper.decodeChunk[Issue]
    )

  def issue(config: GiteaConfig, owner: String, repo: String, index: Long): GiteaRequest[Issue] =
    get(
      config,
      GiteaEndpoints.issueGetIssue,
      List("repos", owner, repo, "issues", index.toString),
      Nil,
      GiteaResponseMapper.decodeJson[Issue]
    )

  def deleteIssue(config: GiteaConfig, owner: String, repo: String, index: Long): GiteaRequest[Unit] =
    delete(
      config,
      GiteaEndpoints.issueDelete,
      List("repos", owner, repo, "issues", index.toString),
      GiteaResponseMapper.decodeNoContent
    )

  def pinIssue(config: GiteaConfig, owner: String, repo: String, index: Long): GiteaRequest[Unit] =
    post(
      config,
      GiteaEndpoints.pinIssue,
      List("repos", owner, repo, "issues", index.toString, "pin"),
      GiteaResponseMapper.decodeNoContent
    )

  def unpinIssue(config: GiteaConfig, owner: String, repo: String, index: Long): GiteaRequest[Unit] =
    delete(
      config,
      GiteaEndpoints.unpinIssue,
      List("repos", owner, repo, "issues", index.toString, "pin"),
      GiteaResponseMapper.decodeNoContent
    )

  def moveIssuePin(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      position: Long
  ): GiteaRequest[Unit] =
    patch(
      config,
      GiteaEndpoints.moveIssuePin,
      List("repos", owner, repo, "issues", index.toString, "pin", position.toString),
      GiteaResponseMapper.decodeNoContent
    )

  def createIssue(config: GiteaConfig, owner: String, repo: String, body: CreateIssue): GiteaRequest[Issue] =
    postJson(
      config,
      GiteaEndpoints.issueCreateIssue,
      List("repos", owner, repo, "issues"),
      body.toJson,
      GiteaResponseMapper.decodeJson[Issue]
    )

  def editIssue(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: EditIssue
  ): GiteaRequest[Issue] =
    patchJson(
      config,
      GiteaEndpoints.issueEditIssue,
      List("repos", owner, repo, "issues", index.toString),
      body.toJson,
      GiteaResponseMapper.decodeJson[Issue]
    )

  def createIssueComment(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: CreateIssueComment
  ): GiteaRequest[Comment] =
    postJson(
      config,
      GiteaEndpoints.issueCreateComment,
      List("repos", owner, repo, "issues", index.toString, "comments"),
      body.toJson,
      GiteaResponseMapper.decodeJson[Comment]
    )

  def issueComments(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      params: IssueCommentListParams = IssueCommentListParams.default
  ): GiteaRequest[Chunk[Comment]] =
    get(
      config,
      GiteaEndpoints.issueGetComments,
      List("repos", owner, repo, "issues", index.toString, "comments"),
      issueCommentQuery(params),
      GiteaResponseMapper.decodeChunk[Comment]
    )

  def repoIssueComments(
      config: GiteaConfig,
      owner: String,
      repo: String,
      params: RepositoryCommentListParams = RepositoryCommentListParams.default
  ): GiteaRequest[Page[Comment]] =
    paginatedWindow[Comment](
      config,
      GiteaEndpoints.issueGetRepoComments,
      List("repos", owner, repo, "issues", "comments"),
      params.page,
      params.limit,
      repositoryCommentQuery(params, _)
    )

  def issueComment(config: GiteaConfig, owner: String, repo: String, id: Long): GiteaRequest[Comment] =
    get(
      config,
      GiteaEndpoints.issueGetComment,
      List("repos", owner, repo, "issues", "comments", id.toString),
      Nil,
      GiteaResponseMapper.decodeJsonUnlessNoContent[Comment](_, notPlainComment(id))
    )

  def editIssueComment(
      config: GiteaConfig,
      owner: String,
      repo: String,
      id: Long,
      body: EditIssueComment
  ): GiteaRequest[Comment] =
    patchJson(
      config,
      GiteaEndpoints.issueEditComment,
      List("repos", owner, repo, "issues", "comments", id.toString),
      body.toJson,
      GiteaResponseMapper.decodeJsonUnlessNoContent[Comment](_, notPlainComment(id))
    )

  /** Gitea answers 204 for a comment id that exists but is not a plain comment (for example a label event). */
  private def notPlainComment(id: Long): GiteaError =
    GiteaError.DecodeError(s"comment $id is not a plain comment (204 No Content)", "")

  def deleteIssueComment(config: GiteaConfig, owner: String, repo: String, id: Long): GiteaRequest[Unit] =
    delete(
      config,
      GiteaEndpoints.issueDeleteComment,
      List("repos", owner, repo, "issues", "comments", id.toString),
      GiteaResponseMapper.decodeNoContent
    )

  def issueCommentReactions(
      config: GiteaConfig,
      owner: String,
      repo: String,
      id: Long
  ): GiteaRequest[Chunk[Reaction]] =
    get(
      config,
      GiteaEndpoints.issueGetCommentReactions,
      List("repos", owner, repo, "issues", "comments", id.toString, "reactions"),
      Nil,
      GiteaResponseMapper.decodeChunk[Reaction]
    )

  def postIssueCommentReaction(
      config: GiteaConfig,
      owner: String,
      repo: String,
      id: Long,
      body: EditReactionOption
  ): GiteaRequest[Reaction] =
    postJson(
      config,
      GiteaEndpoints.issuePostCommentReaction,
      List("repos", owner, repo, "issues", "comments", id.toString, "reactions"),
      body.toJson,
      GiteaResponseMapper.decodeJson[Reaction]
    )

  def deleteIssueCommentReaction(
      config: GiteaConfig,
      owner: String,
      repo: String,
      id: Long,
      body: EditReactionOption
  ): GiteaRequest[Unit] =
    deleteJson(
      config,
      GiteaEndpoints.issueDeleteCommentReaction,
      List("repos", owner, repo, "issues", "comments", id.toString, "reactions"),
      body.toJson,
      GiteaResponseMapper.decodeNoContent
    )

  def issueBlocks(config: GiteaConfig, owner: String, repo: String, index: Long, page: Int = 1)
      : GiteaRequest[Page[Issue]] =
    paginated[Issue](
      config = config,
      endpoint = GiteaEndpoints.issueListBlocks,
      path = List("repos", owner, repo, "issues", index.toString, "blocks"),
      page = page
    )

  def createIssueBlocking(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: IssueMeta
  ): GiteaRequest[Issue] =
    postJson(
      config,
      GiteaEndpoints.issueCreateIssueBlocking,
      List("repos", owner, repo, "issues", index.toString, "blocks"),
      body.toJson,
      GiteaResponseMapper.decodeJson[Issue]
    )

  def removeIssueBlocking(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: IssueMeta
  ): GiteaRequest[Issue] =
    deleteJson(
      config,
      GiteaEndpoints.issueRemoveIssueBlocking,
      List("repos", owner, repo, "issues", index.toString, "blocks"),
      body.toJson,
      GiteaResponseMapper.decodeJson[Issue]
    )

  def issueDependencies(config: GiteaConfig, owner: String, repo: String, index: Long, page: Int = 1)
      : GiteaRequest[Page[Issue]] =
    paginated[Issue](
      config = config,
      endpoint = GiteaEndpoints.issueListIssueDependencies,
      path = List("repos", owner, repo, "issues", index.toString, "dependencies"),
      page = page
    )

  def createIssueDependency(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: IssueMeta
  ): GiteaRequest[Issue] =
    postJson(
      config,
      GiteaEndpoints.issueCreateIssueDependencies,
      List("repos", owner, repo, "issues", index.toString, "dependencies"),
      body.toJson,
      GiteaResponseMapper.decodeJson[Issue]
    )

  def removeIssueDependency(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: IssueMeta
  ): GiteaRequest[Issue] =
    deleteJson(
      config,
      GiteaEndpoints.issueRemoveIssueDependencies,
      List("repos", owner, repo, "issues", index.toString, "dependencies"),
      body.toJson,
      GiteaResponseMapper.decodeJson[Issue]
    )

  def issueLabels(config: GiteaConfig, owner: String, repo: String, index: Long): GiteaRequest[Chunk[Label]] =
    get(
      config,
      GiteaEndpoints.issueGetLabels,
      List("repos", owner, repo, "issues", index.toString, "labels"),
      Nil,
      GiteaResponseMapper.decodeChunk[Label]
    )

  def replaceIssueLabels(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: IssueLabelsOption
  ): GiteaRequest[Chunk[Label]] =
    putJson(
      config,
      GiteaEndpoints.issueReplaceLabels,
      List("repos", owner, repo, "issues", index.toString, "labels"),
      body.toJson,
      GiteaResponseMapper.decodeChunk[Label]
    )

  def addIssueLabels(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: IssueLabelsOption
  ): GiteaRequest[Chunk[Label]] =
    postJson(
      config,
      GiteaEndpoints.issueAddLabel,
      List("repos", owner, repo, "issues", index.toString, "labels"),
      body.toJson,
      GiteaResponseMapper.decodeChunk[Label]
    )

  def clearIssueLabels(config: GiteaConfig, owner: String, repo: String, index: Long): GiteaRequest[Unit] =
    delete(
      config,
      GiteaEndpoints.issueClearLabels,
      List("repos", owner, repo, "issues", index.toString, "labels"),
      GiteaResponseMapper.decodeNoContent
    )

  def removeIssueLabel(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      id: Long
  ): GiteaRequest[Unit] =
    delete(
      config,
      GiteaEndpoints.issueRemoveLabel,
      List("repos", owner, repo, "issues", index.toString, "labels", id.toString),
      GiteaResponseMapper.decodeNoContent
    )

  def lockIssue(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: LockIssueOption
  ): GiteaRequest[Unit] =
    putJson(
      config,
      GiteaEndpoints.issueLockIssue,
      List("repos", owner, repo, "issues", index.toString, "lock"),
      body.toJson,
      GiteaResponseMapper.decodeNoContent
    )

  def unlockIssue(config: GiteaConfig, owner: String, repo: String, index: Long): GiteaRequest[Unit] =
    delete(
      config,
      GiteaEndpoints.issueUnlockIssue,
      List("repos", owner, repo, "issues", index.toString, "lock"),
      GiteaResponseMapper.decodeNoContent
    )

  def editIssueDeadline(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: EditDeadlineOption
  ): GiteaRequest[IssueDeadline] =
    postJson(
      config,
      GiteaEndpoints.issueEditIssueDeadline,
      List("repos", owner, repo, "issues", index.toString, "deadline"),
      body.toJson,
      GiteaResponseMapper.decodeJson[IssueDeadline]
    )

  def issueReactions(config: GiteaConfig, owner: String, repo: String, index: Long, page: Int = 1)
      : GiteaRequest[Page[Reaction]] =
    paginated[Reaction](
      config = config,
      endpoint = GiteaEndpoints.issueGetIssueReactions,
      path = List("repos", owner, repo, "issues", index.toString, "reactions"),
      page = page
    )

  def postIssueReaction(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: EditReactionOption
  ): GiteaRequest[Reaction] =
    postJson(
      config,
      GiteaEndpoints.issuePostIssueReaction,
      List("repos", owner, repo, "issues", index.toString, "reactions"),
      body.toJson,
      GiteaResponseMapper.decodeJson[Reaction]
    )

  def deleteIssueReaction(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: EditReactionOption
  ): GiteaRequest[Unit] =
    deleteJson(
      config,
      GiteaEndpoints.issueDeleteIssueReaction,
      List("repos", owner, repo, "issues", index.toString, "reactions"),
      body.toJson,
      GiteaResponseMapper.decodeNoContent
    )

  def issueSubscriptions(config: GiteaConfig, owner: String, repo: String, index: Long, page: Int = 1)
      : GiteaRequest[Page[User]] =
    paginated[User](
      config = config,
      endpoint = GiteaEndpoints.issueSubscriptions,
      path = List("repos", owner, repo, "issues", index.toString, "subscriptions"),
      page = page
    )

  def issueSubscription(config: GiteaConfig, owner: String, repo: String, index: Long): GiteaRequest[WatchInfo] =
    get(
      config,
      GiteaEndpoints.issueCheckSubscription,
      List("repos", owner, repo, "issues", index.toString, "subscriptions", "check"),
      Nil,
      GiteaResponseMapper.decodeJson[WatchInfo]
    )

  def addIssueSubscription(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      user: String
  ): GiteaRequest[Unit] =
    put(
      config,
      GiteaEndpoints.issueAddSubscription,
      List("repos", owner, repo, "issues", index.toString, "subscriptions", user),
      GiteaResponseMapper.decodeUnit
    )

  def deleteIssueSubscription(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      user: String
  ): GiteaRequest[Unit] =
    delete(
      config,
      GiteaEndpoints.issueDeleteSubscription,
      List("repos", owner, repo, "issues", index.toString, "subscriptions", user),
      GiteaResponseMapper.decodeUnit
    )

  def issueTrackedTimes(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      params: IssueTrackedTimeListParams = IssueTrackedTimeListParams.default
  ): GiteaRequest[Page[TrackedTime]] =
    paginatedWindow[TrackedTime](
      config,
      GiteaEndpoints.issueTrackedTimes,
      List("repos", owner, repo, "issues", index.toString, "times"),
      params.page,
      params.limit,
      trackedTimeQuery(params, _)
    )

  def addIssueTrackedTime(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: AddTimeOption
  ): GiteaRequest[TrackedTime] =
    postJson(
      config,
      GiteaEndpoints.issueAddTime,
      List("repos", owner, repo, "issues", index.toString, "times"),
      body.toJson,
      GiteaResponseMapper.decodeJson[TrackedTime]
    )

  def resetIssueTrackedTime(config: GiteaConfig, owner: String, repo: String, index: Long): GiteaRequest[Unit] =
    delete(
      config,
      GiteaEndpoints.issueResetTime,
      List("repos", owner, repo, "issues", index.toString, "times"),
      GiteaResponseMapper.decodeNoContent
    )

  def deleteIssueTrackedTime(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      id: Long
  ): GiteaRequest[Unit] =
    delete(
      config,
      GiteaEndpoints.issueDeleteTime,
      List("repos", owner, repo, "issues", index.toString, "times", id.toString),
      GiteaResponseMapper.decodeNoContent
    )

  def startIssueStopwatch(config: GiteaConfig, owner: String, repo: String, index: Long): GiteaRequest[Unit] =
    post(
      config,
      GiteaEndpoints.issueStartStopWatch,
      List("repos", owner, repo, "issues", index.toString, "stopwatch", "start"),
      response => GiteaResponseMapper.decodeUnitAt(response, Set(StatusCode.Created))
    )

  def stopIssueStopwatch(config: GiteaConfig, owner: String, repo: String, index: Long): GiteaRequest[Unit] =
    post(
      config,
      GiteaEndpoints.issueStopStopWatch,
      List("repos", owner, repo, "issues", index.toString, "stopwatch", "stop"),
      response => GiteaResponseMapper.decodeUnitAt(response, Set(StatusCode.Created))
    )

  def deleteIssueStopwatch(config: GiteaConfig, owner: String, repo: String, index: Long): GiteaRequest[Unit] =
    delete(
      config,
      GiteaEndpoints.issueDeleteStopWatch,
      List("repos", owner, repo, "issues", index.toString, "stopwatch", "delete"),
      GiteaResponseMapper.decodeNoContent
    )

  def notifications(config: GiteaConfig, params: NotificationListParams = NotificationListParams.default)
      : GiteaRequest[Page[NotificationThread]] =
    paginatedWindow[NotificationThread](
      config,
      GiteaEndpoints.notifyGetList,
      List("notifications"),
      params.page,
      params.limit,
      notificationQuery(params, _)
    )

  def notificationCount(config: GiteaConfig): GiteaRequest[NotificationCount] =
    get(
      config,
      GiteaEndpoints.notifyNewAvailable,
      List("notifications", "new"),
      Nil,
      GiteaResponseMapper.decodeJson[NotificationCount]
    )

  def notificationThread(config: GiteaConfig, id: String): GiteaRequest[NotificationThread] =
    get(
      config,
      GiteaEndpoints.notifyGetThread,
      List("notifications", "threads", id),
      Nil,
      GiteaResponseMapper.decodeJson[NotificationThread]
    )

  def userFollowers(config: GiteaConfig, username: String, page: Int = 1): GiteaRequest[Page[User]] =
    paginated[User](
      config = config,
      endpoint = GiteaEndpoints.userListFollowers,
      path = List("users", username, "followers"),
      page = page
    )

  def userFollowing(config: GiteaConfig, username: String, page: Int = 1): GiteaRequest[Page[User]] =
    paginated[User](
      config = config,
      endpoint = GiteaEndpoints.userListFollowing,
      path = List("users", username, "following"),
      page = page
    )

  /** Attaches a JSON body to a caller-built sttp request, with the config's JSON headers
    * (auth, `User-Agent`, `X-Gitea-OTP`) and the OTP redirect containment of [[redirectPolicy]].
    *
    * Unlike requests built as a [[GiteaRequest]], it does not apply the response body-size cap,
    * the read timeout or retries; the caller owns those.
    */
  def withJsonBody(config: GiteaConfig, request: Request[String], json: String): Request[String] =
    redirectPolicy(config, withJson(request, json).headers(config.headersAccepting(Accept.Json)))

  // sttp's `asStringAlways` and `asByteArrayAlways` are `def`s whose bodies
  // capture the charset, so every call rebuilds an identical description graph
  // for what is a compile-time constant. sttp shares one itself for the same
  // reason (`val quickRequest = basicRequest.response(asStringAlways)`).
  private val stringResponse: ResponseAs[String] = asStringAlways
  private val byteArrayResponse: ResponseAs[Array[Byte]] = asByteArrayAlways

  /** Ceiling on a buffered JSON (or diff/patch) response body.
    *
    * sttp's default is no limit at all, so a hostile or simply broken server
    * could stream an unbounded body into the heap; `readTimeout` does not
    * help, because a body that arrives steadily never trips it. Real Gitea API
    * pages are orders of magnitude below this.
    *
    * The limit counts bytes as they arrive on the wire, before decompression:
    * both shipped backends apply it to the raw body and decompress afterwards,
    * and `basicRequest` sends `Accept-Encoding: gzip, deflate`. A highly
    * compressible payload can therefore still expand well past this figure
    * once decoded, which is why the number is a safety ceiling rather than a
    * tight bound.
    */
  private val jsonBodyLimitBytes: Long = 32L * 1024 * 1024

  /** The base request for a JSON endpoint, carrying the body-size ceiling. */
  private def jsonRequest(config: GiteaConfig): PartialRequest[Either[String, String]] =
    redirectPolicy(config, basicRequest.maxResponseBodyLength(jsonBodyLimitBytes))

  /** The base request for a binary endpoint.
    *
    * Deliberately uncapped: a repository archive larger than any ceiling worth
    * setting is completely ordinary, so a limit here would turn a slow but
    * successful fetch into a transport failure. Callers pulling large archives
    * should prefer `backend-zio`'s streaming `GiteaDownloads`, which never
    * buffers the body at all.
    */
  private def binaryRequest(config: GiteaConfig): PartialRequest[Either[String, String]] =
    redirectPolicy(config, basicRequest)

  /** Stops a configured one-time password from being replayed to a redirect target.
    *
    * sttp strips `Authorization` on every redirect, so the API token is never
    * forwarded. It does not strip `X-Gitea-OTP`, which is not in its sensitive
    * header set, so a `Location` pointing anywhere — including a plain-HTTP
    * host — would receive the second factor. Wrapping the backend in another
    * `FollowRedirectsBackend` with a wider sensitive set does not help: the
    * inner, default-configured wrapper is closer to the socket and handles the
    * 3xx before the outer one ever sees it. Declining to follow redirects at
    * all is the containment that works, and it only applies to configs that
    * actually set an OTP.
    */
  private[gitea4s] def redirectPolicy[T](config: GiteaConfig, request: PartialRequest[T]): PartialRequest[T] =
    containingOtp(config, request)

  /** [[redirectPolicy]] for a request that already has a method and URI. */
  private def redirectPolicy[T](config: GiteaConfig, request: Request[T]): Request[T] =
    containingOtp(config, request)

  /** The one body behind both [[redirectPolicy]] overloads. */
  private def containingOtp[PR <: PartialRequestBuilder[PR, ?]](config: GiteaConfig, request: PR): PR =
    if config.otp.isDefined then request.followRedirects(false) else request

  /** Finishes a JSON request with what every endpoint shares: the string
    * response, the read timeout, the common headers, and the retry policy
    * implied by the verb.
    */
  private def jsonCall[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      request: Request[Either[String, String]],
      decode: Response[String] => Either[GiteaError, A],
      accept: Accept = Accept.Json
  ): GiteaRequest[A] =
    GiteaRequest(
      endpoint = endpoint,
      request = request
        .response(stringResponse)
        .readTimeout(config.timeout)
        .headers(config.headersAccepting(accept)),
      decode = decode,
      retryable = GiteaRequest.isReadOnly(endpoint)
    )

  /** The request body every write helper attaches, spelled once. */
  private def withJson[T](
      request: Request[T],
      json: String,
      contentType: MediaType = MediaType.ApplicationJson
  ): Request[T] =
    request.body(json).contentType(contentType)

  /** Builds one JSON endpoint call for [[fromContract]]; verb helpers reach the overload below through [[verbCall]].
    *
    * The verb comes from `endpoint` alone, so a helper cannot send a method its endpoint does not declare.
    */
  private def call[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      query: List[(String, String)],
      body: Option[String],
      decode: Response[String] => Either[GiteaError, A],
      contentType: MediaType,
      accept: Accept
  ): GiteaRequest[A] =
    call(endpoint.httpMethod, config, endpoint, path, query, body, decode, contentType, accept)

  /** [[call]] for a verb the caller has already parsed from `endpoint`, so it is read once per build. */
  private def call[A](
      method: Method,
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      query: List[(String, String)],
      body: Option[String],
      decode: Response[String] => Either[GiteaError, A],
      contentType: MediaType,
      accept: Accept
  ): GiteaRequest[A] =
    val request = jsonRequest(config).method(method, apiUri(config.baseUrl, path, query))
    jsonCall(config, endpoint, body.fold(request)(withJson(request, _, contentType)), decode, accept)

  private def get[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      query: List[(String, String)],
      decode: Response[String] => Either[GiteaError, A],
      accept: Accept = Accept.Json
  ): GiteaRequest[A] =
    verbCall(Method.GET, config, endpoint, path, query, None, decode, accept)

  /** Builds a call through a verb-named helper, failing fast when the helper and its endpoint disagree on the verb. */
  private def verbCall[A](
      expected: Method,
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      query: List[(String, String)],
      body: Option[String],
      decode: Response[String] => Either[GiteaError, A],
      accept: Accept
  ): GiteaRequest[A] =
    val method = endpoint.httpMethod
    require(method == expected, s"${endpoint.operationId} is ${endpoint.method}, not $expected")
    call(method, config, endpoint, path, query, body, decode, MediaType.ApplicationJson, accept)

  /** Where one binary endpoint lives, named once so the buffered and
    * streaming builders for the same file or archive address the same request.
    */
  private final case class BinaryTarget(
      endpoint: GiteaEndpoint,
      path: List[String],
      query: List[(String, String)]
  )

  private def rawFileTarget(owner: String, repo: String, filepath: String, params: ContentsParams): BinaryTarget =
    BinaryTarget(GiteaEndpoints.repoGetRawFile, List("repos", owner, repo, "raw", filepath), contentsQuery(params))

  private def mediaFileTarget(owner: String, repo: String, filepath: String, params: ContentsParams): BinaryTarget =
    BinaryTarget(
      endpoint = GiteaEndpoints.repoGetRawFileOrLFS,
      path = List("repos", owner, repo, "media", filepath),
      query = contentsQuery(params)
    )

  private def archiveTarget(owner: String, repo: String, archive: String, params: ArchiveParams): BinaryTarget =
    BinaryTarget(GiteaEndpoints.repoGetArchive, List("repos", owner, repo, "archive", archive), archiveQuery(params))

  private def getBytes(config: GiteaConfig, target: BinaryTarget): GiteaRequest[Chunk[Byte]] =
    GiteaRequest.withBody[Chunk[Byte], Array[Byte]](
      endpoint = target.endpoint,
      request = binaryGet(config, download(config, target)).response(byteArrayResponse),
      decode = GiteaResponseMapper.decodeBytes,
      retryable = GiteaRequest.isReadOnly(target.endpoint)
    )

  private def download(config: GiteaConfig, target: BinaryTarget): GiteaDownloadRequest =
    GiteaDownloadRequest(
      endpoint = target.endpoint,
      uri = apiUri(config.baseUrl, target.path, target.query),
      headers = config.headersAccepting(Accept.OctetStream),
      timeout = config.timeout
    )

  /** The binary GET a download descriptor describes, shared by the buffered
    * builders here and backend-zio's streaming `GiteaDownloads`; callers pick
    * the response handling.
    */
  private[gitea4s] def binaryGet(
      config: GiteaConfig,
      descriptor: GiteaDownloadRequest
  ): Request[Either[String, String]] =
    val hasOtp = config.otp.isDefined || descriptor.headers.keys.exists(_.equalsIgnoreCase(CredentialHeaders.Otp))
    binaryRequest(config)
      .followRedirects(!hasOtp)
      .method(descriptor.endpoint.httpMethod, GiteaConfigParsing.stripUserInfo(descriptor.uri))
      .headers(descriptor.headers)
      .readTimeout(descriptor.timeout)

  private def post[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      query: List[(String, String)],
      decode: Response[String] => Either[GiteaError, A]
  ): GiteaRequest[A] =
    verbCall(Method.POST, config, endpoint, path, query, None, decode, Accept.Json)

  private def post[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      decode: Response[String] => Either[GiteaError, A]
  ): GiteaRequest[A] =
    verbCall(Method.POST, config, endpoint, path, Nil, None, decode, Accept.Json)

  private def postJson[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      json: String,
      decode: Response[String] => Either[GiteaError, A]
  ): GiteaRequest[A] =
    verbCall(Method.POST, config, endpoint, path, Nil, Some(json), decode, Accept.Json)

  private def putJson[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      json: String,
      decode: Response[String] => Either[GiteaError, A]
  ): GiteaRequest[A] =
    verbCall(Method.PUT, config, endpoint, path, Nil, Some(json), decode, Accept.Json)

  private def put[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      decode: Response[String] => Either[GiteaError, A]
  ): GiteaRequest[A] =
    verbCall(Method.PUT, config, endpoint, path, Nil, None, decode, Accept.Json)

  private def patchJson[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      json: String,
      decode: Response[String] => Either[GiteaError, A]
  ): GiteaRequest[A] =
    verbCall(Method.PATCH, config, endpoint, path, Nil, Some(json), decode, Accept.Json)

  private def patch[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      decode: Response[String] => Either[GiteaError, A]
  ): GiteaRequest[A] =
    verbCall(Method.PATCH, config, endpoint, path, Nil, None, decode, Accept.Json)

  private def delete[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      decode: Response[String] => Either[GiteaError, A]
  ): GiteaRequest[A] =
    verbCall(Method.DELETE, config, endpoint, path, Nil, None, decode, Accept.Json)

  private def deleteJson[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      json: String,
      decode: Response[String] => Either[GiteaError, A]
  ): GiteaRequest[A] =
    verbCall(Method.DELETE, config, endpoint, path, Nil, Some(json), decode, Accept.Json)

  /** Userinfo is stripped because sttp renders the URI into exception messages
    * and a programmatic `baseUrl` may carry `user:password@`; no backend sends it.
    * Dot segments (`"."` and `".."`) are percent-encoded so caller-supplied path
    * parameters cannot trigger RFC 3986 path traversal on proxies or servers.
    */
  private val pathSegmentEncoding: String => String =
    case "."   => "%2E"
    case ".."  => "%2E%2E"
    case other => Uri.PathSegmentEncoding.Standard(other)

  private def apiUri(baseUrl: Uri, path: List[String], query: List[(String, String)]): Uri =
    GiteaConfigParsing
      .stripUserInfo(baseUrl)
      .addPathSegments((List("api", "v1") ++ path).map(Uri.Segment(_, pathSegmentEncoding)))
      .addParams(query*)

  private def issueQuery(params: IssueListParams, window: PageWindow): List[(String, String)] =
    List(
      params.state.map(state => "state" -> state.queryValue),
      nonEmptyCsv("labels", params.labels),
      optionalParam("q", params.q),
      params.issueType.map(issueType => "type" -> issueType.queryValue),
      nonEmptyCsv("milestones", params.milestones)
    ).flatten ++ sinceBefore(params.since, params.before) ++ List(
      optionalParam("created_by", params.createdBy),
      optionalParam("assigned_by", params.assignedBy),
      optionalParam("mentioned_by", params.mentionedBy)
    ).flatten ++ window.query

  private def workflowRunsQuery(params: WorkflowRunsParams): List[(String, String)] =
    List(
      optionalParam("event", params.event),
      optionalParam("branch", params.branch),
      optionalParam("status", params.status),
      optionalParam("actor", params.actor),
      optionalParam("head_sha", params.headSha),
      optionalParam("exclude_pull_requests", params.excludePullRequests),
      optionalParam("scoped_workflow_source_repo_id", params.scopedWorkflowSourceRepoId),
      optionalParam("page", params.page),
      optionalParam("limit", params.limit)
    ).flatten

  private def workflowAttemptJobsQuery(params: WorkflowAttemptJobsParams): List[(String, String)] =
    List(
      optionalParam("status", params.status),
      optionalParam("page", params.page),
      optionalParam("limit", params.limit)
    ).flatten

  private def userSearchQuery(params: UserSearchParams, window: PageWindow): List[(String, String)] =
    List(
      optionalParam("q", params.q),
      optionalParam("uid", params.uid),
    ).flatten ++ window.query

  private def pullRequestQuery(params: PullRequestListParams, window: PageWindow): List[(String, String)] =
    List(
      optionalParam("base_branch", params.baseBranch),
      params.state.map(state => "state" -> state.queryValue),
      params.sort.map(sort => "sort" -> sort.queryValue),
      optionalParam("milestone", params.milestone),
      optionalParam("poster", params.poster),
    ).flatten ++ window.query ++ params.labels.map(label => "labels" -> label.toString)

  private def releaseQuery(params: ReleaseListParams, window: PageWindow): List[(String, String)] =
    List(
      optionalParam("draft", params.draft),
      optionalParam("pre-release", params.preRelease),
    ).flatten ++ window.query

  private def pullRequestFilesQuery(params: PullRequestFilesParams, window: PageWindow): List[(String, String)] =
    List(
      optionalParam("skip-to", params.skipTo),
      params.whitespace.map(value => "whitespace" -> value.queryValue),
    ).flatten ++ window.query

  private def pullRequestCommitsQuery(params: PullRequestCommitsParams, window: PageWindow): List[(String, String)] =
    window.query ++ List(
      optionalParam("verification", params.verification),
      optionalParam("files", params.files)
    ).flatten

  private def commitStatusQuery(params: CommitStatusListParams, window: PageWindow): List[(String, String)] =
    List(
      params.sort.map(sort => "sort" -> sort.queryValue),
      params.state.map(state => "state" -> state.queryValue),
    ).flatten ++ window.query

  private def singleCommitQuery(params: SingleCommitParams): List[(String, String)] =
    List(
      optionalParam("stat", params.stat),
      optionalParam("verification", params.verification),
      optionalParam("files", params.files)
    ).flatten

  private def commitNoteQuery(params: CommitNoteParams): List[(String, String)] =
    List(
      optionalParam("verification", params.verification),
      optionalParam("files", params.files)
    ).flatten

  private def gitTreeQuery(params: GitTreeParams): List[(String, String)] =
    List(
      optionalParam("recursive", params.recursive),
      optionalParam("page", params.page),
      optionalParam("per_page", params.perPage)
    ).flatten

  private def contentsQuery(params: ContentsParams): List[(String, String)] =
    optionalParam("ref", params.ref).toList

  private def archiveQuery(params: ArchiveParams): List[(String, String)] =
    params.path.map(value => "path" -> value).toList

  private def notificationQuery(params: NotificationListParams, window: PageWindow): List[(String, String)] =
    optionalParam("all", params.all).toList ++ sinceBefore(params.since, params.before) ++ window.query ++
      params.statusTypes.map(statusType => "status-types" -> statusType.queryValue) ++
      params.subjectTypes.map(subjectType => "subject-type" -> subjectType.queryValue)

  private def issueCommentQuery(params: IssueCommentListParams): List[(String, String)] =
    sinceBefore(params.since, params.before)

  private def repositoryCommentQuery(params: RepositoryCommentListParams, window: PageWindow): List[(String, String)] =
    sinceBefore(params.since, params.before) ++ window.query

  private def trackedTimeQuery(params: IssueTrackedTimeListParams, window: PageWindow): List[(String, String)] =
    optionalParam("user", params.user).toList ++ sinceBefore(params.since, params.before) ++ window.query

  private def optionalParam[A](name: String, value: Option[A]): Option[(String, String)] =
    value.map(present => name -> present.toString)

  private def sinceBefore(since: Option[Instant], before: Option[Instant]): List[(String, String)] =
    List(optionalParam("since", since), optionalParam("before", before)).flatten

  private def nonEmptyCsv(name: String, values: Chunk[String]): Option[(String, String)] =
    Option.when(values.nonEmpty)(name -> values.mkString(","))

  /** A plain paged GET: one whose only query parameters are `page` and `limit`. */
  private def paginated[A: JsonDecoder](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      page: Int
  ): GiteaRequest[Page[A]] =
    paginatedWindow[A](config, endpoint, path, Some(page), None)

  /** A paged GET whose window comes from a caller's `*Params` and whose reply is a plain JSON array. */
  private def paginatedWindow[A: JsonDecoder](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      requestedPage: Option[Int],
      requestedLimit: Option[Int],
      query: PageWindow => List[(String, String)] = _.query
  ): GiteaRequest[Page[A]] =
    pagedGet(
      config,
      endpoint,
      path,
      requestedPage,
      requestedLimit,
      query,
      windowed(GiteaResponseMapper.decodePage[A])
    )

  /** A paged GET with a caller-chosen page decoder, for replies wrapped in an envelope.
    *
    * The page and size are resolved once and fed to both the query sent and
    * the `Page` built from the reply, so the two cannot disagree.
    */
  private def pagedGet[A](
      config: GiteaConfig,
      endpoint: GiteaEndpoint,
      path: List[String],
      requestedPage: Option[Int],
      requestedLimit: Option[Int],
      query: PageWindow => List[(String, String)],
      decodePage: (Response[String], PageWindow) => Either[GiteaError, Page[A]]
  ): GiteaRequest[Page[A]] =
    val window = resolvedPaging(config, requestedPage, requestedLimit)

    get(config, endpoint, path, query(window), decodePage(_, window))

  /** Adapts a mapper page decoder to the resolved window, so its page and size come from one value. */
  private def windowed[A](
      decode: (Response[String], Int, Int) => Either[GiteaError, Page[A]]
  ): (Response[String], PageWindow) => Either[GiteaError, Page[A]] =
    (response, window) => decode(response, window.page, window.size)

  /** The page and size actually sent: page 1 and `GiteaConfig.pageSize` fill whichever is absent. */
  private def resolvedPaging(
      config: GiteaConfig,
      requestedPage: Option[Int],
      requestedLimit: Option[Int]
  ): PageWindow =
    PageWindow(page = requestedPage.getOrElse(1), size = requestedLimit.getOrElse(config.pageSize))

  /** The resolved page number and page size, named so the two cannot be swapped. */
  private final case class PageWindow(page: Int, size: Int):
    def query: List[(String, String)] =
      List(
        "page" -> page.toString,
        "limit" -> size.toString
      )
