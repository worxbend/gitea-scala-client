package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** Repository represents a repository
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.Repository`.
  *
  * @param objectFormatName ObjectFormatName of the underlying git repository sha1 ObjectFormatSHA1 sha256
  *   ObjectFormatSHA256. Allowed values: `sha1`, `sha256`.
  */
final case class Repository(
    @jsonField("allow_fast_forward_only_merge") allowFastForwardOnlyMerge: Option[Boolean] = None,
    @jsonField("allow_manual_merge") allowManualMerge: Option[Boolean] = None,
    @jsonField("allow_merge_commits") allowMergeCommits: Option[Boolean] = None,
    @jsonField("allow_merge_update") allowMergeUpdate: Option[Boolean] = None,
    @jsonField("allow_rebase") allowRebase: Option[Boolean] = None,
    @jsonField("allow_rebase_explicit") allowRebaseExplicit: Option[Boolean] = None,
    @jsonField("allow_rebase_update") allowRebaseUpdate: Option[Boolean] = None,
    @jsonField("allow_squash_merge") allowSquashMerge: Option[Boolean] = None,
    archived: Option[Boolean] = None,
    @jsonField("archived_at") archivedAt: Option[Instant] = None,
    @jsonField("autodetect_manual_merge") autodetectManualMerge: Option[Boolean] = None,
    @jsonField("avatar_url") avatarUrl: Option[String] = None,
    @jsonField("branch_count") branchCount: Option[Long] = None,
    @jsonField("clone_url") cloneUrl: Option[String] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("default_allow_maintainer_edit") defaultAllowMaintainerEdit: Option[Boolean] = None,
    @jsonField("default_branch") defaultBranch: Option[String] = None,
    @jsonField("default_delete_branch_after_merge") defaultDeleteBranchAfterMerge: Option[Boolean] = None,
    @jsonField("default_merge_style") defaultMergeStyle: Option[String] = None,
    @jsonField("default_target_branch") defaultTargetBranch: Option[String] = None,
    @jsonField("default_update_style") defaultUpdateStyle: Option[String] = None,
    description: Option[String] = None,
    empty: Option[Boolean] = None,
    @jsonField("external_tracker") externalTracker: Option[ExternalTracker] = None,
    @jsonField("external_wiki") externalWiki: Option[ExternalWiki] = None,
    fork: Option[Boolean] = None,
    @jsonField("forks_count") forksCount: Option[Long] = None,
    @jsonField("full_name") fullName: Option[String] = None,
    @jsonField("has_actions") hasActions: Option[Boolean] = None,
    @jsonField("has_code") hasCode: Option[Boolean] = None,
    @jsonField("has_issues") hasIssues: Option[Boolean] = None,
    @jsonField("has_packages") hasPackages: Option[Boolean] = None,
    @jsonField("has_projects") hasProjects: Option[Boolean] = None,
    @jsonField("has_pull_requests") hasPullRequests: Option[Boolean] = None,
    @jsonField("has_releases") hasReleases: Option[Boolean] = None,
    @jsonField("has_wiki") hasWiki: Option[Boolean] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    id: Option[Long] = None,
    @jsonField("ignore_whitespace_conflicts") ignoreWhitespaceConflicts: Option[Boolean] = None,
    internal: Option[Boolean] = None,
    @jsonField("internal_tracker") internalTracker: Option[InternalTracker] = None,
    language: Option[String] = None,
    @jsonField("languages_url") languagesUrl: Option[String] = None,
    licenses: Option[List[String]] = None,
    link: Option[String] = None,
    mirror: Option[Boolean] = None,
    @jsonField("mirror_interval") mirrorInterval: Option[String] = None,
    @jsonField("mirror_last_sync_at") mirrorLastSyncAt: Option[Instant] = None,
    @jsonField("mirror_updated") mirrorUpdated: Option[Instant] = None,
    name: Option[String] = None,
    @jsonField("object_format_name") objectFormatName: Option[String] = None,
    @jsonField("open_issues_count") openIssuesCount: Option[Long] = None,
    @jsonField("open_pr_counter") openPrCounter: Option[Long] = None,
    @jsonField("original_url") originalUrl: Option[String] = None,
    owner: Option[User] = None,
    parent: Option[Repository] = None,
    permissions: Option[Permission] = None,
    `private`: Option[Boolean] = None,
    @jsonField("projects_mode") projectsMode: Option[String] = None,
    @jsonField("release_counter") releaseCounter: Option[Long] = None,
    @jsonField("repo_transfer") repoTransfer: Option[RepoTransfer] = None,
    size: Option[Long] = None,
    @jsonField("ssh_url") sshUrl: Option[String] = None,
    @jsonField("stars_count") starsCount: Option[Long] = None,
    template: Option[Boolean] = None,
    topics: Option[List[String]] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    url: Option[String] = None,
    @jsonField("watchers_count") watchersCount: Option[Long] = None,
    website: Option[String] = None
)

object Repository:
  given JsonCodec[Repository] = DeriveJsonCodec.gen[Repository]
