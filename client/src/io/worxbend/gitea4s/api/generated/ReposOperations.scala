package io.worxbend.gitea4s.api.generated

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.IO

trait ReposOperations:
  /** Migrate a remote git repository. `POST /repos/migrate`; fails with GiteaError on a non-success status. */
  def repoMigrate(body: contract.MigrateRepoOptions): IO[GiteaError, contract.Repository]
  /** Search for repositories. `GET /repos/search`; fails with GiteaError on a non-success status. */
  def repoSearch(q: Option[String] = None, topic: Option[Boolean] = None, includeDesc: Option[Boolean] = None, uid: Option[Long] = None, priorityOwnerId: Option[Long] = None, teamId: Option[Long] = None, starredBy: Option[Long] = None, `private`: Option[Boolean] = None, isPrivate: Option[Boolean] = None, template: Option[Boolean] = None, archived: Option[Boolean] = None, mode: Option[String] = None, exclusive: Option[Boolean] = None, sort: Option[String] = None, order: Option[String] = None, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, contract.SearchResults]
  /** List a repository's activity feeds. `GET /repos/{owner}/{repo}/activities/feeds`; fails with GiteaError on a non-success status. */
  def repoListActivityFeeds(owner: String, repo: String, date: Option[String] = None, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Activity]]
  /** Update avatar. `POST /repos/{owner}/{repo}/avatar`; fails with GiteaError on a non-success status. */
  def repoUpdateAvatar(owner: String, repo: String, body: contract.UpdateRepoAvatarOption): IO[GiteaError, Unit]
  /** Delete avatar. `DELETE /repos/{owner}/{repo}/avatar`; fails with GiteaError on a non-success status. */
  def repoDeleteAvatar(owner: String, repo: String): IO[GiteaError, Unit]
  /** Add or Update a collaborator to a repository. `PUT /repos/{owner}/{repo}/collaborators/{collaborator}`; fails with GiteaError on a non-success status. */
  def repoAddCollaborator(owner: String, repo: String, collaborator: String, body: contract.AddCollaboratorOption): IO[GiteaError, Unit]
  /** Delete a collaborator from a repository. `DELETE /repos/{owner}/{repo}/collaborators/{collaborator}`; fails with GiteaError on a non-success status. */
  def repoDeleteCollaborator(owner: String, repo: String, collaborator: String): IO[GiteaError, Unit]
  /** Get a list of all commits from a repository. `GET /repos/{owner}/{repo}/commits`; fails with GiteaError on a non-success status. */
  def repoGetAllCommits(owner: String, repo: String, sha: Option[String] = None, path: Option[String] = None, since: Option[java.time.Instant] = None, until: Option[java.time.Instant] = None, stat: Option[Boolean] = None, verification: Option[Boolean] = None, files: Option[Boolean] = None, page: Option[Int] = None, limit: Option[Int] = None, not: Option[String] = None): IO[GiteaError, zio.Chunk[contract.Commit]]
  /** Get commit comparison information. `GET /repos/{owner}/{repo}/compare/{basehead}`; fails with GiteaError on a non-success status. */
  def repoCompareDiff(owner: String, repo: String, basehead: String, output: Option[contract.CompareOutput] = None): IO[GiteaError, Either[contract.Compare, String]]
  /** Modify multiple files in a repository. `POST /repos/{owner}/{repo}/contents`; fails with GiteaError on a non-success status. */
  def repoChangeFiles(owner: String, repo: String, body: contract.ChangeFilesOptions): IO[GiteaError, contract.FilesResponse]
  /** The extended "contents" API, to get file metadata and/or content, or list a directory. `GET /repos/{owner}/{repo}/contents-ext/{filepath}`; fails with GiteaError on a non-success status. */
  def repoGetContentsExt(owner: String, repo: String, filepath: String, ref: Option[String] = None, includes: Option[String] = None): IO[GiteaError, contract.ContentsExtResponse]
  /** Update a file in a repository if SHA is set, or create the file if SHA is not set. `PUT /repos/{owner}/{repo}/contents/{filepath}`; fails with GiteaError on a non-success status. */
  def repoUpdateFile(owner: String, repo: String, filepath: String, body: contract.UpdateFileOptions): IO[GiteaError, contract.FileResponse]
  /** Create a file in a repository. `POST /repos/{owner}/{repo}/contents/{filepath}`; fails with GiteaError on a non-success status. */
  def repoCreateFile(owner: String, repo: String, filepath: String, body: contract.CreateFileOptions): IO[GiteaError, contract.FileResponse]
  /** Delete a file in a repository. `DELETE /repos/{owner}/{repo}/contents/{filepath}`; fails with GiteaError on a non-success status. */
  def repoDeleteFile(owner: String, repo: String, filepath: String, body: contract.DeleteFileOptions): IO[GiteaError, contract.FileDeleteResponse]
  /** Apply diff patch to repository. `POST /repos/{owner}/{repo}/diffpatch`; fails with GiteaError on a non-success status. */
  def repoApplyDiffPatch(owner: String, repo: String, body: contract.ApplyDiffPatchFileOptions): IO[GiteaError, contract.FileResponse]
  /** Get the EditorConfig definitions of a file in a repository. `GET /repos/{owner}/{repo}/editorconfig/{filepath}`; fails with GiteaError on a non-success status. */
  def repoGetEditorConfig(owner: String, repo: String, filepath: String, ref: Option[String] = None): IO[GiteaError, String]
  /** Get the metadata and contents of requested files. `GET /repos/{owner}/{repo}/file-contents`; fails with GiteaError on a non-success status. */
  def repoGetFileContents(owner: String, repo: String, ref: Option[String] = None, body: String): IO[GiteaError, zio.Chunk[contract.ContentsResponse]]
  /** Get the metadata and contents of requested files. `POST /repos/{owner}/{repo}/file-contents`; fails with GiteaError on a non-success status. */
  def repoGetFileContentsPost(owner: String, repo: String, body: contract.GetFilesOptions, ref: Option[String] = None): IO[GiteaError, zio.Chunk[contract.ContentsResponse]]
  /** List a repository's forks. `GET /repos/{owner}/{repo}/forks`; fails with GiteaError on a non-success status. */
  def listForks(owner: String, repo: String, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Repository]]
  /** List the hooks in a repository. `GET /repos/{owner}/{repo}/hooks`; fails with GiteaError on a non-success status. */
  def repoListHooks(owner: String, repo: String, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Hook]]
  /** Create a hook. `POST /repos/{owner}/{repo}/hooks`; fails with GiteaError on a non-success status. */
  def repoCreateHook(owner: String, repo: String, body: contract.CreateHookOption): IO[GiteaError, contract.Hook]
  /** Get a hook. `GET /repos/{owner}/{repo}/hooks/{id}`; fails with GiteaError on a non-success status. */
  def repoGetHook(owner: String, repo: String, id: Long): IO[GiteaError, contract.Hook]
  /** Delete a hook in a repository. `DELETE /repos/{owner}/{repo}/hooks/{id}`; fails with GiteaError on a non-success status. */
  def repoDeleteHook(owner: String, repo: String, id: Long): IO[GiteaError, Unit]
  /** Edit a hook in a repository. `PATCH /repos/{owner}/{repo}/hooks/{id}`; fails with GiteaError on a non-success status. */
  def repoEditHook(owner: String, repo: String, id: Long, body: contract.EditHookOption): IO[GiteaError, contract.Hook]
  /** Test a push webhook. `POST /repos/{owner}/{repo}/hooks/{id}/tests`; fails with GiteaError on a non-success status. */
  def repoTestHook(owner: String, repo: String, id: Long, ref: Option[String] = None): IO[GiteaError, Unit]
  /** Returns the issue config for a repo. `GET /repos/{owner}/{repo}/issue_config`; fails with GiteaError on a non-success status. */
  def repoGetIssueConfig(owner: String, repo: String): IO[GiteaError, contract.IssueConfig]
  /** Returns the validation information for a issue config. `GET /repos/{owner}/{repo}/issue_config/validate`; fails with GiteaError on a non-success status. */
  def repoValidateIssueConfig(owner: String, repo: String): IO[GiteaError, contract.IssueConfigValidation]
  /** Get available issue templates for a repository. `GET /repos/{owner}/{repo}/issue_templates`; fails with GiteaError on a non-success status. */
  def repoGetIssueTemplates(owner: String, repo: String): IO[GiteaError, zio.Chunk[contract.IssueTemplate]]
  /** List a repository's keys. `GET /repos/{owner}/{repo}/keys`; fails with GiteaError on a non-success status. */
  def repoListKeys(owner: String, repo: String, keyId: Option[Int] = None, fingerprint: Option[String] = None, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.DeployKey]]
  /** Add a key to a repository. `POST /repos/{owner}/{repo}/keys`; fails with GiteaError on a non-success status. */
  def repoCreateKey(owner: String, repo: String, body: contract.CreateKeyOption): IO[GiteaError, contract.DeployKey]
  /** Get a repository's key by id. `GET /repos/{owner}/{repo}/keys/{id}`; fails with GiteaError on a non-success status. */
  def repoGetKey(owner: String, repo: String, id: Long): IO[GiteaError, contract.DeployKey]
  /** Delete a key from a repository. `DELETE /repos/{owner}/{repo}/keys/{id}`; fails with GiteaError on a non-success status. */
  def repoDeleteKey(owner: String, repo: String, id: Long): IO[GiteaError, Unit]
  /** Get all of a repository's labels. `GET /repos/{owner}/{repo}/labels`; fails with GiteaError on a non-success status. */
  def issueListLabels(owner: String, repo: String, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Label]]
  /** Create a label. `POST /repos/{owner}/{repo}/labels`; fails with GiteaError on a non-success status. */
  def issueCreateLabel(owner: String, repo: String, body: contract.CreateLabelOption): IO[GiteaError, contract.Label]
  /** Get a single label. `GET /repos/{owner}/{repo}/labels/{id}`; fails with GiteaError on a non-success status. */
  def issueGetLabel(owner: String, repo: String, id: Long): IO[GiteaError, contract.Label]
  /** Delete a label. `DELETE /repos/{owner}/{repo}/labels/{id}`; fails with GiteaError on a non-success status. */
  def issueDeleteLabel(owner: String, repo: String, id: Long): IO[GiteaError, Unit]
  /** Update a label. `PATCH /repos/{owner}/{repo}/labels/{id}`; fails with GiteaError on a non-success status. */
  def issueEditLabel(owner: String, repo: String, id: Long, body: contract.EditLabelOption): IO[GiteaError, contract.Label]
  /** Get repo licenses. `GET /repos/{owner}/{repo}/licenses`; fails with GiteaError on a non-success status. */
  def repoGetLicenses(owner: String, repo: String): IO[GiteaError, zio.Chunk[String]]
  /** Merge a branch from upstream. `POST /repos/{owner}/{repo}/merge-upstream`; fails with GiteaError on a non-success status. */
  def repoMergeUpstream(owner: String, repo: String, body: contract.MergeUpstreamRequest): IO[GiteaError, contract.MergeUpstreamResponse]
  /** Get all of a repository's opened milestones. `GET /repos/{owner}/{repo}/milestones`; fails with GiteaError on a non-success status. */
  def issueGetMilestonesList(owner: String, repo: String, state: Option[String] = None, name: Option[String] = None, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.Milestone]]
  /** Create a milestone. `POST /repos/{owner}/{repo}/milestones`; fails with GiteaError on a non-success status. */
  def issueCreateMilestone(owner: String, repo: String, body: contract.CreateMilestoneOption): IO[GiteaError, contract.Milestone]
  /** Get a milestone. `GET /repos/{owner}/{repo}/milestones/{id}`; fails with GiteaError on a non-success status. */
  def issueGetMilestone(owner: String, repo: String, id: String): IO[GiteaError, contract.Milestone]
  /** Delete a milestone. `DELETE /repos/{owner}/{repo}/milestones/{id}`; fails with GiteaError on a non-success status. */
  def issueDeleteMilestone(owner: String, repo: String, id: String): IO[GiteaError, Unit]
  /** Update a milestone. `PATCH /repos/{owner}/{repo}/milestones/{id}`; fails with GiteaError on a non-success status. */
  def issueEditMilestone(owner: String, repo: String, id: String, body: contract.EditMilestoneOption): IO[GiteaError, contract.Milestone]
  /** Sync a mirrored repository. `POST /repos/{owner}/{repo}/mirror-sync`; fails with GiteaError on a non-success status. */
  def repoMirrorSync(owner: String, repo: String): IO[GiteaError, Unit]
  /** Get all push mirrors of the repository. `GET /repos/{owner}/{repo}/push_mirrors`; fails with GiteaError on a non-success status. */
  def repoListPushMirrors(owner: String, repo: String, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.PushMirror]]
  /** add a push mirror to the repository. `POST /repos/{owner}/{repo}/push_mirrors`; fails with GiteaError on a non-success status. */
  def repoAddPushMirror(owner: String, repo: String, body: contract.CreatePushMirrorOption): IO[GiteaError, contract.PushMirror]
  /** Sync all push mirrored repository. `POST /repos/{owner}/{repo}/push_mirrors-sync`; fails with GiteaError on a non-success status. */
  def repoPushMirrorSync(owner: String, repo: String): IO[GiteaError, Unit]
  /** Get push mirror of the repository by remoteName. `GET /repos/{owner}/{repo}/push_mirrors/{name}`; fails with GiteaError on a non-success status. */
  def repoGetPushMirrorByRemoteName(owner: String, repo: String, name: String): IO[GiteaError, contract.PushMirror]
  /** deletes a push mirror from a repository by remoteName. `DELETE /repos/{owner}/{repo}/push_mirrors/{name}`; fails with GiteaError on a non-success status. */
  def repoDeletePushMirror(owner: String, repo: String, name: String): IO[GiteaError, Unit]
  /** Get signing-key.pub for given repository. `GET /repos/{owner}/{repo}/signing-key.pub`; fails with GiteaError on a non-success status. */
  def repoSigningKeySSH(owner: String, repo: String): IO[GiteaError, String]
  /** Check if the current user is watching a repo. `GET /repos/{owner}/{repo}/subscription`; fails with GiteaError on a non-success status. */
  def userCurrentCheckSubscription(owner: String, repo: String): IO[GiteaError, contract.WatchInfo]
  /** Watch a repo. `PUT /repos/{owner}/{repo}/subscription`; fails with GiteaError on a non-success status. */
  def userCurrentPutSubscription(owner: String, repo: String): IO[GiteaError, contract.WatchInfo]
  /** Unwatch a repo. `DELETE /repos/{owner}/{repo}/subscription`; fails with GiteaError on a non-success status. */
  def userCurrentDeleteSubscription(owner: String, repo: String): IO[GiteaError, Unit]
  /** Create a new git tag in a repository. `POST /repos/{owner}/{repo}/tags`; fails with GiteaError on a non-success status. */
  def repoCreateTag(owner: String, repo: String, body: contract.CreateTagOption): IO[GiteaError, contract.Tag]
  /** Delete a repository's tag by name. `DELETE /repos/{owner}/{repo}/tags/{tag}`; fails with GiteaError on a non-success status. */
  def repoDeleteTag(owner: String, repo: String, tag: String): IO[GiteaError, Unit]
  /** Add a team to a repository. `PUT /repos/{owner}/{repo}/teams/{team}`; fails with GiteaError on a non-success status. */
  def repoAddTeam(owner: String, repo: String, team: String): IO[GiteaError, Unit]
  /** Delete a team from a repository. `DELETE /repos/{owner}/{repo}/teams/{team}`; fails with GiteaError on a non-success status. */
  def repoDeleteTeam(owner: String, repo: String, team: String): IO[GiteaError, Unit]
  /** List a repo's tracked times. `GET /repos/{owner}/{repo}/times`; fails with GiteaError on a non-success status. */
  def repoTrackedTimes(owner: String, repo: String, user: Option[String] = None, since: Option[java.time.Instant] = None, before: Option[java.time.Instant] = None, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.TrackedTime]]
  /** List a user's tracked times in a repo. `GET /repos/{owner}/{repo}/times/{user}`; fails with GiteaError on a non-success status. */
  def userTrackedTimes(owner: String, repo: String, user: String): IO[GiteaError, zio.Chunk[contract.TrackedTime]]
  /** Replace list of topics for a repository. `PUT /repos/{owner}/{repo}/topics`; fails with GiteaError on a non-success status. */
  def repoUpdateTopics(owner: String, repo: String, body: contract.RepoTopicOptions): IO[GiteaError, Unit]
  /** Add a topic to a repository. `PUT /repos/{owner}/{repo}/topics/{topic}`; fails with GiteaError on a non-success status. */
  def repoAddTopic(owner: String, repo: String, topic: String): IO[GiteaError, Unit]
  /** Delete a topic from a repository. `DELETE /repos/{owner}/{repo}/topics/{topic}`; fails with GiteaError on a non-success status. */
  def repoDeleteTopic(owner: String, repo: String, topic: String): IO[GiteaError, Unit]
  /** Create a wiki page. `POST /repos/{owner}/{repo}/wiki/new`; fails with GiteaError on a non-success status. */
  def repoCreateWikiPage(owner: String, repo: String, body: contract.CreateWikiPageOptions): IO[GiteaError, contract.WikiPage]
  /** Get a wiki page. `GET /repos/{owner}/{repo}/wiki/page/{pageName}`; fails with GiteaError on a non-success status. */
  def repoGetWikiPage(owner: String, repo: String, pageName: String): IO[GiteaError, contract.WikiPage]
  /** Delete a wiki page. `DELETE /repos/{owner}/{repo}/wiki/page/{pageName}`; fails with GiteaError on a non-success status. */
  def repoDeleteWikiPage(owner: String, repo: String, pageName: String): IO[GiteaError, Unit]
  /** Edit a wiki page. `PATCH /repos/{owner}/{repo}/wiki/page/{pageName}`; fails with GiteaError on a non-success status. */
  def repoEditWikiPage(owner: String, repo: String, pageName: String, body: contract.CreateWikiPageOptions): IO[GiteaError, contract.WikiPage]
  /** Get all wiki pages. `GET /repos/{owner}/{repo}/wiki/pages`; fails with GiteaError on a non-success status. */
  def repoGetWikiPages(owner: String, repo: String, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.WikiPageMetaData]]
  /** Get revisions of a wiki page. `GET /repos/{owner}/{repo}/wiki/revisions/{pageName}`; fails with GiteaError on a non-success status. */
  def repoGetWikiPageRevisions(owner: String, repo: String, pageName: String, page: Option[Int] = None): IO[GiteaError, contract.WikiCommitList]
  /** Create a repository using a template. `POST /repos/{template_owner}/{template_repo}/generate`; fails with GiteaError on a non-success status. */
  def generateRepo(templateOwner: String, templateRepo: String, body: contract.GenerateRepoOption): IO[GiteaError, contract.Repository]
