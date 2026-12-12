package io.worxbend.gitea4s.model.contract

import zio.json.*
import zio.test.*

object GeneratedRedactionSpec extends ZIOSpecDefault:
  def spec: Spec[Any, Any] =
    suite("contract models carrying secrets never render them")(
      test("AccessToken") {
        val rendered = "{\"created_at\":\"2026-09-29T00:00:00Z\",\"id\":3,\"last_used_at\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"scopes\":[\"example\"],\"sha1\":\"s3cr3t\",\"token_last_eight\":\"example\"}".fromJson[AccessToken].map(_.toString)
        assertTrue(rendered == Right("AccessToken(<redacted>)"), !rendered.exists(_.contains("s3cr3t")))
      },
      test("CreateHookOption") {
        val rendered = "{\"active\":false,\"authorization_header\":\"s3cr3t\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"events\":[\"example\"],\"name\":\"example\",\"type\":\"dingtalk\"}".fromJson[CreateHookOption].map(_.toString)
        assertTrue(rendered == Right("CreateHookOption(<redacted>)"), !rendered.exists(_.contains("s3cr3t")))
      },
      test("CreateHookOptionConfig") {
        val rendered = "{\"example\":\"s3cr3t\"}".fromJson[CreateHookOptionConfig].map(_.toString)
        assertTrue(rendered == Right("CreateHookOptionConfig(<redacted>)"), !rendered.exists(_.contains("s3cr3t")))
      },
      test("CreateOrUpdateSecretOption") {
        val rendered = "{\"data\":\"s3cr3t\",\"description\":\"example\"}".fromJson[CreateOrUpdateSecretOption].map(_.toString)
        assertTrue(rendered == Right("CreateOrUpdateSecretOption(<redacted>)"), !rendered.exists(_.contains("s3cr3t")))
      },
      test("CreatePushMirrorOption") {
        val rendered = "{\"interval\":\"example\",\"remote_address\":\"example\",\"remote_password\":\"s3cr3t\",\"remote_username\":\"example\",\"sync_on_commit\":false}".fromJson[CreatePushMirrorOption].map(_.toString)
        assertTrue(rendered == Right("CreatePushMirrorOption(<redacted>)"), !rendered.exists(_.contains("s3cr3t")))
      },
      test("CreateUserOption") {
        val rendered = "{\"created_at\":\"2026-09-29T00:00:00Z\",\"email\":\"example\",\"full_name\":\"example\",\"login_name\":\"example\",\"must_change_password\":false,\"password\":\"s3cr3t\",\"restricted\":false,\"send_notify\":false,\"source_id\":3,\"username\":\"example\",\"visibility\":\"public\"}".fromJson[CreateUserOption].map(_.toString)
        assertTrue(rendered == Right("CreateUserOption(<redacted>)"), !rendered.exists(_.contains("s3cr3t")))
      },
      test("EditHookOption") {
        val rendered = "{\"active\":false,\"authorization_header\":\"s3cr3t\",\"branch_filter\":\"example\",\"config\":{\"secret\":\"s3cr3t\"},\"events\":[\"example\"],\"name\":\"example\"}".fromJson[EditHookOption].map(_.toString)
        assertTrue(rendered == Right("EditHookOption(<redacted>)"), !rendered.exists(_.contains("s3cr3t")))
      },
      test("EditRepoOption") {
        val rendered = "{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"autodetect_manual_merge\":false,\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"enable_prune\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"ignore_whitespace_conflicts\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"mirror_interval\":\"example\",\"mirror_password\":\"s3cr3t\",\"mirror_token\":\"s3cr3t\",\"mirror_username\":\"example\",\"name\":\"example\",\"private\":false,\"projects_mode\":\"example\",\"template\":false,\"website\":\"example\"}".fromJson[EditRepoOption].map(_.toString)
        assertTrue(rendered == Right("EditRepoOption(<redacted>)"), !rendered.exists(_.contains("s3cr3t")))
      },
      test("EditUserOption") {
        val rendered = "{\"active\":false,\"admin\":false,\"allow_create_organization\":false,\"allow_git_hook\":false,\"allow_import_local\":false,\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"location\":\"example\",\"login_name\":\"example\",\"max_repo_creation\":3,\"must_change_password\":false,\"password\":\"s3cr3t\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"visibility\":\"public\",\"website\":\"example\"}".fromJson[EditUserOption].map(_.toString)
        assertTrue(rendered == Right("EditUserOption(<redacted>)"), !rendered.exists(_.contains("s3cr3t")))
      },
      test("Hook") {
        val rendered = "{\"active\":false,\"authorization_header\":\"s3cr3t\",\"branch_filter\":\"example\",\"config\":{\"secret\":\"s3cr3t\"},\"created_at\":\"2026-09-29T00:00:00Z\",\"events\":[\"example\"],\"id\":3,\"name\":\"example\",\"type\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}".fromJson[Hook].map(_.toString)
        assertTrue(rendered == Right("Hook(<redacted>)"), !rendered.exists(_.contains("s3cr3t")))
      },
      test("MigrateRepoOptions") {
        val rendered = "{\"auth_password\":\"s3cr3t\",\"auth_token\":\"s3cr3t\",\"auth_username\":\"example\",\"aws_access_key_id\":\"s3cr3t\",\"aws_secret_access_key\":\"s3cr3t\",\"clone_addr\":\"example\",\"description\":\"example\",\"issues\":false,\"labels\":false,\"lfs\":false,\"lfs_endpoint\":\"example\",\"milestones\":false,\"mirror\":false,\"mirror_interval\":\"example\",\"private\":false,\"pull_requests\":false,\"releases\":false,\"repo_name\":\"example\",\"repo_owner\":\"example\",\"service\":\"git\",\"uid\":3,\"wiki\":false}".fromJson[MigrateRepoOptions].map(_.toString)
        assertTrue(rendered == Right("MigrateRepoOptions(<redacted>)"), !rendered.exists(_.contains("s3cr3t")))
      },
      test("OAuth2Application") {
        val rendered = "{\"client_id\":\"example\",\"client_secret\":\"s3cr3t\",\"confidential_client\":false,\"created\":\"2026-09-29T00:00:00Z\",\"id\":3,\"name\":\"example\",\"redirect_uris\":[\"example\"],\"skip_secondary_authorization\":false}".fromJson[OAuth2Application].map(_.toString)
        assertTrue(rendered == Right("OAuth2Application(<redacted>)"), !rendered.exists(_.contains("s3cr3t")))
      },
      test("RunnerRegistrationToken") {
        val rendered = "{\"token\":\"s3cr3t\"}".fromJson[RunnerRegistrationToken].map(_.toString)
        assertTrue(rendered == Right("RunnerRegistrationToken(<redacted>)"), !rendered.exists(_.contains("s3cr3t")))
      }
    )
