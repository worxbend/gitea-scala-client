package io.worxbend.gitea4s.api.generated

import java.time.Instant

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

/** Generated Gitea Repos operations, also reached through `client.repos`, whose `ReposApi` extends this trait.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a non-success status, on a
  * transport failure or timeout, and on a body that does not decode. A GET or HEAD that fails with a retryable error is
  * retried up to `GiteaConfig.maxRetries` times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set:
  * a transient transport failure, a 429, or a 500/502/503/504. Other methods are sent once. An idempotent write opts in
  * by taking its request from `GeneratedReposRequests`, calling `copy(retryable = true)` and running it with
  * [[io.worxbend.gitea4s.http.GiteaRequestRunner]]: `GiteaRequestRunner.fromConfig(config, backend).send(...)`.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a `GiteaError`.
  *
  * Methods returning `Chunk` issue one request and return that single response; they do not follow further pages, even
  * when they take `page` and `limit`.
  *
  * Implement this trait for test doubles only; see the implementation policy in [[io.worxbend.gitea4s.GiteaClient]].
  */
trait ReposOperations:
  /** Migrate a remote git repository. `POST /repos/migrate`. */
  def repoMigrate(body: contract.MigrateRepoOptions): IO[GiteaError, contract.Repository]

  /** Search for repositories. `GET /repos/search`.
    *
    * @param q keyword
    * @param topic Limit search to repositories with keyword as topic
    * @param includeDesc include search of keyword within repository description
    * @param uid search only for repos that the user with the given id owns or contributes to
    * @param priorityOwnerId repo owner to prioritize in the results
    * @param teamId search only for repos that belong to the given team id
    * @param starredBy search only for repos that the user with the given id has starred
    * @param private include private repositories this user has access to (defaults to true)
    * @param isPrivate show only pubic, private or all repositories (defaults to all)
    * @param template include template repositories this user has access to (defaults to true)
    * @param archived show only archived, non-archived or all repositories (defaults to all)
    * @param mode type of repository to search for. Supported values are "fork", "source", "mirror" and "collaborative"
    * @param exclusive if `uid` is given, search only for repos that the user owns
    * @param sort sort repos by attribute. Supported values are "alpha", "created", "updated", "size", "git_size",
    *   "lfs_size", "stars", "forks" and "id". Default is "alpha"
    * @param order sort order, either "asc" (ascending) or "desc" (descending). Default is "asc", ignored if "sort" is
    *   not specified.
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def repoSearch(
      q: Option[String] = None,
      topic: Option[Boolean] = None,
      includeDesc: Option[Boolean] = None,
      uid: Option[Long] = None,
      priorityOwnerId: Option[Long] = None,
      teamId: Option[Long] = None,
      starredBy: Option[Long] = None,
      `private`: Option[Boolean] = None,
      isPrivate: Option[Boolean] = None,
      template: Option[Boolean] = None,
      archived: Option[Boolean] = None,
      mode: Option[String] = None,
      exclusive: Option[Boolean] = None,
      sort: Option[String] = None,
      order: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, contract.SearchResults]

  /** List a repository's activity feeds. `GET /repos/{owner}/{repo}/activities/feeds`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param date the date of the activities to be found
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def repoListActivityFeeds(
      owner: String,
      repo: String,
      date: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Activity]]

  /** Update avatar. `POST /repos/{owner}/{repo}/avatar`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def repoUpdateAvatar(owner: String, repo: String, body: contract.UpdateRepoAvatarOption): IO[GiteaError, Unit]

  /** Delete avatar. `DELETE /repos/{owner}/{repo}/avatar`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def repoDeleteAvatar(owner: String, repo: String): IO[GiteaError, Unit]

  /** Add or Update a collaborator to a repository. `PUT /repos/{owner}/{repo}/collaborators/{collaborator}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param collaborator username of the user to add or update as a collaborator
    */
  def repoAddCollaborator(
      owner: String,
      repo: String,
      collaborator: String,
      body: contract.AddCollaboratorOption
  ): IO[GiteaError, Unit]

  /** Delete a collaborator from a repository. `DELETE /repos/{owner}/{repo}/collaborators/{collaborator}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param collaborator username of the collaborator to delete
    */
  def repoDeleteCollaborator(owner: String, repo: String, collaborator: String): IO[GiteaError, Unit]

  /** Get a list of all commits from a repository. `GET /repos/{owner}/{repo}/commits`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param sha SHA or branch to start listing commits from (usually 'master')
    * @param path filepath of a file/dir
    * @param since Only commits after this date will be returned (ISO 8601 format)
    * @param until Only commits before this date will be returned (ISO 8601 format)
    * @param stat include diff stats for every commit (disable for speedup, default 'true')
    * @param verification include verification for every commit (disable for speedup, default 'true')
    * @param files include a list of affected files for every commit (disable for speedup, default 'true')
    * @param page page number of results to return (1-based)
    * @param limit page size of results (ignored if used with 'path')
    * @param not commits that match the given specifier will not be listed.
    */
  def repoGetAllCommits(
      owner: String,
      repo: String,
      sha: Option[String] = None,
      path: Option[String] = None,
      since: Option[Instant] = None,
      until: Option[Instant] = None,
      stat: Option[Boolean] = None,
      verification: Option[Boolean] = None,
      files: Option[Boolean] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None,
      not: Option[String] = None
  ): IO[GiteaError, Chunk[contract.Commit]]

  /** Get commit comparison information. `GET /repos/{owner}/{repo}/compare/{basehead}`. Returns `Left`
    * (`contract.Compare`) when `output` is `None`, or `Right` (raw diff/patch) when set.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param basehead compare two refs as `base...head` (or `base..head`); refs may be branches, tags, full or short
    *   SHAs (including branch names that contain slashes), optionally with a `^` or `~N` revision suffix.
    * @param output return the raw comparison as `diff` or `patch` instead of JSON. Allowed values: `diff`, `patch`.
    */
  def repoCompareDiff(
      owner: String,
      repo: String,
      basehead: String,
      output: Option[contract.CompareOutput] = None
  ): IO[GiteaError, Either[contract.Compare, String]]

  /** Modify multiple files in a repository. `POST /repos/{owner}/{repo}/contents`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def repoChangeFiles(
      owner: String,
      repo: String,
      body: contract.ChangeFilesOptions
  ): IO[GiteaError, contract.FilesResponse]

  /** The extended "contents" API, to get file metadata and/or content, or list a directory. `GET
    * /repos/{owner}/{repo}/contents-ext/{filepath}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param filepath path of the dir, file, symlink or submodule in the repo. Swagger requires path parameter to be
    *   "required", you can leave it empty or pass a single dot (".") to get the root directory.
    * @param ref the name of the commit/branch/tag, default to the repository’s default branch.
    * @param includes By default this API's response only contains file's metadata. Use comma-separated "includes"
    *   options to retrieve more fields. Option "file_content" will try to retrieve the file content, "lfs_metadata"
    *   will try to retrieve LFS metadata, "commit_metadata" will try to retrieve commit metadata, and "commit_message"
    *   will try to retrieve commit message.
    */
  def repoGetContentsExt(
      owner: String,
      repo: String,
      filepath: String,
      ref: Option[String] = None,
      includes: Option[String] = None
  ): IO[GiteaError, contract.ContentsExtResponse]

  /** Update a file in a repository if SHA is set, or create the file if SHA is not set. `PUT
    * /repos/{owner}/{repo}/contents/{filepath}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param filepath path of the file to update
    */
  def repoUpdateFile(
      owner: String,
      repo: String,
      filepath: String,
      body: contract.UpdateFileOptions
  ): IO[GiteaError, contract.FileResponse]

  /** Create a file in a repository. `POST /repos/{owner}/{repo}/contents/{filepath}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param filepath path of the file to create
    */
  def repoCreateFile(
      owner: String,
      repo: String,
      filepath: String,
      body: contract.CreateFileOptions
  ): IO[GiteaError, contract.FileResponse]

  /** Delete a file in a repository. `DELETE /repos/{owner}/{repo}/contents/{filepath}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param filepath path of the file to delete
    */
  def repoDeleteFile(
      owner: String,
      repo: String,
      filepath: String,
      body: contract.DeleteFileOptions
  ): IO[GiteaError, contract.FileDeleteResponse]

  /** Apply diff patch to repository. `POST /repos/{owner}/{repo}/diffpatch`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def repoApplyDiffPatch(
      owner: String,
      repo: String,
      body: contract.ApplyDiffPatchFileOptions
  ): IO[GiteaError, contract.FileResponse]

  /** Get the EditorConfig definitions of a file in a repository. `GET /repos/{owner}/{repo}/editorconfig/{filepath}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param filepath filepath of file to get
    * @param ref The name of the commit/branch/tag. Default to the repository’s default branch.
    */
  def repoGetEditorConfig(
      owner: String,
      repo: String,
      filepath: String,
      ref: Option[String] = None
  ): IO[GiteaError, String]

  /** Get the metadata and contents of requested files. `GET /repos/{owner}/{repo}/file-contents`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param ref The name of the commit/branch/tag. Default to the repository’s default branch.
    * @param body The JSON encoded body (see the POST request): {"files": ["filename1", "filename2"]}
    */
  def repoGetFileContents(
      owner: String,
      repo: String,
      ref: Option[String] = None,
      body: String
  ): IO[GiteaError, Chunk[contract.ContentsResponse]]

  /** Get the metadata and contents of requested files. `POST /repos/{owner}/{repo}/file-contents`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param ref The name of the commit/branch/tag. Default to the repository’s default branch.
    */
  def repoGetFileContentsPost(
      owner: String,
      repo: String,
      body: contract.GetFilesOptions,
      ref: Option[String] = None
  ): IO[GiteaError, Chunk[contract.ContentsResponse]]

  /** List a repository's forks. `GET /repos/{owner}/{repo}/forks`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def listForks(
      owner: String,
      repo: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Repository]]

  /** List the hooks in a repository. `GET /repos/{owner}/{repo}/hooks`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def repoListHooks(
      owner: String,
      repo: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Hook]]

  /** Create a hook. `POST /repos/{owner}/{repo}/hooks`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def repoCreateHook(owner: String, repo: String, body: contract.CreateHookOption): IO[GiteaError, contract.Hook]

  /** Get a hook. `GET /repos/{owner}/{repo}/hooks/{id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id id of the hook to get
    */
  def repoGetHook(owner: String, repo: String, id: Long): IO[GiteaError, contract.Hook]

  /** Delete a hook in a repository. `DELETE /repos/{owner}/{repo}/hooks/{id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id id of the hook to delete
    */
  def repoDeleteHook(owner: String, repo: String, id: Long): IO[GiteaError, Unit]

  /** Edit a hook in a repository. `PATCH /repos/{owner}/{repo}/hooks/{id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id index of the hook
    */
  def repoEditHook(owner: String, repo: String, id: Long, body: contract.EditHookOption): IO[GiteaError, contract.Hook]

  /** Test a push webhook. `POST /repos/{owner}/{repo}/hooks/{id}/tests`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id id of the hook to test
    * @param ref The name of the commit/branch/tag, indicates which commit will be loaded to the webhook payload.
    */
  def repoTestHook(owner: String, repo: String, id: Long, ref: Option[String] = None): IO[GiteaError, Unit]

  /** Returns the issue config for a repo. `GET /repos/{owner}/{repo}/issue_config`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def repoGetIssueConfig(owner: String, repo: String): IO[GiteaError, contract.IssueConfig]

  /** Returns the validation information for a issue config. `GET /repos/{owner}/{repo}/issue_config/validate`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def repoValidateIssueConfig(owner: String, repo: String): IO[GiteaError, contract.IssueConfigValidation]

  /** Get available issue templates for a repository. `GET /repos/{owner}/{repo}/issue_templates`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def repoGetIssueTemplates(owner: String, repo: String): IO[GiteaError, Chunk[contract.IssueTemplate]]

  /** List a repository's keys. `GET /repos/{owner}/{repo}/keys`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param keyId the key_id to search for
    * @param fingerprint fingerprint of the key
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def repoListKeys(
      owner: String,
      repo: String,
      keyId: Option[Int] = None,
      fingerprint: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.DeployKey]]

  /** Add a key to a repository. `POST /repos/{owner}/{repo}/keys`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def repoCreateKey(owner: String, repo: String, body: contract.CreateKeyOption): IO[GiteaError, contract.DeployKey]

  /** Get a repository's key by id. `GET /repos/{owner}/{repo}/keys/{id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id id of the key to get
    */
  def repoGetKey(owner: String, repo: String, id: Long): IO[GiteaError, contract.DeployKey]

  /** Delete a key from a repository. `DELETE /repos/{owner}/{repo}/keys/{id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id id of the key to delete
    */
  def repoDeleteKey(owner: String, repo: String, id: Long): IO[GiteaError, Unit]

  /** Get all of a repository's labels. `GET /repos/{owner}/{repo}/labels`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def issueListLabels(
      owner: String,
      repo: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Label]]

  /** Create a label. `POST /repos/{owner}/{repo}/labels`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def issueCreateLabel(owner: String, repo: String, body: contract.CreateLabelOption): IO[GiteaError, contract.Label]

  /** Get a single label. `GET /repos/{owner}/{repo}/labels/{id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id id of the label to get
    */
  def issueGetLabel(owner: String, repo: String, id: Long): IO[GiteaError, contract.Label]

  /** Delete a label. `DELETE /repos/{owner}/{repo}/labels/{id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id id of the label to delete
    */
  def issueDeleteLabel(owner: String, repo: String, id: Long): IO[GiteaError, Unit]

  /** Update a label. `PATCH /repos/{owner}/{repo}/labels/{id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id id of the label to edit
    */
  def issueEditLabel(
      owner: String,
      repo: String,
      id: Long,
      body: contract.EditLabelOption
  ): IO[GiteaError, contract.Label]

  /** Get repo licenses. `GET /repos/{owner}/{repo}/licenses`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def repoGetLicenses(owner: String, repo: String): IO[GiteaError, Chunk[String]]

  /** Merge a branch from upstream. `POST /repos/{owner}/{repo}/merge-upstream`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def repoMergeUpstream(
      owner: String,
      repo: String,
      body: contract.MergeUpstreamRequest
  ): IO[GiteaError, contract.MergeUpstreamResponse]

  /** Get all of a repository's opened milestones. `GET /repos/{owner}/{repo}/milestones`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param state Milestone state, Recognized values are open, closed and all. Defaults to "open"
    * @param name filter by milestone name
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def issueGetMilestonesList(
      owner: String,
      repo: String,
      state: Option[String] = None,
      name: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.Milestone]]

  /** Create a milestone. `POST /repos/{owner}/{repo}/milestones`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def issueCreateMilestone(
      owner: String,
      repo: String,
      body: contract.CreateMilestoneOption
  ): IO[GiteaError, contract.Milestone]

  /** Get a milestone. `GET /repos/{owner}/{repo}/milestones/{id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id the milestone to get, identified by ID and if not available by name
    */
  def issueGetMilestone(owner: String, repo: String, id: String): IO[GiteaError, contract.Milestone]

  /** Delete a milestone. `DELETE /repos/{owner}/{repo}/milestones/{id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id the milestone to delete, identified by ID and if not available by name
    */
  def issueDeleteMilestone(owner: String, repo: String, id: String): IO[GiteaError, Unit]

  /** Update a milestone. `PATCH /repos/{owner}/{repo}/milestones/{id}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param id the milestone to edit, identified by ID and if not available by name
    */
  def issueEditMilestone(
      owner: String,
      repo: String,
      id: String,
      body: contract.EditMilestoneOption
  ): IO[GiteaError, contract.Milestone]

  /** Sync a mirrored repository. `POST /repos/{owner}/{repo}/mirror-sync`.
    *
    * @param owner owner of the repo to sync
    * @param repo name of the repo to sync
    */
  def repoMirrorSync(owner: String, repo: String): IO[GiteaError, Unit]

  /** Get all push mirrors of the repository. `GET /repos/{owner}/{repo}/push_mirrors`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def repoListPushMirrors(
      owner: String,
      repo: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.PushMirror]]

  /** add a push mirror to the repository. `POST /repos/{owner}/{repo}/push_mirrors`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def repoAddPushMirror(
      owner: String,
      repo: String,
      body: contract.CreatePushMirrorOption
  ): IO[GiteaError, contract.PushMirror]

  /** Sync all push mirrored repository. `POST /repos/{owner}/{repo}/push_mirrors-sync`.
    *
    * @param owner owner of the repo to sync
    * @param repo name of the repo to sync
    */
  def repoPushMirrorSync(owner: String, repo: String): IO[GiteaError, Unit]

  /** Get push mirror of the repository by remoteName. `GET /repos/{owner}/{repo}/push_mirrors/{name}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param name remote name of push mirror
    */
  def repoGetPushMirrorByRemoteName(owner: String, repo: String, name: String): IO[GiteaError, contract.PushMirror]

  /** deletes a push mirror from a repository by remoteName. `DELETE /repos/{owner}/{repo}/push_mirrors/{name}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param name remote name of the pushMirror
    */
  def repoDeletePushMirror(owner: String, repo: String, name: String): IO[GiteaError, Unit]

  /** Get signing-key.pub for given repository. `GET /repos/{owner}/{repo}/signing-key.pub`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def repoSigningKeySSH(owner: String, repo: String): IO[GiteaError, String]

  /** Check if the current user is watching a repo. `GET /repos/{owner}/{repo}/subscription`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def userCurrentCheckSubscription(owner: String, repo: String): IO[GiteaError, contract.WatchInfo]

  /** Watch a repo. `PUT /repos/{owner}/{repo}/subscription`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def userCurrentPutSubscription(owner: String, repo: String): IO[GiteaError, contract.WatchInfo]

  /** Unwatch a repo. `DELETE /repos/{owner}/{repo}/subscription`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def userCurrentDeleteSubscription(owner: String, repo: String): IO[GiteaError, Unit]

  /** Create a new git tag in a repository. `POST /repos/{owner}/{repo}/tags`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def repoCreateTag(owner: String, repo: String, body: contract.CreateTagOption): IO[GiteaError, contract.Tag]

  /** Delete a repository's tag by name. `DELETE /repos/{owner}/{repo}/tags/{tag}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param tag name of tag to delete
    */
  def repoDeleteTag(owner: String, repo: String, tag: String): IO[GiteaError, Unit]

  /** Add a team to a repository. `PUT /repos/{owner}/{repo}/teams/{team}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param team team name
    */
  def repoAddTeam(owner: String, repo: String, team: String): IO[GiteaError, Unit]

  /** Delete a team from a repository. `DELETE /repos/{owner}/{repo}/teams/{team}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param team team name
    */
  def repoDeleteTeam(owner: String, repo: String, team: String): IO[GiteaError, Unit]

  /** List a repo's tracked times. `GET /repos/{owner}/{repo}/times`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param user optional filter by user (available for issue managers)
    * @param since Only show times updated after the given time. This is a timestamp in RFC 3339 format
    * @param before Only show times updated before the given time. This is a timestamp in RFC 3339 format
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def repoTrackedTimes(
      owner: String,
      repo: String,
      user: Option[String] = None,
      since: Option[Instant] = None,
      before: Option[Instant] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.TrackedTime]]

  /** List a user's tracked times in a repo. `GET /repos/{owner}/{repo}/times/{user}`. Deprecated in Gitea's API.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param user username of the user whose tracked times are to be listed
    */
  def userTrackedTimes(owner: String, repo: String, user: String): IO[GiteaError, Chunk[contract.TrackedTime]]

  /** Replace list of topics for a repository. `PUT /repos/{owner}/{repo}/topics`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def repoUpdateTopics(owner: String, repo: String, body: contract.RepoTopicOptions): IO[GiteaError, Unit]

  /** Add a topic to a repository. `PUT /repos/{owner}/{repo}/topics/{topic}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param topic name of the topic to add
    */
  def repoAddTopic(owner: String, repo: String, topic: String): IO[GiteaError, Unit]

  /** Delete a topic from a repository. `DELETE /repos/{owner}/{repo}/topics/{topic}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param topic name of the topic to delete
    */
  def repoDeleteTopic(owner: String, repo: String, topic: String): IO[GiteaError, Unit]

  /** Create a wiki page. `POST /repos/{owner}/{repo}/wiki/new`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    */
  def repoCreateWikiPage(
      owner: String,
      repo: String,
      body: contract.CreateWikiPageOptions
  ): IO[GiteaError, contract.WikiPage]

  /** Get a wiki page. `GET /repos/{owner}/{repo}/wiki/page/{pageName}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param pageName name of the page
    */
  def repoGetWikiPage(owner: String, repo: String, pageName: String): IO[GiteaError, contract.WikiPage]

  /** Delete a wiki page. `DELETE /repos/{owner}/{repo}/wiki/page/{pageName}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param pageName name of the page
    */
  def repoDeleteWikiPage(owner: String, repo: String, pageName: String): IO[GiteaError, Unit]

  /** Edit a wiki page. `PATCH /repos/{owner}/{repo}/wiki/page/{pageName}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param pageName name of the page
    */
  def repoEditWikiPage(
      owner: String,
      repo: String,
      pageName: String,
      body: contract.CreateWikiPageOptions
  ): IO[GiteaError, contract.WikiPage]

  /** Get all wiki pages. `GET /repos/{owner}/{repo}/wiki/pages`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def repoGetWikiPages(
      owner: String,
      repo: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.WikiPageMetaData]]

  /** Get revisions of a wiki page. `GET /repos/{owner}/{repo}/wiki/revisions/{pageName}`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param pageName name of the page
    * @param page page number of results to return (1-based)
    */
  def repoGetWikiPageRevisions(
      owner: String,
      repo: String,
      pageName: String,
      page: Option[Int] = None
  ): IO[GiteaError, contract.WikiCommitList]

  /** Create a repository using a template. `POST /repos/{template_owner}/{template_repo}/generate`.
    *
    * @param templateOwner owner of the template repository
    * @param templateRepo name of the template repository
    */
  def generateRepo(
      templateOwner: String,
      templateRepo: String,
      body: contract.GenerateRepoOption
  ): IO[GiteaError, contract.Repository]
