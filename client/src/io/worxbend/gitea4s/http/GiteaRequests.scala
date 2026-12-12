package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.{Accept, GiteaConfig}
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.internal.http.{GiteaRequestBuilder, MultipartAttachments}
import io.worxbend.gitea4s.internal.http.GiteaRequestBuilder.{
  call,
  delete,
  get,
  paginated,
  paginatedWindow,
  patch,
  post,
  put
}
import io.worxbend.gitea4s.internal.http.GiteaRequestQueries.*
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
import sttp.client4.{PartialRequest, Request, Response}
import sttp.model.{MediaType, StatusCode}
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

  def issueCreateIssueCommentAttachment(
      config: GiteaConfig, owner: String, repo: String, id: Long, upload: AttachmentUpload, name: Option[String] = None
  ): GiteaRequest[Attachment] =
    MultipartAttachments.uploadAttachment(config, GiteaEndpoints.issueCreateIssueCommentAttachment,
      List("repos", owner, repo, "issues", "comments", id.toString, "assets"), name, upload)

  def issueCreateIssueAttachment(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      upload: AttachmentUpload,
      name: Option[String] = None
  ): GiteaRequest[Attachment] =
    MultipartAttachments.uploadAttachment(config, GiteaEndpoints.issueCreateIssueAttachment,
      List("repos", owner, repo, "issues", index.toString, "assets"), name, upload)

  def repoCreateReleaseAttachment(
      config: GiteaConfig, owner: String, repo: String, id: Long, upload: AttachmentUpload, name: Option[String] = None
  ): GiteaRequest[Attachment] =
    MultipartAttachments.uploadAttachment(config, GiteaEndpoints.repoCreateReleaseAttachment,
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
    post(
      config,
      GiteaEndpoints.repoCreateBranchProtection,
      List("repos", owner, repo, "branch_protections"),
      response => GiteaResponseMapper.decodeJsonAt[BranchProtection](response, StatusCode.Created),
      body = Some(body.toJsonBody)
    )

  def updateBranchProtectionPriorities(
      config: GiteaConfig, owner: String, repo: String, body: UpdateBranchProtectionPriorities
  ): GiteaRequest[Unit] =
    post(
      config,
      GiteaEndpoints.repoUpdateBranchProtectionPriories,
      List("repos", owner, repo, "branch_protections", "priority"),
      GiteaResponseMapper.decodeNoContent,
      body = Some(body.toJson)
    )

  def editBranchProtection(
      config: GiteaConfig, owner: String, repo: String, name: String, body: EditBranchProtectionOption
  ): GiteaRequest[BranchProtection] =
    patch(
      config,
      GiteaEndpoints.repoEditBranchProtection,
      List("repos", owner, repo, "branch_protections", name),
      response => GiteaResponseMapper.decodeJsonAt[BranchProtection](response, StatusCode.Ok),
      body = Some(body.toJsonBody)
    )

  def deleteBranchProtection(config: GiteaConfig, owner: String, repo: String, name: String): GiteaRequest[Unit] =
    delete(
      config, GiteaEndpoints.repoDeleteBranchProtection, List("repos", owner, repo, "branch_protections", name),
      GiteaResponseMapper.decodeNoContent
    )

  def createCurrentUserRepo(config: GiteaConfig, body: CreateRepoOption): GiteaRequest[Repository] =
    post(
      config,
      GiteaEndpoints.createCurrentUserRepo,
      List("user", "repos"),
      response => GiteaResponseMapper.decodeJsonAt[Repository](response, StatusCode.Created),
      body = Some(body.toJson)
    )

  def createOrgRepo(config: GiteaConfig, org: String, body: CreateRepoOption): GiteaRequest[Repository] =
    post(
      config,
      GiteaEndpoints.createOrgRepo,
      List("orgs", org, "repos"),
      response => GiteaResponseMapper.decodeJsonAt[Repository](response, StatusCode.Created),
      body = Some(body.toJson)
    )

  def createOrgRepoDeprecated(config: GiteaConfig, org: String, body: CreateRepoOption): GiteaRequest[Repository] =
    post(
      config,
      GiteaEndpoints.createOrgRepoDeprecated,
      List("org", org, "repos"),
      response => GiteaResponseMapper.decodeJsonAt[Repository](response, StatusCode.Created),
      body = Some(body.toJson)
    )

  def editRepository(config: GiteaConfig, owner: String, repo: String, body: EditRepoOption): GiteaRequest[Repository] =
    patch(
      config,
      GiteaEndpoints.repoEdit,
      List("repos", owner, repo),
      response => GiteaResponseMapper.decodeJsonAt[Repository](response, StatusCode.Ok),
      body = Some(body.toJson)
    )

  def deleteRepository(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Unit] =
    delete(config, GiteaEndpoints.repoDelete, List("repos", owner, repo), GiteaResponseMapper.decodeNoContent)

  def createFork(config: GiteaConfig, owner: String, repo: String, body: CreateForkOption): GiteaRequest[Repository] =
    post(
      config,
      GiteaEndpoints.createFork,
      List("repos", owner, repo, "forks"),
      response => GiteaResponseMapper.decodeJsonAt[Repository](response, StatusCode.Accepted),
      body = Some(body.toJson)
    )

  def createBranch(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: CreateBranchRepoOption
  ): GiteaRequest[Branch] =
    post(
      config,
      GiteaEndpoints.repoCreateBranch,
      List("repos", owner, repo, "branches"),
      response => GiteaResponseMapper.decodeJsonAt[Branch](response, StatusCode.Created),
      body = Some(body.toJson)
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
    put(
      config,
      GiteaEndpoints.repoUpdateBranch,
      List("repos", owner, repo, "branches", branch),
      GiteaResponseMapper.decodeNoContent,
      body = Some(body.toJson)
    )

  def renameBranch(
      config: GiteaConfig,
      owner: String,
      repo: String,
      branch: String,
      body: RenameBranchRepoOption
  ): GiteaRequest[Unit] =
    patch(
      config,
      GiteaEndpoints.repoRenameBranch,
      List("repos", owner, repo, "branches", branch),
      GiteaResponseMapper.decodeNoContent,
      body = Some(body.toJson)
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
    patch(
      config,
      GiteaEndpoints.repoEditGitHook,
      List("repos", owner, repo, "hooks", "git", id),
      response => GiteaResponseMapper.decodeJsonAt[GitHook](response, StatusCode.Ok),
      body = Some(body.toJson)
    )

  def createTagProtection(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: CreateTagProtectionOption
  ): GiteaRequest[TagProtection] =
    post(
      config,
      GiteaEndpoints.repoCreateTagProtection,
      List("repos", owner, repo, "tag_protections"),
      response => GiteaResponseMapper.decodeJsonAt[TagProtection](response, StatusCode.Created),
      body = Some(body.toJson)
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
    patch(
      config,
      GiteaEndpoints.repoEditTagProtection,
      List("repos", owner, repo, "tag_protections", id.toString),
      response => GiteaResponseMapper.decodeJsonAt[TagProtection](response, StatusCode.Ok),
      body = Some(body.toJson)
    )

  def transferRepository(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: TransferRepoOption
  ): GiteaRequest[Repository] =
    post(
      config,
      GiteaEndpoints.repoTransfer,
      List("repos", owner, repo, "transfer"),
      response => GiteaResponseMapper.decodeJsonAt[Repository](response, StatusCode.Accepted),
      body = Some(body.toJson)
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
    post(
      config,
      GiteaEndpoints.repoCreatePullReviewCommentReply,
      List("repos", owner, repo, "pulls", index.toString, "comments", commentId.toString, "replies"),
      GiteaResponseMapper.decodeJson[PullReviewComment],
      body = Some(CreatePullReviewCommentReplyOptions(body).toJson)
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
    post(
      config,
      GiteaEndpoints.issueAddAssignees,
      List("repos", owner, repo, "issues", index.toString, "assignees"),
      GiteaResponseMapper.decodeJson[Issue],
      body = Some(body.toJson)
    )

  def issueRemoveAssignees(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: IssueAssigneesOption
  ): GiteaRequest[Issue] =
    delete(
      config,
      GiteaEndpoints.issueRemoveAssignees,
      List("repos", owner, repo, "issues", index.toString, "assignees"),
      GiteaResponseMapper.decodeJson[Issue],
      body = Some(body.toJson)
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
    GiteaRequestBuilder.pagedGet(
      config = config,
      endpoint = GiteaEndpoints.userSearch,
      path = List("users", "search"),
      requestedPage = params.page,
      requestedLimit = params.limit,
      query = userSearchQuery(params, _),
      decodePage = GiteaResponseMapper.decodeUserSearchPage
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
    GiteaRequestBuilder.pagedGet(
      config = config,
      endpoint = GiteaEndpoints.repoListTopics,
      path = List("repos", owner, repo, "topics"),
      requestedPage = Some(page),
      requestedLimit = None,
      query = identity,
      decodePage = GiteaResponseMapper.decodeTopicNamesPage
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
      repoBranchesQuery(query, _)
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
    post(
      config,
      GiteaEndpoints.repoCreateStatus,
      List("repos", owner, repo, "statuses", sha),
      GiteaResponseMapper.decodeJson[CommitStatus],
      body = Some(body.toJson)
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
    post(
      config,
      GiteaEndpoints.repoCreatePullRequest,
      List("repos", owner, repo, "pulls"),
      GiteaResponseMapper.decodeJson[PullRequest],
      body = Some(body.toJson)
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
    patch(
      config,
      GiteaEndpoints.repoEditPullRequest,
      List("repos", owner, repo, "pulls", index.toString),
      GiteaResponseMapper.decodeJson[PullRequest],
      body = Some(body.toJson)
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
    post(
      config,
      GiteaEndpoints.repoMergePullRequest,
      List("repos", owner, repo, "pulls", index.toString, "merge"),
      GiteaResponseMapper.decodeUnit,
      body = Some(body.toJson)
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
      GiteaResponseMapper.decodeUnit,
      query = updatePullRequestQuery(style)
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
    post(
      config,
      GiteaEndpoints.repoCreatePullReviewRequests,
      List("repos", owner, repo, "pulls", index.toString, "requested_reviewers"),
      GiteaResponseMapper.decodeChunk[PullReview],
      body = Some(body.toJson)
    )

  def deletePullReviewRequests(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: PullReviewRequestOptions
  ): GiteaRequest[Unit] =
    delete(
      config,
      GiteaEndpoints.repoDeletePullReviewRequests,
      List("repos", owner, repo, "pulls", index.toString, "requested_reviewers"),
      GiteaResponseMapper.decodeNoContent,
      body = Some(body.toJson)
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
    post(
      config,
      GiteaEndpoints.repoCreatePullReview,
      List("repos", owner, repo, "pulls", index.toString, "reviews"),
      GiteaResponseMapper.decodeJson[PullReview],
      body = Some(body.toJson)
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
    post(
      config,
      GiteaEndpoints.repoSubmitPullReview,
      List("repos", owner, repo, "pulls", index.toString, "reviews", id.toString),
      GiteaResponseMapper.decodeJson[PullReview],
      body = Some(body.toJson)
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
    post(
      config,
      GiteaEndpoints.repoDismissPullReview,
      List("repos", owner, repo, "pulls", index.toString, "reviews", id.toString, "dismissals"),
      GiteaResponseMapper.decodeJson[PullReview],
      body = Some(body.toJson)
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
      pullRequestDiffOrPatchQuery(binary),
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
    post(
      config,
      GiteaEndpoints.issueCreateIssue,
      List("repos", owner, repo, "issues"),
      GiteaResponseMapper.decodeJson[Issue],
      body = Some(body.toJson)
    )

  def editIssue(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: EditIssue
  ): GiteaRequest[Issue] =
    patch(
      config,
      GiteaEndpoints.issueEditIssue,
      List("repos", owner, repo, "issues", index.toString),
      GiteaResponseMapper.decodeJson[Issue],
      body = Some(body.toJson)
    )

  def createIssueComment(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: CreateIssueComment
  ): GiteaRequest[Comment] =
    post(
      config,
      GiteaEndpoints.issueCreateComment,
      List("repos", owner, repo, "issues", index.toString, "comments"),
      GiteaResponseMapper.decodeJson[Comment],
      body = Some(body.toJson)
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
    patch(
      config,
      GiteaEndpoints.issueEditComment,
      List("repos", owner, repo, "issues", "comments", id.toString),
      GiteaResponseMapper.decodeJsonUnlessNoContent[Comment](_, notPlainComment(id)),
      body = Some(body.toJson)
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
    post(
      config,
      GiteaEndpoints.issuePostCommentReaction,
      List("repos", owner, repo, "issues", "comments", id.toString, "reactions"),
      GiteaResponseMapper.decodeJson[Reaction],
      body = Some(body.toJson)
    )

  def deleteIssueCommentReaction(
      config: GiteaConfig,
      owner: String,
      repo: String,
      id: Long,
      body: EditReactionOption
  ): GiteaRequest[Unit] =
    delete(
      config,
      GiteaEndpoints.issueDeleteCommentReaction,
      List("repos", owner, repo, "issues", "comments", id.toString, "reactions"),
      GiteaResponseMapper.decodeNoContent,
      body = Some(body.toJson)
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
    post(
      config,
      GiteaEndpoints.issueCreateIssueBlocking,
      List("repos", owner, repo, "issues", index.toString, "blocks"),
      GiteaResponseMapper.decodeJson[Issue],
      body = Some(body.toJson)
    )

  def removeIssueBlocking(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: IssueMeta
  ): GiteaRequest[Issue] =
    delete(
      config,
      GiteaEndpoints.issueRemoveIssueBlocking,
      List("repos", owner, repo, "issues", index.toString, "blocks"),
      GiteaResponseMapper.decodeJson[Issue],
      body = Some(body.toJson)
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
    post(
      config,
      GiteaEndpoints.issueCreateIssueDependencies,
      List("repos", owner, repo, "issues", index.toString, "dependencies"),
      GiteaResponseMapper.decodeJson[Issue],
      body = Some(body.toJson)
    )

  def removeIssueDependency(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: IssueMeta
  ): GiteaRequest[Issue] =
    delete(
      config,
      GiteaEndpoints.issueRemoveIssueDependencies,
      List("repos", owner, repo, "issues", index.toString, "dependencies"),
      GiteaResponseMapper.decodeJson[Issue],
      body = Some(body.toJson)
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
    put(
      config,
      GiteaEndpoints.issueReplaceLabels,
      List("repos", owner, repo, "issues", index.toString, "labels"),
      GiteaResponseMapper.decodeChunk[Label],
      body = Some(body.toJson)
    )

  def addIssueLabels(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: IssueLabelsOption
  ): GiteaRequest[Chunk[Label]] =
    post(
      config,
      GiteaEndpoints.issueAddLabel,
      List("repos", owner, repo, "issues", index.toString, "labels"),
      GiteaResponseMapper.decodeChunk[Label],
      body = Some(body.toJson)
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
    put(
      config,
      GiteaEndpoints.issueLockIssue,
      List("repos", owner, repo, "issues", index.toString, "lock"),
      GiteaResponseMapper.decodeNoContent,
      body = Some(body.toJson)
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
    post(
      config,
      GiteaEndpoints.issueEditIssueDeadline,
      List("repos", owner, repo, "issues", index.toString, "deadline"),
      GiteaResponseMapper.decodeJson[IssueDeadline],
      body = Some(body.toJson)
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
    post(
      config,
      GiteaEndpoints.issuePostIssueReaction,
      List("repos", owner, repo, "issues", index.toString, "reactions"),
      GiteaResponseMapper.decodeJson[Reaction],
      body = Some(body.toJson)
    )

  def deleteIssueReaction(
      config: GiteaConfig,
      owner: String,
      repo: String,
      index: Long,
      body: EditReactionOption
  ): GiteaRequest[Unit] =
    delete(
      config,
      GiteaEndpoints.issueDeleteIssueReaction,
      List("repos", owner, repo, "issues", index.toString, "reactions"),
      GiteaResponseMapper.decodeNoContent,
      body = Some(body.toJson)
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
    post(
      config,
      GiteaEndpoints.issueAddTime,
      List("repos", owner, repo, "issues", index.toString, "times"),
      GiteaResponseMapper.decodeJson[TrackedTime],
      body = Some(body.toJson)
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
      response => GiteaResponseMapper.decodeUnitAt(response, StatusCode.Created)
    )

  def stopIssueStopwatch(config: GiteaConfig, owner: String, repo: String, index: Long): GiteaRequest[Unit] =
    post(
      config,
      GiteaEndpoints.issueStopStopWatch,
      List("repos", owner, repo, "issues", index.toString, "stopwatch", "stop"),
      response => GiteaResponseMapper.decodeUnitAt(response, StatusCode.Created)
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
    GiteaRequestBuilder.withJsonBody(config, request, json)

  /** Stops a configured one-time password from being replayed to a redirect target. */
  private[gitea4s] def redirectPolicy[T](config: GiteaConfig, request: PartialRequest[T]): PartialRequest[T] =
    GiteaRequestBuilder.redirectPolicy(config, request)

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
    GiteaRequestBuilder.getBytes(config, target.endpoint, target.path, target.query)

  private def download(config: GiteaConfig, target: BinaryTarget): GiteaDownloadRequest =
    GiteaRequestBuilder.download(config, target.endpoint, target.path, target.query)

  /** The binary GET a download descriptor describes, shared by the buffered
    * builders here and backend-zio's streaming `GiteaDownloads`; callers pick
    * the response handling.
    */
  private[gitea4s] def binaryGet(
      config: GiteaConfig,
      descriptor: GiteaDownloadRequest
  ): Request[Either[String, String]] =
    GiteaRequestBuilder.binaryGet(config, descriptor)

  /** The page and size actually sent: page 1 and `GiteaConfig.pageSize` fill whichever is absent. */
  private def resolvedPaging(
      config: GiteaConfig,
      requestedPage: Option[Int],
      requestedLimit: Option[Int]
  ): PageWindow =
    val (page, size) = GiteaRequestBuilder.resolvedPageSize(config, requestedPage, requestedLimit)
    PageWindow(page, size)

  /** The resolved page number and page size, named so the two cannot be swapped. */
  private final case class PageWindow(page: Int, size: Int):
    def query: List[(String, String)] =
      GiteaRequestBuilder.pagingQuery(page, size)
