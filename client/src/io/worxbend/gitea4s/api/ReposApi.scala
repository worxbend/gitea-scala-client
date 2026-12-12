package io.worxbend.gitea4s.api

import io.worxbend.gitea4s.api.generated.ReposOperations
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.{
  ArchiveParams,
  CombinedStatusParams,
  CommitNoteParams,
  CommitStatusListParams,
  ContentsParams,
  GitTreeParams,
  RepoListParams,
  SingleCommitParams
}
import io.worxbend.gitea4s.model.{
  AnnotatedTag,
  Branch,
  BranchProtection,
  CreateBranchProtectionOption,
  CreateBranchRepoOption,
  CreateForkOption,
  CreateRepoOption,
  CreateTagProtectionOption,
  Commit,
  CommitDiffType,
  CombinedStatus,
  CommitStatus,
  ContentsResponse,
  CreateStatusOption,
  EditBranchProtectionOption,
  EditGitHookOption,
  EditRepoOption,
  EditTagProtectionOption,
  GitBlobResponse,
  GitHook,
  GitTreeResponse,
  LanguageStatistics,
  NewIssuePinsAllowed,
  Note,
  Reference,
  RenameBranchRepoOption,
  RepoCollaboratorPermission,
  Repository,
  User,
  Tag,
  TagProtection,
  Team,
  TransferRepoOption,
  UpdateBranchProtectionPriorities,
  UpdateBranchRepoOption
}
import zio.{Chunk, IO}
import zio.stream.ZStream

/** Repository operations, reached through `client.repos`: repository metadata,
  * Git data (commits, trees, blobs, refs, tags), file contents and downloads,
  * collaborators and teams, branch/tag protections, and commit statuses.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a
  * non-success status, on a transport failure or timeout, and on a body that does not decode.
  * A GET or HEAD that fails with a retryable error is retried up to `GiteaConfig.maxRetries`
  * times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set: a transient
  * transport failure, a 429, or a 500/502/503/504. Other methods are sent once.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a
  * `GiteaError`.
  *
  * Methods returning `ZStream` page through the collection lazily: one request
  * per page, starting at `params.page` (the first page when absent or when the
  * method takes no params), stopping on an empty page or when the server
  * reports no next page. Each page is a separate read of a live collection, so
  * concurrent writes can make an item repeat or be skipped.
  *
  * Unless stated otherwise, methods returning `Chunk` issue one request and
  * return that single response; they do not follow further pages, even when
  * they take `page` and `limit`. `topics` is the exception, see its doc.
  *
  * Implement this trait for test doubles only; see the implementation policy in [[io.worxbend.gitea4s.GiteaClient]].
  */
