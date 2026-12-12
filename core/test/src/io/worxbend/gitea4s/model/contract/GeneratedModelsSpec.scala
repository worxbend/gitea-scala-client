package io.worxbend.gitea4s.model.contract

import zio.json.*
import zio.json.ast.Json
import zio.test.*

object GeneratedModelsSpec extends ZIOSpecDefault:
  private def roundTripFields[A: JsonCodec](json: String): Option[Set[String]] =
    json.fromJson[A].toOption.flatMap(_.toJson.fromJson[Json].toOption).collect {
      case Json.Obj(values) => values.map(_._1).toSet
    }

  def spec: Spec[Any, Any] =
    suite("every current-contract model round-trips all declared fields")(
      test("APIError") {
        val json = "{\"message\":\"example\",\"url\":\"example\"}"
        val decoded = json.fromJson[APIError]
        val expected = Set("message", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[APIError]) == decoded,
          roundTripFields[APIError](json).contains(expected)
        )
      },
      test("AccessToken") {
        val json = "{\"created_at\":\"2026-09-29T00:00:00Z\",\"id\":3,\"last_used_at\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"scopes\":[\"example\"],\"sha1\":\"example\",\"token_last_eight\":\"example\"}"
        val decoded = json.fromJson[AccessToken]
        val expected = Set("created_at", "id", "last_used_at", "name", "scopes", "sha1", "token_last_eight")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[AccessToken]) == decoded,
          roundTripFields[AccessToken](json).contains(expected)
        )
      },
      test("ActionArtifact") {
        val json = "{\"archive_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"expired\":false,\"expires_at\":\"2026-09-29T00:00:00Z\",\"id\":3,\"name\":\"example\",\"size_in_bytes\":3,\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"workflow_run\":{\"actor\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"completed_at\":\"2026-09-29T00:00:00Z\",\"conclusion\":\"example\",\"display_title\":\"example\",\"event\":\"example\",\"head_branch\":\"example\",\"head_repository\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"head_sha\":\"example\",\"html_url\":\"example\",\"id\":3,\"path\":\"example\",\"previous_attempt_url\":\"example\",\"pull_requests\":[{\"base\":{\"ref\":\"example\",\"repo\":{\"id\":3,\"name\":\"example\",\"url\":\"example\"},\"sha\":\"example\"},\"head\":{\"ref\":\"example\",\"repo\":{\"id\":3,\"name\":\"example\",\"url\":\"example\"},\"sha\":\"example\"},\"id\":3,\"number\":3,\"url\":\"example\"}],\"repository\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"repository_id\":3,\"run_attempt\":3,\"run_number\":3,\"started_at\":\"2026-09-29T00:00:00Z\",\"status\":\"example\",\"trigger_actor\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"url\":\"example\"}}"
        val decoded = json.fromJson[ActionArtifact]
        val expected = Set(
          "archive_download_url", "created_at", "expired", "expires_at", "id", "name", "size_in_bytes", "updated_at",
          "url", "workflow_run"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ActionArtifact]) == decoded,
          roundTripFields[ActionArtifact](json).contains(expected)
        )
      },
      test("ActionArtifactsResponse") {
        val json = "{\"artifacts\":[{\"archive_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"expired\":false,\"expires_at\":\"2026-09-29T00:00:00Z\",\"id\":3,\"name\":\"example\",\"size_in_bytes\":3,\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"workflow_run\":{\"actor\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"completed_at\":\"2026-09-29T00:00:00Z\",\"conclusion\":\"example\",\"display_title\":\"example\",\"event\":\"example\",\"head_branch\":\"example\",\"head_repository\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"head_sha\":\"example\",\"html_url\":\"example\",\"id\":3,\"path\":\"example\",\"previous_attempt_url\":\"example\",\"pull_requests\":[{\"base\":{\"ref\":\"example\",\"repo\":{\"id\":3,\"name\":\"example\",\"url\":\"example\"},\"sha\":\"example\"},\"head\":{\"ref\":\"example\",\"repo\":{\"id\":3,\"name\":\"example\",\"url\":\"example\"},\"sha\":\"example\"},\"id\":3,\"number\":3,\"url\":\"example\"}],\"repository\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"repository_id\":3,\"run_attempt\":3,\"run_number\":3,\"started_at\":\"2026-09-29T00:00:00Z\",\"status\":\"example\",\"trigger_actor\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"url\":\"example\"}}],\"total_count\":3}"
        val decoded = json.fromJson[ActionArtifactsResponse]
        val expected = Set("artifacts", "total_count")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ActionArtifactsResponse]) == decoded,
          roundTripFields[ActionArtifactsResponse](json).contains(expected)
        )
      },
      test("ActionRunner") {
        val json = "{\"busy\":false,\"disabled\":false,\"ephemeral\":false,\"id\":3,\"labels\":[{\"id\":3,\"name\":\"example\",\"type\":\"example\"}],\"name\":\"example\",\"status\":\"example\"}"
        val decoded = json.fromJson[ActionRunner]
        val expected = Set("busy", "disabled", "ephemeral", "id", "labels", "name", "status")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ActionRunner]) == decoded,
          roundTripFields[ActionRunner](json).contains(expected)
        )
      },
      test("ActionRunnerLabel") {
        val json = "{\"id\":3,\"name\":\"example\",\"type\":\"example\"}"
        val decoded = json.fromJson[ActionRunnerLabel]
        val expected = Set("id", "name", "type")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ActionRunnerLabel]) == decoded,
          roundTripFields[ActionRunnerLabel](json).contains(expected)
        )
      },
      test("ActionRunnersResponse") {
        val json = "{\"runners\":[{\"busy\":false,\"disabled\":false,\"ephemeral\":false,\"id\":3,\"labels\":[{\"id\":3,\"name\":\"example\",\"type\":\"example\"}],\"name\":\"example\",\"status\":\"example\"}],\"total_count\":3}"
        val decoded = json.fromJson[ActionRunnersResponse]
        val expected = Set("runners", "total_count")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ActionRunnersResponse]) == decoded,
          roundTripFields[ActionRunnersResponse](json).contains(expected)
        )
      },
      test("ActionTask") {
        val json = "{\"created_at\":\"2026-09-29T00:00:00Z\",\"display_title\":\"example\",\"event\":\"example\",\"head_branch\":\"example\",\"head_sha\":\"example\",\"id\":3,\"name\":\"example\",\"run_number\":3,\"run_started_at\":\"2026-09-29T00:00:00Z\",\"status\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"workflow_id\":\"example\"}"
        val decoded = json.fromJson[ActionTask]
        val expected = Set(
          "created_at", "display_title", "event", "head_branch", "head_sha", "id", "name", "run_number",
          "run_started_at", "status", "updated_at", "url", "workflow_id"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ActionTask]) == decoded,
          roundTripFields[ActionTask](json).contains(expected)
        )
      },
      test("ActionTaskResponse") {
        val json = "{\"total_count\":3,\"workflow_runs\":[{\"created_at\":\"2026-09-29T00:00:00Z\",\"display_title\":\"example\",\"event\":\"example\",\"head_branch\":\"example\",\"head_sha\":\"example\",\"id\":3,\"name\":\"example\",\"run_number\":3,\"run_started_at\":\"2026-09-29T00:00:00Z\",\"status\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"workflow_id\":\"example\"}]}"
        val decoded = json.fromJson[ActionTaskResponse]
        val expected = Set("total_count", "workflow_runs")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ActionTaskResponse]) == decoded,
          roundTripFields[ActionTaskResponse](json).contains(expected)
        )
      },
      test("ActionVariable") {
        val json = "{\"data\":\"example\",\"description\":\"example\",\"name\":\"example\",\"owner_id\":3,\"repo_id\":3}"
        val decoded = json.fromJson[ActionVariable]
        val expected = Set("data", "description", "name", "owner_id", "repo_id")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ActionVariable]) == decoded,
          roundTripFields[ActionVariable](json).contains(expected)
        )
      },
      test("ActionWorkflow") {
        val json = "{\"badge_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"deleted_at\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":\"example\",\"name\":\"example\",\"path\":\"example\",\"state\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\"}"
        val decoded = json.fromJson[ActionWorkflow]
        val expected = Set("badge_url", "created_at", "deleted_at", "html_url", "id", "name", "path", "state", "updated_at", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ActionWorkflow]) == decoded,
          roundTripFields[ActionWorkflow](json).contains(expected)
        )
      },
      test("ActionWorkflowJob") {
        val json = "{\"completed_at\":\"2026-09-29T00:00:00Z\",\"conclusion\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"head_branch\":\"example\",\"head_sha\":\"example\",\"html_url\":\"example\",\"id\":3,\"labels\":[\"example\"],\"name\":\"example\",\"run_attempt\":3,\"run_id\":3,\"run_url\":\"example\",\"runner_id\":3,\"runner_name\":\"example\",\"started_at\":\"2026-09-29T00:00:00Z\",\"status\":\"example\",\"steps\":[{\"completed_at\":\"2026-09-29T00:00:00Z\",\"conclusion\":\"example\",\"name\":\"example\",\"number\":3,\"started_at\":\"2026-09-29T00:00:00Z\",\"status\":\"example\"}],\"url\":\"example\"}"
        val decoded = json.fromJson[ActionWorkflowJob]
        val expected = Set(
          "completed_at", "conclusion", "created_at", "head_branch", "head_sha", "html_url", "id", "labels", "name",
          "run_attempt", "run_id", "run_url", "runner_id", "runner_name", "started_at", "status", "steps", "url"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ActionWorkflowJob]) == decoded,
          roundTripFields[ActionWorkflowJob](json).contains(expected)
        )
      },
      test("ActionWorkflowJobsResponse") {
        val json = "{\"jobs\":[{\"completed_at\":\"2026-09-29T00:00:00Z\",\"conclusion\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"head_branch\":\"example\",\"head_sha\":\"example\",\"html_url\":\"example\",\"id\":3,\"labels\":[\"example\"],\"name\":\"example\",\"run_attempt\":3,\"run_id\":3,\"run_url\":\"example\",\"runner_id\":3,\"runner_name\":\"example\",\"started_at\":\"2026-09-29T00:00:00Z\",\"status\":\"example\",\"steps\":[{\"completed_at\":\"2026-09-29T00:00:00Z\",\"conclusion\":\"example\",\"name\":\"example\",\"number\":3,\"started_at\":\"2026-09-29T00:00:00Z\",\"status\":\"example\"}],\"url\":\"example\"}],\"total_count\":3}"
        val decoded = json.fromJson[ActionWorkflowJobsResponse]
        val expected = Set("jobs", "total_count")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ActionWorkflowJobsResponse]) == decoded,
          roundTripFields[ActionWorkflowJobsResponse](json).contains(expected)
        )
      },
      test("ActionWorkflowResponse") {
        val json = "{\"total_count\":3,\"workflows\":[{\"badge_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"deleted_at\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":\"example\",\"name\":\"example\",\"path\":\"example\",\"state\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\"}]}"
        val decoded = json.fromJson[ActionWorkflowResponse]
        val expected = Set("total_count", "workflows")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ActionWorkflowResponse]) == decoded,
          roundTripFields[ActionWorkflowResponse](json).contains(expected)
        )
      },
      test("ActionWorkflowRun") {
        val json = "{\"actor\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"completed_at\":\"2026-09-29T00:00:00Z\",\"conclusion\":\"example\",\"display_title\":\"example\",\"event\":\"example\",\"head_branch\":\"example\",\"head_repository\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"head_sha\":\"example\",\"html_url\":\"example\",\"id\":3,\"path\":\"example\",\"previous_attempt_url\":\"example\",\"pull_requests\":[{\"base\":{\"ref\":\"example\",\"repo\":{\"id\":3,\"name\":\"example\",\"url\":\"example\"},\"sha\":\"example\"},\"head\":{\"ref\":\"example\",\"repo\":{\"id\":3,\"name\":\"example\",\"url\":\"example\"},\"sha\":\"example\"},\"id\":3,\"number\":3,\"url\":\"example\"}],\"repository\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"repository_id\":3,\"run_attempt\":3,\"run_number\":3,\"started_at\":\"2026-09-29T00:00:00Z\",\"status\":\"example\",\"trigger_actor\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"url\":\"example\"}"
        val decoded = json.fromJson[ActionWorkflowRun]
        val expected = Set(
          "actor", "completed_at", "conclusion", "display_title", "event", "head_branch", "head_repository", "head_sha",
          "html_url", "id", "path", "previous_attempt_url", "pull_requests", "repository", "repository_id",
          "run_attempt", "run_number", "started_at", "status", "trigger_actor", "url"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ActionWorkflowRun]) == decoded,
          roundTripFields[ActionWorkflowRun](json).contains(expected)
        )
      },
      test("ActionWorkflowRunsResponse") {
        val json = "{\"total_count\":3,\"workflow_runs\":[{\"actor\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"completed_at\":\"2026-09-29T00:00:00Z\",\"conclusion\":\"example\",\"display_title\":\"example\",\"event\":\"example\",\"head_branch\":\"example\",\"head_repository\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"head_sha\":\"example\",\"html_url\":\"example\",\"id\":3,\"path\":\"example\",\"previous_attempt_url\":\"example\",\"pull_requests\":[{\"base\":{\"ref\":\"example\",\"repo\":{\"id\":3,\"name\":\"example\",\"url\":\"example\"},\"sha\":\"example\"},\"head\":{\"ref\":\"example\",\"repo\":{\"id\":3,\"name\":\"example\",\"url\":\"example\"},\"sha\":\"example\"},\"id\":3,\"number\":3,\"url\":\"example\"}],\"repository\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"repository_id\":3,\"run_attempt\":3,\"run_number\":3,\"started_at\":\"2026-09-29T00:00:00Z\",\"status\":\"example\",\"trigger_actor\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"url\":\"example\"}]}"
        val decoded = json.fromJson[ActionWorkflowRunsResponse]
        val expected = Set("total_count", "workflow_runs")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ActionWorkflowRunsResponse]) == decoded,
          roundTripFields[ActionWorkflowRunsResponse](json).contains(expected)
        )
      },
      test("ActionWorkflowStep") {
        val json = "{\"completed_at\":\"2026-09-29T00:00:00Z\",\"conclusion\":\"example\",\"name\":\"example\",\"number\":3,\"started_at\":\"2026-09-29T00:00:00Z\",\"status\":\"example\"}"
        val decoded = json.fromJson[ActionWorkflowStep]
        val expected = Set("completed_at", "conclusion", "name", "number", "started_at", "status")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ActionWorkflowStep]) == decoded,
          roundTripFields[ActionWorkflowStep](json).contains(expected)
        )
      },
      test("Activity") {
        val json = "{\"act_user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"act_user_id\":3,\"comment\":{\"assets\":[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}],\"body\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":3,\"issue_url\":\"example\",\"original_author\":\"example\",\"original_author_id\":3,\"pull_request_url\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}},\"comment_id\":3,\"content\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"id\":3,\"is_private\":false,\"op_type\":\"create_repo\",\"ref_name\":\"example\",\"repo\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"repo_id\":3,\"user_id\":3}"
        val decoded = json.fromJson[Activity]
        val expected = Set(
          "act_user", "act_user_id", "comment", "comment_id", "content", "created", "id", "is_private", "op_type",
          "ref_name", "repo", "repo_id", "user_id"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Activity]) == decoded,
          roundTripFields[Activity](json).contains(expected)
        )
      },
      test("AddCollaboratorOption") {
        val json = "{\"permission\":\"read\"}"
        val decoded = json.fromJson[AddCollaboratorOption]
        val expected = Set("permission")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[AddCollaboratorOption]) == decoded,
          roundTripFields[AddCollaboratorOption](json).contains(expected)
        )
      },
      test("AddTimeOption") {
        val json = "{\"created\":\"2026-09-29T00:00:00Z\",\"time\":3,\"user_name\":\"example\"}"
        val decoded = json.fromJson[AddTimeOption]
        val expected = Set("created", "time", "user_name")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[AddTimeOption]) == decoded,
          roundTripFields[AddTimeOption](json).contains(expected)
        )
      },
      test("AnnotatedTag") {
        val json = "{\"message\":\"example\",\"object\":{\"sha\":\"example\",\"type\":\"example\",\"url\":\"example\"},\"sha\":\"example\",\"tag\":\"example\",\"tagger\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"url\":\"example\",\"verification\":{\"payload\":\"example\",\"reason\":\"example\",\"signature\":\"example\",\"signer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"verified\":false}}"
        val decoded = json.fromJson[AnnotatedTag]
        val expected = Set("message", "object", "sha", "tag", "tagger", "url", "verification")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[AnnotatedTag]) == decoded,
          roundTripFields[AnnotatedTag](json).contains(expected)
        )
      },
      test("AnnotatedTagObject") {
        val json = "{\"sha\":\"example\",\"type\":\"example\",\"url\":\"example\"}"
        val decoded = json.fromJson[AnnotatedTagObject]
        val expected = Set("sha", "type", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[AnnotatedTagObject]) == decoded,
          roundTripFields[AnnotatedTagObject](json).contains(expected)
        )
      },
      test("ApplyDiffPatchFileOptions") {
        val json = "{\"author\":{\"email\":\"example\",\"name\":\"example\"},\"branch\":\"example\",\"committer\":{\"email\":\"example\",\"name\":\"example\"},\"content\":\"example\",\"dates\":{\"author\":\"2026-09-29T00:00:00Z\",\"committer\":\"2026-09-29T00:00:00Z\"},\"force_push\":false,\"message\":\"example\",\"new_branch\":\"example\",\"signoff\":false}"
        val decoded = json.fromJson[ApplyDiffPatchFileOptions]
        val expected = Set("author", "branch", "committer", "content", "dates", "force_push", "message", "new_branch", "signoff")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ApplyDiffPatchFileOptions]) == decoded,
          roundTripFields[ApplyDiffPatchFileOptions](json).contains(expected)
        )
      },
      test("Attachment") {
        val json = "{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}"
        val decoded = json.fromJson[Attachment]
        val expected = Set("browser_download_url", "created_at", "download_count", "id", "name", "size", "uuid")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Attachment]) == decoded,
          roundTripFields[Attachment](json).contains(expected)
        )
      },
      test("Badge") {
        val json = "{\"description\":\"example\",\"id\":3,\"image_url\":\"example\",\"slug\":\"example\"}"
        val decoded = json.fromJson[Badge]
        val expected = Set("description", "id", "image_url", "slug")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Badge]) == decoded,
          roundTripFields[Badge](json).contains(expected)
        )
      },
      test("Branch") {
        val json = "{\"commit\":{\"added\":[\"example\"],\"author\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"committer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"id\":\"example\",\"message\":\"example\",\"modified\":[\"example\"],\"removed\":[\"example\"],\"timestamp\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"verification\":{\"payload\":\"example\",\"reason\":\"example\",\"signature\":\"example\",\"signer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"verified\":false}},\"effective_branch_protection_name\":\"example\",\"enable_status_check\":false,\"name\":\"example\",\"protected\":false,\"required_approvals\":3,\"status_check_contexts\":[\"example\"],\"user_can_merge\":false,\"user_can_push\":false}"
        val decoded = json.fromJson[Branch]
        val expected = Set(
          "commit", "effective_branch_protection_name", "enable_status_check", "name", "protected",
          "required_approvals", "status_check_contexts", "user_can_merge", "user_can_push"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Branch]) == decoded,
          roundTripFields[Branch](json).contains(expected)
        )
      },
      test("BranchProtection") {
        val json = "{\"approvals_whitelist_teams\":[\"example\"],\"approvals_whitelist_username\":[\"example\"],\"block_admin_merge_override\":false,\"block_on_official_review_requests\":false,\"block_on_outdated_branch\":false,\"block_on_rejected_reviews\":false,\"branch_name\":\"example\",\"bypass_allowlist_teams\":[\"example\"],\"bypass_allowlist_usernames\":[\"example\"],\"created_at\":\"2026-09-29T00:00:00Z\",\"dismiss_stale_approvals\":false,\"enable_approvals_whitelist\":false,\"enable_bypass_allowlist\":false,\"enable_force_push\":false,\"enable_force_push_allowlist\":false,\"enable_merge_whitelist\":false,\"enable_push\":false,\"enable_push_whitelist\":false,\"enable_status_check\":false,\"force_push_allowlist_deploy_keys\":false,\"force_push_allowlist_teams\":[\"example\"],\"force_push_allowlist_usernames\":[\"example\"],\"ignore_stale_approvals\":false,\"merge_whitelist_teams\":[\"example\"],\"merge_whitelist_usernames\":[\"example\"],\"priority\":3,\"protected_file_patterns\":\"example\",\"push_whitelist_deploy_keys\":false,\"push_whitelist_teams\":[\"example\"],\"push_whitelist_usernames\":[\"example\"],\"require_signed_commits\":false,\"required_approvals\":3,\"rule_name\":\"example\",\"status_check_contexts\":[\"example\"],\"unprotected_file_patterns\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}"
        val decoded = json.fromJson[BranchProtection]
        val expected = Set(
          "approvals_whitelist_teams", "approvals_whitelist_username", "block_admin_merge_override",
          "block_on_official_review_requests", "block_on_outdated_branch", "block_on_rejected_reviews", "branch_name",
          "bypass_allowlist_teams", "bypass_allowlist_usernames", "created_at", "dismiss_stale_approvals",
          "enable_approvals_whitelist", "enable_bypass_allowlist", "enable_force_push", "enable_force_push_allowlist",
          "enable_merge_whitelist", "enable_push", "enable_push_whitelist", "enable_status_check",
          "force_push_allowlist_deploy_keys", "force_push_allowlist_teams", "force_push_allowlist_usernames",
          "ignore_stale_approvals", "merge_whitelist_teams", "merge_whitelist_usernames", "priority",
          "protected_file_patterns", "push_whitelist_deploy_keys", "push_whitelist_teams", "push_whitelist_usernames",
          "require_signed_commits", "required_approvals", "rule_name", "status_check_contexts",
          "unprotected_file_patterns", "updated_at"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[BranchProtection]) == decoded,
          roundTripFields[BranchProtection](json).contains(expected)
        )
      },
      test("ChangeFileOperation") {
        val json = "{\"content\":\"example\",\"from_path\":\"example\",\"operation\":\"create\",\"path\":\"example\",\"sha\":\"example\"}"
        val decoded = json.fromJson[ChangeFileOperation]
        val expected = Set("content", "from_path", "operation", "path", "sha")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ChangeFileOperation]) == decoded,
          roundTripFields[ChangeFileOperation](json).contains(expected)
        )
      },
      test("ChangeFilesOptions") {
        val json = "{\"author\":{\"email\":\"example\",\"name\":\"example\"},\"branch\":\"example\",\"committer\":{\"email\":\"example\",\"name\":\"example\"},\"dates\":{\"author\":\"2026-09-29T00:00:00Z\",\"committer\":\"2026-09-29T00:00:00Z\"},\"files\":[{\"content\":\"example\",\"from_path\":\"example\",\"operation\":\"create\",\"path\":\"example\",\"sha\":\"example\"}],\"force_push\":false,\"message\":\"example\",\"new_branch\":\"example\",\"signoff\":false}"
        val decoded = json.fromJson[ChangeFilesOptions]
        val expected = Set("author", "branch", "committer", "dates", "files", "force_push", "message", "new_branch", "signoff")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ChangeFilesOptions]) == decoded,
          roundTripFields[ChangeFilesOptions](json).contains(expected)
        )
      },
      test("ChangedFile") {
        val json = "{\"additions\":3,\"changes\":3,\"contents_url\":\"example\",\"deletions\":3,\"filename\":\"example\",\"html_url\":\"example\",\"previous_filename\":\"example\",\"raw_url\":\"example\",\"status\":\"example\"}"
        val decoded = json.fromJson[ChangedFile]
        val expected = Set(
          "additions", "changes", "contents_url", "deletions", "filename", "html_url", "previous_filename", "raw_url",
          "status"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ChangedFile]) == decoded,
          roundTripFields[ChangedFile](json).contains(expected)
        )
      },
      test("CombinedStatus") {
        val json = "{\"commit_url\":\"example\",\"repository\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"sha\":\"example\",\"state\":\"pending\",\"statuses\":[{\"context\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"creator\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"description\":\"example\",\"id\":3,\"status\":\"pending\",\"target_url\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\"}],\"total_count\":3,\"url\":\"example\"}"
        val decoded = json.fromJson[CombinedStatus]
        val expected = Set("commit_url", "repository", "sha", "state", "statuses", "total_count", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CombinedStatus]) == decoded,
          roundTripFields[CombinedStatus](json).contains(expected)
        )
      },
      test("Comment") {
        val json = "{\"assets\":[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}],\"body\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":3,\"issue_url\":\"example\",\"original_author\":\"example\",\"original_author_id\":3,\"pull_request_url\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}}"
        val decoded = json.fromJson[Comment]
        val expected = Set(
          "assets", "body", "created_at", "html_url", "id", "issue_url", "original_author", "original_author_id",
          "pull_request_url", "updated_at", "user"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Comment]) == decoded,
          roundTripFields[Comment](json).contains(expected)
        )
      },
      test("Commit") {
        val json = "{\"author\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"committer\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"message\":\"example\",\"tree\":{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"},\"url\":\"example\",\"verification\":{\"payload\":\"example\",\"reason\":\"example\",\"signature\":\"example\",\"signer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"verified\":false}},\"committer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"created\":\"2026-09-29T00:00:00Z\",\"files\":[{\"filename\":\"example\",\"status\":\"example\"}],\"html_url\":\"example\",\"parents\":[{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"}],\"sha\":\"example\",\"stats\":{\"additions\":3,\"deletions\":3,\"total\":3},\"url\":\"example\"}"
        val decoded = json.fromJson[Commit]
        val expected = Set("author", "commit", "committer", "created", "files", "html_url", "parents", "sha", "stats", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Commit]) == decoded,
          roundTripFields[Commit](json).contains(expected)
        )
      },
      test("CommitAffectedFiles") {
        val json = "{\"filename\":\"example\",\"status\":\"example\"}"
        val decoded = json.fromJson[CommitAffectedFiles]
        val expected = Set("filename", "status")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CommitAffectedFiles]) == decoded,
          roundTripFields[CommitAffectedFiles](json).contains(expected)
        )
      },
      test("CommitDateOptions") {
        val json = "{\"author\":\"2026-09-29T00:00:00Z\",\"committer\":\"2026-09-29T00:00:00Z\"}"
        val decoded = json.fromJson[CommitDateOptions]
        val expected = Set("author", "committer")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CommitDateOptions]) == decoded,
          roundTripFields[CommitDateOptions](json).contains(expected)
        )
      },
      test("CommitMeta") {
        val json = "{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"}"
        val decoded = json.fromJson[CommitMeta]
        val expected = Set("created", "sha", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CommitMeta]) == decoded,
          roundTripFields[CommitMeta](json).contains(expected)
        )
      },
      test("CommitStats") {
        val json = "{\"additions\":3,\"deletions\":3,\"total\":3}"
        val decoded = json.fromJson[CommitStats]
        val expected = Set("additions", "deletions", "total")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CommitStats]) == decoded,
          roundTripFields[CommitStats](json).contains(expected)
        )
      },
      test("CommitStatus") {
        val json = "{\"context\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"creator\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"description\":\"example\",\"id\":3,\"status\":\"pending\",\"target_url\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\"}"
        val decoded = json.fromJson[CommitStatus]
        val expected = Set("context", "created_at", "creator", "description", "id", "status", "target_url", "updated_at", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CommitStatus]) == decoded,
          roundTripFields[CommitStatus](json).contains(expected)
        )
      },
      test("CommitUser") {
        val json = "{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"}"
        val decoded = json.fromJson[CommitUser]
        val expected = Set("date", "email", "name")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CommitUser]) == decoded,
          roundTripFields[CommitUser](json).contains(expected)
        )
      },
      test("Compare") {
        val json = "{\"commits\":[{\"author\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"committer\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"message\":\"example\",\"tree\":{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"},\"url\":\"example\",\"verification\":{\"payload\":\"example\",\"reason\":\"example\",\"signature\":\"example\",\"signer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"verified\":false}},\"committer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"created\":\"2026-09-29T00:00:00Z\",\"files\":[{\"filename\":\"example\",\"status\":\"example\"}],\"html_url\":\"example\",\"parents\":[{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"}],\"sha\":\"example\",\"stats\":{\"additions\":3,\"deletions\":3,\"total\":3},\"url\":\"example\"}],\"total_commits\":3}"
        val decoded = json.fromJson[Compare]
        val expected = Set("commits", "total_commits")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Compare]) == decoded,
          roundTripFields[Compare](json).contains(expected)
        )
      },
      test("ContentsExtResponse") {
        val json = "{\"dir_contents\":[{\"_links\":{\"git\":\"example\",\"html\":\"example\",\"self\":\"example\"},\"content\":\"example\",\"download_url\":\"example\",\"encoding\":\"example\",\"git_url\":\"example\",\"html_url\":\"example\",\"last_author_date\":\"2026-09-29T00:00:00Z\",\"last_commit_message\":\"example\",\"last_commit_sha\":\"example\",\"last_committer_date\":\"2026-09-29T00:00:00Z\",\"lfs_oid\":\"example\",\"lfs_size\":3,\"name\":\"example\",\"path\":\"example\",\"sha\":\"example\",\"size\":3,\"submodule_git_url\":\"example\",\"target\":\"example\",\"type\":\"example\",\"url\":\"example\"}],\"file_contents\":{\"_links\":{\"git\":\"example\",\"html\":\"example\",\"self\":\"example\"},\"content\":\"example\",\"download_url\":\"example\",\"encoding\":\"example\",\"git_url\":\"example\",\"html_url\":\"example\",\"last_author_date\":\"2026-09-29T00:00:00Z\",\"last_commit_message\":\"example\",\"last_commit_sha\":\"example\",\"last_committer_date\":\"2026-09-29T00:00:00Z\",\"lfs_oid\":\"example\",\"lfs_size\":3,\"name\":\"example\",\"path\":\"example\",\"sha\":\"example\",\"size\":3,\"submodule_git_url\":\"example\",\"target\":\"example\",\"type\":\"example\",\"url\":\"example\"}}"
        val decoded = json.fromJson[ContentsExtResponse]
        val expected = Set("dir_contents", "file_contents")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ContentsExtResponse]) == decoded,
          roundTripFields[ContentsExtResponse](json).contains(expected)
        )
      },
      test("ContentsResponse") {
        val json = "{\"_links\":{\"git\":\"example\",\"html\":\"example\",\"self\":\"example\"},\"content\":\"example\",\"download_url\":\"example\",\"encoding\":\"example\",\"git_url\":\"example\",\"html_url\":\"example\",\"last_author_date\":\"2026-09-29T00:00:00Z\",\"last_commit_message\":\"example\",\"last_commit_sha\":\"example\",\"last_committer_date\":\"2026-09-29T00:00:00Z\",\"lfs_oid\":\"example\",\"lfs_size\":3,\"name\":\"example\",\"path\":\"example\",\"sha\":\"example\",\"size\":3,\"submodule_git_url\":\"example\",\"target\":\"example\",\"type\":\"example\",\"url\":\"example\"}"
        val decoded = json.fromJson[ContentsResponse]
        val expected = Set(
          "_links", "content", "download_url", "encoding", "git_url", "html_url", "last_author_date",
          "last_commit_message", "last_commit_sha", "last_committer_date", "lfs_oid", "lfs_size", "name", "path", "sha",
          "size", "submodule_git_url", "target", "type", "url"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ContentsResponse]) == decoded,
          roundTripFields[ContentsResponse](json).contains(expected)
        )
      },
      test("CreateAccessTokenOption") {
        val json = "{\"name\":\"example\",\"scopes\":[\"example\"]}"
        val decoded = json.fromJson[CreateAccessTokenOption]
        val expected = Set("name", "scopes")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateAccessTokenOption]) == decoded,
          roundTripFields[CreateAccessTokenOption](json).contains(expected)
        )
      },
      test("CreateActionWorkflowDispatch") {
        val json = "{\"inputs\":{\"example\":\"example\"},\"ref\":\"example\"}"
        val decoded = json.fromJson[CreateActionWorkflowDispatch]
        val expected = Set("inputs", "ref")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateActionWorkflowDispatch]) == decoded,
          roundTripFields[CreateActionWorkflowDispatch](json).contains(expected)
        )
      },
      test("CreateBranchProtectionOption") {
        val json = "{\"approvals_whitelist_teams\":[\"example\"],\"approvals_whitelist_username\":[\"example\"],\"block_admin_merge_override\":false,\"block_on_official_review_requests\":false,\"block_on_outdated_branch\":false,\"block_on_rejected_reviews\":false,\"branch_name\":\"example\",\"bypass_allowlist_teams\":[\"example\"],\"bypass_allowlist_usernames\":[\"example\"],\"dismiss_stale_approvals\":false,\"enable_approvals_whitelist\":false,\"enable_bypass_allowlist\":false,\"enable_force_push\":false,\"enable_force_push_allowlist\":false,\"enable_merge_whitelist\":false,\"enable_push\":false,\"enable_push_whitelist\":false,\"enable_status_check\":false,\"force_push_allowlist_deploy_keys\":false,\"force_push_allowlist_teams\":[\"example\"],\"force_push_allowlist_usernames\":[\"example\"],\"ignore_stale_approvals\":false,\"merge_whitelist_teams\":[\"example\"],\"merge_whitelist_usernames\":[\"example\"],\"priority\":3,\"protected_file_patterns\":\"example\",\"push_whitelist_deploy_keys\":false,\"push_whitelist_teams\":[\"example\"],\"push_whitelist_usernames\":[\"example\"],\"require_signed_commits\":false,\"required_approvals\":3,\"rule_name\":\"example\",\"status_check_contexts\":[\"example\"],\"unprotected_file_patterns\":\"example\"}"
        val decoded = json.fromJson[CreateBranchProtectionOption]
        val expected = Set(
          "approvals_whitelist_teams", "approvals_whitelist_username", "block_admin_merge_override",
          "block_on_official_review_requests", "block_on_outdated_branch", "block_on_rejected_reviews", "branch_name",
          "bypass_allowlist_teams", "bypass_allowlist_usernames", "dismiss_stale_approvals",
          "enable_approvals_whitelist", "enable_bypass_allowlist", "enable_force_push", "enable_force_push_allowlist",
          "enable_merge_whitelist", "enable_push", "enable_push_whitelist", "enable_status_check",
          "force_push_allowlist_deploy_keys", "force_push_allowlist_teams", "force_push_allowlist_usernames",
          "ignore_stale_approvals", "merge_whitelist_teams", "merge_whitelist_usernames", "priority",
          "protected_file_patterns", "push_whitelist_deploy_keys", "push_whitelist_teams", "push_whitelist_usernames",
          "require_signed_commits", "required_approvals", "rule_name", "status_check_contexts",
          "unprotected_file_patterns"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateBranchProtectionOption]) == decoded,
          roundTripFields[CreateBranchProtectionOption](json).contains(expected)
        )
      },
      test("CreateBranchRepoOption") {
        val json = "{\"new_branch_name\":\"example\",\"old_branch_name\":\"example\",\"old_ref_name\":\"example\"}"
        val decoded = json.fromJson[CreateBranchRepoOption]
        val expected = Set("new_branch_name", "old_branch_name", "old_ref_name")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateBranchRepoOption]) == decoded,
          roundTripFields[CreateBranchRepoOption](json).contains(expected)
        )
      },
      test("CreateEmailOption") {
        val json = "{\"emails\":[\"example\"]}"
        val decoded = json.fromJson[CreateEmailOption]
        val expected = Set("emails")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateEmailOption]) == decoded,
          roundTripFields[CreateEmailOption](json).contains(expected)
        )
      },
      test("CreateFileOptions") {
        val json = "{\"author\":{\"email\":\"example\",\"name\":\"example\"},\"branch\":\"example\",\"committer\":{\"email\":\"example\",\"name\":\"example\"},\"content\":\"example\",\"dates\":{\"author\":\"2026-09-29T00:00:00Z\",\"committer\":\"2026-09-29T00:00:00Z\"},\"force_push\":false,\"message\":\"example\",\"new_branch\":\"example\",\"signoff\":false}"
        val decoded = json.fromJson[CreateFileOptions]
        val expected = Set("author", "branch", "committer", "content", "dates", "force_push", "message", "new_branch", "signoff")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateFileOptions]) == decoded,
          roundTripFields[CreateFileOptions](json).contains(expected)
        )
      },
      test("CreateForkOption") {
        val json = "{\"name\":\"example\",\"organization\":\"example\"}"
        val decoded = json.fromJson[CreateForkOption]
        val expected = Set("name", "organization")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateForkOption]) == decoded,
          roundTripFields[CreateForkOption](json).contains(expected)
        )
      },
      test("CreateGPGKeyOption") {
        val json = "{\"armored_public_key\":\"example\",\"armored_signature\":\"example\"}"
        val decoded = json.fromJson[CreateGPGKeyOption]
        val expected = Set("armored_public_key", "armored_signature")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateGPGKeyOption]) == decoded,
          roundTripFields[CreateGPGKeyOption](json).contains(expected)
        )
      },
      test("CreateHookOption") {
        val json = "{\"active\":false,\"authorization_header\":\"example\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"events\":[\"example\"],\"name\":\"example\",\"type\":\"dingtalk\"}"
        val decoded = json.fromJson[CreateHookOption]
        val expected = Set("active", "authorization_header", "branch_filter", "config", "events", "name", "type")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateHookOption]) == decoded,
          roundTripFields[CreateHookOption](json).contains(expected)
        )
      },
      test("CreateHookOptionConfig") {
        val json = "{\"example\":\"example\"}"
        val decoded = json.fromJson[CreateHookOptionConfig]
        assertTrue(decoded.isRight, decoded.flatMap(value => value.toJson.fromJson[CreateHookOptionConfig]) == decoded)
      },
      test("CreateIssueCommentOption") {
        val json = "{\"body\":\"example\"}"
        val decoded = json.fromJson[CreateIssueCommentOption]
        val expected = Set("body")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateIssueCommentOption]) == decoded,
          roundTripFields[CreateIssueCommentOption](json).contains(expected)
        )
      },
      test("CreateIssueOption") {
        val json = "{\"assignee\":\"example\",\"assignees\":[\"example\"],\"body\":\"example\",\"closed\":false,\"due_date\":\"2026-09-29T00:00:00Z\",\"labels\":[3],\"milestone\":3,\"projects\":[3],\"ref\":\"example\",\"title\":\"example\"}"
        val decoded = json.fromJson[CreateIssueOption]
        val expected = Set("assignee", "assignees", "body", "closed", "due_date", "labels", "milestone", "projects", "ref", "title")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateIssueOption]) == decoded,
          roundTripFields[CreateIssueOption](json).contains(expected)
        )
      },
      test("CreateKeyOption") {
        val json = "{\"key\":\"example\",\"read_only\":false,\"title\":\"example\"}"
        val decoded = json.fromJson[CreateKeyOption]
        val expected = Set("key", "read_only", "title")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateKeyOption]) == decoded,
          roundTripFields[CreateKeyOption](json).contains(expected)
        )
      },
      test("CreateLabelOption") {
        val json = "{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"is_archived\":false,\"name\":\"example\"}"
        val decoded = json.fromJson[CreateLabelOption]
        val expected = Set("color", "description", "exclusive", "is_archived", "name")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateLabelOption]) == decoded,
          roundTripFields[CreateLabelOption](json).contains(expected)
        )
      },
      test("CreateMilestoneOption") {
        val json = "{\"description\":\"example\",\"due_on\":\"2026-09-29T00:00:00Z\",\"state\":\"open\",\"title\":\"example\"}"
        val decoded = json.fromJson[CreateMilestoneOption]
        val expected = Set("description", "due_on", "state", "title")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateMilestoneOption]) == decoded,
          roundTripFields[CreateMilestoneOption](json).contains(expected)
        )
      },
      test("CreateOAuth2ApplicationOptions") {
        val json = "{\"confidential_client\":false,\"name\":\"example\",\"redirect_uris\":[\"example\"],\"skip_secondary_authorization\":false}"
        val decoded = json.fromJson[CreateOAuth2ApplicationOptions]
        val expected = Set("confidential_client", "name", "redirect_uris", "skip_secondary_authorization")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateOAuth2ApplicationOptions]) == decoded,
          roundTripFields[CreateOAuth2ApplicationOptions](json).contains(expected)
        )
      },
      test("CreateOrUpdateSecretOption") {
        val json = "{\"data\":\"example\",\"description\":\"example\"}"
        val decoded = json.fromJson[CreateOrUpdateSecretOption]
        val expected = Set("data", "description")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateOrUpdateSecretOption]) == decoded,
          roundTripFields[CreateOrUpdateSecretOption](json).contains(expected)
        )
      },
      test("CreateOrgOption") {
        val json = "{\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"location\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"}"
        val decoded = json.fromJson[CreateOrgOption]
        val expected = Set(
          "description", "email", "full_name", "location", "repo_admin_change_team_access", "username", "visibility",
          "website"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateOrgOption]) == decoded,
          roundTripFields[CreateOrgOption](json).contains(expected)
        )
      },
      test("CreatePullRequestOption") {
        val json = "{\"allow_maintainer_edit\":false,\"assignee\":\"example\",\"assignees\":[\"example\"],\"base\":\"example\",\"body\":\"example\",\"due_date\":\"2026-09-29T00:00:00Z\",\"head\":\"example\",\"labels\":[3],\"milestone\":3,\"reviewers\":[\"example\"],\"team_reviewers\":[\"example\"],\"title\":\"example\"}"
        val decoded = json.fromJson[CreatePullRequestOption]
        val expected = Set(
          "allow_maintainer_edit", "assignee", "assignees", "base", "body", "due_date", "head", "labels", "milestone",
          "reviewers", "team_reviewers", "title"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreatePullRequestOption]) == decoded,
          roundTripFields[CreatePullRequestOption](json).contains(expected)
        )
      },
      test("CreatePullReviewComment") {
        val json = "{\"body\":\"example\",\"new_position\":3,\"old_position\":3,\"path\":\"example\"}"
        val decoded = json.fromJson[CreatePullReviewComment]
        val expected = Set("body", "new_position", "old_position", "path")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreatePullReviewComment]) == decoded,
          roundTripFields[CreatePullReviewComment](json).contains(expected)
        )
      },
      test("CreatePullReviewCommentReplyOptions") {
        val json = "{\"body\":\"example\"}"
        val decoded = json.fromJson[CreatePullReviewCommentReplyOptions]
        val expected = Set("body")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreatePullReviewCommentReplyOptions]) == decoded,
          roundTripFields[CreatePullReviewCommentReplyOptions](json).contains(expected)
        )
      },
      test("CreatePullReviewOptions") {
        val json = "{\"body\":\"example\",\"comments\":[{\"body\":\"example\",\"new_position\":3,\"old_position\":3,\"path\":\"example\"}],\"commit_id\":\"example\",\"event\":\"APPROVED\"}"
        val decoded = json.fromJson[CreatePullReviewOptions]
        val expected = Set("body", "comments", "commit_id", "event")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreatePullReviewOptions]) == decoded,
          roundTripFields[CreatePullReviewOptions](json).contains(expected)
        )
      },
      test("CreatePushMirrorOption") {
        val json = "{\"interval\":\"example\",\"remote_address\":\"example\",\"remote_password\":\"example\",\"remote_username\":\"example\",\"sync_on_commit\":false}"
        val decoded = json.fromJson[CreatePushMirrorOption]
        val expected = Set("interval", "remote_address", "remote_password", "remote_username", "sync_on_commit")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreatePushMirrorOption]) == decoded,
          roundTripFields[CreatePushMirrorOption](json).contains(expected)
        )
      },
      test("CreateReleaseOption") {
        val json = "{\"body\":\"example\",\"draft\":false,\"name\":\"example\",\"prerelease\":false,\"tag_message\":\"example\",\"tag_name\":\"example\",\"target_commitish\":\"example\"}"
        val decoded = json.fromJson[CreateReleaseOption]
        val expected = Set("body", "draft", "name", "prerelease", "tag_message", "tag_name", "target_commitish")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateReleaseOption]) == decoded,
          roundTripFields[CreateReleaseOption](json).contains(expected)
        )
      },
      test("CreateRepoOption") {
        val json = "{\"auto_init\":false,\"default_branch\":\"example\",\"description\":\"example\",\"gitignores\":\"example\",\"issue_labels\":\"example\",\"license\":\"example\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"private\":false,\"readme\":\"example\",\"template\":false,\"trust_model\":\"default\"}"
        val decoded = json.fromJson[CreateRepoOption]
        val expected = Set(
          "auto_init", "default_branch", "description", "gitignores", "issue_labels", "license", "name",
          "object_format_name", "private", "readme", "template", "trust_model"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateRepoOption]) == decoded,
          roundTripFields[CreateRepoOption](json).contains(expected)
        )
      },
      test("CreateStatusOption") {
        val json = "{\"context\":\"example\",\"description\":\"example\",\"state\":\"pending\",\"target_url\":\"example\"}"
        val decoded = json.fromJson[CreateStatusOption]
        val expected = Set("context", "description", "state", "target_url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateStatusOption]) == decoded,
          roundTripFields[CreateStatusOption](json).contains(expected)
        )
      },
      test("CreateTagOption") {
        val json = "{\"message\":\"example\",\"tag_name\":\"example\",\"target\":\"example\"}"
        val decoded = json.fromJson[CreateTagOption]
        val expected = Set("message", "tag_name", "target")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateTagOption]) == decoded,
          roundTripFields[CreateTagOption](json).contains(expected)
        )
      },
      test("CreateTagProtectionOption") {
        val json = "{\"name_pattern\":\"example\",\"whitelist_teams\":[\"example\"],\"whitelist_usernames\":[\"example\"]}"
        val decoded = json.fromJson[CreateTagProtectionOption]
        val expected = Set("name_pattern", "whitelist_teams", "whitelist_usernames")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateTagProtectionOption]) == decoded,
          roundTripFields[CreateTagProtectionOption](json).contains(expected)
        )
      },
      test("CreateTeamOption") {
        val json = "{\"can_create_org_repo\":false,\"description\":\"example\",\"includes_all_repositories\":false,\"name\":\"example\",\"permission\":\"read\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}"
        val decoded = json.fromJson[CreateTeamOption]
        val expected = Set(
          "can_create_org_repo", "description", "includes_all_repositories", "name", "permission", "units", "units_map",
          "visibility"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateTeamOption]) == decoded,
          roundTripFields[CreateTeamOption](json).contains(expected)
        )
      },
      test("CreateUserOption") {
        val json = "{\"created_at\":\"2026-09-29T00:00:00Z\",\"email\":\"example\",\"full_name\":\"example\",\"login_name\":\"example\",\"must_change_password\":false,\"password\":\"example\",\"restricted\":false,\"send_notify\":false,\"source_id\":3,\"username\":\"example\",\"visibility\":\"public\"}"
        val decoded = json.fromJson[CreateUserOption]
        val expected = Set(
          "created_at", "email", "full_name", "login_name", "must_change_password", "password", "restricted",
          "send_notify", "source_id", "username", "visibility"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateUserOption]) == decoded,
          roundTripFields[CreateUserOption](json).contains(expected)
        )
      },
      test("CreateVariableOption") {
        val json = "{\"description\":\"example\",\"value\":\"example\"}"
        val decoded = json.fromJson[CreateVariableOption]
        val expected = Set("description", "value")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateVariableOption]) == decoded,
          roundTripFields[CreateVariableOption](json).contains(expected)
        )
      },
      test("CreateWikiPageOptions") {
        val json = "{\"content_base64\":\"example\",\"message\":\"example\",\"title\":\"example\"}"
        val decoded = json.fromJson[CreateWikiPageOptions]
        val expected = Set("content_base64", "message", "title")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CreateWikiPageOptions]) == decoded,
          roundTripFields[CreateWikiPageOptions](json).contains(expected)
        )
      },
      test("Cron") {
        val json = "{\"exec_times\":3,\"name\":\"example\",\"next\":\"2026-09-29T00:00:00Z\",\"prev\":\"2026-09-29T00:00:00Z\",\"schedule\":\"example\"}"
        val decoded = json.fromJson[Cron]
        val expected = Set("exec_times", "name", "next", "prev", "schedule")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Cron]) == decoded,
          roundTripFields[Cron](json).contains(expected)
        )
      },
      test("CurrentAccessToken") {
        val json = "{\"created_at\":\"2026-09-29T00:00:00Z\",\"id\":3,\"last_used_at\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"scopes\":[\"example\"],\"user\":{\"id\":3,\"login\":\"example\"}}"
        val decoded = json.fromJson[CurrentAccessToken]
        val expected = Set("created_at", "id", "last_used_at", "name", "scopes", "user")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[CurrentAccessToken]) == decoded,
          roundTripFields[CurrentAccessToken](json).contains(expected)
        )
      },
      test("DeleteEmailOption") {
        val json = "{\"emails\":[\"example\"]}"
        val decoded = json.fromJson[DeleteEmailOption]
        val expected = Set("emails")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[DeleteEmailOption]) == decoded,
          roundTripFields[DeleteEmailOption](json).contains(expected)
        )
      },
      test("DeleteFileOptions") {
        val json = "{\"author\":{\"email\":\"example\",\"name\":\"example\"},\"branch\":\"example\",\"committer\":{\"email\":\"example\",\"name\":\"example\"},\"dates\":{\"author\":\"2026-09-29T00:00:00Z\",\"committer\":\"2026-09-29T00:00:00Z\"},\"force_push\":false,\"message\":\"example\",\"new_branch\":\"example\",\"sha\":\"example\",\"signoff\":false}"
        val decoded = json.fromJson[DeleteFileOptions]
        val expected = Set("author", "branch", "committer", "dates", "force_push", "message", "new_branch", "sha", "signoff")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[DeleteFileOptions]) == decoded,
          roundTripFields[DeleteFileOptions](json).contains(expected)
        )
      },
      test("DeployKey") {
        val json = "{\"created_at\":\"2026-09-29T00:00:00Z\",\"fingerprint\":\"example\",\"id\":3,\"key\":\"example\",\"key_id\":3,\"read_only\":false,\"repository\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"title\":\"example\",\"url\":\"example\"}"
        val decoded = json.fromJson[DeployKey]
        val expected = Set("created_at", "fingerprint", "id", "key", "key_id", "read_only", "repository", "title", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[DeployKey]) == decoded,
          roundTripFields[DeployKey](json).contains(expected)
        )
      },
      test("DismissPullReviewOptions") {
        val json = "{\"message\":\"example\",\"priors\":false}"
        val decoded = json.fromJson[DismissPullReviewOptions]
        val expected = Set("message", "priors")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[DismissPullReviewOptions]) == decoded,
          roundTripFields[DismissPullReviewOptions](json).contains(expected)
        )
      },
      test("EditActionRunnerOption") {
        val json = "{\"disabled\":false}"
        val decoded = json.fromJson[EditActionRunnerOption]
        val expected = Set("disabled")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[EditActionRunnerOption]) == decoded,
          roundTripFields[EditActionRunnerOption](json).contains(expected)
        )
      },
      test("EditAttachmentOptions") {
        val json = "{\"name\":\"example\"}"
        val decoded = json.fromJson[EditAttachmentOptions]
        val expected = Set("name")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[EditAttachmentOptions]) == decoded,
          roundTripFields[EditAttachmentOptions](json).contains(expected)
        )
      },
      test("EditBranchProtectionOption") {
        val json = "{\"approvals_whitelist_teams\":[\"example\"],\"approvals_whitelist_username\":[\"example\"],\"block_admin_merge_override\":false,\"block_on_official_review_requests\":false,\"block_on_outdated_branch\":false,\"block_on_rejected_reviews\":false,\"bypass_allowlist_teams\":[\"example\"],\"bypass_allowlist_usernames\":[\"example\"],\"dismiss_stale_approvals\":false,\"enable_approvals_whitelist\":false,\"enable_bypass_allowlist\":false,\"enable_force_push\":false,\"enable_force_push_allowlist\":false,\"enable_merge_whitelist\":false,\"enable_push\":false,\"enable_push_whitelist\":false,\"enable_status_check\":false,\"force_push_allowlist_deploy_keys\":false,\"force_push_allowlist_teams\":[\"example\"],\"force_push_allowlist_usernames\":[\"example\"],\"ignore_stale_approvals\":false,\"merge_whitelist_teams\":[\"example\"],\"merge_whitelist_usernames\":[\"example\"],\"priority\":3,\"protected_file_patterns\":\"example\",\"push_whitelist_deploy_keys\":false,\"push_whitelist_teams\":[\"example\"],\"push_whitelist_usernames\":[\"example\"],\"require_signed_commits\":false,\"required_approvals\":3,\"status_check_contexts\":[\"example\"],\"unprotected_file_patterns\":\"example\"}"
        val decoded = json.fromJson[EditBranchProtectionOption]
        val expected = Set(
          "approvals_whitelist_teams", "approvals_whitelist_username", "block_admin_merge_override",
          "block_on_official_review_requests", "block_on_outdated_branch", "block_on_rejected_reviews",
          "bypass_allowlist_teams", "bypass_allowlist_usernames", "dismiss_stale_approvals",
          "enable_approvals_whitelist", "enable_bypass_allowlist", "enable_force_push", "enable_force_push_allowlist",
          "enable_merge_whitelist", "enable_push", "enable_push_whitelist", "enable_status_check",
          "force_push_allowlist_deploy_keys", "force_push_allowlist_teams", "force_push_allowlist_usernames",
          "ignore_stale_approvals", "merge_whitelist_teams", "merge_whitelist_usernames", "priority",
          "protected_file_patterns", "push_whitelist_deploy_keys", "push_whitelist_teams", "push_whitelist_usernames",
          "require_signed_commits", "required_approvals", "status_check_contexts", "unprotected_file_patterns"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[EditBranchProtectionOption]) == decoded,
          roundTripFields[EditBranchProtectionOption](json).contains(expected)
        )
      },
      test("EditDeadlineOption") {
        val json = "{\"due_date\":\"2026-09-29T00:00:00Z\"}"
        val decoded = json.fromJson[EditDeadlineOption]
        val expected = Set("due_date")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[EditDeadlineOption]) == decoded,
          roundTripFields[EditDeadlineOption](json).contains(expected)
        )
      },
      test("EditGitHookOption") {
        val json = "{\"content\":\"example\"}"
        val decoded = json.fromJson[EditGitHookOption]
        val expected = Set("content")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[EditGitHookOption]) == decoded,
          roundTripFields[EditGitHookOption](json).contains(expected)
        )
      },
      test("EditHookOption") {
        val json = "{\"active\":false,\"authorization_header\":\"example\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"events\":[\"example\"],\"name\":\"example\"}"
        val decoded = json.fromJson[EditHookOption]
        val expected = Set("active", "authorization_header", "branch_filter", "config", "events", "name")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[EditHookOption]) == decoded,
          roundTripFields[EditHookOption](json).contains(expected)
        )
      },
      test("EditIssueCommentOption") {
        val json = "{\"body\":\"example\"}"
        val decoded = json.fromJson[EditIssueCommentOption]
        val expected = Set("body")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[EditIssueCommentOption]) == decoded,
          roundTripFields[EditIssueCommentOption](json).contains(expected)
        )
      },
      test("EditIssueOption") {
        val json = "{\"assignee\":\"example\",\"assignees\":[\"example\"],\"body\":\"example\",\"content_version\":3,\"due_date\":\"2026-09-29T00:00:00Z\",\"milestone\":3,\"projects\":[3],\"ref\":\"example\",\"state\":\"example\",\"title\":\"example\",\"unset_due_date\":false}"
        val decoded = json.fromJson[EditIssueOption]
        val expected = Set(
          "assignee", "assignees", "body", "content_version", "due_date", "milestone", "projects", "ref", "state",
          "title", "unset_due_date"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[EditIssueOption]) == decoded,
          roundTripFields[EditIssueOption](json).contains(expected)
        )
      },
      test("EditLabelOption") {
        val json = "{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"is_archived\":false,\"name\":\"example\"}"
        val decoded = json.fromJson[EditLabelOption]
        val expected = Set("color", "description", "exclusive", "is_archived", "name")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[EditLabelOption]) == decoded,
          roundTripFields[EditLabelOption](json).contains(expected)
        )
      },
      test("EditMilestoneOption") {
        val json = "{\"description\":\"example\",\"due_on\":\"2026-09-29T00:00:00Z\",\"state\":\"open\",\"title\":\"example\"}"
        val decoded = json.fromJson[EditMilestoneOption]
        val expected = Set("description", "due_on", "state", "title")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[EditMilestoneOption]) == decoded,
          roundTripFields[EditMilestoneOption](json).contains(expected)
        )
      },
      test("EditOrgOption") {
        val json = "{\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"location\":\"example\",\"repo_admin_change_team_access\":false,\"visibility\":\"public\",\"website\":\"example\"}"
        val decoded = json.fromJson[EditOrgOption]
        val expected = Set("description", "email", "full_name", "location", "repo_admin_change_team_access", "visibility", "website")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[EditOrgOption]) == decoded,
          roundTripFields[EditOrgOption](json).contains(expected)
        )
      },
      test("EditPullRequestOption") {
        val json = "{\"allow_maintainer_edit\":false,\"assignee\":\"example\",\"assignees\":[\"example\"],\"base\":\"example\",\"body\":\"example\",\"content_version\":3,\"due_date\":\"2026-09-29T00:00:00Z\",\"labels\":[3],\"milestone\":3,\"state\":\"example\",\"title\":\"example\",\"unset_due_date\":false}"
        val decoded = json.fromJson[EditPullRequestOption]
        val expected = Set(
          "allow_maintainer_edit", "assignee", "assignees", "base", "body", "content_version", "due_date", "labels",
          "milestone", "state", "title", "unset_due_date"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[EditPullRequestOption]) == decoded,
          roundTripFields[EditPullRequestOption](json).contains(expected)
        )
      },
      test("EditReactionOption") {
        val json = "{\"content\":\"example\"}"
        val decoded = json.fromJson[EditReactionOption]
        val expected = Set("content")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[EditReactionOption]) == decoded,
          roundTripFields[EditReactionOption](json).contains(expected)
        )
      },
      test("EditReleaseOption") {
        val json = "{\"body\":\"example\",\"draft\":false,\"name\":\"example\",\"prerelease\":false,\"tag_name\":\"example\",\"target_commitish\":\"example\"}"
        val decoded = json.fromJson[EditReleaseOption]
        val expected = Set("body", "draft", "name", "prerelease", "tag_name", "target_commitish")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[EditReleaseOption]) == decoded,
          roundTripFields[EditReleaseOption](json).contains(expected)
        )
      },
      test("EditRepoOption") {
        val json = "{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"autodetect_manual_merge\":false,\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"enable_prune\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"ignore_whitespace_conflicts\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"mirror_interval\":\"example\",\"mirror_password\":\"example\",\"mirror_token\":\"example\",\"mirror_username\":\"example\",\"name\":\"example\",\"private\":false,\"projects_mode\":\"example\",\"template\":false,\"website\":\"example\"}"
        val decoded = json.fromJson[EditRepoOption]
        val expected = Set(
          "allow_fast_forward_only_merge", "allow_manual_merge", "allow_merge_commits", "allow_merge_update",
          "allow_rebase", "allow_rebase_explicit", "allow_rebase_update", "allow_squash_merge", "archived",
          "autodetect_manual_merge", "default_allow_maintainer_edit", "default_branch",
          "default_delete_branch_after_merge", "default_merge_style", "default_update_style", "description",
          "enable_prune", "external_tracker", "external_wiki", "has_actions", "has_code", "has_issues", "has_packages",
          "has_projects", "has_pull_requests", "has_releases", "has_wiki", "ignore_whitespace_conflicts",
          "internal_tracker", "mirror_interval", "mirror_password", "mirror_token", "mirror_username", "name",
          "private", "projects_mode", "template", "website"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[EditRepoOption]) == decoded,
          roundTripFields[EditRepoOption](json).contains(expected)
        )
      },
      test("EditTagProtectionOption") {
        val json = "{\"name_pattern\":\"example\",\"whitelist_teams\":[\"example\"],\"whitelist_usernames\":[\"example\"]}"
        val decoded = json.fromJson[EditTagProtectionOption]
        val expected = Set("name_pattern", "whitelist_teams", "whitelist_usernames")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[EditTagProtectionOption]) == decoded,
          roundTripFields[EditTagProtectionOption](json).contains(expected)
        )
      },
      test("EditTeamOption") {
        val json = "{\"can_create_org_repo\":false,\"description\":\"example\",\"includes_all_repositories\":false,\"name\":\"example\",\"permission\":\"read\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}"
        val decoded = json.fromJson[EditTeamOption]
        val expected = Set(
          "can_create_org_repo", "description", "includes_all_repositories", "name", "permission", "units", "units_map",
          "visibility"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[EditTeamOption]) == decoded,
          roundTripFields[EditTeamOption](json).contains(expected)
        )
      },
      test("EditUserOption") {
        val json = "{\"active\":false,\"admin\":false,\"allow_create_organization\":false,\"allow_git_hook\":false,\"allow_import_local\":false,\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"location\":\"example\",\"login_name\":\"example\",\"max_repo_creation\":3,\"must_change_password\":false,\"password\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"visibility\":\"public\",\"website\":\"example\"}"
        val decoded = json.fromJson[EditUserOption]
        val expected = Set(
          "active", "admin", "allow_create_organization", "allow_git_hook", "allow_import_local", "description",
          "email", "full_name", "location", "login_name", "max_repo_creation", "must_change_password", "password",
          "prohibit_login", "restricted", "source_id", "visibility", "website"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[EditUserOption]) == decoded,
          roundTripFields[EditUserOption](json).contains(expected)
        )
      },
      test("Email") {
        val json = "{\"email\":\"example\",\"primary\":false,\"user_id\":3,\"username\":\"example\",\"verified\":false}"
        val decoded = json.fromJson[Email]
        val expected = Set("email", "primary", "user_id", "username", "verified")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Email]) == decoded,
          roundTripFields[Email](json).contains(expected)
        )
      },
      test("ExternalTracker") {
        val json = "{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"}"
        val decoded = json.fromJson[ExternalTracker]
        val expected = Set(
          "external_tracker_format", "external_tracker_regexp_pattern", "external_tracker_style",
          "external_tracker_url"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ExternalTracker]) == decoded,
          roundTripFields[ExternalTracker](json).contains(expected)
        )
      },
      test("ExternalWiki") {
        val json = "{\"external_wiki_url\":\"example\"}"
        val decoded = json.fromJson[ExternalWiki]
        val expected = Set("external_wiki_url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ExternalWiki]) == decoded,
          roundTripFields[ExternalWiki](json).contains(expected)
        )
      },
      test("FileCommitResponse") {
        val json = "{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"committer\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"created\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"message\":\"example\",\"parents\":[{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"}],\"sha\":\"example\",\"tree\":{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"},\"url\":\"example\"}"
        val decoded = json.fromJson[FileCommitResponse]
        val expected = Set("author", "committer", "created", "html_url", "message", "parents", "sha", "tree", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[FileCommitResponse]) == decoded,
          roundTripFields[FileCommitResponse](json).contains(expected)
        )
      },
      test("FileDeleteResponse") {
        val json = "{\"commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"committer\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"created\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"message\":\"example\",\"parents\":[{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"}],\"sha\":\"example\",\"tree\":{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"},\"url\":\"example\"},\"content\":null,\"verification\":{\"payload\":\"example\",\"reason\":\"example\",\"signature\":\"example\",\"signer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"verified\":false}}"
        val decoded = json.fromJson[FileDeleteResponse]
        val expected = Set("commit", "verification")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[FileDeleteResponse]) == decoded,
          roundTripFields[FileDeleteResponse](json).contains(expected)
        )
      },
      test("FileLinksResponse") {
        val json = "{\"git\":\"example\",\"html\":\"example\",\"self\":\"example\"}"
        val decoded = json.fromJson[FileLinksResponse]
        val expected = Set("git", "html", "self")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[FileLinksResponse]) == decoded,
          roundTripFields[FileLinksResponse](json).contains(expected)
        )
      },
      test("FileResponse") {
        val json = "{\"commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"committer\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"created\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"message\":\"example\",\"parents\":[{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"}],\"sha\":\"example\",\"tree\":{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"},\"url\":\"example\"},\"content\":{\"_links\":{\"git\":\"example\",\"html\":\"example\",\"self\":\"example\"},\"content\":\"example\",\"download_url\":\"example\",\"encoding\":\"example\",\"git_url\":\"example\",\"html_url\":\"example\",\"last_author_date\":\"2026-09-29T00:00:00Z\",\"last_commit_message\":\"example\",\"last_commit_sha\":\"example\",\"last_committer_date\":\"2026-09-29T00:00:00Z\",\"lfs_oid\":\"example\",\"lfs_size\":3,\"name\":\"example\",\"path\":\"example\",\"sha\":\"example\",\"size\":3,\"submodule_git_url\":\"example\",\"target\":\"example\",\"type\":\"example\",\"url\":\"example\"},\"verification\":{\"payload\":\"example\",\"reason\":\"example\",\"signature\":\"example\",\"signer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"verified\":false}}"
        val decoded = json.fromJson[FileResponse]
        val expected = Set("commit", "content", "verification")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[FileResponse]) == decoded,
          roundTripFields[FileResponse](json).contains(expected)
        )
      },
      test("FilesResponse") {
        val json = "{\"commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"committer\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"created\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"message\":\"example\",\"parents\":[{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"}],\"sha\":\"example\",\"tree\":{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"},\"url\":\"example\"},\"files\":[{\"_links\":{\"git\":\"example\",\"html\":\"example\",\"self\":\"example\"},\"content\":\"example\",\"download_url\":\"example\",\"encoding\":\"example\",\"git_url\":\"example\",\"html_url\":\"example\",\"last_author_date\":\"2026-09-29T00:00:00Z\",\"last_commit_message\":\"example\",\"last_commit_sha\":\"example\",\"last_committer_date\":\"2026-09-29T00:00:00Z\",\"lfs_oid\":\"example\",\"lfs_size\":3,\"name\":\"example\",\"path\":\"example\",\"sha\":\"example\",\"size\":3,\"submodule_git_url\":\"example\",\"target\":\"example\",\"type\":\"example\",\"url\":\"example\"}],\"verification\":{\"payload\":\"example\",\"reason\":\"example\",\"signature\":\"example\",\"signer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"verified\":false}}"
        val decoded = json.fromJson[FilesResponse]
        val expected = Set("commit", "files", "verification")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[FilesResponse]) == decoded,
          roundTripFields[FilesResponse](json).contains(expected)
        )
      },
      test("GPGKey") {
        val json = "{\"can_certify\":false,\"can_encrypt_comms\":false,\"can_encrypt_storage\":false,\"can_sign\":false,\"created_at\":\"2026-09-29T00:00:00Z\",\"emails\":[{\"email\":\"example\",\"verified\":false}],\"expires_at\":\"2026-09-29T00:00:00Z\",\"id\":3,\"key_id\":\"example\",\"primary_key_id\":\"example\",\"public_key\":\"example\",\"subkeys\":[],\"verified\":false}"
        val decoded = json.fromJson[GPGKey]
        val expected = Set(
          "can_certify", "can_encrypt_comms", "can_encrypt_storage", "can_sign", "created_at", "emails", "expires_at",
          "id", "key_id", "primary_key_id", "public_key", "subkeys", "verified"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[GPGKey]) == decoded,
          roundTripFields[GPGKey](json).contains(expected)
        )
      },
      test("GPGKeyEmail") {
        val json = "{\"email\":\"example\",\"verified\":false}"
        val decoded = json.fromJson[GPGKeyEmail]
        val expected = Set("email", "verified")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[GPGKeyEmail]) == decoded,
          roundTripFields[GPGKeyEmail](json).contains(expected)
        )
      },
      test("GeneralAPISettings") {
        val json = "{\"default_git_trees_per_page\":3,\"default_max_blob_size\":3,\"default_max_response_size\":3,\"default_paging_num\":3,\"max_response_items\":3}"
        val decoded = json.fromJson[GeneralAPISettings]
        val expected = Set(
          "default_git_trees_per_page", "default_max_blob_size", "default_max_response_size", "default_paging_num",
          "max_response_items"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[GeneralAPISettings]) == decoded,
          roundTripFields[GeneralAPISettings](json).contains(expected)
        )
      },
      test("GeneralAttachmentSettings") {
        val json = "{\"allowed_types\":\"example\",\"enabled\":false,\"max_files\":3,\"max_size\":3}"
        val decoded = json.fromJson[GeneralAttachmentSettings]
        val expected = Set("allowed_types", "enabled", "max_files", "max_size")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[GeneralAttachmentSettings]) == decoded,
          roundTripFields[GeneralAttachmentSettings](json).contains(expected)
        )
      },
      test("GeneralRepoSettings") {
        val json = "{\"http_git_disabled\":false,\"lfs_disabled\":false,\"migrations_disabled\":false,\"mirrors_disabled\":false,\"stars_disabled\":false,\"time_tracking_disabled\":false}"
        val decoded = json.fromJson[GeneralRepoSettings]
        val expected = Set(
          "http_git_disabled", "lfs_disabled", "migrations_disabled", "mirrors_disabled", "stars_disabled",
          "time_tracking_disabled"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[GeneralRepoSettings]) == decoded,
          roundTripFields[GeneralRepoSettings](json).contains(expected)
        )
      },
      test("GeneralUISettings") {
        val json = "{\"allowed_reactions\":[\"example\"],\"custom_emojis\":[\"example\"],\"default_theme\":\"example\"}"
        val decoded = json.fromJson[GeneralUISettings]
        val expected = Set("allowed_reactions", "custom_emojis", "default_theme")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[GeneralUISettings]) == decoded,
          roundTripFields[GeneralUISettings](json).contains(expected)
        )
      },
      test("GenerateRepoOption") {
        val json = "{\"avatar\":false,\"default_branch\":\"example\",\"description\":\"example\",\"git_content\":false,\"git_hooks\":false,\"labels\":false,\"name\":\"example\",\"owner\":\"example\",\"private\":false,\"protected_branch\":false,\"topics\":false,\"webhooks\":false}"
        val decoded = json.fromJson[GenerateRepoOption]
        val expected = Set(
          "avatar", "default_branch", "description", "git_content", "git_hooks", "labels", "name", "owner", "private",
          "protected_branch", "topics", "webhooks"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[GenerateRepoOption]) == decoded,
          roundTripFields[GenerateRepoOption](json).contains(expected)
        )
      },
      test("GetFilesOptions") {
        val json = "{\"files\":[\"example\"]}"
        val decoded = json.fromJson[GetFilesOptions]
        val expected = Set("files")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[GetFilesOptions]) == decoded,
          roundTripFields[GetFilesOptions](json).contains(expected)
        )
      },
      test("GitBlobResponse") {
        val json = "{\"content\":\"example\",\"encoding\":\"example\",\"lfs_oid\":\"example\",\"lfs_size\":3,\"sha\":\"example\",\"size\":3,\"url\":\"example\"}"
        val decoded = json.fromJson[GitBlobResponse]
        val expected = Set("content", "encoding", "lfs_oid", "lfs_size", "sha", "size", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[GitBlobResponse]) == decoded,
          roundTripFields[GitBlobResponse](json).contains(expected)
        )
      },
      test("GitEntry") {
        val json = "{\"mode\":\"example\",\"path\":\"example\",\"sha\":\"example\",\"size\":3,\"type\":\"example\",\"url\":\"example\"}"
        val decoded = json.fromJson[GitEntry]
        val expected = Set("mode", "path", "sha", "size", "type", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[GitEntry]) == decoded,
          roundTripFields[GitEntry](json).contains(expected)
        )
      },
      test("GitHook") {
        val json = "{\"content\":\"example\",\"is_active\":false,\"name\":\"example\"}"
        val decoded = json.fromJson[GitHook]
        val expected = Set("content", "is_active", "name")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[GitHook]) == decoded,
          roundTripFields[GitHook](json).contains(expected)
        )
      },
      test("GitObject") {
        val json = "{\"sha\":\"example\",\"type\":\"example\",\"url\":\"example\"}"
        val decoded = json.fromJson[GitObject]
        val expected = Set("sha", "type", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[GitObject]) == decoded,
          roundTripFields[GitObject](json).contains(expected)
        )
      },
      test("GitTreeResponse") {
        val json = "{\"page\":3,\"sha\":\"example\",\"total_count\":3,\"tree\":[{\"mode\":\"example\",\"path\":\"example\",\"sha\":\"example\",\"size\":3,\"type\":\"example\",\"url\":\"example\"}],\"truncated\":false,\"url\":\"example\"}"
        val decoded = json.fromJson[GitTreeResponse]
        val expected = Set("page", "sha", "total_count", "tree", "truncated", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[GitTreeResponse]) == decoded,
          roundTripFields[GitTreeResponse](json).contains(expected)
        )
      },
      test("GitignoreTemplateInfo") {
        val json = "{\"name\":\"example\",\"source\":\"example\"}"
        val decoded = json.fromJson[GitignoreTemplateInfo]
        val expected = Set("name", "source")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[GitignoreTemplateInfo]) == decoded,
          roundTripFields[GitignoreTemplateInfo](json).contains(expected)
        )
      },
      test("Hook") {
        val json = "{\"active\":false,\"authorization_header\":\"example\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"created_at\":\"2026-09-29T00:00:00Z\",\"events\":[\"example\"],\"id\":3,\"name\":\"example\",\"type\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}"
        val decoded = json.fromJson[Hook]
        val expected = Set(
          "active", "authorization_header", "branch_filter", "config", "created_at", "events", "id", "name", "type",
          "updated_at"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Hook]) == decoded,
          roundTripFields[Hook](json).contains(expected)
        )
      },
      test("Identity") {
        val json = "{\"email\":\"example\",\"name\":\"example\"}"
        val decoded = json.fromJson[Identity]
        val expected = Set("email", "name")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Identity]) == decoded,
          roundTripFields[Identity](json).contains(expected)
        )
      },
      test("InternalTracker") {
        val json = "{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false}"
        val decoded = json.fromJson[InternalTracker]
        val expected = Set("allow_only_contributors_to_track_time", "enable_issue_dependencies", "enable_time_tracker")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[InternalTracker]) == decoded,
          roundTripFields[InternalTracker](json).contains(expected)
        )
      },
      test("Issue") {
        val json = "{\"assets\":[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}],\"assignee\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"assignees\":[{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}],\"body\":\"example\",\"closed_at\":\"2026-09-29T00:00:00Z\",\"comments\":3,\"content_version\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"due_date\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":3,\"is_locked\":false,\"labels\":[{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"id\":3,\"is_archived\":false,\"name\":\"example\",\"url\":\"example\"}],\"milestone\":{\"closed_at\":\"2026-09-29T00:00:00Z\",\"closed_issues\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"due_on\":\"2026-09-29T00:00:00Z\",\"id\":3,\"open_issues\":3,\"state\":\"open\",\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"},\"number\":3,\"original_author\":\"example\",\"original_author_id\":3,\"pin_order\":3,\"projects\":[{\"closed_at\":\"2026-09-29T00:00:00Z\",\"created_at\":\"2026-09-29T00:00:00Z\",\"creator_id\":3,\"description\":\"example\",\"id\":3,\"is_closed\":false,\"owner_id\":3,\"repo_id\":3,\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}],\"pull_request\":{\"draft\":false,\"html_url\":\"example\",\"merged\":false,\"merged_at\":\"2026-09-29T00:00:00Z\"},\"ref\":\"example\",\"repository\":{\"full_name\":\"example\",\"id\":3,\"name\":\"example\",\"owner\":\"example\"},\"state\":\"open\",\"time_estimate\":3,\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}}"
        val decoded = json.fromJson[Issue]
        val expected = Set(
          "assets", "assignee", "assignees", "body", "closed_at", "comments", "content_version", "created_at",
          "due_date", "html_url", "id", "is_locked", "labels", "milestone", "number", "original_author",
          "original_author_id", "pin_order", "projects", "pull_request", "ref", "repository", "state", "time_estimate",
          "title", "updated_at", "url", "user"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Issue]) == decoded,
          roundTripFields[Issue](json).contains(expected)
        )
      },
      test("IssueAssigneesOption") {
        val json = "{\"assignees\":[\"example\"]}"
        val decoded = json.fromJson[IssueAssigneesOption]
        val expected = Set("assignees")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[IssueAssigneesOption]) == decoded,
          roundTripFields[IssueAssigneesOption](json).contains(expected)
        )
      },
      test("IssueConfig") {
        val json = "{\"blank_issues_enabled\":false,\"contact_links\":[{\"about\":\"example\",\"name\":\"example\",\"url\":\"example\"}]}"
        val decoded = json.fromJson[IssueConfig]
        val expected = Set("blank_issues_enabled", "contact_links")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[IssueConfig]) == decoded,
          roundTripFields[IssueConfig](json).contains(expected)
        )
      },
      test("IssueConfigContactLink") {
        val json = "{\"about\":\"example\",\"name\":\"example\",\"url\":\"example\"}"
        val decoded = json.fromJson[IssueConfigContactLink]
        val expected = Set("about", "name", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[IssueConfigContactLink]) == decoded,
          roundTripFields[IssueConfigContactLink](json).contains(expected)
        )
      },
      test("IssueConfigValidation") {
        val json = "{\"message\":\"example\",\"valid\":false}"
        val decoded = json.fromJson[IssueConfigValidation]
        val expected = Set("message", "valid")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[IssueConfigValidation]) == decoded,
          roundTripFields[IssueConfigValidation](json).contains(expected)
        )
      },
      test("IssueDeadline") {
        val json = "{\"due_date\":\"2026-09-29T00:00:00Z\"}"
        val decoded = json.fromJson[IssueDeadline]
        val expected = Set("due_date")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[IssueDeadline]) == decoded,
          roundTripFields[IssueDeadline](json).contains(expected)
        )
      },
      test("IssueFormField") {
        val json = "{\"attributes\":{\"example\":null},\"id\":\"example\",\"type\":\"markdown\",\"validations\":{\"example\":null},\"visible\":[\"form\"]}"
        val decoded = json.fromJson[IssueFormField]
        val expected = Set("attributes", "id", "type", "validations", "visible")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[IssueFormField]) == decoded,
          roundTripFields[IssueFormField](json).contains(expected)
        )
      },
      test("IssueLabelsOption") {
        val json = "{\"labels\":[null]}"
        val decoded = json.fromJson[IssueLabelsOption]
        val expected = Set("labels")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[IssueLabelsOption]) == decoded,
          roundTripFields[IssueLabelsOption](json).contains(expected)
        )
      },
      test("IssueMeta") {
        val json = "{\"index\":3,\"owner\":\"example\",\"repo\":\"example\"}"
        val decoded = json.fromJson[IssueMeta]
        val expected = Set("index", "owner", "repo")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[IssueMeta]) == decoded,
          roundTripFields[IssueMeta](json).contains(expected)
        )
      },
      test("IssueTemplate") {
        val json = "{\"about\":\"example\",\"assignees\":[\"example\"],\"body\":[{\"attributes\":{\"example\":null},\"id\":\"example\",\"type\":\"markdown\",\"validations\":{\"example\":null},\"visible\":[\"form\"]}],\"content\":\"example\",\"file_name\":\"example\",\"labels\":[\"example\"],\"name\":\"example\",\"ref\":\"example\",\"title\":\"example\"}"
        val decoded = json.fromJson[IssueTemplate]
        val expected = Set("about", "assignees", "body", "content", "file_name", "labels", "name", "ref", "title")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[IssueTemplate]) == decoded,
          roundTripFields[IssueTemplate](json).contains(expected)
        )
      },
      test("IssueTemplateStringSlice") {
        val json = "[\"example\"]"
        val decoded = json.fromJson[IssueTemplateStringSlice]
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[IssueTemplateStringSlice]) == decoded
        )
      },
      test("Label") {
        val json = "{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"id\":3,\"is_archived\":false,\"name\":\"example\",\"url\":\"example\"}"
        val decoded = json.fromJson[Label]
        val expected = Set("color", "description", "exclusive", "id", "is_archived", "name", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Label]) == decoded,
          roundTripFields[Label](json).contains(expected)
        )
      },
      test("LabelTemplate") {
        val json = "{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"name\":\"example\"}"
        val decoded = json.fromJson[LabelTemplate]
        val expected = Set("color", "description", "exclusive", "name")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[LabelTemplate]) == decoded,
          roundTripFields[LabelTemplate](json).contains(expected)
        )
      },
      test("LicenseTemplateInfo") {
        val json = "{\"body\":\"example\",\"implementation\":\"example\",\"key\":\"example\",\"name\":\"example\",\"url\":\"example\"}"
        val decoded = json.fromJson[LicenseTemplateInfo]
        val expected = Set("body", "implementation", "key", "name", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[LicenseTemplateInfo]) == decoded,
          roundTripFields[LicenseTemplateInfo](json).contains(expected)
        )
      },
      test("LicensesTemplateListEntry") {
        val json = "{\"key\":\"example\",\"name\":\"example\",\"url\":\"example\"}"
        val decoded = json.fromJson[LicensesTemplateListEntry]
        val expected = Set("key", "name", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[LicensesTemplateListEntry]) == decoded,
          roundTripFields[LicensesTemplateListEntry](json).contains(expected)
        )
      },
      test("LockIssueOption") {
        val json = "{\"lock_reason\":\"example\"}"
        val decoded = json.fromJson[LockIssueOption]
        val expected = Set("lock_reason")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[LockIssueOption]) == decoded,
          roundTripFields[LockIssueOption](json).contains(expected)
        )
      },
      test("MarkdownOption") {
        val json = "{\"Context\":\"example\",\"Mode\":\"example\",\"Text\":\"example\",\"Wiki\":false}"
        val decoded = json.fromJson[MarkdownOption]
        val expected = Set("Context", "Mode", "Text", "Wiki")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[MarkdownOption]) == decoded,
          roundTripFields[MarkdownOption](json).contains(expected)
        )
      },
      test("MarkupOption") {
        val json = "{\"Context\":\"example\",\"FilePath\":\"example\",\"Mode\":\"example\",\"Text\":\"example\",\"Wiki\":false}"
        val decoded = json.fromJson[MarkupOption]
        val expected = Set("Context", "FilePath", "Mode", "Text", "Wiki")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[MarkupOption]) == decoded,
          roundTripFields[MarkupOption](json).contains(expected)
        )
      },
      test("MergePullRequestOption") {
        val json = "{\"delete_branch_after_merge\":false,\"do\":\"merge\",\"force_merge\":false,\"head_commit_id\":\"example\",\"merge_commit_id\":\"example\",\"merge_message_field\":\"example\",\"merge_title_field\":\"example\",\"merge_when_checks_succeed\":false}"
        val decoded = json.fromJson[MergePullRequestOption]
        val expected = Set(
          "delete_branch_after_merge", "do", "force_merge", "head_commit_id", "merge_commit_id", "merge_message_field",
          "merge_title_field", "merge_when_checks_succeed"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[MergePullRequestOption]) == decoded,
          roundTripFields[MergePullRequestOption](json).contains(expected)
        )
      },
      test("MergeUpstreamRequest") {
        val json = "{\"branch\":\"example\",\"ff_only\":false}"
        val decoded = json.fromJson[MergeUpstreamRequest]
        val expected = Set("branch", "ff_only")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[MergeUpstreamRequest]) == decoded,
          roundTripFields[MergeUpstreamRequest](json).contains(expected)
        )
      },
      test("MergeUpstreamResponse") {
        val json = "{\"merge_type\":\"example\"}"
        val decoded = json.fromJson[MergeUpstreamResponse]
        val expected = Set("merge_type")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[MergeUpstreamResponse]) == decoded,
          roundTripFields[MergeUpstreamResponse](json).contains(expected)
        )
      },
      test("MigrateRepoOptions") {
        val json = "{\"auth_password\":\"example\",\"auth_token\":\"example\",\"auth_username\":\"example\",\"aws_access_key_id\":\"example\",\"aws_secret_access_key\":\"example\",\"clone_addr\":\"example\",\"description\":\"example\",\"issues\":false,\"labels\":false,\"lfs\":false,\"lfs_endpoint\":\"example\",\"milestones\":false,\"mirror\":false,\"mirror_interval\":\"example\",\"private\":false,\"pull_requests\":false,\"releases\":false,\"repo_name\":\"example\",\"repo_owner\":\"example\",\"service\":\"git\",\"uid\":3,\"wiki\":false}"
        val decoded = json.fromJson[MigrateRepoOptions]
        val expected = Set(
          "auth_password", "auth_token", "auth_username", "aws_access_key_id", "aws_secret_access_key", "clone_addr",
          "description", "issues", "labels", "lfs", "lfs_endpoint", "milestones", "mirror", "mirror_interval",
          "private", "pull_requests", "releases", "repo_name", "repo_owner", "service", "uid", "wiki"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[MigrateRepoOptions]) == decoded,
          roundTripFields[MigrateRepoOptions](json).contains(expected)
        )
      },
      test("Milestone") {
        val json = "{\"closed_at\":\"2026-09-29T00:00:00Z\",\"closed_issues\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"due_on\":\"2026-09-29T00:00:00Z\",\"id\":3,\"open_issues\":3,\"state\":\"open\",\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}"
        val decoded = json.fromJson[Milestone]
        val expected = Set(
          "closed_at", "closed_issues", "created_at", "description", "due_on", "id", "open_issues", "state", "title",
          "updated_at"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Milestone]) == decoded,
          roundTripFields[Milestone](json).contains(expected)
        )
      },
      test("NewIssuePinsAllowed") {
        val json = "{\"issues\":false,\"pull_requests\":false}"
        val decoded = json.fromJson[NewIssuePinsAllowed]
        val expected = Set("issues", "pull_requests")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[NewIssuePinsAllowed]) == decoded,
          roundTripFields[NewIssuePinsAllowed](json).contains(expected)
        )
      },
      test("NodeInfo") {
        val json = "{\"metadata\":{},\"openRegistrations\":false,\"protocols\":[\"example\"],\"services\":{\"inbound\":[\"example\"],\"outbound\":[\"example\"]},\"software\":{\"homepage\":\"example\",\"name\":\"example\",\"repository\":\"example\",\"version\":\"example\"},\"usage\":{\"localComments\":3,\"localPosts\":3,\"users\":{\"activeHalfyear\":3,\"activeMonth\":3,\"total\":3}},\"version\":\"example\"}"
        val decoded = json.fromJson[NodeInfo]
        val expected = Set("metadata", "openRegistrations", "protocols", "services", "software", "usage", "version")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[NodeInfo]) == decoded,
          roundTripFields[NodeInfo](json).contains(expected)
        )
      },
      test("NodeInfoServices") {
        val json = "{\"inbound\":[\"example\"],\"outbound\":[\"example\"]}"
        val decoded = json.fromJson[NodeInfoServices]
        val expected = Set("inbound", "outbound")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[NodeInfoServices]) == decoded,
          roundTripFields[NodeInfoServices](json).contains(expected)
        )
      },
      test("NodeInfoSoftware") {
        val json = "{\"homepage\":\"example\",\"name\":\"example\",\"repository\":\"example\",\"version\":\"example\"}"
        val decoded = json.fromJson[NodeInfoSoftware]
        val expected = Set("homepage", "name", "repository", "version")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[NodeInfoSoftware]) == decoded,
          roundTripFields[NodeInfoSoftware](json).contains(expected)
        )
      },
      test("NodeInfoUsage") {
        val json = "{\"localComments\":3,\"localPosts\":3,\"users\":{\"activeHalfyear\":3,\"activeMonth\":3,\"total\":3}}"
        val decoded = json.fromJson[NodeInfoUsage]
        val expected = Set("localComments", "localPosts", "users")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[NodeInfoUsage]) == decoded,
          roundTripFields[NodeInfoUsage](json).contains(expected)
        )
      },
      test("NodeInfoUsageUsers") {
        val json = "{\"activeHalfyear\":3,\"activeMonth\":3,\"total\":3}"
        val decoded = json.fromJson[NodeInfoUsageUsers]
        val expected = Set("activeHalfyear", "activeMonth", "total")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[NodeInfoUsageUsers]) == decoded,
          roundTripFields[NodeInfoUsageUsers](json).contains(expected)
        )
      },
      test("Note") {
        val json = "{\"commit\":{\"author\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"committer\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"message\":\"example\",\"tree\":{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"},\"url\":\"example\",\"verification\":{\"payload\":\"example\",\"reason\":\"example\",\"signature\":\"example\",\"signer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"verified\":false}},\"committer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"created\":\"2026-09-29T00:00:00Z\",\"files\":[{\"filename\":\"example\",\"status\":\"example\"}],\"html_url\":\"example\",\"parents\":[{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"}],\"sha\":\"example\",\"stats\":{\"additions\":3,\"deletions\":3,\"total\":3},\"url\":\"example\"},\"message\":\"example\"}"
        val decoded = json.fromJson[Note]
        val expected = Set("commit", "message")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Note]) == decoded,
          roundTripFields[Note](json).contains(expected)
        )
      },
      test("NotificationCount") {
        val json = "{\"new\":3}"
        val decoded = json.fromJson[NotificationCount]
        val expected = Set("new")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[NotificationCount]) == decoded,
          roundTripFields[NotificationCount](json).contains(expected)
        )
      },
      test("NotificationSubject") {
        val json = "{\"html_url\":\"example\",\"latest_comment_html_url\":\"example\",\"latest_comment_url\":\"example\",\"state\":\"open\",\"title\":\"example\",\"type\":\"Issue\",\"url\":\"example\"}"
        val decoded = json.fromJson[NotificationSubject]
        val expected = Set("html_url", "latest_comment_html_url", "latest_comment_url", "state", "title", "type", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[NotificationSubject]) == decoded,
          roundTripFields[NotificationSubject](json).contains(expected)
        )
      },
      test("NotificationThread") {
        val json = "{\"id\":3,\"pinned\":false,\"repository\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"subject\":{\"html_url\":\"example\",\"latest_comment_html_url\":\"example\",\"latest_comment_url\":\"example\",\"state\":\"open\",\"title\":\"example\",\"type\":\"Issue\",\"url\":\"example\"},\"unread\":false,\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\"}"
        val decoded = json.fromJson[NotificationThread]
        val expected = Set("id", "pinned", "repository", "subject", "unread", "updated_at", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[NotificationThread]) == decoded,
          roundTripFields[NotificationThread](json).contains(expected)
        )
      },
      test("OAuth2Application") {
        val json = "{\"client_id\":\"example\",\"client_secret\":\"example\",\"confidential_client\":false,\"created\":\"2026-09-29T00:00:00Z\",\"id\":3,\"name\":\"example\",\"redirect_uris\":[\"example\"],\"skip_secondary_authorization\":false}"
        val decoded = json.fromJson[OAuth2Application]
        val expected = Set(
          "client_id", "client_secret", "confidential_client", "created", "id", "name", "redirect_uris",
          "skip_secondary_authorization"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[OAuth2Application]) == decoded,
          roundTripFields[OAuth2Application](json).contains(expected)
        )
      },
      test("Organization") {
        val json = "{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"}"
        val decoded = json.fromJson[Organization]
        val expected = Set(
          "avatar_url", "description", "email", "full_name", "id", "location", "name", "repo_admin_change_team_access",
          "username", "visibility", "website"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Organization]) == decoded,
          roundTripFields[Organization](json).contains(expected)
        )
      },
      test("OrganizationPermissions") {
        val json = "{\"can_create_repository\":false,\"can_read\":false,\"can_write\":false,\"is_admin\":false,\"is_owner\":false}"
        val decoded = json.fromJson[OrganizationPermissions]
        val expected = Set("can_create_repository", "can_read", "can_write", "is_admin", "is_owner")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[OrganizationPermissions]) == decoded,
          roundTripFields[OrganizationPermissions](json).contains(expected)
        )
      },
      test("PRBranchInfo") {
        val json = "{\"label\":\"example\",\"ref\":\"example\",\"repo\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"repo_id\":3,\"sha\":\"example\"}"
        val decoded = json.fromJson[PRBranchInfo]
        val expected = Set("label", "ref", "repo", "repo_id", "sha")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[PRBranchInfo]) == decoded,
          roundTripFields[PRBranchInfo](json).contains(expected)
        )
      },
      test("Package") {
        val json = "{\"created_at\":\"2026-09-29T00:00:00Z\",\"creator\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"html_url\":\"example\",\"id\":3,\"name\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"repository\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"type\":\"example\",\"version\":\"example\"}"
        val decoded = json.fromJson[Package]
        val expected = Set("created_at", "creator", "html_url", "id", "name", "owner", "repository", "type", "version")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Package]) == decoded,
          roundTripFields[Package](json).contains(expected)
        )
      },
      test("PackageFile") {
        val json = "{\"id\":3,\"md5\":\"example\",\"name\":\"example\",\"sha1\":\"example\",\"sha256\":\"example\",\"sha512\":\"example\",\"size\":3}"
        val decoded = json.fromJson[PackageFile]
        val expected = Set("id", "md5", "name", "sha1", "sha256", "sha512", "size")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[PackageFile]) == decoded,
          roundTripFields[PackageFile](json).contains(expected)
        )
      },
      test("PayloadCommit") {
        val json = "{\"added\":[\"example\"],\"author\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"committer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"id\":\"example\",\"message\":\"example\",\"modified\":[\"example\"],\"removed\":[\"example\"],\"timestamp\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"verification\":{\"payload\":\"example\",\"reason\":\"example\",\"signature\":\"example\",\"signer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"verified\":false}}"
        val decoded = json.fromJson[PayloadCommit]
        val expected = Set("added", "author", "committer", "id", "message", "modified", "removed", "timestamp", "url", "verification")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[PayloadCommit]) == decoded,
          roundTripFields[PayloadCommit](json).contains(expected)
        )
      },
      test("PayloadCommitVerification") {
        val json = "{\"payload\":\"example\",\"reason\":\"example\",\"signature\":\"example\",\"signer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"verified\":false}"
        val decoded = json.fromJson[PayloadCommitVerification]
        val expected = Set("payload", "reason", "signature", "signer", "verified")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[PayloadCommitVerification]) == decoded,
          roundTripFields[PayloadCommitVerification](json).contains(expected)
        )
      },
      test("PayloadUser") {
        val json = "{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"}"
        val decoded = json.fromJson[PayloadUser]
        val expected = Set("email", "name", "username")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[PayloadUser]) == decoded,
          roundTripFields[PayloadUser](json).contains(expected)
        )
      },
      test("Permission") {
        val json = "{\"admin\":false,\"pull\":false,\"push\":false}"
        val decoded = json.fromJson[Permission]
        val expected = Set("admin", "pull", "push")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Permission]) == decoded,
          roundTripFields[Permission](json).contains(expected)
        )
      },
      test("Project") {
        val json = "{\"closed_at\":\"2026-09-29T00:00:00Z\",\"created_at\":\"2026-09-29T00:00:00Z\",\"creator_id\":3,\"description\":\"example\",\"id\":3,\"is_closed\":false,\"owner_id\":3,\"repo_id\":3,\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}"
        val decoded = json.fromJson[Project]
        val expected = Set(
          "closed_at", "created_at", "creator_id", "description", "id", "is_closed", "owner_id", "repo_id", "title",
          "updated_at"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Project]) == decoded,
          roundTripFields[Project](json).contains(expected)
        )
      },
      test("PublicKey") {
        val json = "{\"created_at\":\"2026-09-29T00:00:00Z\",\"fingerprint\":\"example\",\"id\":3,\"key\":\"example\",\"key_type\":\"example\",\"last_used_at\":\"2026-09-29T00:00:00Z\",\"read_only\":false,\"title\":\"example\",\"url\":\"example\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}}"
        val decoded = json.fromJson[PublicKey]
        val expected = Set("created_at", "fingerprint", "id", "key", "key_type", "last_used_at", "read_only", "title", "url", "user")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[PublicKey]) == decoded,
          roundTripFields[PublicKey](json).contains(expected)
        )
      },
      test("PullRequest") {
        val json = "{\"additions\":3,\"allow_maintainer_edit\":false,\"assignee\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"assignees\":[{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}],\"base\":{\"label\":\"example\",\"ref\":\"example\",\"repo\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"repo_id\":3,\"sha\":\"example\"},\"body\":\"example\",\"changed_files\":3,\"closed_at\":\"2026-09-29T00:00:00Z\",\"comments\":3,\"content_version\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"deletions\":3,\"diff_url\":\"example\",\"draft\":false,\"due_date\":\"2026-09-29T00:00:00Z\",\"head\":{\"label\":\"example\",\"ref\":\"example\",\"repo\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"repo_id\":3,\"sha\":\"example\"},\"html_url\":\"example\",\"id\":3,\"is_locked\":false,\"labels\":[{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"id\":3,\"is_archived\":false,\"name\":\"example\",\"url\":\"example\"}],\"merge_base\":\"example\",\"merge_commit_sha\":\"example\",\"mergeable\":false,\"merged\":false,\"merged_at\":\"2026-09-29T00:00:00Z\",\"merged_by\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"milestone\":{\"closed_at\":\"2026-09-29T00:00:00Z\",\"closed_issues\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"due_on\":\"2026-09-29T00:00:00Z\",\"id\":3,\"open_issues\":3,\"state\":\"open\",\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"},\"number\":3,\"patch_url\":\"example\",\"pin_order\":3,\"requested_reviewers\":[{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}],\"requested_reviewers_teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}],\"review_comments\":3,\"state\":\"open\",\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}}"
        val decoded = json.fromJson[PullRequest]
        val expected = Set(
          "additions", "allow_maintainer_edit", "assignee", "assignees", "base", "body", "changed_files", "closed_at",
          "comments", "content_version", "created_at", "deletions", "diff_url", "draft", "due_date", "head", "html_url",
          "id", "is_locked", "labels", "merge_base", "merge_commit_sha", "mergeable", "merged", "merged_at",
          "merged_by", "milestone", "number", "patch_url", "pin_order", "requested_reviewers",
          "requested_reviewers_teams", "review_comments", "state", "title", "updated_at", "url", "user"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[PullRequest]) == decoded,
          roundTripFields[PullRequest](json).contains(expected)
        )
      },
      test("PullRequestMeta") {
        val json = "{\"draft\":false,\"html_url\":\"example\",\"merged\":false,\"merged_at\":\"2026-09-29T00:00:00Z\"}"
        val decoded = json.fromJson[PullRequestMeta]
        val expected = Set("draft", "html_url", "merged", "merged_at")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[PullRequestMeta]) == decoded,
          roundTripFields[PullRequestMeta](json).contains(expected)
        )
      },
      test("PullRequestMinimal") {
        val json = "{\"base\":{\"ref\":\"example\",\"repo\":{\"id\":3,\"name\":\"example\",\"url\":\"example\"},\"sha\":\"example\"},\"head\":{\"ref\":\"example\",\"repo\":{\"id\":3,\"name\":\"example\",\"url\":\"example\"},\"sha\":\"example\"},\"id\":3,\"number\":3,\"url\":\"example\"}"
        val decoded = json.fromJson[PullRequestMinimal]
        val expected = Set("base", "head", "id", "number", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[PullRequestMinimal]) == decoded,
          roundTripFields[PullRequestMinimal](json).contains(expected)
        )
      },
      test("PullRequestMinimalHead") {
        val json = "{\"ref\":\"example\",\"repo\":{\"id\":3,\"name\":\"example\",\"url\":\"example\"},\"sha\":\"example\"}"
        val decoded = json.fromJson[PullRequestMinimalHead]
        val expected = Set("ref", "repo", "sha")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[PullRequestMinimalHead]) == decoded,
          roundTripFields[PullRequestMinimalHead](json).contains(expected)
        )
      },
      test("PullRequestMinimalHeadRepo") {
        val json = "{\"id\":3,\"name\":\"example\",\"url\":\"example\"}"
        val decoded = json.fromJson[PullRequestMinimalHeadRepo]
        val expected = Set("id", "name", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[PullRequestMinimalHeadRepo]) == decoded,
          roundTripFields[PullRequestMinimalHeadRepo](json).contains(expected)
        )
      },
      test("PullReview") {
        val json = "{\"body\":\"example\",\"comments_count\":3,\"commit_id\":\"example\",\"dismissed\":false,\"html_url\":\"example\",\"id\":3,\"official\":false,\"pull_request_url\":\"example\",\"stale\":false,\"state\":\"APPROVED\",\"submitted_at\":\"2026-09-29T00:00:00Z\",\"team\":{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"},\"updated_at\":\"2026-09-29T00:00:00Z\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}}"
        val decoded = json.fromJson[PullReview]
        val expected = Set(
          "body", "comments_count", "commit_id", "dismissed", "html_url", "id", "official", "pull_request_url", "stale",
          "state", "submitted_at", "team", "updated_at", "user"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[PullReview]) == decoded,
          roundTripFields[PullReview](json).contains(expected)
        )
      },
      test("PullReviewComment") {
        val json = "{\"body\":\"example\",\"commit_id\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"diff_hunk\":\"example\",\"html_url\":\"example\",\"id\":3,\"original_commit_id\":\"example\",\"original_position\":3,\"path\":\"example\",\"position\":3,\"pull_request_review_id\":3,\"pull_request_url\":\"example\",\"resolver\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"updated_at\":\"2026-09-29T00:00:00Z\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}}"
        val decoded = json.fromJson[PullReviewComment]
        val expected = Set(
          "body", "commit_id", "created_at", "diff_hunk", "html_url", "id", "original_commit_id", "original_position",
          "path", "position", "pull_request_review_id", "pull_request_url", "resolver", "updated_at", "user"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[PullReviewComment]) == decoded,
          roundTripFields[PullReviewComment](json).contains(expected)
        )
      },
      test("PullReviewRequestOptions") {
        val json = "{\"reviewers\":[\"example\"],\"team_reviewers\":[\"example\"]}"
        val decoded = json.fromJson[PullReviewRequestOptions]
        val expected = Set("reviewers", "team_reviewers")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[PullReviewRequestOptions]) == decoded,
          roundTripFields[PullReviewRequestOptions](json).contains(expected)
        )
      },
      test("PushMirror") {
        val json = "{\"created\":\"2026-09-29T00:00:00Z\",\"interval\":\"example\",\"last_error\":\"example\",\"last_update\":\"2026-09-29T00:00:00Z\",\"remote_address\":\"example\",\"remote_name\":\"example\",\"repo_name\":\"example\",\"sync_on_commit\":false}"
        val decoded = json.fromJson[PushMirror]
        val expected = Set(
          "created", "interval", "last_error", "last_update", "remote_address", "remote_name", "repo_name",
          "sync_on_commit"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[PushMirror]) == decoded,
          roundTripFields[PushMirror](json).contains(expected)
        )
      },
      test("Reaction") {
        val json = "{\"content\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}}"
        val decoded = json.fromJson[Reaction]
        val expected = Set("content", "created_at", "user")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Reaction]) == decoded,
          roundTripFields[Reaction](json).contains(expected)
        )
      },
      test("Reference") {
        val json = "{\"object\":{\"sha\":\"example\",\"type\":\"example\",\"url\":\"example\"},\"ref\":\"example\",\"url\":\"example\"}"
        val decoded = json.fromJson[Reference]
        val expected = Set("object", "ref", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Reference]) == decoded,
          roundTripFields[Reference](json).contains(expected)
        )
      },
      test("Release") {
        val json = "{\"assets\":[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}],\"author\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"body\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"draft\":false,\"html_url\":\"example\",\"id\":3,\"name\":\"example\",\"prerelease\":false,\"published_at\":\"2026-09-29T00:00:00Z\",\"tag_name\":\"example\",\"tarball_url\":\"example\",\"target_commitish\":\"example\",\"upload_url\":\"example\",\"url\":\"example\",\"zipball_url\":\"example\"}"
        val decoded = json.fromJson[Release]
        val expected = Set(
          "assets", "author", "body", "created_at", "draft", "html_url", "id", "name", "prerelease", "published_at",
          "tag_name", "tarball_url", "target_commitish", "upload_url", "url", "zipball_url"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Release]) == decoded,
          roundTripFields[Release](json).contains(expected)
        )
      },
      test("RenameBranchRepoOption") {
        val json = "{\"name\":\"example\"}"
        val decoded = json.fromJson[RenameBranchRepoOption]
        val expected = Set("name")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[RenameBranchRepoOption]) == decoded,
          roundTripFields[RenameBranchRepoOption](json).contains(expected)
        )
      },
      test("RenameOrgOption") {
        val json = "{\"new_name\":\"example\"}"
        val decoded = json.fromJson[RenameOrgOption]
        val expected = Set("new_name")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[RenameOrgOption]) == decoded,
          roundTripFields[RenameOrgOption](json).contains(expected)
        )
      },
      test("RenameUserOption") {
        val json = "{\"new_username\":\"example\"}"
        val decoded = json.fromJson[RenameUserOption]
        val expected = Set("new_username")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[RenameUserOption]) == decoded,
          roundTripFields[RenameUserOption](json).contains(expected)
        )
      },
      test("RepoCollaboratorPermission") {
        val json = "{\"permission\":\"none\",\"role_name\":\"example\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}}"
        val decoded = json.fromJson[RepoCollaboratorPermission]
        val expected = Set("permission", "role_name", "user")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[RepoCollaboratorPermission]) == decoded,
          roundTripFields[RepoCollaboratorPermission](json).contains(expected)
        )
      },
      test("RepoCommit") {
        val json = "{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"committer\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"message\":\"example\",\"tree\":{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"},\"url\":\"example\",\"verification\":{\"payload\":\"example\",\"reason\":\"example\",\"signature\":\"example\",\"signer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"verified\":false}}"
        val decoded = json.fromJson[RepoCommit]
        val expected = Set("author", "committer", "message", "tree", "url", "verification")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[RepoCommit]) == decoded,
          roundTripFields[RepoCommit](json).contains(expected)
        )
      },
      test("RepoTopicOptions") {
        val json = "{\"topics\":[\"example\"]}"
        val decoded = json.fromJson[RepoTopicOptions]
        val expected = Set("topics")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[RepoTopicOptions]) == decoded,
          roundTripFields[RepoTopicOptions](json).contains(expected)
        )
      },
      test("RepoTransfer") {
        val json = "{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]}"
        val decoded = json.fromJson[RepoTransfer]
        val expected = Set("doer", "recipient", "teams")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[RepoTransfer]) == decoded,
          roundTripFields[RepoTransfer](json).contains(expected)
        )
      },
      test("Repository") {
        val json = "{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"}"
        val decoded = json.fromJson[Repository]
        val expected = Set(
          "allow_fast_forward_only_merge", "allow_manual_merge", "allow_merge_commits", "allow_merge_update",
          "allow_rebase", "allow_rebase_explicit", "allow_rebase_update", "allow_squash_merge", "archived",
          "archived_at", "autodetect_manual_merge", "avatar_url", "branch_count", "clone_url", "created_at",
          "default_allow_maintainer_edit", "default_branch", "default_delete_branch_after_merge", "default_merge_style",
          "default_target_branch", "default_update_style", "description", "empty", "external_tracker", "external_wiki",
          "fork", "forks_count", "full_name", "has_actions", "has_code", "has_issues", "has_packages", "has_projects",
          "has_pull_requests", "has_releases", "has_wiki", "html_url", "id", "ignore_whitespace_conflicts", "internal",
          "internal_tracker", "language", "languages_url", "licenses", "link", "mirror", "mirror_interval",
          "mirror_last_sync_at", "mirror_updated", "name", "object_format_name", "open_issues_count", "open_pr_counter",
          "original_url", "owner", "parent", "permissions", "private", "projects_mode", "release_counter",
          "repo_transfer", "size", "ssh_url", "stars_count", "template", "topics", "updated_at", "url",
          "watchers_count", "website"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Repository]) == decoded,
          roundTripFields[Repository](json).contains(expected)
        )
      },
      test("RepositoryMeta") {
        val json = "{\"full_name\":\"example\",\"id\":3,\"name\":\"example\",\"owner\":\"example\"}"
        val decoded = json.fromJson[RepositoryMeta]
        val expected = Set("full_name", "id", "name", "owner")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[RepositoryMeta]) == decoded,
          roundTripFields[RepositoryMeta](json).contains(expected)
        )
      },
      test("RunDetails") {
        val json = "{\"html_url\":\"example\",\"run_url\":\"example\",\"workflow_run_id\":3}"
        val decoded = json.fromJson[RunDetails]
        val expected = Set("html_url", "run_url", "workflow_run_id")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[RunDetails]) == decoded,
          roundTripFields[RunDetails](json).contains(expected)
        )
      },
      test("SearchResults") {
        val json = "{\"data\":[{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"}],\"ok\":false}"
        val decoded = json.fromJson[SearchResults]
        val expected = Set("data", "ok")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[SearchResults]) == decoded,
          roundTripFields[SearchResults](json).contains(expected)
        )
      },
      test("Secret") {
        val json = "{\"created_at\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"name\":\"example\"}"
        val decoded = json.fromJson[Secret]
        val expected = Set("created_at", "description", "name")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Secret]) == decoded,
          roundTripFields[Secret](json).contains(expected)
        )
      },
      test("ServerVersion") {
        val json = "{\"version\":\"example\"}"
        val decoded = json.fromJson[ServerVersion]
        val expected = Set("version")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[ServerVersion]) == decoded,
          roundTripFields[ServerVersion](json).contains(expected)
        )
      },
      test("StopWatch") {
        val json = "{\"created\":\"2026-09-29T00:00:00Z\",\"duration\":\"example\",\"issue_index\":3,\"issue_title\":\"example\",\"repo_name\":\"example\",\"repo_owner_name\":\"example\",\"seconds\":3}"
        val decoded = json.fromJson[StopWatch]
        val expected = Set("created", "duration", "issue_index", "issue_title", "repo_name", "repo_owner_name", "seconds")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[StopWatch]) == decoded,
          roundTripFields[StopWatch](json).contains(expected)
        )
      },
      test("SubmitPullReviewOptions") {
        val json = "{\"body\":\"example\",\"event\":\"APPROVED\"}"
        val decoded = json.fromJson[SubmitPullReviewOptions]
        val expected = Set("body", "event")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[SubmitPullReviewOptions]) == decoded,
          roundTripFields[SubmitPullReviewOptions](json).contains(expected)
        )
      },
      test("Tag") {
        val json = "{\"commit\":{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"},\"id\":\"example\",\"message\":\"example\",\"name\":\"example\",\"tarball_url\":\"example\",\"zipball_url\":\"example\"}"
        val decoded = json.fromJson[Tag]
        val expected = Set("commit", "id", "message", "name", "tarball_url", "zipball_url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Tag]) == decoded,
          roundTripFields[Tag](json).contains(expected)
        )
      },
      test("TagProtection") {
        val json = "{\"created_at\":\"2026-09-29T00:00:00Z\",\"id\":3,\"name_pattern\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"whitelist_teams\":[\"example\"],\"whitelist_usernames\":[\"example\"]}"
        val decoded = json.fromJson[TagProtection]
        val expected = Set("created_at", "id", "name_pattern", "updated_at", "whitelist_teams", "whitelist_usernames")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[TagProtection]) == decoded,
          roundTripFields[TagProtection](json).contains(expected)
        )
      },
      test("Team") {
        val json = "{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}"
        val decoded = json.fromJson[Team]
        val expected = Set(
          "can_create_org_repo", "description", "id", "includes_all_repositories", "name", "organization", "permission",
          "units", "units_map", "visibility"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[Team]) == decoded,
          roundTripFields[Team](json).contains(expected)
        )
      },
      test("TimeStamp") {
        val json = "3"
        val decoded = json.fromJson[TimeStamp]
        assertTrue(decoded.isRight, decoded.flatMap(value => value.toJson.fromJson[TimeStamp]) == decoded)
      },
      test("TimelineComment") {
        val json = "{\"assignee\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"assignee_team\":{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"},\"body\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"dependent_issue\":{\"assets\":[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}],\"assignee\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"assignees\":[{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}],\"body\":\"example\",\"closed_at\":\"2026-09-29T00:00:00Z\",\"comments\":3,\"content_version\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"due_date\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":3,\"is_locked\":false,\"labels\":[{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"id\":3,\"is_archived\":false,\"name\":\"example\",\"url\":\"example\"}],\"milestone\":{\"closed_at\":\"2026-09-29T00:00:00Z\",\"closed_issues\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"due_on\":\"2026-09-29T00:00:00Z\",\"id\":3,\"open_issues\":3,\"state\":\"open\",\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"},\"number\":3,\"original_author\":\"example\",\"original_author_id\":3,\"pin_order\":3,\"projects\":[{\"closed_at\":\"2026-09-29T00:00:00Z\",\"created_at\":\"2026-09-29T00:00:00Z\",\"creator_id\":3,\"description\":\"example\",\"id\":3,\"is_closed\":false,\"owner_id\":3,\"repo_id\":3,\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}],\"pull_request\":{\"draft\":false,\"html_url\":\"example\",\"merged\":false,\"merged_at\":\"2026-09-29T00:00:00Z\"},\"ref\":\"example\",\"repository\":{\"full_name\":\"example\",\"id\":3,\"name\":\"example\",\"owner\":\"example\"},\"state\":\"open\",\"time_estimate\":3,\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}},\"html_url\":\"example\",\"id\":3,\"issue_url\":\"example\",\"label\":{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"id\":3,\"is_archived\":false,\"name\":\"example\",\"url\":\"example\"},\"milestone\":{\"closed_at\":\"2026-09-29T00:00:00Z\",\"closed_issues\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"due_on\":\"2026-09-29T00:00:00Z\",\"id\":3,\"open_issues\":3,\"state\":\"open\",\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"},\"new_ref\":\"example\",\"new_title\":\"example\",\"old_milestone\":{\"closed_at\":\"2026-09-29T00:00:00Z\",\"closed_issues\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"due_on\":\"2026-09-29T00:00:00Z\",\"id\":3,\"open_issues\":3,\"state\":\"open\",\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"},\"old_project_id\":3,\"old_ref\":\"example\",\"old_title\":\"example\",\"project_id\":3,\"pull_request_url\":\"example\",\"ref_action\":\"example\",\"ref_comment\":{\"assets\":[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}],\"body\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":3,\"issue_url\":\"example\",\"original_author\":\"example\",\"original_author_id\":3,\"pull_request_url\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}},\"ref_commit_sha\":\"example\",\"ref_issue\":{\"assets\":[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}],\"assignee\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"assignees\":[{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}],\"body\":\"example\",\"closed_at\":\"2026-09-29T00:00:00Z\",\"comments\":3,\"content_version\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"due_date\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":3,\"is_locked\":false,\"labels\":[{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"id\":3,\"is_archived\":false,\"name\":\"example\",\"url\":\"example\"}],\"milestone\":{\"closed_at\":\"2026-09-29T00:00:00Z\",\"closed_issues\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"due_on\":\"2026-09-29T00:00:00Z\",\"id\":3,\"open_issues\":3,\"state\":\"open\",\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"},\"number\":3,\"original_author\":\"example\",\"original_author_id\":3,\"pin_order\":3,\"projects\":[{\"closed_at\":\"2026-09-29T00:00:00Z\",\"created_at\":\"2026-09-29T00:00:00Z\",\"creator_id\":3,\"description\":\"example\",\"id\":3,\"is_closed\":false,\"owner_id\":3,\"repo_id\":3,\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}],\"pull_request\":{\"draft\":false,\"html_url\":\"example\",\"merged\":false,\"merged_at\":\"2026-09-29T00:00:00Z\"},\"ref\":\"example\",\"repository\":{\"full_name\":\"example\",\"id\":3,\"name\":\"example\",\"owner\":\"example\"},\"state\":\"open\",\"time_estimate\":3,\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}},\"removed_assignee\":false,\"resolve_doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"review_id\":3,\"tracked_time\":{\"created\":\"2026-09-29T00:00:00Z\",\"id\":3,\"issue\":{\"assets\":[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}],\"assignee\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"assignees\":[{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}],\"body\":\"example\",\"closed_at\":\"2026-09-29T00:00:00Z\",\"comments\":3,\"content_version\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"due_date\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":3,\"is_locked\":false,\"labels\":[{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"id\":3,\"is_archived\":false,\"name\":\"example\",\"url\":\"example\"}],\"milestone\":{\"closed_at\":\"2026-09-29T00:00:00Z\",\"closed_issues\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"due_on\":\"2026-09-29T00:00:00Z\",\"id\":3,\"open_issues\":3,\"state\":\"open\",\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"},\"number\":3,\"original_author\":\"example\",\"original_author_id\":3,\"pin_order\":3,\"projects\":[{\"closed_at\":\"2026-09-29T00:00:00Z\",\"created_at\":\"2026-09-29T00:00:00Z\",\"creator_id\":3,\"description\":\"example\",\"id\":3,\"is_closed\":false,\"owner_id\":3,\"repo_id\":3,\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}],\"pull_request\":{\"draft\":false,\"html_url\":\"example\",\"merged\":false,\"merged_at\":\"2026-09-29T00:00:00Z\"},\"ref\":\"example\",\"repository\":{\"full_name\":\"example\",\"id\":3,\"name\":\"example\",\"owner\":\"example\"},\"state\":\"open\",\"time_estimate\":3,\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}},\"issue_id\":3,\"time\":3,\"user_id\":3,\"user_name\":\"example\"},\"type\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}}"
        val decoded = json.fromJson[TimelineComment]
        val expected = Set(
          "assignee", "assignee_team", "body", "created_at", "dependent_issue", "html_url", "id", "issue_url", "label",
          "milestone", "new_ref", "new_title", "old_milestone", "old_project_id", "old_ref", "old_title", "project_id",
          "pull_request_url", "ref_action", "ref_comment", "ref_commit_sha", "ref_issue", "removed_assignee",
          "resolve_doer", "review_id", "tracked_time", "type", "updated_at", "user"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[TimelineComment]) == decoded,
          roundTripFields[TimelineComment](json).contains(expected)
        )
      },
      test("TopicListResponse") {
        val json = "{\"topics\":[{\"created\":\"2026-09-29T00:00:00Z\",\"id\":3,\"repo_count\":3,\"topic_name\":\"example\",\"updated\":\"2026-09-29T00:00:00Z\"}]}"
        val decoded = json.fromJson[TopicListResponse]
        val expected = Set("topics")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[TopicListResponse]) == decoded,
          roundTripFields[TopicListResponse](json).contains(expected)
        )
      },
      test("TopicName") {
        val json = "{\"topics\":[\"example\"]}"
        val decoded = json.fromJson[TopicName]
        val expected = Set("topics")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[TopicName]) == decoded,
          roundTripFields[TopicName](json).contains(expected)
        )
      },
      test("TopicResponse") {
        val json = "{\"created\":\"2026-09-29T00:00:00Z\",\"id\":3,\"repo_count\":3,\"topic_name\":\"example\",\"updated\":\"2026-09-29T00:00:00Z\"}"
        val decoded = json.fromJson[TopicResponse]
        val expected = Set("created", "id", "repo_count", "topic_name", "updated")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[TopicResponse]) == decoded,
          roundTripFields[TopicResponse](json).contains(expected)
        )
      },
      test("TrackedTime") {
        val json = "{\"created\":\"2026-09-29T00:00:00Z\",\"id\":3,\"issue\":{\"assets\":[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}],\"assignee\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"assignees\":[{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}],\"body\":\"example\",\"closed_at\":\"2026-09-29T00:00:00Z\",\"comments\":3,\"content_version\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"due_date\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":3,\"is_locked\":false,\"labels\":[{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"id\":3,\"is_archived\":false,\"name\":\"example\",\"url\":\"example\"}],\"milestone\":{\"closed_at\":\"2026-09-29T00:00:00Z\",\"closed_issues\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"due_on\":\"2026-09-29T00:00:00Z\",\"id\":3,\"open_issues\":3,\"state\":\"open\",\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"},\"number\":3,\"original_author\":\"example\",\"original_author_id\":3,\"pin_order\":3,\"projects\":[{\"closed_at\":\"2026-09-29T00:00:00Z\",\"created_at\":\"2026-09-29T00:00:00Z\",\"creator_id\":3,\"description\":\"example\",\"id\":3,\"is_closed\":false,\"owner_id\":3,\"repo_id\":3,\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}],\"pull_request\":{\"draft\":false,\"html_url\":\"example\",\"merged\":false,\"merged_at\":\"2026-09-29T00:00:00Z\"},\"ref\":\"example\",\"repository\":{\"full_name\":\"example\",\"id\":3,\"name\":\"example\",\"owner\":\"example\"},\"state\":\"open\",\"time_estimate\":3,\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}},\"issue_id\":3,\"time\":3,\"user_id\":3,\"user_name\":\"example\"}"
        val decoded = json.fromJson[TrackedTime]
        val expected = Set("created", "id", "issue", "issue_id", "time", "user_id", "user_name")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[TrackedTime]) == decoded,
          roundTripFields[TrackedTime](json).contains(expected)
        )
      },
      test("TransferRepoOption") {
        val json = "{\"new_owner\":\"example\",\"team_ids\":[3]}"
        val decoded = json.fromJson[TransferRepoOption]
        val expected = Set("new_owner", "team_ids")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[TransferRepoOption]) == decoded,
          roundTripFields[TransferRepoOption](json).contains(expected)
        )
      },
      test("UpdateBranchProtectionPriories") {
        val json = "{\"ids\":[3]}"
        val decoded = json.fromJson[UpdateBranchProtectionPriories]
        val expected = Set("ids")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[UpdateBranchProtectionPriories]) == decoded,
          roundTripFields[UpdateBranchProtectionPriories](json).contains(expected)
        )
      },
      test("UpdateBranchRepoOption") {
        val json = "{\"force\":false,\"new_commit_id\":\"example\",\"old_commit_id\":\"example\"}"
        val decoded = json.fromJson[UpdateBranchRepoOption]
        val expected = Set("force", "new_commit_id", "old_commit_id")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[UpdateBranchRepoOption]) == decoded,
          roundTripFields[UpdateBranchRepoOption](json).contains(expected)
        )
      },
      test("UpdateFileOptions") {
        val json = "{\"author\":{\"email\":\"example\",\"name\":\"example\"},\"branch\":\"example\",\"committer\":{\"email\":\"example\",\"name\":\"example\"},\"content\":\"example\",\"dates\":{\"author\":\"2026-09-29T00:00:00Z\",\"committer\":\"2026-09-29T00:00:00Z\"},\"force_push\":false,\"from_path\":\"example\",\"message\":\"example\",\"new_branch\":\"example\",\"sha\":\"example\",\"signoff\":false}"
        val decoded = json.fromJson[UpdateFileOptions]
        val expected = Set(
          "author", "branch", "committer", "content", "dates", "force_push", "from_path", "message", "new_branch",
          "sha", "signoff"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[UpdateFileOptions]) == decoded,
          roundTripFields[UpdateFileOptions](json).contains(expected)
        )
      },
      test("UpdateRepoAvatarOption") {
        val json = "{\"image\":\"example\"}"
        val decoded = json.fromJson[UpdateRepoAvatarOption]
        val expected = Set("image")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[UpdateRepoAvatarOption]) == decoded,
          roundTripFields[UpdateRepoAvatarOption](json).contains(expected)
        )
      },
      test("UpdateUserAvatarOption") {
        val json = "{\"image\":\"example\"}"
        val decoded = json.fromJson[UpdateUserAvatarOption]
        val expected = Set("image")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[UpdateUserAvatarOption]) == decoded,
          roundTripFields[UpdateUserAvatarOption](json).contains(expected)
        )
      },
      test("UpdateVariableOption") {
        val json = "{\"description\":\"example\",\"name\":\"example\",\"value\":\"example\"}"
        val decoded = json.fromJson[UpdateVariableOption]
        val expected = Set("description", "name", "value")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[UpdateVariableOption]) == decoded,
          roundTripFields[UpdateVariableOption](json).contains(expected)
        )
      },
      test("User") {
        val json = "{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}"
        val decoded = json.fromJson[User]
        val expected = Set(
          "active", "avatar_url", "created", "description", "email", "followers_count", "following_count", "full_name",
          "html_url", "id", "is_admin", "language", "last_login", "location", "login", "login_name", "prohibit_login",
          "restricted", "source_id", "starred_repos_count", "visibility", "website"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[User]) == decoded,
          roundTripFields[User](json).contains(expected)
        )
      },
      test("UserBadgeOption") {
        val json = "{\"badge_slugs\":[\"example\"]}"
        val decoded = json.fromJson[UserBadgeOption]
        val expected = Set("badge_slugs")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[UserBadgeOption]) == decoded,
          roundTripFields[UserBadgeOption](json).contains(expected)
        )
      },
      test("UserHeatmapData") {
        val json = "{\"contributions\":3,\"timestamp\":3}"
        val decoded = json.fromJson[UserHeatmapData]
        val expected = Set("contributions", "timestamp")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[UserHeatmapData]) == decoded,
          roundTripFields[UserHeatmapData](json).contains(expected)
        )
      },
      test("UserMeta") {
        val json = "{\"id\":3,\"login\":\"example\"}"
        val decoded = json.fromJson[UserMeta]
        val expected = Set("id", "login")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[UserMeta]) == decoded,
          roundTripFields[UserMeta](json).contains(expected)
        )
      },
      test("UserSettings") {
        val json = "{\"description\":\"example\",\"diff_view_style\":\"example\",\"full_name\":\"example\",\"hide_activity\":false,\"hide_email\":false,\"language\":\"example\",\"location\":\"example\",\"theme\":\"example\",\"website\":\"example\"}"
        val decoded = json.fromJson[UserSettings]
        val expected = Set(
          "description", "diff_view_style", "full_name", "hide_activity", "hide_email", "language", "location", "theme",
          "website"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[UserSettings]) == decoded,
          roundTripFields[UserSettings](json).contains(expected)
        )
      },
      test("UserSettingsOptions") {
        val json = "{\"description\":\"example\",\"diff_view_style\":\"example\",\"full_name\":\"example\",\"hide_activity\":false,\"hide_email\":false,\"language\":\"example\",\"location\":\"example\",\"theme\":\"example\",\"website\":\"example\"}"
        val decoded = json.fromJson[UserSettingsOptions]
        val expected = Set(
          "description", "diff_view_style", "full_name", "hide_activity", "hide_email", "language", "location", "theme",
          "website"
        )
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[UserSettingsOptions]) == decoded,
          roundTripFields[UserSettingsOptions](json).contains(expected)
        )
      },
      test("WatchInfo") {
        val json = "{\"created_at\":\"2026-09-29T00:00:00Z\",\"ignored\":false,\"reason\":null,\"repository_url\":\"example\",\"subscribed\":false,\"url\":\"example\"}"
        val decoded = json.fromJson[WatchInfo]
        val expected = Set("created_at", "ignored", "repository_url", "subscribed", "url")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[WatchInfo]) == decoded,
          roundTripFields[WatchInfo](json).contains(expected)
        )
      },
      test("WikiCommit") {
        val json = "{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"commiter\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"message\":\"example\",\"sha\":\"example\"}"
        val decoded = json.fromJson[WikiCommit]
        val expected = Set("author", "commiter", "message", "sha")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[WikiCommit]) == decoded,
          roundTripFields[WikiCommit](json).contains(expected)
        )
      },
      test("WikiCommitList") {
        val json = "{\"commits\":[{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"commiter\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"message\":\"example\",\"sha\":\"example\"}],\"count\":3}"
        val decoded = json.fromJson[WikiCommitList]
        val expected = Set("commits", "count")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[WikiCommitList]) == decoded,
          roundTripFields[WikiCommitList](json).contains(expected)
        )
      },
      test("WikiPage") {
        val json = "{\"commit_count\":3,\"content_base64\":\"example\",\"footer\":\"example\",\"html_url\":\"example\",\"last_commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"commiter\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"message\":\"example\",\"sha\":\"example\"},\"sidebar\":\"example\",\"sub_url\":\"example\",\"title\":\"example\"}"
        val decoded = json.fromJson[WikiPage]
        val expected = Set("commit_count", "content_base64", "footer", "html_url", "last_commit", "sidebar", "sub_url", "title")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[WikiPage]) == decoded,
          roundTripFields[WikiPage](json).contains(expected)
        )
      },
      test("WikiPageMetaData") {
        val json = "{\"html_url\":\"example\",\"last_commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"commiter\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"message\":\"example\",\"sha\":\"example\"},\"sub_url\":\"example\",\"title\":\"example\"}"
        val decoded = json.fromJson[WikiPageMetaData]
        val expected = Set("html_url", "last_commit", "sub_url", "title")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[WikiPageMetaData]) == decoded,
          roundTripFields[WikiPageMetaData](json).contains(expected)
        )
      },
      test("RunnerRegistrationToken") {
        val json = "{\"token\":\"example\"}"
        val decoded = json.fromJson[RunnerRegistrationToken]
        val expected = Set("token")
        assertTrue(
          decoded.isRight,
          decoded.flatMap(value => value.toJson.fromJson[RunnerRegistrationToken]) == decoded,
          roundTripFields[RunnerRegistrationToken](json).contains(expected)
        )
      }
    )
