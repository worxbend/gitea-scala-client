package io.worxbend.gitea4s.model.contract

import zio.json.*

/** EditRepoOption options when editing a repository's properties
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.EditRepoOption`.
  *
  * @param allowFastForwardOnlyMerge either `true` to allow fast-forward-only merging pull requests, or `false` to
  *   prevent fast-forward-only merging.
  * @param allowManualMerge either `true` to allow mark pr as merged manually, or `false` to prevent it.
  * @param allowMergeCommits either `true` to allow merging pull requests with a merge commit, or `false` to prevent
  *   merging pull requests with merge commits.
  * @param allowMergeUpdate either `true` to allow updating pull request branch by merge, or `false` to prevent it.
  * @param allowRebase either `true` to allow rebase-merging pull requests, or `false` to prevent rebase-merging.
  * @param allowRebaseExplicit either `true` to allow rebase with explicit merge commits (--no-ff), or `false` to
  *   prevent rebase with explicit merge commits.
  * @param allowRebaseUpdate either `true` to allow updating pull request branch by rebase, or `false` to prevent it.
  * @param allowSquashMerge either `true` to allow squash-merging pull requests, or `false` to prevent squash-merging.
  * @param archived set to `true` to archive this repository.
  * @param autodetectManualMerge either `true` to enable AutodetectManualMerge, or `false` to prevent it. Note: In some
  *   special cases, misjudgments can occur.
  * @param defaultAllowMaintainerEdit set to `true` to allow edits from maintainers by default
  * @param defaultBranch sets the default branch for this repository.
  * @param defaultDeleteBranchAfterMerge set to `true` to delete pr branch after merge by default
  * @param defaultMergeStyle set to a merge style to be used by this repository: "merge", "rebase", "rebase-merge",
  *   "squash", or "fast-forward-only".
  * @param defaultUpdateStyle set to an update style to be used by this repository: "merge" or "rebase".
  * @param description a short description of the repository.
  * @param enablePrune enable prune - remove obsolete remote-tracking references when mirroring
  * @param hasActions either `true` to enable actions unit, or `false` to disable them.
  * @param hasCode either `true` to enable code for this repository or `false` to disable it.
  * @param hasIssues either `true` to enable issues for this repository or `false` to disable them.
  * @param hasPackages either `true` to enable packages unit, or `false` to disable them.
  * @param hasProjects either `true` to enable project unit, or `false` to disable them.
  * @param hasPullRequests either `true` to allow pull requests, or `false` to prevent pull request.
  * @param hasReleases either `true` to enable releases unit, or `false` to disable them.
  * @param hasWiki either `true` to enable the wiki for this repository or `false` to disable it.
  * @param ignoreWhitespaceConflicts either `true` to ignore whitespace for conflicts, or `false` to not ignore
  *   whitespace.
  * @param mirrorInterval set to a string like `8h30m0s` to set the mirror interval time
  * @param mirrorPassword authentication password for the remote repository (mirrors)
  * @param mirrorToken authentication token for the remote repository (mirrors)
  * @param mirrorUsername authentication username for the remote repository (mirrors)
  * @param name name of the repository
  * @param private either `true` to make the repository private or `false` to make it public. Note: you will get a 422
  *   error if the organization restricts changing repository visibility to organization owners and a non-owner tries to
  *   change the value of private.
  * @param projectsMode `repo` to only allow repo-level projects, `owner` to only allow owner projects, `all` to allow
  *   both.
  * @param template either `true` to make this repository a template or `false` to make it a normal repository
  * @param website a URL with more information about the repository.
  */
final case class EditRepoOption(
    @jsonField("allow_fast_forward_only_merge") allowFastForwardOnlyMerge: Option[Boolean] = None,
    @jsonField("allow_manual_merge") allowManualMerge: Option[Boolean] = None,
    @jsonField("allow_merge_commits") allowMergeCommits: Option[Boolean] = None,
    @jsonField("allow_merge_update") allowMergeUpdate: Option[Boolean] = None,
    @jsonField("allow_rebase") allowRebase: Option[Boolean] = None,
    @jsonField("allow_rebase_explicit") allowRebaseExplicit: Option[Boolean] = None,
    @jsonField("allow_rebase_update") allowRebaseUpdate: Option[Boolean] = None,
    @jsonField("allow_squash_merge") allowSquashMerge: Option[Boolean] = None,
    @jsonField("archived") archived: Option[Boolean] = None,
    @jsonField("autodetect_manual_merge") autodetectManualMerge: Option[Boolean] = None,
    @jsonField("default_allow_maintainer_edit") defaultAllowMaintainerEdit: Option[Boolean] = None,
    @jsonField("default_branch") defaultBranch: Option[String] = None,
    @jsonField("default_delete_branch_after_merge") defaultDeleteBranchAfterMerge: Option[Boolean] = None,
    @jsonField("default_merge_style") defaultMergeStyle: Option[String] = None,
    @jsonField("default_update_style") defaultUpdateStyle: Option[String] = None,
    @jsonField("description") description: Option[String] = None,
    @jsonField("enable_prune") enablePrune: Option[Boolean] = None,
    @jsonField("external_tracker") externalTracker: Option[ExternalTracker] = None,
    @jsonField("external_wiki") externalWiki: Option[ExternalWiki] = None,
    @jsonField("has_actions") hasActions: Option[Boolean] = None,
    @jsonField("has_code") hasCode: Option[Boolean] = None,
    @jsonField("has_issues") hasIssues: Option[Boolean] = None,
    @jsonField("has_packages") hasPackages: Option[Boolean] = None,
    @jsonField("has_projects") hasProjects: Option[Boolean] = None,
    @jsonField("has_pull_requests") hasPullRequests: Option[Boolean] = None,
    @jsonField("has_releases") hasReleases: Option[Boolean] = None,
    @jsonField("has_wiki") hasWiki: Option[Boolean] = None,
    @jsonField("ignore_whitespace_conflicts") ignoreWhitespaceConflicts: Option[Boolean] = None,
    @jsonField("internal_tracker") internalTracker: Option[InternalTracker] = None,
    @jsonField("mirror_interval") mirrorInterval: Option[String] = None,
    @jsonField("mirror_password") mirrorPassword: Option[String] = None,
    @jsonField("mirror_token") mirrorToken: Option[String] = None,
    @jsonField("mirror_username") mirrorUsername: Option[String] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("private") `private`: Option[Boolean] = None,
    @jsonField("projects_mode") projectsMode: Option[String] = None,
    @jsonField("template") template: Option[Boolean] = None,
    @jsonField("website") website: Option[String] = None
):
  override def toString: String = "EditRepoOption(<redacted>)"

object EditRepoOption:
  given JsonCodec[EditRepoOption] = DeriveJsonCodec.gen[EditRepoOption]