trait ReposApi extends ReposOperations:
  /** Creates a repository owned by the authenticated user. `POST /user/repos`.
    *
    * @param body repository creation options
    */
  def createForCurrentUser(body: CreateRepoOption): IO[GiteaError, Repository]

  /** Updates repository metadata and settings. `PATCH /repos/{owner}/{repo}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param body fields to update on the repository
    */
  def edit(owner: String, repo: String, body: EditRepoOption): IO[GiteaError, Repository]

  /** Permanently deletes the named repository. `DELETE /repos/{owner}/{repo}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def delete(owner: String, repo: String): IO[GiteaError, Unit]

  /** Forks a repository. `POST /repos/{owner}/{repo}/forks`.
    *
    * @param owner owner of the source repository
    * @param repo name of the source repository
    * @param body fork target organization and name options
    */
  def fork(owner: String, repo: String, body: CreateForkOption): IO[GiteaError, Repository]

  /** Creates a branch in the repository. `POST /repos/{owner}/{repo}/branches`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param body new branch name and source branch or ref
    */
  def createBranch(owner: String, repo: String, body: CreateBranchRepoOption): IO[GiteaError, Branch]

  /** Deletes a branch from the repository. `DELETE /repos/{owner}/{repo}/branches/{branch}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param branch branch name
    */
  def deleteBranch(owner: String, repo: String, branch: String): IO[GiteaError, Unit]

  /** Fetches metadata for a branch. `GET /repos/{owner}/{repo}/branches/{branch}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param branch branch name
    */
  def getBranch(owner: String, repo: String, branch: String): IO[GiteaError, Branch]

  /** Updates a branch from another branch or ref (for example, merging the base branch).
    * `PUT /repos/{owner}/{repo}/branches/{branch}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param branch target branch name
    * @param body update strategy options
    */
  def updateBranch(owner: String, repo: String, branch: String, body: UpdateBranchRepoOption): IO[GiteaError, Unit]

  /** Renames a branch in the repository. `PATCH /repos/{owner}/{repo}/branches/{branch}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param branch current branch name
    * @param body new branch name
    */
  def renameBranch(owner: String, repo: String, branch: String, body: RenameBranchRepoOption): IO[GiteaError, Unit]

  /** Lists server-side Git hooks for the repository. `GET /repos/{owner}/{repo}/hooks/git`.
    *
    * Issues one request and returns a `Chunk` of Git hooks (the endpoint is not paginated).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def gitHooks(owner: String, repo: String): IO[GiteaError, Chunk[GitHook]]

  /** Fetches a single server-side Git hook. `GET /repos/{owner}/{repo}/hooks/git/{id}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param id Git hook identifier (`id` in the path, e.g., `"pre-receive"`)
    */
  def gitHook(owner: String, repo: String, id: String): IO[GiteaError, GitHook]

  /** Updates a server-side Git hook. `PATCH /repos/{owner}/{repo}/hooks/git/{id}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param id Git hook identifier (`id` in the path)
    * @param body hook active state and script content
    */
  def editGitHook(owner: String, repo: String, id: String, body: EditGitHookOption): IO[GiteaError, GitHook]

  /** Deletes a server-side Git hook. `DELETE /repos/{owner}/{repo}/hooks/git/{id}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param id Git hook identifier (`id` in the path)
    */
  def deleteGitHook(owner: String, repo: String, id: String): IO[GiteaError, Unit]

  /** Creates a tag protection rule. `POST /repos/{owner}/{repo}/tag_protections`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param body tag protection pattern and allowlist options
    */
  def createTagProtection(owner: String, repo: String, body: CreateTagProtectionOption): IO[GiteaError, TagProtection]

  /** Updates a tag protection rule. `PATCH /repos/{owner}/{repo}/tag_protections/{id}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param id numeric tag protection rule ID
    * @param body fields to update on the tag protection rule
    */
  def editTagProtection(
      owner: String,
      repo: String,
      id: Long,
      body: EditTagProtectionOption
  ): IO[GiteaError, TagProtection]

  /** Deletes a tag protection rule. `DELETE /repos/{owner}/{repo}/tag_protections/{id}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param id numeric tag protection rule ID
    */
  def deleteTagProtection(owner: String, repo: String, id: Long): IO[GiteaError, Unit]

  /** Creates a branch protection rule. `POST /repos/{owner}/{repo}/branch_protections`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param body branch protection rule configuration
    */
  def createBranchProtection(
      owner: String,
      repo: String,
      body: CreateBranchProtectionOption
  ): IO[GiteaError, BranchProtection]

  /** Updates a branch protection rule. `PATCH /repos/{owner}/{repo}/branch_protections/{name}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param name branch protection rule name
    * @param body fields to update on the branch protection rule
    */
  def editBranchProtection(
      owner: String,
      repo: String,
      name: String,
      body: EditBranchProtectionOption
  ): IO[GiteaError, BranchProtection]

  /** Deletes a branch protection rule. `DELETE /repos/{owner}/{repo}/branch_protections/{name}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param name branch protection rule name
    */
  def deleteBranchProtection(owner: String, repo: String, name: String): IO[GiteaError, Unit]

  /** Updates evaluation priority order for branch protection rules.
    * `POST /repos/{owner}/{repo}/branch_protections/priority`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param body ordered priority mapping
    */
  def updateBranchProtectionPriorities(
      owner: String,
      repo: String,
      body: UpdateBranchProtectionPriorities
  ): IO[GiteaError, Unit]

  /** Requests transfer of repository ownership to `body.newOwner`. `POST /repos/{owner}/{repo}/transfer`.
    *
    * @param owner current owner of the repository
    * @param repo name of the repository
    * @param body target owner and optional team IDs
    */
  def transfer(owner: String, repo: String, body: TransferRepoOption): IO[GiteaError, Repository]

  /** Accepts a pending repository ownership transfer. `POST /repos/{owner}/{repo}/transfer/accept`.
    *
    * @param owner current owner of the repository
    * @param repo name of the repository
    */
  def acceptTransfer(owner: String, repo: String): IO[GiteaError, Repository]

  /** Rejects a pending repository ownership transfer. `POST /repos/{owner}/{repo}/transfer/reject`.
    *
    * @param owner current owner of the repository
    * @param repo name of the repository
    */
  def rejectTransfer(owner: String, repo: String): IO[GiteaError, Repository]

  /** Checks whether `assignee` can be assigned to issues in the repository.
    * `GET /repos/{owner}/{repo}/assignees/{assignee}`.
    *
    * Answers through the status code: `true` on 204, `false` on 404. Gitea
    * also returns 404 for a missing or invisible repository, so `false` may
    * mean that instead. Any other status fails with the mapped
    * `GiteaError`. Callers who must tell these cases apart should check that
    * the repository exists first.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param assignee username to check
    */
  def isAssignee(owner: String, repo: String, assignee: String): IO[GiteaError, Boolean]

  /** Fetches repository metadata. `GET /repos/{owner}/{repo}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def get(owner: String, repo: String): IO[GiteaError, Repository]

  /** Fetches a single commit by SHA. `GET /repos/{owner}/{repo}/git/commits/{sha}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param sha commit SHA
    * @param params optional flags controlling diff stats, signature verification, and changed files
    */
  def commit(
      owner: String,
      repo: String,
      sha: String,
      params: SingleCommitParams = SingleCommitParams.default
  ): IO[GiteaError, Commit]

  /** Downloads a commit diff or patch as a `text/plain` `String`.
    * `GET /repos/{owner}/{repo}/git/commits/{sha}.{diffType}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param sha commit SHA
    * @param diffType selects `.diff` or `.patch` output
    */
  def commitDiffOrPatch(owner: String, repo: String, sha: String, diffType: CommitDiffType): IO[GiteaError, String]

  /** Fetches Git notes for commit `sha`. `GET /repos/{owner}/{repo}/git/notes/{sha}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param sha commit SHA
    * @param params optional verification and file-list flags
    */
  def commitNote(
      owner: String,
      repo: String,
      sha: String,
      params: CommitNoteParams = CommitNoteParams.default
  ): IO[GiteaError, Note]

  /** Fetches a Git tree by commit or tree `sha` (`GET /repos/{owner}/{repo}/git/trees/{sha}`).
    *
    * Issues one request and returns a single-page [[GitTreeResponse]]; it does not follow further pages.
    * `GitTreeParams` sends `per_page` (not `limit`) via `perPage`, and `GitTreeResponse.truncated` indicates whether
    * more entries remain after this page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param sha commit or tree SHA
    * @param params optional recursive flag and single-page cursor (`page`, `perPage`)
    */
  def gitTree(
      owner: String,
      repo: String,
      sha: String,
      params: GitTreeParams = GitTreeParams.default
  ): IO[GiteaError, GitTreeResponse]

  /** Fetches a Git blob by SHA. `GET /repos/{owner}/{repo}/git/blobs/{sha}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param sha blob SHA
    */
  def gitBlob(owner: String, repo: String, sha: String): IO[GiteaError, GitBlobResponse]

  /** Fetches an annotated Git tag object by object SHA. `GET /repos/{owner}/{repo}/git/tags/{sha}`.
    *
    * For lightweight or named tags, use [[tag]].
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param sha Git tag object SHA (not a tag name)
    */
  def annotatedTag(owner: String, repo: String, sha: String): IO[GiteaError, AnnotatedTag]

  /** Lists every Git reference in the repository. `GET /repos/{owner}/{repo}/git/refs`.
    *
    * Issues one request and returns a `Chunk` of references (the endpoint is not paginated).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def gitRefs(owner: String, repo: String): IO[GiteaError, Chunk[Reference]]

  /** Lists Git references matching the prefix `ref` (for example `"heads/main"` or `"tags"`).
    * `GET /repos/{owner}/{repo}/git/refs/{ref}`.
    *
    * Issues one request and returns a `Chunk` of matching references (the endpoint is not paginated).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param ref reference prefix or path under `refs/`
    */
  def gitRefs(owner: String, repo: String, ref: String): IO[GiteaError, Chunk[Reference]]

  /** Lists the entries at the repository root using default parameters (`ContentsParams.default`).
    * `GET /repos/{owner}/{repo}/contents`.
    *
    * Issues one request and returns a `Chunk` of entries (the endpoint is not paginated).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def contents(owner: String, repo: String): IO[GiteaError, Chunk[ContentsResponse]] =
    contents(owner, repo, ContentsParams.default)

  /** Lists the entries at the repository root. `GET /repos/{owner}/{repo}/contents`.
    *
    * Issues one request and returns a `Chunk` of entries (the endpoint is not paginated).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param params optional Git `ref` (branch, tag, or commit SHA)
    */
  def contents(
      owner: String,
      repo: String,
      params: ContentsParams
  ): IO[GiteaError, Chunk[ContentsResponse]]

  /** Reads metadata and content for a single file or directory at `filepath` using default parameters
    * (`ContentsParams.default`). `GET /repos/{owner}/{repo}/contents/{filepath}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param filepath repository-relative path to the file or directory
    */
  def contents(owner: String, repo: String, filepath: String): IO[GiteaError, ContentsResponse] =
    contents(owner, repo, filepath, ContentsParams.default)

  /** Reads metadata and content for a single file or directory at `filepath`.
    * `GET /repos/{owner}/{repo}/contents/{filepath}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param filepath repository-relative path to the file or directory
    * @param params optional Git `ref` (branch, tag, or commit SHA)
    */
  def contents(
      owner: String,
      repo: String,
      filepath: String,
      params: ContentsParams
  ): IO[GiteaError, ContentsResponse]

  /** Downloads a raw repository file, buffering the entire body in memory. `GET /repos/{owner}/{repo}/raw/{filepath}`.
    *
    * When [[io.worxbend.gitea4s.GiteaConfig.otp]] is set, redirects are not followed and a 3xx
    * fails with [[GiteaError.ServerError]]. For large files, prefer `GiteaDownloads.rawFile` in `backend-zio`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param filepath repository-relative path to the file
    * @param params optional Git `ref` (branch, tag, or commit SHA)
    */
  def rawFile(
      owner: String,
      repo: String,
      filepath: String,
      params: ContentsParams = ContentsParams.default
  ): IO[GiteaError, Chunk[Byte]]

  /** Downloads a repository media/LFS file, buffering the entire body in memory.
    * `GET /repos/{owner}/{repo}/media/{filepath}`.
    *
    * When [[io.worxbend.gitea4s.GiteaConfig.otp]] is set, redirects are not followed and a 3xx
    * fails with [[GiteaError.ServerError]]. For large files, prefer `GiteaDownloads.mediaFile` in `backend-zio`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param filepath repository-relative path to the media/LFS file
    * @param params optional Git `ref` (branch, tag, or commit SHA)
    */
  def mediaFile(
      owner: String,
      repo: String,
      filepath: String,
      params: ContentsParams = ContentsParams.default
  ): IO[GiteaError, Chunk[Byte]]

  /** Downloads a repository archive, buffering the entire body in memory.
    * `GET /repos/{owner}/{repo}/archive/{archive}`.
    *
    * `archive` must include the archive extension (for example `"main.tar.gz"` or `"v1.0.zip"`),
    * not a bare ref. When [[io.worxbend.gitea4s.GiteaConfig.otp]] is set, redirects are not
    * followed and a 3xx fails with [[GiteaError.ServerError]]. For large archives, prefer
    * `GiteaDownloads.archive` in `backend-zio`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param archive ref plus archive extension (for example `"main.tar.gz"` or `"v1.0.zip"`)
    * @param params optional subpath filter (`path`) within the archive
    */
  def archive(
      owner: String,
      repo: String,
      archive: String,
      params: ArchiveParams = ArchiveParams.default
  ): IO[GiteaError, Chunk[Byte]]

  /** Lists users who can be assigned to issues in the repository. `GET /repos/{owner}/{repo}/assignees`.
    *
    * Issues one request and returns a `Chunk` of users (the endpoint is not paginated).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def assignees(owner: String, repo: String): IO[GiteaError, Chunk[User]]

  /** Lists users who can be requested to review pull requests in the repository. `GET /repos/{owner}/{repo}/reviewers`.
    *
    * Issues one request and returns a `Chunk` of users (the endpoint is not paginated).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def reviewers(owner: String, repo: String): IO[GiteaError, Chunk[User]]

  /** Streams users who have starred the repository. `GET /repos/{owner}/{repo}/stargazers`.
    *
    * Pages lazily from page 1 using `GiteaConfig.pageSize` as `limit`, stopping on an empty page or when the server
    * reports no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def stargazers(owner: String, repo: String): ZStream[Any, GiteaError, User]

  /** Streams users watching (subscribed to) the repository. `GET /repos/{owner}/{repo}/subscribers`.
    *
    * Pages lazily from page 1 using `GiteaConfig.pageSize` as `limit`, stopping on an empty page or when the server
    * reports no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def watchers(owner: String, repo: String): ZStream[Any, GiteaError, User]

  /** Streams collaborators on the repository. `GET /repos/{owner}/{repo}/collaborators`.
    *
    * Pages lazily from page 1 using `GiteaConfig.pageSize` as `limit`, stopping on an empty page or when the server
    * reports no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def collaborators(owner: String, repo: String): ZStream[Any, GiteaError, User]

  /** Checks whether `collaborator` is a collaborator on the repository.
    * `GET /repos/{owner}/{repo}/collaborators/{collaborator}`.
    *
    * Answers through the status code: `true` on 204, `false` on 404. Gitea
    * also returns 404 for a missing or invisible repository, so `false` may
    * mean that instead. Any other status fails with the mapped
    * `GiteaError`. Callers who must tell these cases apart should check that
    * the repository exists first.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param collaborator username to check
    */
  def isCollaborator(owner: String, repo: String, collaborator: String): IO[GiteaError, Boolean]

  /** Fetches the permission level of `collaborator` on the repository.
    * `GET /repos/{owner}/{repo}/collaborators/{collaborator}/permission`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param collaborator username to inspect
    */
  def collaboratorPermission(
      owner: String,
      repo: String,
      collaborator: String
  ): IO[GiteaError, RepoCollaboratorPermission]

  /** Streams teams assigned to the repository (`GET /repos/{owner}/{repo}/teams`).
    *
    * Pages lazily from page 1 using `GiteaConfig.pageSize` as `limit`, stopping on an empty page or when the server
    * reports no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def teams(owner: String, repo: String): ZStream[Any, GiteaError, Team]

  /** Checks and fetches a team assigned to the repository. `GET /repos/{owner}/{repo}/teams/{team}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param team team name
    */
  def team(owner: String, repo: String, team: String): IO[GiteaError, Team]

  /** Lists repositories owned by the user `owner` via `GET /users/{username}/repos`.
    *
    * Pages lazily starting at `params.page` (page 1 when absent), stopping on an empty page or when the server reports
    * no next page. For organization repositories, use [[OrgsApi.repos]] (`GET /orgs/{org}/repos`).
    *
    * @param owner username of the repository owner (`username` in the path)
    * @param params optional paging parameters
    */
  def list(owner: String, params: RepoListParams = RepoListParams.default): ZStream[Any, GiteaError, Repository]

  /** Checks whether pinning new issues is allowed in the repository. `GET /repos/{owner}/{repo}/new_pin_allowed`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def newIssuePinsAllowed(owner: String, repo: String): IO[GiteaError, NewIssuePinsAllowed]

  /** Every topic on the repository. `GET /repos/{owner}/{repo}/topics`.
    *
    * The endpoint is paginated and this crawls it to exhaustion rather than
    * returning a stream, because Gitea caps a repository at 25 topics — below
    * the default page size, so in practice this is a single request. The other
    * paginated reads on this trait return a `ZStream` precisely because their
    * collections have no such bound.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def topics(owner: String, repo: String): IO[GiteaError, Chunk[String]]

  /** Streams branches in the repository. `GET /repos/{owner}/{repo}/branches`.
    *
    * Pages lazily from page 1 using `GiteaConfig.pageSize` as `limit`, stopping on an empty page or when the server
    * reports no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def branches(owner: String, repo: String): ZStream[Any, GiteaError, Branch]

  /** Streams branches in the repository filtered by name. `GET /repos/{owner}/{repo}/branches`.
    *
    * Pages lazily from page 1 using `GiteaConfig.pageSize` as `limit`, stopping on an empty page or when the server
    * reports no next page. The built-in client sends `q` to Gitea; other implementations retain a working default without
    * implementing the new method.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param query substring filter for branch names
    */
  def branches(owner: String, repo: String, query: String): ZStream[Any, GiteaError, Branch] =
    branches(owner, repo).filter(_.name.exists(_.contains(query)))

  /** Streams tags in the repository. `GET /repos/{owner}/{repo}/tags`.
    *
    * Pages lazily from page 1 using `GiteaConfig.pageSize` as `limit`, stopping on an empty page or when the server
    * reports no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def tags(owner: String, repo: String): ZStream[Any, GiteaError, Tag]

  /** Fetches language byte-count statistics for the repository. `GET /repos/{owner}/{repo}/languages`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def languages(owner: String, repo: String): IO[GiteaError, LanguageStatistics]

  /** Downloads the repository's GPG armored public signing key as a `text/plain` `String`
    * (`GET /repos/{owner}/{repo}/signing-key.gpg`).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def gpgSigningKey(owner: String, repo: String): IO[GiteaError, String]

  /** Fetches tag metadata by tag name. `GET /repos/{owner}/{repo}/tags/{tag}`.
    *
    * For annotated tag object metadata by SHA, use [[annotatedTag]].
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param tag tag name
    */
  def tag(owner: String, repo: String, tag: String): IO[GiteaError, Tag]

  /** Lists tag protection rules for the repository. `GET /repos/{owner}/{repo}/tag_protections`.
    *
    * Issues one request and returns a `Chunk` of tag protections (the endpoint is not paginated).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def tagProtections(owner: String, repo: String): IO[GiteaError, Chunk[TagProtection]]

  /** Fetches a tag protection rule by ID. `GET /repos/{owner}/{repo}/tag_protections/{id}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param id numeric tag protection rule ID
    */
  def tagProtection(owner: String, repo: String, id: Long): IO[GiteaError, TagProtection]

  /** Lists branch protection rules for the repository. `GET /repos/{owner}/{repo}/branch_protections`.
    *
    * Issues one request and returns a `Chunk` of branch protections (the endpoint is not paginated).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def branchProtections(owner: String, repo: String): IO[GiteaError, Chunk[BranchProtection]]

  /** Fetches a branch protection rule by name. `GET /repos/{owner}/{repo}/branch_protections/{name}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param name branch protection rule name
    */
  def branchProtection(owner: String, repo: String, name: String): IO[GiteaError, BranchProtection]

  /** Fetches the combined commit status for `ref`. `GET /repos/{owner}/{repo}/commits/{ref}/status`.
    *
    * Issues one request returning a single [[CombinedStatus]] despite `params` (`CombinedStatusParams`) accepting
    * `page` and `limit`; it does not follow further pages (see [[statusesByRef]] for a paginated `ZStream`).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param ref Git ref (branch name, tag name, or commit SHA)
    * @param params optional single-page `page` and `limit` selectors
    */
  def combinedStatusByRef(
      owner: String,
      repo: String,
      ref: String,
      params: CombinedStatusParams = CombinedStatusParams.default
  ): IO[GiteaError, CombinedStatus]

  /** Streams commit statuses for `ref`. `GET /repos/{owner}/{repo}/commits/{ref}/statuses`.
    *
    * Pages lazily starting at `params.page` (page 1 when absent), stopping on an empty page or when the server reports
    * no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param ref Git ref (branch name, tag name, or commit SHA)
    * @param params optional sort, state, and page filters
    */
  def statusesByRef(
      owner: String,
      repo: String,
      ref: String,
      params: CommitStatusListParams = CommitStatusListParams.default
  ): ZStream[Any, GiteaError, CommitStatus]

  /** Streams commit statuses for commit `sha`. `GET /repos/{owner}/{repo}/statuses/{sha}`.
    *
    * Pages lazily starting at `params.page` (page 1 when absent), stopping on an empty page or when the server reports
    * no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param sha commit SHA
    * @param params optional sort, state, and page filters
    */
  def statuses(
      owner: String,
      repo: String,
      sha: String,
      params: CommitStatusListParams = CommitStatusListParams.default
  ): ZStream[Any, GiteaError, CommitStatus]

  /** Creates a commit status for commit `sha`. `POST /repos/{owner}/{repo}/statuses/{sha}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param sha commit SHA
    * @param body status state, context, target URL, and description
    */
  def createStatus(
      owner: String,
      repo: String,
      sha: String,
      body: CreateStatusOption
  ): IO[GiteaError, CommitStatus]
