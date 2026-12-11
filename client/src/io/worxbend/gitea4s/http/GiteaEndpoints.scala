package io.worxbend.gitea4s.http

/** Every hand-written Gitea operation: those the generator cannot model, plus the ones served by hand-written
  * builders in [[GiteaRequests]].
  *
  * `tools/generate_contract.py` skips any operation id declared here, so each operation has exactly one endpoint.
  * [[all]] is `GeneratedEndpoints.all` plus these, and is audited against the vendored OpenAPI spec.
  */
object GiteaEndpoints:
  val downloadArtifact: GiteaEndpoint =
    GiteaEndpoint(
      "GET",
      "/repos/{owner}/{repo}/actions/artifacts/{artifact_id}/zip",
      "downloadArtifact",
      List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("artifact_id", "path", required = true)
      ),
      "description: redirect to the blob download"
    )

  val issueCreateIssueCommentAttachment: GiteaEndpoint =
    GiteaEndpoint(
      "POST",
      "/repos/{owner}/{repo}/issues/comments/{id}/assets",
      "issueCreateIssueCommentAttachment",
      List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("id", "path", required = true),
        GiteaParameter("name", "query", required = false),
        GiteaParameter("attachment", "formData", required = true)
      ),
      "#/responses/Attachment"
    )

  val issueCreateIssueAttachment: GiteaEndpoint =
    GiteaEndpoint(
      "POST",
      "/repos/{owner}/{repo}/issues/{index}/assets",
      "issueCreateIssueAttachment",
      List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("name", "query", required = false),
        GiteaParameter("attachment", "formData", required = true)
      ),
      "#/responses/Attachment"
    )

  val repoCreateReleaseAttachment: GiteaEndpoint =
    GiteaEndpoint(
      "POST",
      "/repos/{owner}/{repo}/releases/{id}/assets",
      "repoCreateReleaseAttachment",
      List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("id", "path", required = true),
        GiteaParameter("name", "query", required = false),
        GiteaParameter("attachment", "formData", required = false)
      ),
      "#/responses/Attachment"
    )

  val getGeneralAPISettings: GiteaEndpoint =
    GiteaEndpoint("GET", "/settings/api", "getGeneralAPISettings", Nil, "#/responses/GeneralAPISettings")

  val getGeneralAttachmentSettings: GiteaEndpoint =
    GiteaEndpoint(
      "GET",
      "/settings/attachment",
      "getGeneralAttachmentSettings",
      Nil,
      "#/responses/GeneralAttachmentSettings"
    )

  val getGeneralRepositorySettings: GiteaEndpoint =
    GiteaEndpoint("GET", "/settings/repository", "getGeneralRepositorySettings", Nil, "#/responses/GeneralRepoSettings")

  val getGeneralUISettings: GiteaEndpoint =
    GiteaEndpoint("GET", "/settings/ui", "getGeneralUISettings", Nil, "#/responses/GeneralUISettings")

  val actionsListWorkflowRuns: GiteaEndpoint =
    GiteaEndpoint(
      "GET",
      "/repos/{owner}/{repo}/actions/workflows/{workflow_id}/runs",
      "ActionsListWorkflowRuns",
      List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("workflow_id", "path", required = true),
        GiteaParameter("event", "query", required = false),
        GiteaParameter("branch", "query", required = false),
        GiteaParameter("status", "query", required = false),
        GiteaParameter("actor", "query", required = false),
        GiteaParameter("head_sha", "query", required = false),
        GiteaParameter("exclude_pull_requests", "query", required = false),
        GiteaParameter("scoped_workflow_source_repo_id", "query", required = false),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      "#/responses/WorkflowRunsList"
    )

  val getWorkflowRunAttempt: GiteaEndpoint =
    GiteaEndpoint(
      "GET",
      "/repos/{owner}/{repo}/actions/runs/{run}/attempts/{attempt}",
      "getWorkflowRunAttempt",
      List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("run", "path", required = true),
        GiteaParameter("attempt", "path", required = true)
      ),
      "#/responses/WorkflowRun"
    )

  val listWorkflowRunAttemptJobs: GiteaEndpoint =
    GiteaEndpoint(
      "GET",
      "/repos/{owner}/{repo}/actions/runs/{run}/attempts/{attempt}/jobs",
      "listWorkflowRunAttemptJobs",
      getWorkflowRunAttempt.parameters ++ List(
        GiteaParameter("status", "query", required = false),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      "#/responses/WorkflowJobsList"
    )

  val repoCreatePullReviewCommentReply: GiteaEndpoint =
    GiteaEndpoint(
      "POST",
      "/repos/{owner}/{repo}/pulls/{index}/comments/{id}/replies",
      "repoCreatePullReviewCommentReply",
      List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("id", "path", required = true),
        GiteaParameter("body", "body", required = true)
      ),
      "#/responses/PullReviewComment"
    )

  val orgDeleteRepos: GiteaEndpoint =
    GiteaEndpoint(
      "DELETE",
      "/orgs/{org}/repos",
      "orgDeleteRepos",
      List(GiteaParameter("org", "path", required = true)),
      "#/responses/empty"
    )

  val repoCheckAssignee: GiteaEndpoint =
    GiteaEndpoint(
      "GET",
      "/repos/{owner}/{repo}/assignees/{assignee}",
      "repoCheckAssignee",
      List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("assignee", "path", required = true)
      ),
      "#/responses/empty"
    )

  val issueAddAssignees: GiteaEndpoint =
    GiteaEndpoint(
      "POST",
      "/repos/{owner}/{repo}/issues/{index}/assignees",
      "issueAddAssignees",
      List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("body", "body", required = true)
      ),
      "#/responses/Issue"
    )

  val issueRemoveAssignees: GiteaEndpoint =
    issueAddAssignees.copy(method = "DELETE", operationId = "issueRemoveAssignees")

  val issueCheckAssignee: GiteaEndpoint =
    GiteaEndpoint(
      "GET",
      "/repos/{owner}/{repo}/issues/{index}/assignees/{assignee}",
      "issueCheckAssignee",
      List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("assignee", "path", required = true)
      ),
      "#/responses/empty"
    )

  val getCurrentToken: GiteaEndpoint =
    GiteaEndpoint("GET", "/token", "getCurrentToken", Nil, "#/responses/CurrentAccessToken")

  val deleteCurrentToken: GiteaEndpoint =
    GiteaEndpoint("DELETE", "/token", "deleteCurrentToken", Nil, "description: token deleted")

  val userGetCurrent: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/user",
      operationId = "userGetCurrent",
      parameters = Nil,
      response = "#/responses/User"
    )

  val userGet: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/users/{username}",
      operationId = "userGet",
      parameters = List(GiteaParameter("username", "path", required = true)),
      response = "#/responses/User"
    )

  val userSearch: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/users/search",
      operationId = "userSearch",
      parameters = List(
        GiteaParameter("q", "query", required = false),
        GiteaParameter("uid", "query", required = false),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "SearchResults[User]"
    )

  val repoGet: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}",
      operationId = "repoGet",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true)
      ),
      response = "#/responses/Repository"
    )

  val createCurrentUserRepo: GiteaEndpoint =
    GiteaEndpoint(
      "POST", "/user/repos", "createCurrentUserRepo",
      List(GiteaParameter("body", "body", required = false)), "#/responses/Repository"
    )

  val createOrgRepo: GiteaEndpoint =
    GiteaEndpoint(
      "POST", "/orgs/{org}/repos", "createOrgRepo",
      List(GiteaParameter("org", "path", required = true), GiteaParameter("body", "body", required = false)),
      "#/responses/Repository"
    )

  val createOrgRepoDeprecated: GiteaEndpoint =
    createOrgRepo.copy(path = "/org/{org}/repos", operationId = "createOrgRepoDeprecated")

  val repoEdit: GiteaEndpoint =
    GiteaEndpoint(
      "PATCH", repoGet.path, "repoEdit",
      repoGet.parameters :+ GiteaParameter("body", "body", required = false), "#/responses/Repository"
    )

  val repoDelete: GiteaEndpoint =
    GiteaEndpoint("DELETE", repoGet.path, "repoDelete", repoGet.parameters, "#/responses/empty")

  val createFork: GiteaEndpoint =
    GiteaEndpoint(
      "POST", "/repos/{owner}/{repo}/forks", "createFork",
      repoGet.parameters :+ GiteaParameter("body", "body", required = false), "#/responses/Repository"
    )

  val repoCreateBranch: GiteaEndpoint =
    GiteaEndpoint(
      "POST", "/repos/{owner}/{repo}/branches", "repoCreateBranch",
      repoGet.parameters :+ GiteaParameter("body", "body", required = false), "#/responses/Branch"
    )

  val repoDeleteBranch: GiteaEndpoint =
    GiteaEndpoint(
      "DELETE", "/repos/{owner}/{repo}/branches/{branch}", "repoDeleteBranch",
      repoGet.parameters :+ GiteaParameter("branch", "path", required = true), "#/responses/empty"
    )

  val repoGetBranch: GiteaEndpoint =
    GiteaEndpoint("GET", repoDeleteBranch.path, "repoGetBranch", repoDeleteBranch.parameters, "#/responses/Branch")

  val repoUpdateBranch: GiteaEndpoint =
    GiteaEndpoint(
      "PUT", repoDeleteBranch.path, "repoUpdateBranch",
      repoDeleteBranch.parameters :+ GiteaParameter("body", "body", required = false), "#/responses/empty"
    )

  val repoRenameBranch: GiteaEndpoint =
    GiteaEndpoint(
      "PATCH", repoDeleteBranch.path, "repoRenameBranch",
      repoDeleteBranch.parameters :+ GiteaParameter("body", "body", required = false), "#/responses/empty"
    )

  val repoListGitHooks: GiteaEndpoint =
    GiteaEndpoint(
      "GET",
      "/repos/{owner}/{repo}/hooks/git",
      "repoListGitHooks",
      repoGet.parameters,
      "#/responses/GitHookList"
    )

  val repoGetGitHook: GiteaEndpoint =
    GiteaEndpoint(
      "GET", "/repos/{owner}/{repo}/hooks/git/{id}", "repoGetGitHook",
      repoGet.parameters :+ GiteaParameter("id", "path", required = true), "#/responses/GitHook"
    )

  val repoDeleteGitHook: GiteaEndpoint =
    GiteaEndpoint("DELETE", repoGetGitHook.path, "repoDeleteGitHook", repoGetGitHook.parameters, "#/responses/empty")

  val repoEditGitHook: GiteaEndpoint =
    GiteaEndpoint(
      "PATCH", repoGetGitHook.path, "repoEditGitHook",
      repoGetGitHook.parameters :+ GiteaParameter("body", "body", required = false), "#/responses/GitHook"
    )

  val repoCreateTagProtection: GiteaEndpoint =
    GiteaEndpoint(
      "POST", "/repos/{owner}/{repo}/tag_protections", "repoCreateTagProtection",
      repoGet.parameters :+ GiteaParameter("body", "body", required = false), "#/responses/TagProtection"
    )

  val repoDeleteTagProtection: GiteaEndpoint =
    GiteaEndpoint(
      "DELETE", "/repos/{owner}/{repo}/tag_protections/{id}", "repoDeleteTagProtection",
      repoGet.parameters :+ GiteaParameter("id", "path", required = true), "#/responses/empty"
    )

  val repoEditTagProtection: GiteaEndpoint =
    GiteaEndpoint(
      "PATCH",
      repoDeleteTagProtection.path,
      "repoEditTagProtection",
      repoDeleteTagProtection.parameters :+ GiteaParameter("body", "body", required = false),
      "#/responses/TagProtection"
    )

  val repoTransfer: GiteaEndpoint =
    GiteaEndpoint(
      "POST", "/repos/{owner}/{repo}/transfer", "repoTransfer",
      repoGet.parameters :+ GiteaParameter("body", "body", required = true), "#/responses/Repository"
    )

  val acceptRepoTransfer: GiteaEndpoint =
    GiteaEndpoint(
      "POST", "/repos/{owner}/{repo}/transfer/accept", "acceptRepoTransfer",
      repoGet.parameters, "#/responses/Repository"
    )

  val rejectRepoTransfer: GiteaEndpoint =
    GiteaEndpoint(
      "POST", "/repos/{owner}/{repo}/transfer/reject", "rejectRepoTransfer",
      repoGet.parameters, "#/responses/Repository"
    )

  val orgGet: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/orgs/{org}",
      operationId = "orgGet",
      parameters = List(GiteaParameter("org", "path", required = true)),
      response = "#/responses/Organization"
    )

  val orgListMembers: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/orgs/{org}/members",
      operationId = "orgListMembers",
      parameters = List(
        GiteaParameter("org", "path", required = true),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/UserList"
    )

  val orgListPublicMembers: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/orgs/{org}/public_members",
      operationId = "orgListPublicMembers",
      parameters = List(
        GiteaParameter("org", "path", required = true),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/UserList"
    )

  val orgListRepos: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/orgs/{org}/repos",
      operationId = "orgListRepos",
      parameters = List(
        GiteaParameter("org", "path", required = true),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/RepositoryList"
    )

  val userListRepos: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/users/{username}/repos",
      operationId = "userListRepos",
      parameters = List(
        GiteaParameter("username", "path", required = true),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/RepositoryList"
    )

  val repoListTopics: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/topics",
      operationId = "repoListTopics",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/TopicNames"
    )

  val repoNewPinAllowed: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/new_pin_allowed",
      operationId = "repoNewPinAllowed",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true)
      ),
      response = "#/responses/RepoNewIssuePinsAllowed"
    )

  val repoGetAssignees: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/assignees",
      operationId = "repoGetAssignees",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true)
      ),
      response = "#/responses/UserList"
    )

  val repoGetReviewers: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/reviewers",
      operationId = "repoGetReviewers",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true)
      ),
      response = "#/responses/UserList"
    )

  val repoListStargazers: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/stargazers",
      operationId = "repoListStargazers",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/UserList"
    )

  val repoListSubscribers: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/subscribers",
      operationId = "repoListSubscribers",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/UserList"
    )

  val repoListBranches: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/branches",
      operationId = "repoListBranches",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false),
        GiteaParameter("q", "query", required = false)
      ),
      response = "#/responses/BranchList"
    )

  val repoListTags: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/tags",
      operationId = "repoListTags",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/TagList"
    )

  val repoGetLanguages: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/languages",
      operationId = "repoGetLanguages",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true)
      ),
      response = "#/responses/LanguageStatistics"
    )

  val repoSigningKey: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/signing-key.gpg",
      operationId = "repoSigningKey",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true)
      ),
      response = "#/responses/string"
    )

  val repoGetTag: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/tags/{tag}",
      operationId = "repoGetTag",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("tag", "path", required = true)
      ),
      response = "#/responses/Tag"
    )

  val repoListTagProtection: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/tag_protections",
      operationId = "repoListTagProtection",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true)
      ),
      response = "#/responses/TagProtectionList"
    )

  val repoGetTagProtection: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/tag_protections/{id}",
      operationId = "repoGetTagProtection",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("id", "path", required = true)
      ),
      response = "#/responses/TagProtection"
    )

  val repoListBranchProtection: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/branch_protections",
      operationId = "repoListBranchProtection",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true)
      ),
      response = "#/responses/BranchProtectionList"
    )

  val repoGetBranchProtection: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/branch_protections/{name}",
      operationId = "repoGetBranchProtection",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("name", "path", required = true)
      ),
      response = "#/responses/BranchProtection"
    )

  val repoCreateBranchProtection: GiteaEndpoint =
    GiteaEndpoint(
      "POST",
      repoListBranchProtection.path,
      "repoCreateBranchProtection",
      repoListBranchProtection.parameters :+ GiteaParameter("body", "body", required = false),
      "#/responses/BranchProtection"
    )

  val repoUpdateBranchProtectionPriories: GiteaEndpoint =
    GiteaEndpoint(
      "POST", "/repos/{owner}/{repo}/branch_protections/priority", "repoUpdateBranchProtectionPriories",
      repoListBranchProtection.parameters :+ GiteaParameter("body", "body", required = false), "#/responses/empty"
    )

  val repoDeleteBranchProtection: GiteaEndpoint =
    GiteaEndpoint(
      "DELETE",
      repoGetBranchProtection.path,
      "repoDeleteBranchProtection",
      repoGetBranchProtection.parameters,
      "#/responses/empty"
    )

  val repoEditBranchProtection: GiteaEndpoint =
    GiteaEndpoint(
      "PATCH",
      repoGetBranchProtection.path,
      "repoEditBranchProtection",
      repoGetBranchProtection.parameters :+ GiteaParameter("body", "body", required = false),
      "#/responses/BranchProtection"
    )

  val repoListReleases: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/releases",
      operationId = "repoListReleases",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("draft", "query", required = false),
        GiteaParameter("pre-release", "query", required = false),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/ReleaseList"
    )

  val repoGetRelease: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/releases/{id}",
      operationId = "repoGetRelease",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("id", "path", required = true)
      ),
      response = "#/responses/Release"
    )

  val repoGetLatestRelease: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/releases/latest",
      operationId = "repoGetLatestRelease",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true)
      ),
      response = "#/responses/Release"
    )

  val repoGetReleaseByTag: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/releases/tags/{tag}",
      operationId = "repoGetReleaseByTag",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("tag", "path", required = true)
      ),
      response = "#/responses/Release"
    )

  val repoListReleaseAttachments: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/releases/{id}/assets",
      operationId = "repoListReleaseAttachments",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("id", "path", required = true)
      ),
      response = "#/responses/AttachmentList"
    )

  val repoGetReleaseAttachment: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/releases/{id}/assets/{attachment_id}",
      operationId = "repoGetReleaseAttachment",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("id", "path", required = true),
        GiteaParameter("attachment_id", "path", required = true)
      ),
      response = "#/responses/Attachment"
    )

  val repoListCollaborators: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/collaborators",
      operationId = "repoListCollaborators",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/UserList"
    )

  val repoCheckCollaborator: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/collaborators/{collaborator}",
      operationId = "repoCheckCollaborator",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("collaborator", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val repoGetRepoPermissions: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/collaborators/{collaborator}/permission",
      operationId = "repoGetRepoPermissions",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("collaborator", "path", required = true)
      ),
      response = "#/responses/RepoCollaboratorPermission"
    )

  val repoListTeams: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/teams",
      operationId = "repoListTeams",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true)
      ),
      response = "#/responses/TeamList"
    )

  val repoCheckTeam: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/teams/{team}",
      operationId = "repoCheckTeam",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("team", "path", required = true)
      ),
      response = "#/responses/Team"
    )

  val repoGetCombinedStatusByRef: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/commits/{ref}/status",
      operationId = "repoGetCombinedStatusByRef",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("ref", "path", required = true),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/CombinedStatus"
    )

  val repoListStatusesByRef: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/commits/{ref}/statuses",
      operationId = "repoListStatusesByRef",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("ref", "path", required = true),
        GiteaParameter("sort", "query", required = false),
        GiteaParameter("state", "query", required = false),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/CommitStatusList"
    )

  val repoListStatuses: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/statuses/{sha}",
      operationId = "repoListStatuses",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("sha", "path", required = true),
        GiteaParameter("sort", "query", required = false),
        GiteaParameter("state", "query", required = false),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/CommitStatusList"
    )

  val repoCreateStatus: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/statuses/{sha}",
      operationId = "repoCreateStatus",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("sha", "path", required = true),
        GiteaParameter("body", "body", required = false)
      ),
      response = "#/responses/CommitStatus"
    )

  val repoGetCommitPullRequest: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/commits/{sha}/pull",
      operationId = "repoGetCommitPullRequest",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("sha", "path", required = true)
      ),
      response = "#/responses/PullRequest"
    )

  val repoGetSingleCommit: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/git/commits/{sha}",
      operationId = "repoGetSingleCommit",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("sha", "path", required = true),
        GiteaParameter("stat", "query", required = false),
        GiteaParameter("verification", "query", required = false),
        GiteaParameter("files", "query", required = false)
      ),
      response = "#/responses/Commit"
    )

  val repoDownloadCommitDiffOrPatch: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/git/commits/{sha}.{diffType}",
      operationId = "repoDownloadCommitDiffOrPatch",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("sha", "path", required = true),
        GiteaParameter("diffType", "path", required = true)
      ),
      response = "#/responses/string"
    )

  val repoGetNote: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/git/notes/{sha}",
      operationId = "repoGetNote",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("sha", "path", required = true),
        GiteaParameter("verification", "query", required = false),
        GiteaParameter("files", "query", required = false)
      ),
      response = "#/responses/Note"
    )

  val getTree: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/git/trees/{sha}",
      operationId = "GetTree",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("sha", "path", required = true),
        GiteaParameter("recursive", "query", required = false),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("per_page", "query", required = false)
      ),
      response = "#/responses/GitTreeResponse"
    )

  val getBlob: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/git/blobs/{sha}",
      operationId = "GetBlob",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("sha", "path", required = true)
      ),
      response = "#/responses/GitBlobResponse"
    )

  val getAnnotatedTag: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/git/tags/{sha}",
      operationId = "GetAnnotatedTag",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("sha", "path", required = true)
      ),
      response = "#/responses/AnnotatedTag"
    )

  val repoListAllGitRefs: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/git/refs",
      operationId = "repoListAllGitRefs",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true)
      ),
      response = "#/responses/ReferenceList"
    )

  val repoListGitRefs: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/git/refs/{ref}",
      operationId = "repoListGitRefs",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("ref", "path", required = true)
      ),
      response = "#/responses/ReferenceList"
    )

  val repoGetContentsList: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/contents",
      operationId = "repoGetContentsList",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("ref", "query", required = false)
      ),
      response = "#/responses/ContentsListResponse"
    )

  val repoGetContents: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/contents/{filepath}",
      operationId = "repoGetContents",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("filepath", "path", required = true),
        GiteaParameter("ref", "query", required = false)
      ),
      response = "#/responses/ContentsResponse"
    )

  val repoGetArchive: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/archive/{archive}",
      operationId = "repoGetArchive",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("archive", "path", required = true),
        GiteaParameter("path", "query", required = false)
      ),
      response = "description: success"
    )

  val repoGetRawFile: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/raw/{filepath}",
      operationId = "repoGetRawFile",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("filepath", "path", required = true),
        GiteaParameter("ref", "query", required = false)
      ),
      response = "type:file"
    )

  val repoGetRawFileOrLFS: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/media/{filepath}",
      operationId = "repoGetRawFileOrLFS",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("filepath", "path", required = true),
        GiteaParameter("ref", "query", required = false)
      ),
      response = "type:file"
    )

  val repoListPullRequests: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/pulls",
      operationId = "repoListPullRequests",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("base_branch", "query", required = false),
        GiteaParameter("state", "query", required = false),
        GiteaParameter("sort", "query", required = false),
        GiteaParameter("milestone", "query", required = false),
        GiteaParameter("labels", "query", required = false),
        GiteaParameter("poster", "query", required = false),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/PullRequestList"
    )

  val repoCreatePullRequest: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/pulls",
      operationId = "repoCreatePullRequest",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("body", "body", required = false)
      ),
      response = "#/responses/PullRequest"
    )

  val repoListPinnedPullRequests: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/pulls/pinned",
      operationId = "repoListPinnedPullRequests",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true)
      ),
      response = "#/responses/PullRequestList"
    )

  val repoGetPullRequestByBaseHead: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/pulls/{base}/{head}",
      operationId = "repoGetPullRequestByBaseHead",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("base", "path", required = true),
        GiteaParameter("head", "path", required = true)
      ),
      response = "#/responses/PullRequest"
    )

  val repoGetPullRequest: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/pulls/{index}",
      operationId = "repoGetPullRequest",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true)
      ),
      response = "#/responses/PullRequest"
    )

  val repoEditPullRequest: GiteaEndpoint =
    GiteaEndpoint(
      method = "PATCH",
      path = "/repos/{owner}/{repo}/pulls/{index}",
      operationId = "repoEditPullRequest",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("body", "body", required = false)
      ),
      response = "#/responses/PullRequest"
    )

  val repoPullRequestIsMerged: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/pulls/{index}/merge",
      operationId = "repoPullRequestIsMerged",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true)
      ),
      response = "204 merged / 404 not merged"
    )

  val repoMergePullRequest: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/pulls/{index}/merge",
      operationId = "repoMergePullRequest",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("body", "body", required = false)
      ),
      response = "#/responses/empty"
    )

  val repoCancelScheduledAutoMerge: GiteaEndpoint =
    GiteaEndpoint(
      method = "DELETE",
      path = "/repos/{owner}/{repo}/pulls/{index}/merge",
      operationId = "repoCancelScheduledAutoMerge",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val repoUpdatePullRequest: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/pulls/{index}/update",
      operationId = "repoUpdatePullRequest",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("style", "query", required = false)
      ),
      response = "#/responses/empty"
    )

  val repoResolvePullReviewComment: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/pulls/comments/{id}/resolve",
      operationId = "repoResolvePullReviewComment",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("id", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val repoUnresolvePullReviewComment: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/pulls/comments/{id}/unresolve",
      operationId = "repoUnresolvePullReviewComment",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("id", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val repoCreatePullReviewRequests: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/pulls/{index}/requested_reviewers",
      operationId = "repoCreatePullReviewRequests",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("body", "body", required = true)
      ),
      response = "#/responses/PullReviewList"
    )

  val repoDeletePullReviewRequests: GiteaEndpoint =
    GiteaEndpoint(
      method = "DELETE",
      path = "/repos/{owner}/{repo}/pulls/{index}/requested_reviewers",
      operationId = "repoDeletePullReviewRequests",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("body", "body", required = true)
      ),
      response = "#/responses/empty"
    )

  val repoListPullReviews: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/pulls/{index}/reviews",
      operationId = "repoListPullReviews",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/PullReviewList"
    )

  val repoCreatePullReview: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/pulls/{index}/reviews",
      operationId = "repoCreatePullReview",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("body", "body", required = true)
      ),
      response = "#/responses/PullReview"
    )

  val repoGetPullReview: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/pulls/{index}/reviews/{id}",
      operationId = "repoGetPullReview",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("id", "path", required = true)
      ),
      response = "#/responses/PullReview"
    )

  val repoSubmitPullReview: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/pulls/{index}/reviews/{id}",
      operationId = "repoSubmitPullReview",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("id", "path", required = true),
        GiteaParameter("body", "body", required = true)
      ),
      response = "#/responses/PullReview"
    )

  val repoDeletePullReview: GiteaEndpoint =
    GiteaEndpoint(
      method = "DELETE",
      path = "/repos/{owner}/{repo}/pulls/{index}/reviews/{id}",
      operationId = "repoDeletePullReview",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("id", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val repoGetPullReviewComments: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/pulls/{index}/reviews/{id}/comments",
      operationId = "repoGetPullReviewComments",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("id", "path", required = true)
      ),
      response = "#/responses/PullReviewCommentList"
    )

  val repoDismissPullReview: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/pulls/{index}/reviews/{id}/dismissals",
      operationId = "repoDismissPullReview",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("id", "path", required = true),
        GiteaParameter("body", "body", required = true)
      ),
      response = "#/responses/PullReview"
    )

  val repoUnDismissPullReview: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/pulls/{index}/reviews/{id}/undismissals",
      operationId = "repoUnDismissPullReview",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("id", "path", required = true)
      ),
      response = "#/responses/PullReview"
    )

  val repoDownloadPullDiffOrPatch: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/pulls/{index}.{diffType}",
      operationId = "repoDownloadPullDiffOrPatch",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("diffType", "path", required = true),
        GiteaParameter("binary", "query", required = false)
      ),
      response = "#/responses/string"
    )

  val repoGetPullRequestFiles: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/pulls/{index}/files",
      operationId = "repoGetPullRequestFiles",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("skip-to", "query", required = false),
        GiteaParameter("whitespace", "query", required = false),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/ChangedFileList"
    )

  val repoGetPullRequestCommits: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/pulls/{index}/commits",
      operationId = "repoGetPullRequestCommits",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false),
        GiteaParameter("verification", "query", required = false),
        GiteaParameter("files", "query", required = false)
      ),
      response = "#/responses/CommitList"
    )

  val issueListIssues: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/issues",
      operationId = "issueListIssues",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("state", "query", required = false),
        GiteaParameter("labels", "query", required = false),
        GiteaParameter("q", "query", required = false),
        GiteaParameter("type", "query", required = false),
        GiteaParameter("milestones", "query", required = false),
        GiteaParameter("since", "query", required = false),
        GiteaParameter("before", "query", required = false),
        GiteaParameter("created_by", "query", required = false),
        GiteaParameter("assigned_by", "query", required = false),
        GiteaParameter("mentioned_by", "query", required = false),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/IssueList"
    )

  val repoListPinnedIssues: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/issues/pinned",
      operationId = "repoListPinnedIssues",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true)
      ),
      response = "#/responses/IssueList"
    )

  val issueGetIssue: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/issues/{index}",
      operationId = "issueGetIssue",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true)
      ),
      response = "#/responses/Issue"
    )

  val issueDelete: GiteaEndpoint =
    GiteaEndpoint(
      method = "DELETE",
      path = "/repos/{owner}/{repo}/issues/{index}",
      operationId = "issueDelete",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val pinIssue: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/issues/{index}/pin",
      operationId = "pinIssue",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val unpinIssue: GiteaEndpoint =
    GiteaEndpoint(
      method = "DELETE",
      path = "/repos/{owner}/{repo}/issues/{index}/pin",
      operationId = "unpinIssue",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val moveIssuePin: GiteaEndpoint =
    GiteaEndpoint(
      method = "PATCH",
      path = "/repos/{owner}/{repo}/issues/{index}/pin/{position}",
      operationId = "moveIssuePin",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("position", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val issueCreateIssue: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/issues",
      operationId = "issueCreateIssue",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("body", "body", required = false)
      ),
      response = "#/responses/Issue"
    )

  val issueEditIssue: GiteaEndpoint =
    GiteaEndpoint(
      method = "PATCH",
      path = "/repos/{owner}/{repo}/issues/{index}",
      operationId = "issueEditIssue",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("body", "body", required = false)
      ),
      response = "#/responses/Issue"
    )

  val issueCreateComment: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/issues/{index}/comments",
      operationId = "issueCreateComment",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("body", "body", required = false)
      ),
      response = "#/responses/Comment"
    )

  val issueGetComments: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/issues/{index}/comments",
      operationId = "issueGetComments",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("since", "query", required = false),
        GiteaParameter("before", "query", required = false)
      ),
      response = "#/responses/CommentList"
    )

  val issueGetRepoComments: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/issues/comments",
      operationId = "issueGetRepoComments",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("since", "query", required = false),
        GiteaParameter("before", "query", required = false),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/CommentList"
    )

  val issueGetComment: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/issues/comments/{id}",
      operationId = "issueGetComment",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("id", "path", required = true)
      ),
      response = "#/responses/Comment"
    )

  val issueEditComment: GiteaEndpoint =
    GiteaEndpoint(
      method = "PATCH",
      path = "/repos/{owner}/{repo}/issues/comments/{id}",
      operationId = "issueEditComment",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("id", "path", required = true),
        GiteaParameter("body", "body", required = false)
      ),
      response = "#/responses/Comment"
    )

  val issueDeleteComment: GiteaEndpoint =
    GiteaEndpoint(
      method = "DELETE",
      path = "/repos/{owner}/{repo}/issues/comments/{id}",
      operationId = "issueDeleteComment",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("id", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val issueGetCommentReactions: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/issues/comments/{id}/reactions",
      operationId = "issueGetCommentReactions",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("id", "path", required = true)
      ),
      response = "#/responses/ReactionList"
    )

  val issuePostCommentReaction: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/issues/comments/{id}/reactions",
      operationId = "issuePostCommentReaction",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("id", "path", required = true),
        GiteaParameter("content", "body", required = false)
      ),
      response = "#/responses/Reaction"
    )

  val issueDeleteCommentReaction: GiteaEndpoint =
    GiteaEndpoint(
      method = "DELETE",
      path = "/repos/{owner}/{repo}/issues/comments/{id}/reactions",
      operationId = "issueDeleteCommentReaction",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("id", "path", required = true),
        GiteaParameter("content", "body", required = false)
      ),
      response = "#/responses/empty"
    )

  val issueListBlocks: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/issues/{index}/blocks",
      operationId = "issueListBlocks",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/IssueList"
    )

  val issueCreateIssueBlocking: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/issues/{index}/blocks",
      operationId = "issueCreateIssueBlocking",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("body", "body", required = false)
      ),
      response = "#/responses/Issue"
    )

  val issueRemoveIssueBlocking: GiteaEndpoint =
    GiteaEndpoint(
      method = "DELETE",
      path = "/repos/{owner}/{repo}/issues/{index}/blocks",
      operationId = "issueRemoveIssueBlocking",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("body", "body", required = false)
      ),
      response = "#/responses/Issue"
    )

  val issueListIssueDependencies: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/issues/{index}/dependencies",
      operationId = "issueListIssueDependencies",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/IssueList"
    )

  val issueCreateIssueDependencies: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/issues/{index}/dependencies",
      operationId = "issueCreateIssueDependencies",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("body", "body", required = false)
      ),
      response = "#/responses/Issue"
    )

  val issueRemoveIssueDependencies: GiteaEndpoint =
    GiteaEndpoint(
      method = "DELETE",
      path = "/repos/{owner}/{repo}/issues/{index}/dependencies",
      operationId = "issueRemoveIssueDependencies",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("body", "body", required = false)
      ),
      response = "#/responses/Issue"
    )

  val issueGetLabels: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/issues/{index}/labels",
      operationId = "issueGetLabels",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true)
      ),
      response = "#/responses/LabelList"
    )

  val issueReplaceLabels: GiteaEndpoint =
    GiteaEndpoint(
      method = "PUT",
      path = "/repos/{owner}/{repo}/issues/{index}/labels",
      operationId = "issueReplaceLabels",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("body", "body", required = false)
      ),
      response = "#/responses/LabelList"
    )

  val issueAddLabel: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/issues/{index}/labels",
      operationId = "issueAddLabel",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("body", "body", required = false)
      ),
      response = "#/responses/LabelList"
    )

  val issueClearLabels: GiteaEndpoint =
    GiteaEndpoint(
      method = "DELETE",
      path = "/repos/{owner}/{repo}/issues/{index}/labels",
      operationId = "issueClearLabels",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val issueRemoveLabel: GiteaEndpoint =
    GiteaEndpoint(
      method = "DELETE",
      path = "/repos/{owner}/{repo}/issues/{index}/labels/{id}",
      operationId = "issueRemoveLabel",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("id", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val issueLockIssue: GiteaEndpoint =
    GiteaEndpoint(
      method = "PUT",
      path = "/repos/{owner}/{repo}/issues/{index}/lock",
      operationId = "issueLockIssue",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("body", "body", required = false)
      ),
      response = "#/responses/empty"
    )

  val issueUnlockIssue: GiteaEndpoint =
    GiteaEndpoint(
      method = "DELETE",
      path = "/repos/{owner}/{repo}/issues/{index}/lock",
      operationId = "issueUnlockIssue",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val issueEditIssueDeadline: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/issues/{index}/deadline",
      operationId = "issueEditIssueDeadline",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("body", "body", required = false)
      ),
      response = "#/responses/IssueDeadline"
    )

  val issueGetIssueReactions: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/issues/{index}/reactions",
      operationId = "issueGetIssueReactions",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/ReactionList"
    )

  val issuePostIssueReaction: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/issues/{index}/reactions",
      operationId = "issuePostIssueReaction",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("content", "body", required = false)
      ),
      response = "#/responses/Reaction"
    )

  val issueDeleteIssueReaction: GiteaEndpoint =
    GiteaEndpoint(
      method = "DELETE",
      path = "/repos/{owner}/{repo}/issues/{index}/reactions",
      operationId = "issueDeleteIssueReaction",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("content", "body", required = false)
      ),
      response = "#/responses/empty"
    )

  val issueDeleteStopWatch: GiteaEndpoint =
    GiteaEndpoint(
      method = "DELETE",
      path = "/repos/{owner}/{repo}/issues/{index}/stopwatch/delete",
      operationId = "issueDeleteStopWatch",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val issueStartStopWatch: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/issues/{index}/stopwatch/start",
      operationId = "issueStartStopWatch",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val issueStopStopWatch: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/issues/{index}/stopwatch/stop",
      operationId = "issueStopStopWatch",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val issueSubscriptions: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/issues/{index}/subscriptions",
      operationId = "issueSubscriptions",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/UserList"
    )

  val issueCheckSubscription: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/issues/{index}/subscriptions/check",
      operationId = "issueCheckSubscription",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true)
      ),
      response = "#/responses/WatchInfo"
    )

  val issueAddSubscription: GiteaEndpoint =
    GiteaEndpoint(
      method = "PUT",
      path = "/repos/{owner}/{repo}/issues/{index}/subscriptions/{user}",
      operationId = "issueAddSubscription",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("user", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val issueDeleteSubscription: GiteaEndpoint =
    GiteaEndpoint(
      method = "DELETE",
      path = "/repos/{owner}/{repo}/issues/{index}/subscriptions/{user}",
      operationId = "issueDeleteSubscription",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("user", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val issueTrackedTimes: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/repos/{owner}/{repo}/issues/{index}/times",
      operationId = "issueTrackedTimes",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("user", "query", required = false),
        GiteaParameter("since", "query", required = false),
        GiteaParameter("before", "query", required = false),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/TrackedTimeList"
    )

  val issueAddTime: GiteaEndpoint =
    GiteaEndpoint(
      method = "POST",
      path = "/repos/{owner}/{repo}/issues/{index}/times",
      operationId = "issueAddTime",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("body", "body", required = false)
      ),
      response = "#/responses/TrackedTime"
    )

  val issueResetTime: GiteaEndpoint =
    GiteaEndpoint(
      method = "DELETE",
      path = "/repos/{owner}/{repo}/issues/{index}/times",
      operationId = "issueResetTime",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val issueDeleteTime: GiteaEndpoint =
    GiteaEndpoint(
      method = "DELETE",
      path = "/repos/{owner}/{repo}/issues/{index}/times/{id}",
      operationId = "issueDeleteTime",
      parameters = List(
        GiteaParameter("owner", "path", required = true),
        GiteaParameter("repo", "path", required = true),
        GiteaParameter("index", "path", required = true),
        GiteaParameter("id", "path", required = true)
      ),
      response = "#/responses/empty"
    )

  val userGetStopWatches: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/user/stopwatches",
      operationId = "userGetStopWatches",
      parameters = List(
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/StopWatchList"
    )

  val notifyGetList: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/notifications",
      operationId = "notifyGetList",
      parameters = List(
        GiteaParameter("all", "query", required = false),
        GiteaParameter("status-types", "query", required = false),
        GiteaParameter("subject-type", "query", required = false),
        GiteaParameter("since", "query", required = false),
        GiteaParameter("before", "query", required = false),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/NotificationThreadList"
    )

  val notifyNewAvailable: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/notifications/new",
      operationId = "notifyNewAvailable",
      parameters = Nil,
      response = "#/responses/NotificationCount"
    )

  val notifyGetThread: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/notifications/threads/{id}",
      operationId = "notifyGetThread",
      parameters = List(GiteaParameter("id", "path", required = true)),
      response = "#/responses/NotificationThread"
    )

  val userListFollowers: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/users/{username}/followers",
      operationId = "userListFollowers",
      parameters = List(
        GiteaParameter("username", "path", required = true),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/UserList"
    )

  val userListFollowing: GiteaEndpoint =
    GiteaEndpoint(
      method = "GET",
      path = "/users/{username}/following",
      operationId = "userListFollowing",
      parameters = List(
        GiteaParameter("username", "path", required = true),
        GiteaParameter("page", "query", required = false),
        GiteaParameter("limit", "query", required = false)
      ),
      response = "#/responses/UserList"
    )

  /** Every endpoint declared above, in declaration order.
    *
    * The audit suite folds over this list and checks each entry against the OpenAPI
    * contract, so an endpoint that is missing here is an endpoint nothing verifies.
    * GiteaEndpointAuditSpec compares the list against the constants it finds by
    * reflection and fails when the two disagree.
    */
  private[gitea4s] val all: List[GiteaEndpoint] = GeneratedEndpoints.all ++ List(
    downloadArtifact,
    issueCreateIssueCommentAttachment,
    issueCreateIssueAttachment,
    repoCreateReleaseAttachment,
    getGeneralAPISettings,
    getGeneralAttachmentSettings,
    getGeneralRepositorySettings,
    getGeneralUISettings,
    createCurrentUserRepo,
    createOrgRepo,
    createOrgRepoDeprecated,
    repoEdit,
    repoDelete,
    createFork,
    repoCreateBranch,
    repoDeleteBranch,
    repoGetBranch,
    repoUpdateBranch,
    repoRenameBranch,
    repoListGitHooks,
    repoGetGitHook,
    repoDeleteGitHook,
    repoEditGitHook,
    repoCreateTagProtection,
    repoDeleteTagProtection,
    repoEditTagProtection,
    repoTransfer,
    acceptRepoTransfer,
    rejectRepoTransfer,
    actionsListWorkflowRuns,
    getWorkflowRunAttempt,
    listWorkflowRunAttemptJobs,
    repoCreatePullReviewCommentReply,
    orgDeleteRepos,
    repoCheckAssignee,
    issueAddAssignees,
    issueRemoveAssignees,
    issueCheckAssignee,
    getCurrentToken,
    deleteCurrentToken,
    userGetCurrent,
    userGet,
    userSearch,
    repoGet,
    orgGet,
    orgListMembers,
    orgListPublicMembers,
    orgListRepos,
    userListRepos,
    repoListTopics,
    repoNewPinAllowed,
    repoGetAssignees,
    repoGetReviewers,
    repoListStargazers,
    repoListSubscribers,
    repoListBranches,
    repoListTags,
    repoGetLanguages,
    repoSigningKey,
    repoGetTag,
    repoListTagProtection,
    repoGetTagProtection,
    repoListBranchProtection,
    repoGetBranchProtection,
    repoCreateBranchProtection,
    repoUpdateBranchProtectionPriories,
    repoDeleteBranchProtection,
    repoEditBranchProtection,
    repoListReleases,
    repoGetRelease,
    repoGetLatestRelease,
    repoGetReleaseByTag,
    repoListReleaseAttachments,
    repoGetReleaseAttachment,
    repoListCollaborators,
    repoCheckCollaborator,
    repoGetRepoPermissions,
    repoListTeams,
    repoCheckTeam,
    repoGetCombinedStatusByRef,
    repoListStatusesByRef,
    repoListStatuses,
    repoCreateStatus,
    repoGetCommitPullRequest,
    repoGetSingleCommit,
    repoDownloadCommitDiffOrPatch,
    repoGetNote,
    getTree,
    getBlob,
    getAnnotatedTag,
    repoListAllGitRefs,
    repoListGitRefs,
    repoGetContentsList,
    repoGetContents,
    repoGetArchive,
    repoGetRawFile,
    repoGetRawFileOrLFS,
    repoListPullRequests,
    repoCreatePullRequest,
    repoListPinnedPullRequests,
    repoGetPullRequestByBaseHead,
    repoGetPullRequest,
    repoEditPullRequest,
    repoPullRequestIsMerged,
    repoMergePullRequest,
    repoCancelScheduledAutoMerge,
    repoUpdatePullRequest,
    repoResolvePullReviewComment,
    repoUnresolvePullReviewComment,
    repoCreatePullReviewRequests,
    repoDeletePullReviewRequests,
    repoListPullReviews,
    repoCreatePullReview,
    repoGetPullReview,
    repoSubmitPullReview,
    repoDeletePullReview,
    repoGetPullReviewComments,
    repoDismissPullReview,
    repoUnDismissPullReview,
    repoDownloadPullDiffOrPatch,
    repoGetPullRequestFiles,
    repoGetPullRequestCommits,
    issueListIssues,
    repoListPinnedIssues,
    issueGetIssue,
    issueDelete,
    pinIssue,
    unpinIssue,
    moveIssuePin,
    issueCreateIssue,
    issueEditIssue,
    issueCreateComment,
    issueGetComments,
    issueGetRepoComments,
    issueGetComment,
    issueEditComment,
    issueDeleteComment,
    issueGetCommentReactions,
    issuePostCommentReaction,
    issueDeleteCommentReaction,
    issueListBlocks,
    issueCreateIssueBlocking,
    issueRemoveIssueBlocking,
    issueListIssueDependencies,
    issueCreateIssueDependencies,
    issueRemoveIssueDependencies,
    issueGetLabels,
    issueReplaceLabels,
    issueAddLabel,
    issueClearLabels,
    issueRemoveLabel,
    issueLockIssue,
    issueUnlockIssue,
    issueEditIssueDeadline,
    issueGetIssueReactions,
    issuePostIssueReaction,
    issueDeleteIssueReaction,
    issueDeleteStopWatch,
    issueStartStopWatch,
    issueStopStopWatch,
    issueSubscriptions,
    issueCheckSubscription,
    issueAddSubscription,
    issueDeleteSubscription,
    issueTrackedTimes,
    issueAddTime,
    issueResetTime,
    issueDeleteTime,
    userGetStopWatches,
    notifyGetList,
    notifyNewAvailable,
    notifyGetThread,
    userListFollowers,
    userListFollowing
  )
