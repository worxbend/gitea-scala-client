package io.worxbend.gitea4s.internal.generated

import java.time.Instant

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.api.generated.ReposOperations
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.GeneratedReposRequests
import io.worxbend.gitea4s.internal.GiteaRequestExecutor
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

private[gitea4s] trait LiveReposOperations extends ReposOperations:
  protected def config: GiteaConfig
  protected def executor: GiteaRequestExecutor

  override def repoMigrate(body: contract.MigrateRepoOptions): IO[GiteaError, contract.Repository] =
    executor.send(GeneratedReposRequests.repoMigrate(config, body = body))

  override def repoSearch(
      q: Option[String],
      topic: Option[Boolean],
      includeDesc: Option[Boolean],
      uid: Option[Long],
      priorityOwnerId: Option[Long],
      teamId: Option[Long],
      starredBy: Option[Long],
      `private`: Option[Boolean],
      isPrivate: Option[Boolean],
      template: Option[Boolean],
      archived: Option[Boolean],
      mode: Option[String],
      exclusive: Option[Boolean],
      sort: Option[String],
      order: Option[String],
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, contract.SearchResults] =
    executor.send(
      GeneratedReposRequests.repoSearch(
        config,
        q = q,
        topic = topic,
        includeDesc = includeDesc,
        uid = uid,
        priorityOwnerId = priorityOwnerId,
        teamId = teamId,
        starredBy = starredBy,
        `private` = `private`,
        isPrivate = isPrivate,
        template = template,
        archived = archived,
        mode = mode,
        exclusive = exclusive,
        sort = sort,
        order = order,
        page = page,
        limit = limit
      )
    )

  override def repoListActivityFeeds(
      owner: String,
      repo: String,
      date: Option[String],
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.Activity]] =
    executor.send(
      GeneratedReposRequests.repoListActivityFeeds(
        config,
        owner = owner,
        repo = repo,
        date = date,
        page = page,
        limit = limit
      )
    )

  override def repoUpdateAvatar(
      owner: String,
      repo: String,
      body: contract.UpdateRepoAvatarOption
  ): IO[GiteaError, Unit] =
    executor.send(GeneratedReposRequests.repoUpdateAvatar(config, owner = owner, repo = repo, body = body))

  override def repoDeleteAvatar(owner: String, repo: String): IO[GiteaError, Unit] =
    executor.send(GeneratedReposRequests.repoDeleteAvatar(config, owner = owner, repo = repo))

  override def repoAddCollaborator(
      owner: String,
      repo: String,
      collaborator: String,
      body: contract.AddCollaboratorOption
  ): IO[GiteaError, Unit] =
    executor.send(
      GeneratedReposRequests.repoAddCollaborator(
        config,
        owner = owner,
        repo = repo,
        collaborator = collaborator,
        body = body
      )
    )

  override def repoDeleteCollaborator(owner: String, repo: String, collaborator: String): IO[GiteaError, Unit] =
    executor.send(
      GeneratedReposRequests.repoDeleteCollaborator(config, owner = owner, repo = repo, collaborator = collaborator)
    )

  override def repoGetAllCommits(
      owner: String,
      repo: String,
      sha: Option[String],
      path: Option[String],
      since: Option[Instant],
      until: Option[Instant],
      stat: Option[Boolean],
      verification: Option[Boolean],
      files: Option[Boolean],
      page: Option[Int],
      limit: Option[Int],
      not: Option[String]
  ): IO[GiteaError, Chunk[contract.Commit]] =
    executor.send(
      GeneratedReposRequests.repoGetAllCommits(
        config,
        owner = owner,
        repo = repo,
        sha = sha,
        path = path,
        since = since,
        until = until,
        stat = stat,
        verification = verification,
        files = files,
        page = page,
        limit = limit,
        not = not
      )
    )

  override def repoCompareDiff(
      owner: String,
      repo: String,
      basehead: String,
      output: Option[contract.CompareOutput]
  ): IO[GiteaError, Either[contract.Compare, String]] =
    executor.send(
      GeneratedReposRequests.repoCompareDiff(config, owner = owner, repo = repo, basehead = basehead, output = output)
    )

  override def repoChangeFiles(
      owner: String,
      repo: String,
      body: contract.ChangeFilesOptions
  ): IO[GiteaError, contract.FilesResponse] =
    executor.send(GeneratedReposRequests.repoChangeFiles(config, owner = owner, repo = repo, body = body))

  override def repoGetContentsExt(
      owner: String,
      repo: String,
      filepath: String,
      ref: Option[String],
      includes: Option[String]
  ): IO[GiteaError, contract.ContentsExtResponse] =
    executor.send(
      GeneratedReposRequests.repoGetContentsExt(
        config,
        owner = owner,
        repo = repo,
        filepath = filepath,
        ref = ref,
        includes = includes
      )
    )

  override def repoUpdateFile(
      owner: String,
      repo: String,
      filepath: String,
      body: contract.UpdateFileOptions
  ): IO[GiteaError, contract.FileResponse] =
    executor.send(
      GeneratedReposRequests.repoUpdateFile(config, owner = owner, repo = repo, filepath = filepath, body = body)
    )

  override def repoCreateFile(
      owner: String,
      repo: String,
      filepath: String,
      body: contract.CreateFileOptions
  ): IO[GiteaError, contract.FileResponse] =
    executor.send(
      GeneratedReposRequests.repoCreateFile(config, owner = owner, repo = repo, filepath = filepath, body = body)
    )

  override def repoDeleteFile(
      owner: String,
      repo: String,
      filepath: String,
      body: contract.DeleteFileOptions
  ): IO[GiteaError, contract.FileDeleteResponse] =
    executor.send(
      GeneratedReposRequests.repoDeleteFile(config, owner = owner, repo = repo, filepath = filepath, body = body)
    )

  override def repoApplyDiffPatch(
      owner: String,
      repo: String,
      body: contract.ApplyDiffPatchFileOptions
  ): IO[GiteaError, contract.FileResponse] =
    executor.send(GeneratedReposRequests.repoApplyDiffPatch(config, owner = owner, repo = repo, body = body))

  override def repoGetEditorConfig(
      owner: String,
      repo: String,
      filepath: String,
      ref: Option[String]
  ): IO[GiteaError, String] =
    executor.send(
      GeneratedReposRequests.repoGetEditorConfig(config, owner = owner, repo = repo, filepath = filepath, ref = ref)
    )

  override def repoGetFileContents(
      owner: String,
      repo: String,
      ref: Option[String],
      body: String
  ): IO[GiteaError, Chunk[contract.ContentsResponse]] =
    executor.send(
      GeneratedReposRequests.repoGetFileContents(config, owner = owner, repo = repo, ref = ref, body = body)
    )

  override def repoGetFileContentsPost(
      owner: String,
      repo: String,
      body: contract.GetFilesOptions,
      ref: Option[String]
  ): IO[GiteaError, Chunk[contract.ContentsResponse]] =
    executor.send(
      GeneratedReposRequests.repoGetFileContentsPost(config, owner = owner, repo = repo, body = body, ref = ref)
    )

  override def listForks(
      owner: String,
      repo: String,
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.Repository]] =
    executor.send(GeneratedReposRequests.listForks(config, owner = owner, repo = repo, page = page, limit = limit))

  override def repoListHooks(
      owner: String,
      repo: String,
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.Hook]] =
    executor.send(GeneratedReposRequests.repoListHooks(config, owner = owner, repo = repo, page = page, limit = limit))

  override def repoCreateHook(
      owner: String,
      repo: String,
      body: contract.CreateHookOption
  ): IO[GiteaError, contract.Hook] =
    executor.send(GeneratedReposRequests.repoCreateHook(config, owner = owner, repo = repo, body = body))

  override def repoGetHook(owner: String, repo: String, id: Long): IO[GiteaError, contract.Hook] =
    executor.send(GeneratedReposRequests.repoGetHook(config, owner = owner, repo = repo, id = id))

  override def repoDeleteHook(owner: String, repo: String, id: Long): IO[GiteaError, Unit] =
    executor.send(GeneratedReposRequests.repoDeleteHook(config, owner = owner, repo = repo, id = id))

  override def repoEditHook(
      owner: String,
      repo: String,
      id: Long,
      body: contract.EditHookOption
  ): IO[GiteaError, contract.Hook] =
    executor.send(GeneratedReposRequests.repoEditHook(config, owner = owner, repo = repo, id = id, body = body))

  override def repoTestHook(owner: String, repo: String, id: Long, ref: Option[String]): IO[GiteaError, Unit] =
    executor.send(GeneratedReposRequests.repoTestHook(config, owner = owner, repo = repo, id = id, ref = ref))

  override def repoGetIssueConfig(owner: String, repo: String): IO[GiteaError, contract.IssueConfig] =
    executor.send(GeneratedReposRequests.repoGetIssueConfig(config, owner = owner, repo = repo))

  override def repoValidateIssueConfig(owner: String, repo: String): IO[GiteaError, contract.IssueConfigValidation] =
    executor.send(GeneratedReposRequests.repoValidateIssueConfig(config, owner = owner, repo = repo))

  override def repoGetIssueTemplates(owner: String, repo: String): IO[GiteaError, Chunk[contract.IssueTemplate]] =
    executor.send(GeneratedReposRequests.repoGetIssueTemplates(config, owner = owner, repo = repo))

  override def repoListKeys(
      owner: String,
      repo: String,
      keyId: Option[Int],
      fingerprint: Option[String],
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.DeployKey]] =
    executor.send(
      GeneratedReposRequests.repoListKeys(
        config,
        owner = owner,
        repo = repo,
        keyId = keyId,
        fingerprint = fingerprint,
        page = page,
        limit = limit
      )
    )

  override def repoCreateKey(
      owner: String,
      repo: String,
      body: contract.CreateKeyOption
  ): IO[GiteaError, contract.DeployKey] =
    executor.send(GeneratedReposRequests.repoCreateKey(config, owner = owner, repo = repo, body = body))

  override def repoGetKey(owner: String, repo: String, id: Long): IO[GiteaError, contract.DeployKey] =
    executor.send(GeneratedReposRequests.repoGetKey(config, owner = owner, repo = repo, id = id))

  override def repoDeleteKey(owner: String, repo: String, id: Long): IO[GiteaError, Unit] =
    executor.send(GeneratedReposRequests.repoDeleteKey(config, owner = owner, repo = repo, id = id))

  override def issueListLabels(
      owner: String,
      repo: String,
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.Label]] =
    executor.send(
      GeneratedReposRequests.issueListLabels(config, owner = owner, repo = repo, page = page, limit = limit)
    )

  override def issueCreateLabel(
      owner: String,
      repo: String,
      body: contract.CreateLabelOption
  ): IO[GiteaError, contract.Label] =
    executor.send(GeneratedReposRequests.issueCreateLabel(config, owner = owner, repo = repo, body = body))

  override def issueGetLabel(owner: String, repo: String, id: Long): IO[GiteaError, contract.Label] =
    executor.send(GeneratedReposRequests.issueGetLabel(config, owner = owner, repo = repo, id = id))

  override def issueDeleteLabel(owner: String, repo: String, id: Long): IO[GiteaError, Unit] =
    executor.send(GeneratedReposRequests.issueDeleteLabel(config, owner = owner, repo = repo, id = id))

  override def issueEditLabel(
      owner: String,
      repo: String,
      id: Long,
      body: contract.EditLabelOption
  ): IO[GiteaError, contract.Label] =
    executor.send(GeneratedReposRequests.issueEditLabel(config, owner = owner, repo = repo, id = id, body = body))

  override def repoGetLicenses(owner: String, repo: String): IO[GiteaError, Chunk[String]] =
    executor.send(GeneratedReposRequests.repoGetLicenses(config, owner = owner, repo = repo))

  override def repoMergeUpstream(
      owner: String,
      repo: String,
      body: contract.MergeUpstreamRequest
  ): IO[GiteaError, contract.MergeUpstreamResponse] =
    executor.send(GeneratedReposRequests.repoMergeUpstream(config, owner = owner, repo = repo, body = body))

  override def issueGetMilestonesList(
      owner: String,
      repo: String,
      state: Option[String],
      name: Option[String],
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.Milestone]] =
    executor.send(
      GeneratedReposRequests.issueGetMilestonesList(
        config,
        owner = owner,
        repo = repo,
        state = state,
        name = name,
        page = page,
        limit = limit
      )
    )

  override def issueCreateMilestone(
      owner: String,
      repo: String,
      body: contract.CreateMilestoneOption
  ): IO[GiteaError, contract.Milestone] =
    executor.send(GeneratedReposRequests.issueCreateMilestone(config, owner = owner, repo = repo, body = body))

  override def issueGetMilestone(owner: String, repo: String, id: String): IO[GiteaError, contract.Milestone] =
    executor.send(GeneratedReposRequests.issueGetMilestone(config, owner = owner, repo = repo, id = id))

  override def issueDeleteMilestone(owner: String, repo: String, id: String): IO[GiteaError, Unit] =
    executor.send(GeneratedReposRequests.issueDeleteMilestone(config, owner = owner, repo = repo, id = id))

  override def issueEditMilestone(
      owner: String,
      repo: String,
      id: String,
      body: contract.EditMilestoneOption
  ): IO[GiteaError, contract.Milestone] =
    executor.send(GeneratedReposRequests.issueEditMilestone(config, owner = owner, repo = repo, id = id, body = body))

  override def repoMirrorSync(owner: String, repo: String): IO[GiteaError, Unit] =
    executor.send(GeneratedReposRequests.repoMirrorSync(config, owner = owner, repo = repo))

  override def repoListPushMirrors(
      owner: String,
      repo: String,
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.PushMirror]] =
    executor.send(
      GeneratedReposRequests.repoListPushMirrors(config, owner = owner, repo = repo, page = page, limit = limit)
    )

  override def repoAddPushMirror(
      owner: String,
      repo: String,
      body: contract.CreatePushMirrorOption
  ): IO[GiteaError, contract.PushMirror] =
    executor.send(GeneratedReposRequests.repoAddPushMirror(config, owner = owner, repo = repo, body = body))

  override def repoPushMirrorSync(owner: String, repo: String): IO[GiteaError, Unit] =
    executor.send(GeneratedReposRequests.repoPushMirrorSync(config, owner = owner, repo = repo))

  override def repoGetPushMirrorByRemoteName(
      owner: String,
      repo: String,
      name: String
  ): IO[GiteaError, contract.PushMirror] =
    executor.send(GeneratedReposRequests.repoGetPushMirrorByRemoteName(config, owner = owner, repo = repo, name = name))

  override def repoDeletePushMirror(owner: String, repo: String, name: String): IO[GiteaError, Unit] =
    executor.send(GeneratedReposRequests.repoDeletePushMirror(config, owner = owner, repo = repo, name = name))

  override def repoSigningKeySSH(owner: String, repo: String): IO[GiteaError, String] =
    executor.send(GeneratedReposRequests.repoSigningKeySSH(config, owner = owner, repo = repo))

  override def userCurrentCheckSubscription(owner: String, repo: String): IO[GiteaError, contract.WatchInfo] =
    executor.send(GeneratedReposRequests.userCurrentCheckSubscription(config, owner = owner, repo = repo))

  override def userCurrentPutSubscription(owner: String, repo: String): IO[GiteaError, contract.WatchInfo] =
    executor.send(GeneratedReposRequests.userCurrentPutSubscription(config, owner = owner, repo = repo))

  override def userCurrentDeleteSubscription(owner: String, repo: String): IO[GiteaError, Unit] =
    executor.send(GeneratedReposRequests.userCurrentDeleteSubscription(config, owner = owner, repo = repo))

  override def repoCreateTag(
      owner: String,
      repo: String,
      body: contract.CreateTagOption
  ): IO[GiteaError, contract.Tag] =
    executor.send(GeneratedReposRequests.repoCreateTag(config, owner = owner, repo = repo, body = body))

  override def repoDeleteTag(owner: String, repo: String, tag: String): IO[GiteaError, Unit] =
    executor.send(GeneratedReposRequests.repoDeleteTag(config, owner = owner, repo = repo, tag = tag))

  override def repoAddTeam(owner: String, repo: String, team: String): IO[GiteaError, Unit] =
    executor.send(GeneratedReposRequests.repoAddTeam(config, owner = owner, repo = repo, team = team))

  override def repoDeleteTeam(owner: String, repo: String, team: String): IO[GiteaError, Unit] =
    executor.send(GeneratedReposRequests.repoDeleteTeam(config, owner = owner, repo = repo, team = team))

  override def repoTrackedTimes(
      owner: String,
      repo: String,
      user: Option[String],
      since: Option[Instant],
      before: Option[Instant],
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.TrackedTime]] =
    executor.send(
      GeneratedReposRequests.repoTrackedTimes(
        config,
        owner = owner,
        repo = repo,
        user = user,
        since = since,
        before = before,
        page = page,
        limit = limit
      )
    )

  override def userTrackedTimes(
      owner: String,
      repo: String,
      user: String
  ): IO[GiteaError, Chunk[contract.TrackedTime]] =
    executor.send(GeneratedReposRequests.userTrackedTimes(config, owner = owner, repo = repo, user = user))

  override def repoUpdateTopics(owner: String, repo: String, body: contract.RepoTopicOptions): IO[GiteaError, Unit] =
    executor.send(GeneratedReposRequests.repoUpdateTopics(config, owner = owner, repo = repo, body = body))

  override def repoAddTopic(owner: String, repo: String, topic: String): IO[GiteaError, Unit] =
    executor.send(GeneratedReposRequests.repoAddTopic(config, owner = owner, repo = repo, topic = topic))

  override def repoDeleteTopic(owner: String, repo: String, topic: String): IO[GiteaError, Unit] =
    executor.send(GeneratedReposRequests.repoDeleteTopic(config, owner = owner, repo = repo, topic = topic))

  override def repoCreateWikiPage(
      owner: String,
      repo: String,
      body: contract.CreateWikiPageOptions
  ): IO[GiteaError, contract.WikiPage] =
    executor.send(GeneratedReposRequests.repoCreateWikiPage(config, owner = owner, repo = repo, body = body))

  override def repoGetWikiPage(owner: String, repo: String, pageName: String): IO[GiteaError, contract.WikiPage] =
    executor.send(GeneratedReposRequests.repoGetWikiPage(config, owner = owner, repo = repo, pageName = pageName))

  override def repoDeleteWikiPage(owner: String, repo: String, pageName: String): IO[GiteaError, Unit] =
    executor.send(GeneratedReposRequests.repoDeleteWikiPage(config, owner = owner, repo = repo, pageName = pageName))

  override def repoEditWikiPage(
      owner: String,
      repo: String,
      pageName: String,
      body: contract.CreateWikiPageOptions
  ): IO[GiteaError, contract.WikiPage] =
    executor.send(
      GeneratedReposRequests.repoEditWikiPage(config, owner = owner, repo = repo, pageName = pageName, body = body)
    )

  override def repoGetWikiPages(
      owner: String,
      repo: String,
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.WikiPageMetaData]] =
    executor.send(
      GeneratedReposRequests.repoGetWikiPages(config, owner = owner, repo = repo, page = page, limit = limit)
    )

  override def repoGetWikiPageRevisions(
      owner: String,
      repo: String,
      pageName: String,
      page: Option[Int]
  ): IO[GiteaError, contract.WikiCommitList] =
    executor.send(
      GeneratedReposRequests.repoGetWikiPageRevisions(
        config,
        owner = owner,
        repo = repo,
        pageName = pageName,
        page = page
      )
    )

  override def generateRepo(
      templateOwner: String,
      templateRepo: String,
      body: contract.GenerateRepoOption
  ): IO[GiteaError, contract.Repository] =
    executor.send(
      GeneratedReposRequests.generateRepo(
        config,
        templateOwner = templateOwner,
        templateRepo = templateRepo,
        body = body
      )
    )
