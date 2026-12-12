package io.worxbend.gitea4s.model

import java.time.Instant
import zio.json.*
import zio.json.ast.Json

final case class Repository(
    id: Option[Long] = None,
    owner: Option[User] = None,
    name: Option[String] = None,
    @jsonField("full_name") fullName: Option[String] = None,
    description: Option[String] = None,
    @jsonField("private") isPrivate: Option[Boolean] = None,
    fork: Option[Boolean] = None,
    empty: Option[Boolean] = None,
    archived: Option[Boolean] = None,
    mirror: Option[Boolean] = None,
    template: Option[Boolean] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("clone_url") cloneUrl: Option[String] = None,
    @jsonField("ssh_url") sshUrl: Option[String] = None,
    @jsonField("default_branch") defaultBranch: Option[String] = None,
    language: Option[String] = None,
    size: Option[Long] = None,
    @jsonField("stars_count") starsCount: Option[Long] = None,
    @jsonField("forks_count") forksCount: Option[Long] = None,
    @jsonField("watchers_count") watchersCount: Option[Long] = None,
    @jsonField("open_issues_count") openIssuesCount: Option[Long] = None,
    permissions: Option[Permission] = None,
    topics: Option[List[String]] = None,
    @jsonField("object_format_name") objectFormatName: Option[ObjectFormatName] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    url: Option[String] = None,
    @jsonField("allow_fast_forward_only_merge") allowFastForwardOnlyMerge: Option[Boolean] = None,
    @jsonField("allow_manual_merge") allowManualMerge: Option[Boolean] = None,
    @jsonField("allow_merge_commits") allowMergeCommits: Option[Boolean] = None,
    @jsonField("allow_merge_update") allowMergeUpdate: Option[Boolean] = None,
    @jsonField("allow_rebase") allowRebase: Option[Boolean] = None,
    @jsonField("allow_rebase_explicit") allowRebaseExplicit: Option[Boolean] = None,
    @jsonField("allow_rebase_update") allowRebaseUpdate: Option[Boolean] = None,
    @jsonField("allow_squash_merge") allowSquashMerge: Option[Boolean] = None,
    @jsonField("archived_at") archivedAt: Option[Instant] = None,
    @jsonField("autodetect_manual_merge") autodetectManualMerge: Option[Boolean] = None,
    @jsonField("avatar_url") avatarUrl: Option[String] = None,
    @jsonField("branch_count") branchCount: Option[Long] = None,
    @jsonField("default_allow_maintainer_edit") defaultAllowMaintainerEdit: Option[Boolean] = None,
    @jsonField("default_delete_branch_after_merge") defaultDeleteBranchAfterMerge: Option[Boolean] = None,
    @jsonField("default_merge_style") defaultMergeStyle: Option[String] = None,
    @jsonField("default_target_branch") defaultTargetBranch: Option[String] = None,
    @jsonField("default_update_style") defaultUpdateStyle: Option[String] = None,
    /** Read shape, with contract field names; [[ExternalTracker]] is the edit-request counterpart. */
    @jsonField("external_tracker") externalTracker: Option[contract.ExternalTracker] = None,
    /** Read shape, with contract field names; [[ExternalWiki]] is the edit-request counterpart. */
    @jsonField("external_wiki") externalWiki: Option[contract.ExternalWiki] = None,
    @jsonField("has_actions") hasActions: Option[Boolean] = None,
    @jsonField("has_code") hasCode: Option[Boolean] = None,
    @jsonField("has_issues") hasIssues: Option[Boolean] = None,
    @jsonField("has_packages") hasPackages: Option[Boolean] = None,
    @jsonField("has_projects") hasProjects: Option[Boolean] = None,
    @jsonField("has_pull_requests") hasPullRequests: Option[Boolean] = None,
    @jsonField("has_releases") hasReleases: Option[Boolean] = None,
    @jsonField("has_wiki") hasWiki: Option[Boolean] = None,
    @jsonField("ignore_whitespace_conflicts") ignoreWhitespaceConflicts: Option[Boolean] = None,
    internal: Option[Boolean] = None,
    /** Read shape, with contract field names; [[InternalTracker]] is the edit-request counterpart. */
    @jsonField("internal_tracker") internalTracker: Option[contract.InternalTracker] = None,
    @jsonField("languages_url") languagesUrl: Option[String] = None,
    licenses: Option[List[String]] = None,
    link: Option[String] = None,
    @jsonField("mirror_interval") mirrorInterval: Option[String] = None,
    @jsonField("mirror_last_sync_at") mirrorLastSyncAt: Option[Instant] = None,
    @jsonField("mirror_updated") mirrorUpdated: Option[Instant] = None,
    @jsonField("open_pr_counter") openPrCounter: Option[Long] = None,
    @jsonField("original_url") originalUrl: Option[String] = None,
    parent: Option[contract.Repository] = None,
    @jsonField("projects_mode") projectsMode: Option[String] = None,
    @jsonField("release_counter") releaseCounter: Option[Long] = None,
    @jsonField("repo_transfer") repoTransfer: Option[contract.RepoTransfer] = None,
    website: Option[String] = None
)

