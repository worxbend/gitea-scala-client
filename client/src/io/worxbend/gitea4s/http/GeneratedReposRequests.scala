package io.worxbend.gitea4s.http

import java.time.Instant

import io.worxbend.gitea4s.{Accept, GiteaConfig}
import io.worxbend.gitea4s.model.contract
import sttp.model.StatusCode
import zio.Chunk
import zio.json.*

/** Request builders for the generated Repos operations. Each method returns a lazy, immutable `GiteaRequest` that sends
  * nothing by itself; the client facades run it through the executor.
  */
object GeneratedReposRequests:
  def repoMigrate(config: GiteaConfig, body: contract.MigrateRepoOptions): GiteaRequest[contract.Repository] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoMigrate,
      List("repos", "migrate"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Repository](response, StatusCode(201))
    )

  def repoSearch(
      config: GiteaConfig,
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
  ): GiteaRequest[contract.SearchResults] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoSearch,
      List("repos", "search"),
      List(
        q.map(value => ("q", value)),
        topic.map(value => ("topic", value.toString)),
        includeDesc.map(value => ("includeDesc", value.toString)),
        uid.map(value => ("uid", value.toString)),
        priorityOwnerId.map(value => ("priority_owner_id", value.toString)),
        teamId.map(value => ("team_id", value.toString)),
        starredBy.map(value => ("starredBy", value.toString)),
        `private`.map(value => ("private", value.toString)),
        isPrivate.map(value => ("is_private", value.toString)),
        template.map(value => ("template", value.toString)),
        archived.map(value => ("archived", value.toString)),
        mode.map(value => ("mode", value)),
        exclusive.map(value => ("exclusive", value.toString)),
        sort.map(value => ("sort", value)),
        order.map(value => ("order", value)),
        page.map(value => ("page", value.toString)),
        limit.map(value => ("limit", value.toString))
      ).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.SearchResults](response, StatusCode(200))
    )

  def repoListActivityFeeds(
      config: GiteaConfig,
      owner: String,
      repo: String,
      date: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.Activity]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoListActivityFeeds,
      List("repos", owner, repo, "activities", "feeds"),
      List(
        date.map(value => ("date", value)),
        page.map(value => ("page", value.toString)),
        limit.map(value => ("limit", value.toString))
      ).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Activity]](response, StatusCode(200))
    )

  def repoUpdateAvatar(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: contract.UpdateRepoAvatarOption
  ): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoUpdateAvatar,
      List("repos", owner, repo, "avatar"),
      Nil,
      Some(body.toJson),
      GiteaResponseMapper.decodeNoContent
    )

  def repoDeleteAvatar(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoDeleteAvatar,
      List("repos", owner, repo, "avatar"),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def repoAddCollaborator(
      config: GiteaConfig,
      owner: String,
      repo: String,
      collaborator: String,
      body: contract.AddCollaboratorOption
  ): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoAddCollaborator,
      List("repos", owner, repo, "collaborators", collaborator),
      Nil,
      Some(body.toJson),
      GiteaResponseMapper.decodeNoContent
    )

  def repoDeleteCollaborator(
      config: GiteaConfig,
      owner: String,
      repo: String,
      collaborator: String
  ): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoDeleteCollaborator,
      List("repos", owner, repo, "collaborators", collaborator),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def repoGetAllCommits(
      config: GiteaConfig,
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
  ): GiteaRequest[Chunk[contract.Commit]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoGetAllCommits,
      List("repos", owner, repo, "commits"),
      List(
        sha.map(value => ("sha", value)),
        path.map(value => ("path", value)),
        since.map(value => ("since", value.toString)),
        until.map(value => ("until", value.toString)),
        stat.map(value => ("stat", value.toString)),
        verification.map(value => ("verification", value.toString)),
        files.map(value => ("files", value.toString)),
        page.map(value => ("page", value.toString)),
        limit.map(value => ("limit", value.toString)),
        not.map(value => ("not", value))
      ).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Commit]](response, StatusCode(200))
    )

  def repoCompareDiff(
      config: GiteaConfig,
      owner: String,
      repo: String,
      basehead: String,
      output: Option[contract.CompareOutput] = None
  ): GiteaRequest[Either[contract.Compare, String]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoCompareDiff,
      List("repos", owner, repo, "compare", basehead),
      List(output.map(value => ("output", value.value))).flatten,
      None,
      response =>
        if output.isDefined then GiteaResponseMapper.decodeStringAt(response, StatusCode.Ok).map(Right(_))
        else GiteaResponseMapper.decodeJsonAt[contract.Compare](response, StatusCode.Ok).map(Left(_)),
      accept = if output.isDefined then Accept.TextPlain else Accept.Json
    )

  def repoChangeFiles(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: contract.ChangeFilesOptions
  ): GiteaRequest[contract.FilesResponse] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoChangeFiles,
      List("repos", owner, repo, "contents"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.FilesResponse](response, StatusCode(201))
    )

  def repoGetContentsExt(
      config: GiteaConfig,
      owner: String,
      repo: String,
      filepath: String,
      ref: Option[String] = None,
      includes: Option[String] = None
  ): GiteaRequest[contract.ContentsExtResponse] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoGetContentsExt,
      List("repos", owner, repo, "contents-ext", filepath),
      List(ref.map(value => ("ref", value)), includes.map(value => ("includes", value))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.ContentsExtResponse](response, StatusCode(200))
    )

  def repoUpdateFile(
      config: GiteaConfig,
      owner: String,
      repo: String,
      filepath: String,
      body: contract.UpdateFileOptions
  ): GiteaRequest[contract.FileResponse] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoUpdateFile,
      List("repos", owner, repo, "contents", filepath),
      Nil,
      Some(body.toJson),
      response =>
        if response.code.code == 200 || response.code.code == 201 then
          GiteaResponseMapper.decodeJson[contract.FileResponse](response)
        else Left(GiteaResponseMapper.toError(response))
    )

  def repoCreateFile(
      config: GiteaConfig,
      owner: String,
      repo: String,
      filepath: String,
      body: contract.CreateFileOptions
  ): GiteaRequest[contract.FileResponse] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoCreateFile,
      List("repos", owner, repo, "contents", filepath),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.FileResponse](response, StatusCode(201))
    )

  def repoDeleteFile(
      config: GiteaConfig,
      owner: String,
      repo: String,
      filepath: String,
      body: contract.DeleteFileOptions
  ): GiteaRequest[contract.FileDeleteResponse] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoDeleteFile,
      List("repos", owner, repo, "contents", filepath),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.FileDeleteResponse](response, StatusCode(200))
    )

  def repoApplyDiffPatch(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: contract.ApplyDiffPatchFileOptions
  ): GiteaRequest[contract.FileResponse] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoApplyDiffPatch,
      List("repos", owner, repo, "diffpatch"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.FileResponse](response, StatusCode(200))
    )

  def repoGetEditorConfig(
      config: GiteaConfig,
      owner: String,
      repo: String,
      filepath: String,
      ref: Option[String] = None
  ): GiteaRequest[String] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoGetEditorConfig,
      List("repos", owner, repo, "editorconfig", filepath),
      List(ref.map(value => ("ref", value))).flatten,
      None,
      response => GiteaResponseMapper.decodeStringAt(response, StatusCode.Ok)
    )

  def repoGetFileContents(
      config: GiteaConfig,
      owner: String,
      repo: String,
      ref: Option[String] = None,
      body: String
  ): GiteaRequest[Chunk[contract.ContentsResponse]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoGetFileContents,
      List("repos", owner, repo, "file-contents"),
      List(ref.map(value => ("ref", value)), Some(("body", body))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.ContentsResponse]](response, StatusCode(200))
    )

  def repoGetFileContentsPost(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: contract.GetFilesOptions,
      ref: Option[String] = None
  ): GiteaRequest[Chunk[contract.ContentsResponse]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoGetFileContentsPost,
      List("repos", owner, repo, "file-contents"),
      List(ref.map(value => ("ref", value))).flatten,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.ContentsResponse]](response, StatusCode(200))
    )

  def listForks(
      config: GiteaConfig,
      owner: String,
      repo: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.Repository]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.listForks,
      List("repos", owner, repo, "forks"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Repository]](response, StatusCode(200))
    )

  def repoListHooks(
      config: GiteaConfig,
      owner: String,
      repo: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.Hook]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoListHooks,
      List("repos", owner, repo, "hooks"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Hook]](response, StatusCode(200))
    )

  def repoCreateHook(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: contract.CreateHookOption
  ): GiteaRequest[contract.Hook] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoCreateHook,
      List("repos", owner, repo, "hooks"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Hook](response, StatusCode(201))
    )

  def repoGetHook(config: GiteaConfig, owner: String, repo: String, id: Long): GiteaRequest[contract.Hook] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoGetHook,
      List("repos", owner, repo, "hooks", id.toString),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.Hook](response, StatusCode(200))
    )

  def repoDeleteHook(config: GiteaConfig, owner: String, repo: String, id: Long): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoDeleteHook,
      List("repos", owner, repo, "hooks", id.toString),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def repoEditHook(
      config: GiteaConfig,
      owner: String,
      repo: String,
      id: Long,
      body: contract.EditHookOption
  ): GiteaRequest[contract.Hook] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoEditHook,
      List("repos", owner, repo, "hooks", id.toString),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Hook](response, StatusCode(200))
    )

  def repoTestHook(
      config: GiteaConfig,
      owner: String,
      repo: String,
      id: Long,
      ref: Option[String] = None
  ): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoTestHook,
      List("repos", owner, repo, "hooks", id.toString, "tests"),
      List(ref.map(value => ("ref", value))).flatten,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def repoGetIssueConfig(config: GiteaConfig, owner: String, repo: String): GiteaRequest[contract.IssueConfig] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoGetIssueConfig,
      List("repos", owner, repo, "issue_config"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.IssueConfig](response, StatusCode(200))
    )

  def repoValidateIssueConfig(
      config: GiteaConfig,
      owner: String,
      repo: String
  ): GiteaRequest[contract.IssueConfigValidation] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoValidateIssueConfig,
      List("repos", owner, repo, "issue_config", "validate"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.IssueConfigValidation](response, StatusCode(200))
    )

  def repoGetIssueTemplates(
      config: GiteaConfig,
      owner: String,
      repo: String
  ): GiteaRequest[Chunk[contract.IssueTemplate]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoGetIssueTemplates,
      List("repos", owner, repo, "issue_templates"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.IssueTemplate]](response, StatusCode(200))
    )

  def repoListKeys(
      config: GiteaConfig,
      owner: String,
      repo: String,
      keyId: Option[Int] = None,
      fingerprint: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.DeployKey]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoListKeys,
      List("repos", owner, repo, "keys"),
      List(
        keyId.map(value => ("key_id", value.toString)),
        fingerprint.map(value => ("fingerprint", value)),
        page.map(value => ("page", value.toString)),
        limit.map(value => ("limit", value.toString))
      ).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.DeployKey]](response, StatusCode(200))
    )

  def repoCreateKey(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: contract.CreateKeyOption
  ): GiteaRequest[contract.DeployKey] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoCreateKey,
      List("repos", owner, repo, "keys"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.DeployKey](response, StatusCode(201))
    )

  def repoGetKey(config: GiteaConfig, owner: String, repo: String, id: Long): GiteaRequest[contract.DeployKey] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoGetKey,
      List("repos", owner, repo, "keys", id.toString),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.DeployKey](response, StatusCode(200))
    )

  def repoDeleteKey(config: GiteaConfig, owner: String, repo: String, id: Long): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoDeleteKey,
      List("repos", owner, repo, "keys", id.toString),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def issueListLabels(
      config: GiteaConfig,
      owner: String,
      repo: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.Label]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.issueListLabels,
      List("repos", owner, repo, "labels"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Label]](response, StatusCode(200))
    )

  def issueCreateLabel(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: contract.CreateLabelOption
  ): GiteaRequest[contract.Label] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.issueCreateLabel,
      List("repos", owner, repo, "labels"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Label](response, StatusCode(201))
    )

  def issueGetLabel(config: GiteaConfig, owner: String, repo: String, id: Long): GiteaRequest[contract.Label] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.issueGetLabel,
      List("repos", owner, repo, "labels", id.toString),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.Label](response, StatusCode(200))
    )

  def issueDeleteLabel(config: GiteaConfig, owner: String, repo: String, id: Long): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.issueDeleteLabel,
      List("repos", owner, repo, "labels", id.toString),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def issueEditLabel(
      config: GiteaConfig,
      owner: String,
      repo: String,
      id: Long,
      body: contract.EditLabelOption
  ): GiteaRequest[contract.Label] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.issueEditLabel,
      List("repos", owner, repo, "labels", id.toString),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Label](response, StatusCode(200))
    )

  def repoGetLicenses(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Chunk[String]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoGetLicenses,
      List("repos", owner, repo, "licenses"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[String]](response, StatusCode(200))
    )

  def repoMergeUpstream(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: contract.MergeUpstreamRequest
  ): GiteaRequest[contract.MergeUpstreamResponse] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoMergeUpstream,
      List("repos", owner, repo, "merge-upstream"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.MergeUpstreamResponse](response, StatusCode(200))
    )

  def issueGetMilestonesList(
      config: GiteaConfig,
      owner: String,
      repo: String,
      state: Option[String] = None,
      name: Option[String] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.Milestone]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.issueGetMilestonesList,
      List("repos", owner, repo, "milestones"),
      List(
        state.map(value => ("state", value)),
        name.map(value => ("name", value)),
        page.map(value => ("page", value.toString)),
        limit.map(value => ("limit", value.toString))
      ).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.Milestone]](response, StatusCode(200))
    )

  def issueCreateMilestone(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: contract.CreateMilestoneOption
  ): GiteaRequest[contract.Milestone] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.issueCreateMilestone,
      List("repos", owner, repo, "milestones"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Milestone](response, StatusCode(201))
    )

  def issueGetMilestone(
      config: GiteaConfig,
      owner: String,
      repo: String,
      id: String
  ): GiteaRequest[contract.Milestone] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.issueGetMilestone,
      List("repos", owner, repo, "milestones", id),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.Milestone](response, StatusCode(200))
    )

  def issueDeleteMilestone(config: GiteaConfig, owner: String, repo: String, id: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.issueDeleteMilestone,
      List("repos", owner, repo, "milestones", id),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def issueEditMilestone(
      config: GiteaConfig,
      owner: String,
      repo: String,
      id: String,
      body: contract.EditMilestoneOption
  ): GiteaRequest[contract.Milestone] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.issueEditMilestone,
      List("repos", owner, repo, "milestones", id),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Milestone](response, StatusCode(200))
    )

  def repoMirrorSync(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoMirrorSync,
      List("repos", owner, repo, "mirror-sync"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeUnitAt(response, Set(StatusCode(200)))
    )

  def repoListPushMirrors(
      config: GiteaConfig,
      owner: String,
      repo: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.PushMirror]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoListPushMirrors,
      List("repos", owner, repo, "push_mirrors"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.PushMirror]](response, StatusCode(200))
    )

  def repoAddPushMirror(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: contract.CreatePushMirrorOption
  ): GiteaRequest[contract.PushMirror] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoAddPushMirror,
      List("repos", owner, repo, "push_mirrors"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.PushMirror](response, StatusCode(200))
    )

  def repoPushMirrorSync(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoPushMirrorSync,
      List("repos", owner, repo, "push_mirrors-sync"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeUnitAt(response, Set(StatusCode(200)))
    )

  def repoGetPushMirrorByRemoteName(
      config: GiteaConfig,
      owner: String,
      repo: String,
      name: String
  ): GiteaRequest[contract.PushMirror] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoGetPushMirrorByRemoteName,
      List("repos", owner, repo, "push_mirrors", name),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.PushMirror](response, StatusCode(200))
    )

  def repoDeletePushMirror(config: GiteaConfig, owner: String, repo: String, name: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoDeletePushMirror,
      List("repos", owner, repo, "push_mirrors", name),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def repoSigningKeySSH(config: GiteaConfig, owner: String, repo: String): GiteaRequest[String] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoSigningKeySSH,
      List("repos", owner, repo, "signing-key.pub"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeStringAt(response, StatusCode(200)),
      accept = Accept.TextPlain
    )

  def userCurrentCheckSubscription(config: GiteaConfig, owner: String, repo: String): GiteaRequest[contract.WatchInfo] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentCheckSubscription,
      List("repos", owner, repo, "subscription"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.WatchInfo](response, StatusCode(200))
    )

  def userCurrentPutSubscription(config: GiteaConfig, owner: String, repo: String): GiteaRequest[contract.WatchInfo] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentPutSubscription,
      List("repos", owner, repo, "subscription"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.WatchInfo](response, StatusCode(200))
    )

  def userCurrentDeleteSubscription(config: GiteaConfig, owner: String, repo: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userCurrentDeleteSubscription,
      List("repos", owner, repo, "subscription"),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def repoCreateTag(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: contract.CreateTagOption
  ): GiteaRequest[contract.Tag] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoCreateTag,
      List("repos", owner, repo, "tags"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Tag](response, StatusCode(200))
    )

  def repoDeleteTag(config: GiteaConfig, owner: String, repo: String, tag: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoDeleteTag,
      List("repos", owner, repo, "tags", tag),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def repoAddTeam(config: GiteaConfig, owner: String, repo: String, team: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoAddTeam,
      List("repos", owner, repo, "teams", team),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def repoDeleteTeam(config: GiteaConfig, owner: String, repo: String, team: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoDeleteTeam,
      List("repos", owner, repo, "teams", team),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def repoTrackedTimes(
      config: GiteaConfig,
      owner: String,
      repo: String,
      user: Option[String] = None,
      since: Option[Instant] = None,
      before: Option[Instant] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.TrackedTime]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoTrackedTimes,
      List("repos", owner, repo, "times"),
      List(
        user.map(value => ("user", value)),
        since.map(value => ("since", value.toString)),
        before.map(value => ("before", value.toString)),
        page.map(value => ("page", value.toString)),
        limit.map(value => ("limit", value.toString))
      ).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.TrackedTime]](response, StatusCode(200))
    )

  def userTrackedTimes(
      config: GiteaConfig,
      owner: String,
      repo: String,
      user: String
  ): GiteaRequest[Chunk[contract.TrackedTime]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.userTrackedTimes,
      List("repos", owner, repo, "times", user),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.TrackedTime]](response, StatusCode(200))
    )

  def repoUpdateTopics(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: contract.RepoTopicOptions
  ): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoUpdateTopics,
      List("repos", owner, repo, "topics"),
      Nil,
      Some(body.toJson),
      GiteaResponseMapper.decodeNoContent
    )

  def repoAddTopic(config: GiteaConfig, owner: String, repo: String, topic: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoAddTopic,
      List("repos", owner, repo, "topics", topic),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def repoDeleteTopic(config: GiteaConfig, owner: String, repo: String, topic: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoDeleteTopic,
      List("repos", owner, repo, "topics", topic),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def repoCreateWikiPage(
      config: GiteaConfig,
      owner: String,
      repo: String,
      body: contract.CreateWikiPageOptions
  ): GiteaRequest[contract.WikiPage] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoCreateWikiPage,
      List("repos", owner, repo, "wiki", "new"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.WikiPage](response, StatusCode(201))
    )

  def repoGetWikiPage(
      config: GiteaConfig,
      owner: String,
      repo: String,
      pageName: String
  ): GiteaRequest[contract.WikiPage] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoGetWikiPage,
      List("repos", owner, repo, "wiki", "page", pageName),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.WikiPage](response, StatusCode(200))
    )

  def repoDeleteWikiPage(config: GiteaConfig, owner: String, repo: String, pageName: String): GiteaRequest[Unit] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoDeleteWikiPage,
      List("repos", owner, repo, "wiki", "page", pageName),
      Nil,
      None,
      GiteaResponseMapper.decodeNoContent
    )

  def repoEditWikiPage(
      config: GiteaConfig,
      owner: String,
      repo: String,
      pageName: String,
      body: contract.CreateWikiPageOptions
  ): GiteaRequest[contract.WikiPage] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoEditWikiPage,
      List("repos", owner, repo, "wiki", "page", pageName),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.WikiPage](response, StatusCode(200))
    )

  def repoGetWikiPages(
      config: GiteaConfig,
      owner: String,
      repo: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[Chunk[contract.WikiPageMetaData]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoGetWikiPages,
      List("repos", owner, repo, "wiki", "pages"),
      List(page.map(value => ("page", value.toString)), limit.map(value => ("limit", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.WikiPageMetaData]](response, StatusCode(200))
    )

  def repoGetWikiPageRevisions(
      config: GiteaConfig,
      owner: String,
      repo: String,
      pageName: String,
      page: Option[Int] = None
  ): GiteaRequest[contract.WikiCommitList] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoGetWikiPageRevisions,
      List("repos", owner, repo, "wiki", "revisions", pageName),
      List(page.map(value => ("page", value.toString))).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.WikiCommitList](response, StatusCode(200))
    )

  def generateRepo(
      config: GiteaConfig,
      templateOwner: String,
      templateRepo: String,
      body: contract.GenerateRepoOption
  ): GiteaRequest[contract.Repository] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.generateRepo,
      List("repos", templateOwner, templateRepo, "generate"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeJsonAt[contract.Repository](response, StatusCode(201))
    )
