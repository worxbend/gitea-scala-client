package io.worxbend.gitea4s.model

import zio.json.*
import zio.json.ast.Json

private[model] object JsonFieldNames:
  val branchProtectionSharedFields: Set[String] = Set(
    "approvals_whitelist_teams", "approvals_whitelist_username", "block_admin_merge_override",
    "block_on_official_review_requests", "block_on_outdated_branch", "block_on_rejected_reviews",
    "bypass_allowlist_teams", "bypass_allowlist_usernames", "dismiss_stale_approvals",
    "enable_approvals_whitelist", "enable_bypass_allowlist", "enable_force_push", "enable_force_push_allowlist",
    "enable_merge_whitelist", "enable_push", "enable_push_whitelist", "enable_status_check",
    "force_push_allowlist_deploy_keys", "force_push_allowlist_teams", "force_push_allowlist_usernames",
    "ignore_stale_approvals", "merge_whitelist_teams", "merge_whitelist_usernames", "priority",
    "protected_file_patterns", "push_whitelist_deploy_keys", "push_whitelist_teams",
    "push_whitelist_usernames", "require_signed_commits", "required_approvals",
    "status_check_contexts", "unprotected_file_patterns"
  )

  def topLevel(json: String): Either[String, List[String]] =
    json.fromJson[Json].flatMap {
      case obj: Json.Obj => Right(obj.keys.toList)
      case other         => Left(s"expected object JSON, got ${other.getClass.getSimpleName}")
    }

  def topLevelSet(json: String): Either[String, Set[String]] =
    topLevel(json).map(_.toSet)