object Repository:
  given JsonCodec[Repository] = DeriveJsonCodec.gen[Repository]

final case class RepositoryMeta(
    id: Option[Long] = None,
    owner: Option[String] = None,
    name: Option[String] = None,
    @jsonField("full_name") fullName: Option[String] = None
)

object RepositoryMeta:
  given JsonCodec[RepositoryMeta] = DeriveJsonCodec.gen[RepositoryMeta]

final case class TopicNames(
    topics: Option[List[String]] = None
)

object TopicNames:
  given JsonCodec[TopicNames] = DeriveJsonCodec.gen[TopicNames]

final case class WatchInfo(
    @jsonField("created_at") createdAt: Option[Instant] = None,
    ignored: Option[Boolean] = None,
    reason: Option[String] = None,
    @jsonField("repository_url") repositoryUrl: Option[String] = None,
    subscribed: Option[Boolean] = None,
    url: Option[String] = None
)

object WatchInfo:
  private val encoder: JsonEncoder[WatchInfo] =
    DeriveJsonEncoder.gen[WatchInfo]

  private val decoder: JsonDecoder[WatchInfo] =
    summon[JsonDecoder[contract.WatchInfo]].map { wire =>
      WatchInfo(
        createdAt = wire.createdAt,
        ignored = wire.ignored,
        reason = normalizeReason(wire.reason),
        repositoryUrl = wire.repositoryUrl,
        subscribed = wire.subscribed,
        url = wire.url
      )
    }

  // Gitea emits `{}` for an empty interface{} reason rather than null or an omitted field.
  private def normalizeReason(reason: Option[Json]): Option[String] =
    reason match
      case None | Some(Json.Null) => None
      case Some(Json.Str(value)) => Some(value)
      case Some(Json.Obj(fields)) if fields.isEmpty => None
      case Some(other) => Some(other.toJson)

  given JsonCodec[WatchInfo] =
    JsonCodec(encoder, decoder)

/** Git object hash format of a repository (`object_format_name`).
  *
  * Decoding is lenient in `Option` fields (an unknown value reads as `None`) and strict elsewhere.
  */
enum ObjectFormatName(val jsonValue: String):
  case Sha1 extends ObjectFormatName("sha1")
  case Sha256 extends ObjectFormatName("sha256")

object ObjectFormatName:
  private val json = JsonValueLookup(ObjectFormatName.values, "object format name", _.jsonValue)

  /** Strict: an unknown value is a `Left` naming the label, for write positions; `Option` fields read it as `None`. */
  def fromString(value: String): Either[String, ObjectFormatName] = json.fromString(value)

  given JsonCodec[ObjectFormatName] = json.codec

  /** Unknown values read as `None` so new server values do not fail decoding. */
  given JsonDecoder[Option[ObjectFormatName]] = json.lenientOptionDecoder

/** Commit-signature trust model for a new repository (`trust_model`); unknown values fail to decode. */
enum RepoTrustModel(val jsonValue: String):
  case Default extends RepoTrustModel("default")
  case Collaborator extends RepoTrustModel("collaborator")
  case Committer extends RepoTrustModel("committer")
  case CollaboratorCommitter extends RepoTrustModel("collaboratorcommitter")

object RepoTrustModel:
  private val json = JsonValueLookup(RepoTrustModel.values, "repository trust model", _.jsonValue)

  /** Strict: an unknown value is a `Left` naming the label; write-only, so `Option` fields stay strict too. */
  def fromString(value: String): Either[String, RepoTrustModel] = json.fromString(value)

  given JsonCodec[RepoTrustModel] = json.codec
