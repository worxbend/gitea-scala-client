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
  */
trait ReposApi extends ReposOperations:
  def createForCurrentUser(body: CreateRepoOption): IO[GiteaError, Repository]
  def edit(owner: String, repo: String, body: EditRepoOption): IO[GiteaError, Repository]
  /** Permanently deletes the named repository. */
  def delete(owner: String, repo: String): IO[GiteaError, Unit]
  def fork(owner: String, repo: String, body: CreateForkOption): IO[GiteaError, Repository]
  def createBranch(owner: String, repo: String, body: CreateBranchRepoOption): IO[GiteaError, Branch]
  def deleteBranch(owner: String, repo: String, branch: String): IO[GiteaError, Unit]
  def getBranch(owner: String, repo: String, branch: String): IO[GiteaError, Branch]
  def updateBranch(owner: String, repo: String, branch: String, body: UpdateBranchRepoOption): IO[GiteaError, Unit]
  def renameBranch(owner: String, repo: String, branch: String, body: RenameBranchRepoOption): IO[GiteaError, Unit]
  def gitHooks(owner: String, repo: String): IO[GiteaError, Chunk[GitHook]]
  def gitHook(owner: String, repo: String, id: String): IO[GiteaError, GitHook]
  def editGitHook(owner: String, repo: String, id: String, body: EditGitHookOption): IO[GiteaError, GitHook]
  def deleteGitHook(owner: String, repo: String, id: String): IO[GiteaError, Unit]
  def createTagProtection(owner: String, repo: String, body: CreateTagProtectionOption): IO[GiteaError, TagProtection]
  def editTagProtection(
      owner: String,
      repo: String,
      id: Long,
      body: EditTagProtectionOption
  ): IO[GiteaError, TagProtection]
  def deleteTagProtection(owner: String, repo: String, id: Long): IO[GiteaError, Unit]
  def createBranchProtection(
      owner: String,
      repo: String,
      body: CreateBranchProtectionOption
  ): IO[GiteaError, BranchProtection]
  def editBranchProtection(
      owner: String,
      repo: String,
      name: String,
      body: EditBranchProtectionOption
  ): IO[GiteaError, BranchProtection]
  def deleteBranchProtection(owner: String, repo: String, name: String): IO[GiteaError, Unit]
  def updateBranchProtectionPriorities(
      owner: String,
      repo: String,
      body: UpdateBranchProtectionPriorities
  ): IO[GiteaError, Unit]
  /** Requests transfer of repository ownership to `body.newOwner`. */
  def transfer(owner: String, repo: String, body: TransferRepoOption): IO[GiteaError, Repository]
  def acceptTransfer(owner: String, repo: String): IO[GiteaError, Repository]
  def rejectTransfer(owner: String, repo: String): IO[GiteaError, Repository]
  /** Answers through the status code: `true` on 204, `false` on 404. Gitea
    * also returns 404 for a missing or invisible repository, so `false` may
    * mean that instead. Any other status fails with the mapped
    * `GiteaError`. Callers who must tell these cases apart should check that
    * the repository exists first.
    */
  def isAssignee(owner: String, repo: String, assignee: String): IO[GiteaError, Boolean]

  def get(owner: String, repo: String): IO[GiteaError, Repository]

  def commit(
      owner: String,
      repo: String,
      sha: String,
      params: SingleCommitParams = SingleCommitParams.default
  ): IO[GiteaError, Commit]

  def commitDiffOrPatch(owner: String, repo: String, sha: String, diffType: CommitDiffType): IO[GiteaError, String]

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
    */
  def gitTree(
      owner: String,
      repo: String,
      sha: String,
      params: GitTreeParams = GitTreeParams.default
  ): IO[GiteaError, GitTreeResponse]

  def gitBlob(owner: String, repo: String, sha: String): IO[GiteaError, GitBlobResponse]

  def annotatedTag(owner: String, repo: String, sha: String): IO[GiteaError, AnnotatedTag]

  /** Lists every Git reference in the repository. */
  def gitRefs(owner: String, repo: String): IO[GiteaError, Chunk[Reference]]

  /** Lists Git references matching the prefix `ref` (for example `"heads/main"` or `"tags"`). */
  def gitRefs(owner: String, repo: String, ref: String): IO[GiteaError, Chunk[Reference]]

  /** Lists the entries at the repository root using default parameters (`ContentsParams.default`). */
  def contents(owner: String, repo: String): IO[GiteaError, Chunk[ContentsResponse]] =
    contents(owner, repo, ContentsParams.default)

  /** Lists the entries at the repository root. */
  def contents(
      owner: String,
      repo: String,
      params: ContentsParams
  ): IO[GiteaError, Chunk[ContentsResponse]]

  /** Reads metadata and content for a single file or directory at `filepath` using default parameters
    * (`ContentsParams.default`).
    */
  def contents(owner: String, repo: String, filepath: String): IO[GiteaError, ContentsResponse] =
    contents(owner, repo, filepath, ContentsParams.default)

  /** Reads metadata and content for a single file or directory at `filepath`. */
  def contents(
      owner: String,
      repo: String,
      filepath: String,
      params: ContentsParams
  ): IO[GiteaError, ContentsResponse]

  /** Downloads a raw repository file, buffering the entire body in memory.
    *
    * When [[io.worxbend.gitea4s.GiteaConfig.otp]] is set, redirects are not followed and a 3xx
    * fails with [[GiteaError.ServerError]]. For large files, prefer `GiteaDownloads.rawFile` in `backend-zio`.
    */
  def rawFile(
      owner: String,
      repo: String,
      filepath: String,
      params: ContentsParams = ContentsParams.default
  ): IO[GiteaError, Chunk[Byte]]

  /** Downloads a repository media/LFS file, buffering the entire body in memory.
    *
    * When [[io.worxbend.gitea4s.GiteaConfig.otp]] is set, redirects are not followed and a 3xx
    * fails with [[GiteaError.ServerError]]. For large files, prefer `GiteaDownloads.mediaFile` in `backend-zio`.
    */
  def mediaFile(
      owner: String,
      repo: String,
      filepath: String,
      params: ContentsParams = ContentsParams.default
  ): IO[GiteaError, Chunk[Byte]]

  /** Downloads a repository archive, buffering the entire body in memory.
    *
    * `archive` must include the archive extension (for example `"main.tar.gz"` or `"v1.0.zip"`),
    * not a bare ref. When [[io.worxbend.gitea4s.GiteaConfig.otp]] is set, redirects are not
    * followed and a 3xx fails with [[GiteaError.ServerError]]. For large archives, prefer
    * `GiteaDownloads.archive` in `backend-zio`.
    */
  def archive(
      owner: String,
      repo: String,
      archive: String,
      params: ArchiveParams = ArchiveParams.default
  ): IO[GiteaError, Chunk[Byte]]

  def assignees(owner: String, repo: String): IO[GiteaError, Chunk[User]]

  def reviewers(owner: String, repo: String): IO[GiteaError, Chunk[User]]

  def stargazers(owner: String, repo: String): ZStream[Any, GiteaError, User]

  def watchers(owner: String, repo: String): ZStream[Any, GiteaError, User]

  def collaborators(owner: String, repo: String): ZStream[Any, GiteaError, User]

  /** Answers through the status code: `true` on 204, `false` on 404. Gitea
    * also returns 404 for a missing or invisible repository, so `false` may
    * mean that instead. Any other status fails with the mapped
    * `GiteaError`. Callers who must tell these cases apart should check that
    * the repository exists first.
    */
  def isCollaborator(owner: String, repo: String, collaborator: String): IO[GiteaError, Boolean]

  def collaboratorPermission(
      owner: String,
      repo: String,
      collaborator: String
  ): IO[GiteaError, RepoCollaboratorPermission]

  /** Streams teams assigned to the repository (`GET /repos/{owner}/{repo}/teams`).
    *
    * Pages lazily from page 1 using `GiteaConfig.pageSize` as `limit`, stopping on an empty page or when the server
    * reports no next page.
    */
  def teams(owner: String, repo: String): ZStream[Any, GiteaError, Team]

  def team(owner: String, repo: String, team: String): IO[GiteaError, Team]

  /** Lists repositories owned by the user `owner` via `GET /users/{username}/repos`.
    *
    * For organization repositories, use [[OrgsApi.repos]] (`GET /orgs/{org}/repos`).
    */
  def list(owner: String, params: RepoListParams = RepoListParams.default): ZStream[Any, GiteaError, Repository]

  def newIssuePinsAllowed(owner: String, repo: String): IO[GiteaError, NewIssuePinsAllowed]

  /** Every topic on the repository.
    *
    * The endpoint is paginated and this crawls it to exhaustion rather than
    * returning a stream, because Gitea caps a repository at 25 topics — below
    * the default page size, so in practice this is a single request. The other
    * paginated reads on this trait return a `ZStream` precisely because their
    * collections have no such bound.
    */
  def topics(owner: String, repo: String): IO[GiteaError, Chunk[String]]

  def branches(owner: String, repo: String): ZStream[Any, GiteaError, Branch]

  /** Filters branches by name. The built-in client sends `q` to Gitea; other
    * implementations retain a working default without implementing the new method.
    */
  def branches(owner: String, repo: String, query: String): ZStream[Any, GiteaError, Branch] =
    branches(owner, repo).filter(_.name.exists(_.contains(query)))

  def tags(owner: String, repo: String): ZStream[Any, GiteaError, Tag]

  def languages(owner: String, repo: String): IO[GiteaError, LanguageStatistics]

  /** Downloads the repository's GPG armored public signing key as a `text/plain` `String`
    * (`GET /repos/{owner}/{repo}/signing-key.gpg`).
    */
  def gpgSigningKey(owner: String, repo: String): IO[GiteaError, String]

  def tag(owner: String, repo: String, tag: String): IO[GiteaError, Tag]

  def tagProtections(owner: String, repo: String): IO[GiteaError, Chunk[TagProtection]]

  def tagProtection(owner: String, repo: String, id: Long): IO[GiteaError, TagProtection]

  def branchProtections(owner: String, repo: String): IO[GiteaError, Chunk[BranchProtection]]

  def branchProtection(owner: String, repo: String, name: String): IO[GiteaError, BranchProtection]

  /** Fetches the combined commit status for `ref`.
    *
    * Issues one request returning a single [[CombinedStatus]] despite `params` (`CombinedStatusParams`) accepting
    * `page` and `limit`; it does not follow further pages (see [[statusesByRef]] for a paginated `ZStream`).
    */
  def combinedStatusByRef(
      owner: String,
      repo: String,
      ref: String,
      params: CombinedStatusParams = CombinedStatusParams.default
  ): IO[GiteaError, CombinedStatus]

  def statusesByRef(
      owner: String,
      repo: String,
      ref: String,
      params: CommitStatusListParams = CommitStatusListParams.default
  ): ZStream[Any, GiteaError, CommitStatus]

  def statuses(
      owner: String,
      repo: String,
      sha: String,
      params: CommitStatusListParams = CommitStatusListParams.default
  ): ZStream[Any, GiteaError, CommitStatus]

  def createStatus(
      owner: String,
      repo: String,
      sha: String,
      body: CreateStatusOption
  ): IO[GiteaError, CommitStatus]
