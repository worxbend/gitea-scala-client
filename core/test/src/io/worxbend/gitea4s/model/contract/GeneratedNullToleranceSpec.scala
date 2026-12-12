package io.worxbend.gitea4s.model.contract

import zio.json.*
import zio.test.*

object GeneratedNullToleranceSpec extends ZIOSpecDefault:
  def spec: Spec[Any, Any] =
    suite("contract models read null optionals as None and ignore unknown fields")(
      test("APIError") {
        val decoded = "{\"message\":null,\"url\":null,\"__unknown\":1}".fromJson[APIError]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[APIError])
      },
      test("AccessToken") {
        val decoded = "{\"created_at\":null,\"id\":null,\"last_used_at\":null,\"name\":null,\"scopes\":null,\"sha1\":null,\"token_last_eight\":null,\"__unknown\":1}".fromJson[AccessToken]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[AccessToken])
      },
      test("ActionArtifact") {
        val decoded = "{\"archive_download_url\":null,\"created_at\":null,\"expired\":null,\"expires_at\":null,\"id\":null,\"name\":null,\"size_in_bytes\":null,\"updated_at\":null,\"url\":null,\"workflow_run\":null,\"__unknown\":1}".fromJson[ActionArtifact]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ActionArtifact])
      },
      test("ActionArtifactsResponse") {
        val decoded = "{\"artifacts\":null,\"total_count\":null,\"__unknown\":1}".fromJson[ActionArtifactsResponse]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ActionArtifactsResponse])
      },
      test("ActionRunner") {
        val decoded = "{\"busy\":null,\"disabled\":null,\"ephemeral\":null,\"id\":null,\"labels\":null,\"name\":null,\"status\":null,\"__unknown\":1}".fromJson[ActionRunner]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ActionRunner])
      },
      test("ActionRunnerLabel") {
        val decoded = "{\"id\":null,\"name\":null,\"type\":null,\"__unknown\":1}".fromJson[ActionRunnerLabel]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ActionRunnerLabel])
      },
      test("ActionRunnersResponse") {
        val decoded = "{\"runners\":null,\"total_count\":null,\"__unknown\":1}".fromJson[ActionRunnersResponse]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ActionRunnersResponse])
      },
      test("ActionTask") {
        val decoded = "{\"created_at\":null,\"display_title\":null,\"event\":null,\"head_branch\":null,\"head_sha\":null,\"id\":null,\"name\":null,\"run_number\":null,\"run_started_at\":null,\"status\":null,\"updated_at\":null,\"url\":null,\"workflow_id\":null,\"__unknown\":1}".fromJson[ActionTask]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ActionTask])
      },
      test("ActionTaskResponse") {
        val decoded = "{\"total_count\":null,\"workflow_runs\":null,\"__unknown\":1}".fromJson[ActionTaskResponse]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ActionTaskResponse])
      },
      test("ActionVariable") {
        val decoded = "{\"data\":null,\"description\":null,\"name\":null,\"owner_id\":null,\"repo_id\":null,\"__unknown\":1}".fromJson[ActionVariable]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ActionVariable])
      },
      test("ActionWorkflow") {
        val decoded = "{\"badge_url\":null,\"created_at\":null,\"deleted_at\":null,\"html_url\":null,\"id\":null,\"name\":null,\"path\":null,\"state\":null,\"updated_at\":null,\"url\":null,\"__unknown\":1}".fromJson[ActionWorkflow]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ActionWorkflow])
      },
      test("ActionWorkflowJob") {
        val decoded = "{\"completed_at\":null,\"conclusion\":null,\"created_at\":null,\"head_branch\":null,\"head_sha\":null,\"html_url\":null,\"id\":null,\"labels\":null,\"name\":null,\"run_attempt\":null,\"run_id\":null,\"run_url\":null,\"runner_id\":null,\"runner_name\":null,\"started_at\":null,\"status\":null,\"steps\":null,\"url\":null,\"__unknown\":1}".fromJson[ActionWorkflowJob]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ActionWorkflowJob])
      },
      test("ActionWorkflowJobsResponse") {
        val decoded = "{\"jobs\":null,\"total_count\":null,\"__unknown\":1}".fromJson[ActionWorkflowJobsResponse]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ActionWorkflowJobsResponse])
      },
      test("ActionWorkflowResponse") {
        val decoded = "{\"total_count\":null,\"workflows\":null,\"__unknown\":1}".fromJson[ActionWorkflowResponse]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ActionWorkflowResponse])
      },
      test("ActionWorkflowRun") {
        val decoded = "{\"actor\":null,\"completed_at\":null,\"conclusion\":null,\"display_title\":null,\"event\":null,\"head_branch\":null,\"head_repository\":null,\"head_sha\":null,\"html_url\":null,\"id\":null,\"path\":null,\"previous_attempt_url\":null,\"pull_requests\":null,\"repository\":null,\"repository_id\":null,\"run_attempt\":null,\"run_number\":null,\"started_at\":null,\"status\":null,\"trigger_actor\":null,\"url\":null,\"__unknown\":1}".fromJson[ActionWorkflowRun]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ActionWorkflowRun])
      },
      test("ActionWorkflowRunsResponse") {
        val decoded = "{\"total_count\":null,\"workflow_runs\":null,\"__unknown\":1}".fromJson[ActionWorkflowRunsResponse]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ActionWorkflowRunsResponse])
      },
      test("ActionWorkflowStep") {
        val decoded = "{\"completed_at\":null,\"conclusion\":null,\"name\":null,\"number\":null,\"started_at\":null,\"status\":null,\"__unknown\":1}".fromJson[ActionWorkflowStep]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ActionWorkflowStep])
      },
      test("Activity") {
        val decoded = "{\"act_user\":null,\"act_user_id\":null,\"comment\":null,\"comment_id\":null,\"content\":null,\"created\":null,\"id\":null,\"is_private\":null,\"op_type\":null,\"ref_name\":null,\"repo\":null,\"repo_id\":null,\"user_id\":null,\"__unknown\":1}".fromJson[Activity]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Activity])
      },
      test("AddCollaboratorOption") {
        val decoded = "{\"permission\":null,\"__unknown\":1}".fromJson[AddCollaboratorOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[AddCollaboratorOption])
      },
      test("AddTimeOption") {
        val decoded = "{\"time\":3,\"created\":null,\"user_name\":null,\"__unknown\":1}".fromJson[AddTimeOption]
        assertTrue(decoded.isRight, decoded == "{\"time\":3}".fromJson[AddTimeOption])
      },
      test("AnnotatedTag") {
        val decoded = "{\"message\":null,\"object\":null,\"sha\":null,\"tag\":null,\"tagger\":null,\"url\":null,\"verification\":null,\"__unknown\":1}".fromJson[AnnotatedTag]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[AnnotatedTag])
      },
      test("AnnotatedTagObject") {
        val decoded = "{\"sha\":null,\"type\":null,\"url\":null,\"__unknown\":1}".fromJson[AnnotatedTagObject]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[AnnotatedTagObject])
      },
      test("ApplyDiffPatchFileOptions") {
        val decoded = "{\"content\":\"example\",\"author\":null,\"branch\":null,\"committer\":null,\"dates\":null,\"force_push\":null,\"message\":null,\"new_branch\":null,\"signoff\":null,\"__unknown\":1}".fromJson[ApplyDiffPatchFileOptions]
        assertTrue(decoded.isRight, decoded == "{\"content\":\"example\"}".fromJson[ApplyDiffPatchFileOptions])
      },
      test("Attachment") {
        val decoded = "{\"browser_download_url\":null,\"created_at\":null,\"download_count\":null,\"id\":null,\"name\":null,\"size\":null,\"uuid\":null,\"__unknown\":1}".fromJson[Attachment]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Attachment])
      },
      test("Badge") {
        val decoded = "{\"description\":null,\"id\":null,\"image_url\":null,\"slug\":null,\"__unknown\":1}".fromJson[Badge]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Badge])
      },
      test("Branch") {
        val decoded = "{\"commit\":null,\"effective_branch_protection_name\":null,\"enable_status_check\":null,\"name\":null,\"protected\":null,\"required_approvals\":null,\"status_check_contexts\":null,\"user_can_merge\":null,\"user_can_push\":null,\"__unknown\":1}".fromJson[Branch]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Branch])
      },
      test("BranchProtection") {
        val decoded = "{\"approvals_whitelist_teams\":null,\"approvals_whitelist_username\":null,\"block_admin_merge_override\":null,\"block_on_official_review_requests\":null,\"block_on_outdated_branch\":null,\"block_on_rejected_reviews\":null,\"branch_name\":null,\"bypass_allowlist_teams\":null,\"bypass_allowlist_usernames\":null,\"created_at\":null,\"dismiss_stale_approvals\":null,\"enable_approvals_whitelist\":null,\"enable_bypass_allowlist\":null,\"enable_force_push\":null,\"enable_force_push_allowlist\":null,\"enable_merge_whitelist\":null,\"enable_push\":null,\"enable_push_whitelist\":null,\"enable_status_check\":null,\"force_push_allowlist_deploy_keys\":null,\"force_push_allowlist_teams\":null,\"force_push_allowlist_usernames\":null,\"ignore_stale_approvals\":null,\"merge_whitelist_teams\":null,\"merge_whitelist_usernames\":null,\"priority\":null,\"protected_file_patterns\":null,\"push_whitelist_deploy_keys\":null,\"push_whitelist_teams\":null,\"push_whitelist_usernames\":null,\"require_signed_commits\":null,\"required_approvals\":null,\"rule_name\":null,\"status_check_contexts\":null,\"unprotected_file_patterns\":null,\"updated_at\":null,\"__unknown\":1}".fromJson[BranchProtection]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[BranchProtection])
      },
      test("ChangeFileOperation") {
        val decoded = "{\"operation\":\"create\",\"path\":\"example\",\"content\":null,\"from_path\":null,\"sha\":null,\"__unknown\":1}".fromJson[ChangeFileOperation]
        assertTrue(
          decoded.isRight,
          decoded == "{\"operation\":\"create\",\"path\":\"example\"}".fromJson[ChangeFileOperation]
        )
      },
      test("ChangeFilesOptions") {
        val decoded = "{\"files\":[{\"content\":\"example\",\"from_path\":\"example\",\"operation\":\"create\",\"path\":\"example\",\"sha\":\"example\"}],\"author\":null,\"branch\":null,\"committer\":null,\"dates\":null,\"force_push\":null,\"message\":null,\"new_branch\":null,\"signoff\":null,\"__unknown\":1}".fromJson[ChangeFilesOptions]
        assertTrue(
          decoded.isRight,
          decoded == "{\"files\":[{\"content\":\"example\",\"from_path\":\"example\",\"operation\":\"create\",\"path\":\"example\",\"sha\":\"example\"}]}".fromJson[ChangeFilesOptions]
        )
      },
      test("ChangedFile") {
        val decoded = "{\"additions\":null,\"changes\":null,\"contents_url\":null,\"deletions\":null,\"filename\":null,\"html_url\":null,\"previous_filename\":null,\"raw_url\":null,\"status\":null,\"__unknown\":1}".fromJson[ChangedFile]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ChangedFile])
      },
      test("CombinedStatus") {
        val decoded = "{\"commit_url\":null,\"repository\":null,\"sha\":null,\"state\":null,\"statuses\":null,\"total_count\":null,\"url\":null,\"__unknown\":1}".fromJson[CombinedStatus]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CombinedStatus])
      },
      test("Comment") {
        val decoded = "{\"assets\":null,\"body\":null,\"created_at\":null,\"html_url\":null,\"id\":null,\"issue_url\":null,\"original_author\":null,\"original_author_id\":null,\"pull_request_url\":null,\"updated_at\":null,\"user\":null,\"__unknown\":1}".fromJson[Comment]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Comment])
      },
      test("Commit") {
        val decoded = "{\"author\":null,\"commit\":null,\"committer\":null,\"created\":null,\"files\":null,\"html_url\":null,\"parents\":null,\"sha\":null,\"stats\":null,\"url\":null,\"__unknown\":1}".fromJson[Commit]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Commit])
      },
      test("CommitAffectedFiles") {
        val decoded = "{\"filename\":null,\"status\":null,\"__unknown\":1}".fromJson[CommitAffectedFiles]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CommitAffectedFiles])
      },
      test("CommitDateOptions") {
        val decoded = "{\"author\":null,\"committer\":null,\"__unknown\":1}".fromJson[CommitDateOptions]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CommitDateOptions])
      },
      test("CommitMeta") {
        val decoded = "{\"created\":null,\"sha\":null,\"url\":null,\"__unknown\":1}".fromJson[CommitMeta]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CommitMeta])
      },
      test("CommitStats") {
        val decoded = "{\"additions\":null,\"deletions\":null,\"total\":null,\"__unknown\":1}".fromJson[CommitStats]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CommitStats])
      },
      test("CommitStatus") {
        val decoded = "{\"context\":null,\"created_at\":null,\"creator\":null,\"description\":null,\"id\":null,\"status\":null,\"target_url\":null,\"updated_at\":null,\"url\":null,\"__unknown\":1}".fromJson[CommitStatus]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CommitStatus])
      },
      test("CommitUser") {
        val decoded = "{\"date\":null,\"email\":null,\"name\":null,\"__unknown\":1}".fromJson[CommitUser]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CommitUser])
      },
      test("Compare") {
        val decoded = "{\"commits\":null,\"total_commits\":null,\"__unknown\":1}".fromJson[Compare]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Compare])
      },
      test("ContentsExtResponse") {
        val decoded = "{\"dir_contents\":null,\"file_contents\":null,\"__unknown\":1}".fromJson[ContentsExtResponse]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ContentsExtResponse])
      },
      test("ContentsResponse") {
        val decoded = "{\"_links\":null,\"content\":null,\"download_url\":null,\"encoding\":null,\"git_url\":null,\"html_url\":null,\"last_author_date\":null,\"last_commit_message\":null,\"last_commit_sha\":null,\"last_committer_date\":null,\"lfs_oid\":null,\"lfs_size\":null,\"name\":null,\"path\":null,\"sha\":null,\"size\":null,\"submodule_git_url\":null,\"target\":null,\"type\":null,\"url\":null,\"__unknown\":1}".fromJson[ContentsResponse]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ContentsResponse])
      },
      test("CreateAccessTokenOption") {
        val decoded = "{\"name\":\"example\",\"scopes\":null,\"__unknown\":1}".fromJson[CreateAccessTokenOption]
        assertTrue(decoded.isRight, decoded == "{\"name\":\"example\"}".fromJson[CreateAccessTokenOption])
      },
      test("CreateActionWorkflowDispatch") {
        val decoded = "{\"ref\":\"example\",\"inputs\":null,\"__unknown\":1}".fromJson[CreateActionWorkflowDispatch]
        assertTrue(decoded.isRight, decoded == "{\"ref\":\"example\"}".fromJson[CreateActionWorkflowDispatch])
      },
      test("CreateBranchProtectionOption") {
        val decoded = "{\"approvals_whitelist_teams\":null,\"approvals_whitelist_username\":null,\"block_admin_merge_override\":null,\"block_on_official_review_requests\":null,\"block_on_outdated_branch\":null,\"block_on_rejected_reviews\":null,\"branch_name\":null,\"bypass_allowlist_teams\":null,\"bypass_allowlist_usernames\":null,\"dismiss_stale_approvals\":null,\"enable_approvals_whitelist\":null,\"enable_bypass_allowlist\":null,\"enable_force_push\":null,\"enable_force_push_allowlist\":null,\"enable_merge_whitelist\":null,\"enable_push\":null,\"enable_push_whitelist\":null,\"enable_status_check\":null,\"force_push_allowlist_deploy_keys\":null,\"force_push_allowlist_teams\":null,\"force_push_allowlist_usernames\":null,\"ignore_stale_approvals\":null,\"merge_whitelist_teams\":null,\"merge_whitelist_usernames\":null,\"priority\":null,\"protected_file_patterns\":null,\"push_whitelist_deploy_keys\":null,\"push_whitelist_teams\":null,\"push_whitelist_usernames\":null,\"require_signed_commits\":null,\"required_approvals\":null,\"rule_name\":null,\"status_check_contexts\":null,\"unprotected_file_patterns\":null,\"__unknown\":1}".fromJson[CreateBranchProtectionOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CreateBranchProtectionOption])
      },
      test("CreateBranchRepoOption") {
        val decoded = "{\"new_branch_name\":\"example\",\"old_branch_name\":null,\"old_ref_name\":null,\"__unknown\":1}".fromJson[CreateBranchRepoOption]
        assertTrue(decoded.isRight, decoded == "{\"new_branch_name\":\"example\"}".fromJson[CreateBranchRepoOption])
      },
      test("CreateEmailOption") {
        val decoded = "{\"emails\":null,\"__unknown\":1}".fromJson[CreateEmailOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CreateEmailOption])
      },
      test("CreateFileOptions") {
        val decoded = "{\"content\":\"example\",\"author\":null,\"branch\":null,\"committer\":null,\"dates\":null,\"force_push\":null,\"message\":null,\"new_branch\":null,\"signoff\":null,\"__unknown\":1}".fromJson[CreateFileOptions]
        assertTrue(decoded.isRight, decoded == "{\"content\":\"example\"}".fromJson[CreateFileOptions])
      },
      test("CreateForkOption") {
        val decoded = "{\"name\":null,\"organization\":null,\"__unknown\":1}".fromJson[CreateForkOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CreateForkOption])
      },
      test("CreateGPGKeyOption") {
        val decoded = "{\"armored_public_key\":\"example\",\"armored_signature\":null,\"__unknown\":1}".fromJson[CreateGPGKeyOption]
        assertTrue(decoded.isRight, decoded == "{\"armored_public_key\":\"example\"}".fromJson[CreateGPGKeyOption])
      },
      test("CreateHookOption") {
        val decoded = "{\"config\":{\"example\":\"example\"},\"type\":\"dingtalk\",\"active\":null,\"authorization_header\":null,\"branch_filter\":null,\"events\":null,\"name\":null,\"__unknown\":1}".fromJson[CreateHookOption]
        assertTrue(
          decoded.isRight,
          decoded == "{\"config\":{\"example\":\"example\"},\"type\":\"dingtalk\"}".fromJson[CreateHookOption]
        )
      },
      test("CreateIssueOption") {
        val decoded = "{\"title\":\"example\",\"assignee\":null,\"assignees\":null,\"body\":null,\"closed\":null,\"due_date\":null,\"labels\":null,\"milestone\":null,\"projects\":null,\"ref\":null,\"__unknown\":1}".fromJson[CreateIssueOption]
        assertTrue(decoded.isRight, decoded == "{\"title\":\"example\"}".fromJson[CreateIssueOption])
      },
      test("CreateKeyOption") {
        val decoded = "{\"key\":\"example\",\"title\":\"example\",\"read_only\":null,\"__unknown\":1}".fromJson[CreateKeyOption]
        assertTrue(decoded.isRight, decoded == "{\"key\":\"example\",\"title\":\"example\"}".fromJson[CreateKeyOption])
      },
      test("CreateLabelOption") {
        val decoded = "{\"color\":\"example\",\"name\":\"example\",\"description\":null,\"exclusive\":null,\"is_archived\":null,\"__unknown\":1}".fromJson[CreateLabelOption]
        assertTrue(
          decoded.isRight,
          decoded == "{\"color\":\"example\",\"name\":\"example\"}".fromJson[CreateLabelOption]
        )
      },
      test("CreateMilestoneOption") {
        val decoded = "{\"description\":null,\"due_on\":null,\"state\":null,\"title\":null,\"__unknown\":1}".fromJson[CreateMilestoneOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CreateMilestoneOption])
      },
      test("CreateOAuth2ApplicationOptions") {
        val decoded = "{\"confidential_client\":null,\"name\":null,\"redirect_uris\":null,\"skip_secondary_authorization\":null,\"__unknown\":1}".fromJson[CreateOAuth2ApplicationOptions]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CreateOAuth2ApplicationOptions])
      },
      test("CreateOrUpdateSecretOption") {
        val decoded = "{\"data\":\"example\",\"description\":null,\"__unknown\":1}".fromJson[CreateOrUpdateSecretOption]
        assertTrue(decoded.isRight, decoded == "{\"data\":\"example\"}".fromJson[CreateOrUpdateSecretOption])
      },
      test("CreateOrgOption") {
        val decoded = "{\"username\":\"example\",\"description\":null,\"email\":null,\"full_name\":null,\"location\":null,\"repo_admin_change_team_access\":null,\"visibility\":null,\"website\":null,\"__unknown\":1}".fromJson[CreateOrgOption]
        assertTrue(decoded.isRight, decoded == "{\"username\":\"example\"}".fromJson[CreateOrgOption])
      },
      test("CreatePullRequestOption") {
        val decoded = "{\"allow_maintainer_edit\":null,\"assignee\":null,\"assignees\":null,\"base\":null,\"body\":null,\"due_date\":null,\"head\":null,\"labels\":null,\"milestone\":null,\"reviewers\":null,\"team_reviewers\":null,\"title\":null,\"__unknown\":1}".fromJson[CreatePullRequestOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CreatePullRequestOption])
      },
      test("CreatePullReviewComment") {
        val decoded = "{\"body\":null,\"new_position\":null,\"old_position\":null,\"path\":null,\"__unknown\":1}".fromJson[CreatePullReviewComment]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CreatePullReviewComment])
      },
      test("CreatePullReviewCommentReplyOptions") {
        val decoded = "{\"body\":null,\"__unknown\":1}".fromJson[CreatePullReviewCommentReplyOptions]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CreatePullReviewCommentReplyOptions])
      },
      test("CreatePullReviewOptions") {
        val decoded = "{\"body\":null,\"comments\":null,\"commit_id\":null,\"event\":null,\"__unknown\":1}".fromJson[CreatePullReviewOptions]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CreatePullReviewOptions])
      },
      test("CreatePushMirrorOption") {
        val decoded = "{\"interval\":null,\"remote_address\":null,\"remote_password\":null,\"remote_username\":null,\"sync_on_commit\":null,\"__unknown\":1}".fromJson[CreatePushMirrorOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CreatePushMirrorOption])
      },
      test("CreateReleaseOption") {
        val decoded = "{\"tag_name\":\"example\",\"body\":null,\"draft\":null,\"name\":null,\"prerelease\":null,\"tag_message\":null,\"target_commitish\":null,\"__unknown\":1}".fromJson[CreateReleaseOption]
        assertTrue(decoded.isRight, decoded == "{\"tag_name\":\"example\"}".fromJson[CreateReleaseOption])
      },
      test("CreateRepoOption") {
        val decoded = "{\"name\":\"example\",\"auto_init\":null,\"default_branch\":null,\"description\":null,\"gitignores\":null,\"issue_labels\":null,\"license\":null,\"object_format_name\":null,\"private\":null,\"readme\":null,\"template\":null,\"trust_model\":null,\"__unknown\":1}".fromJson[CreateRepoOption]
        assertTrue(decoded.isRight, decoded == "{\"name\":\"example\"}".fromJson[CreateRepoOption])
      },
      test("CreateStatusOption") {
        val decoded = "{\"context\":null,\"description\":null,\"state\":null,\"target_url\":null,\"__unknown\":1}".fromJson[CreateStatusOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CreateStatusOption])
      },
      test("CreateTagOption") {
        val decoded = "{\"tag_name\":\"example\",\"message\":null,\"target\":null,\"__unknown\":1}".fromJson[CreateTagOption]
        assertTrue(decoded.isRight, decoded == "{\"tag_name\":\"example\"}".fromJson[CreateTagOption])
      },
      test("CreateTagProtectionOption") {
        val decoded = "{\"name_pattern\":null,\"whitelist_teams\":null,\"whitelist_usernames\":null,\"__unknown\":1}".fromJson[CreateTagProtectionOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CreateTagProtectionOption])
      },
      test("CreateTeamOption") {
        val decoded = "{\"name\":\"example\",\"can_create_org_repo\":null,\"description\":null,\"includes_all_repositories\":null,\"permission\":null,\"units\":null,\"units_map\":null,\"visibility\":null,\"__unknown\":1}".fromJson[CreateTeamOption]
        assertTrue(decoded.isRight, decoded == "{\"name\":\"example\"}".fromJson[CreateTeamOption])
      },
      test("CreateUserOption") {
        val decoded = "{\"email\":\"example\",\"username\":\"example\",\"created_at\":null,\"full_name\":null,\"login_name\":null,\"must_change_password\":null,\"password\":null,\"restricted\":null,\"send_notify\":null,\"source_id\":null,\"visibility\":null,\"__unknown\":1}".fromJson[CreateUserOption]
        assertTrue(
          decoded.isRight,
          decoded == "{\"email\":\"example\",\"username\":\"example\"}".fromJson[CreateUserOption]
        )
      },
      test("CreateVariableOption") {
        val decoded = "{\"value\":\"example\",\"description\":null,\"__unknown\":1}".fromJson[CreateVariableOption]
        assertTrue(decoded.isRight, decoded == "{\"value\":\"example\"}".fromJson[CreateVariableOption])
      },
      test("CreateWikiPageOptions") {
        val decoded = "{\"content_base64\":null,\"message\":null,\"title\":null,\"__unknown\":1}".fromJson[CreateWikiPageOptions]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CreateWikiPageOptions])
      },
      test("Cron") {
        val decoded = "{\"exec_times\":null,\"name\":null,\"next\":null,\"prev\":null,\"schedule\":null,\"__unknown\":1}".fromJson[Cron]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Cron])
      },
      test("CurrentAccessToken") {
        val decoded = "{\"created_at\":null,\"id\":null,\"last_used_at\":null,\"name\":null,\"scopes\":null,\"user\":null,\"__unknown\":1}".fromJson[CurrentAccessToken]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[CurrentAccessToken])
      },
      test("DeleteEmailOption") {
        val decoded = "{\"emails\":null,\"__unknown\":1}".fromJson[DeleteEmailOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[DeleteEmailOption])
      },
      test("DeleteFileOptions") {
        val decoded = "{\"sha\":\"example\",\"author\":null,\"branch\":null,\"committer\":null,\"dates\":null,\"force_push\":null,\"message\":null,\"new_branch\":null,\"signoff\":null,\"__unknown\":1}".fromJson[DeleteFileOptions]
        assertTrue(decoded.isRight, decoded == "{\"sha\":\"example\"}".fromJson[DeleteFileOptions])
      },
      test("DeployKey") {
        val decoded = "{\"created_at\":null,\"fingerprint\":null,\"id\":null,\"key\":null,\"key_id\":null,\"read_only\":null,\"repository\":null,\"title\":null,\"url\":null,\"__unknown\":1}".fromJson[DeployKey]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[DeployKey])
      },
      test("DismissPullReviewOptions") {
        val decoded = "{\"message\":null,\"priors\":null,\"__unknown\":1}".fromJson[DismissPullReviewOptions]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[DismissPullReviewOptions])
      },
      test("EditAttachmentOptions") {
        val decoded = "{\"name\":null,\"__unknown\":1}".fromJson[EditAttachmentOptions]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[EditAttachmentOptions])
      },
      test("EditBranchProtectionOption") {
        val decoded = "{\"approvals_whitelist_teams\":null,\"approvals_whitelist_username\":null,\"block_admin_merge_override\":null,\"block_on_official_review_requests\":null,\"block_on_outdated_branch\":null,\"block_on_rejected_reviews\":null,\"bypass_allowlist_teams\":null,\"bypass_allowlist_usernames\":null,\"dismiss_stale_approvals\":null,\"enable_approvals_whitelist\":null,\"enable_bypass_allowlist\":null,\"enable_force_push\":null,\"enable_force_push_allowlist\":null,\"enable_merge_whitelist\":null,\"enable_push\":null,\"enable_push_whitelist\":null,\"enable_status_check\":null,\"force_push_allowlist_deploy_keys\":null,\"force_push_allowlist_teams\":null,\"force_push_allowlist_usernames\":null,\"ignore_stale_approvals\":null,\"merge_whitelist_teams\":null,\"merge_whitelist_usernames\":null,\"priority\":null,\"protected_file_patterns\":null,\"push_whitelist_deploy_keys\":null,\"push_whitelist_teams\":null,\"push_whitelist_usernames\":null,\"require_signed_commits\":null,\"required_approvals\":null,\"status_check_contexts\":null,\"unprotected_file_patterns\":null,\"__unknown\":1}".fromJson[EditBranchProtectionOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[EditBranchProtectionOption])
      },
      test("EditGitHookOption") {
        val decoded = "{\"content\":null,\"__unknown\":1}".fromJson[EditGitHookOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[EditGitHookOption])
      },
      test("EditHookOption") {
        val decoded = "{\"active\":null,\"authorization_header\":null,\"branch_filter\":null,\"config\":null,\"events\":null,\"name\":null,\"__unknown\":1}".fromJson[EditHookOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[EditHookOption])
      },
      test("EditIssueOption") {
        val decoded = "{\"assignee\":null,\"assignees\":null,\"body\":null,\"content_version\":null,\"due_date\":null,\"milestone\":null,\"projects\":null,\"ref\":null,\"state\":null,\"title\":null,\"unset_due_date\":null,\"__unknown\":1}".fromJson[EditIssueOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[EditIssueOption])
      },
      test("EditLabelOption") {
        val decoded = "{\"color\":null,\"description\":null,\"exclusive\":null,\"is_archived\":null,\"name\":null,\"__unknown\":1}".fromJson[EditLabelOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[EditLabelOption])
      },
      test("EditMilestoneOption") {
        val decoded = "{\"description\":null,\"due_on\":null,\"state\":null,\"title\":null,\"__unknown\":1}".fromJson[EditMilestoneOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[EditMilestoneOption])
      },
      test("EditOrgOption") {
        val decoded = "{\"description\":null,\"email\":null,\"full_name\":null,\"location\":null,\"repo_admin_change_team_access\":null,\"visibility\":null,\"website\":null,\"__unknown\":1}".fromJson[EditOrgOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[EditOrgOption])
      },
      test("EditPullRequestOption") {
        val decoded = "{\"allow_maintainer_edit\":null,\"assignee\":null,\"assignees\":null,\"base\":null,\"body\":null,\"content_version\":null,\"due_date\":null,\"labels\":null,\"milestone\":null,\"state\":null,\"title\":null,\"unset_due_date\":null,\"__unknown\":1}".fromJson[EditPullRequestOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[EditPullRequestOption])
      },
      test("EditReactionOption") {
        val decoded = "{\"content\":null,\"__unknown\":1}".fromJson[EditReactionOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[EditReactionOption])
      },
      test("EditReleaseOption") {
        val decoded = "{\"body\":null,\"draft\":null,\"name\":null,\"prerelease\":null,\"tag_name\":null,\"target_commitish\":null,\"__unknown\":1}".fromJson[EditReleaseOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[EditReleaseOption])
      },
      test("EditRepoOption") {
        val decoded = "{\"allow_fast_forward_only_merge\":null,\"allow_manual_merge\":null,\"allow_merge_commits\":null,\"allow_merge_update\":null,\"allow_rebase\":null,\"allow_rebase_explicit\":null,\"allow_rebase_update\":null,\"allow_squash_merge\":null,\"archived\":null,\"autodetect_manual_merge\":null,\"default_allow_maintainer_edit\":null,\"default_branch\":null,\"default_delete_branch_after_merge\":null,\"default_merge_style\":null,\"default_update_style\":null,\"description\":null,\"enable_prune\":null,\"external_tracker\":null,\"external_wiki\":null,\"has_actions\":null,\"has_code\":null,\"has_issues\":null,\"has_packages\":null,\"has_projects\":null,\"has_pull_requests\":null,\"has_releases\":null,\"has_wiki\":null,\"ignore_whitespace_conflicts\":null,\"internal_tracker\":null,\"mirror_interval\":null,\"mirror_password\":null,\"mirror_token\":null,\"mirror_username\":null,\"name\":null,\"private\":null,\"projects_mode\":null,\"template\":null,\"website\":null,\"__unknown\":1}".fromJson[EditRepoOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[EditRepoOption])
      },
      test("EditTagProtectionOption") {
        val decoded = "{\"name_pattern\":null,\"whitelist_teams\":null,\"whitelist_usernames\":null,\"__unknown\":1}".fromJson[EditTagProtectionOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[EditTagProtectionOption])
      },
      test("EditTeamOption") {
        val decoded = "{\"name\":\"example\",\"can_create_org_repo\":null,\"description\":null,\"includes_all_repositories\":null,\"permission\":null,\"units\":null,\"units_map\":null,\"visibility\":null,\"__unknown\":1}".fromJson[EditTeamOption]
        assertTrue(decoded.isRight, decoded == "{\"name\":\"example\"}".fromJson[EditTeamOption])
      },
      test("EditUserOption") {
        val decoded = "{\"source_id\":3,\"active\":null,\"admin\":null,\"allow_create_organization\":null,\"allow_git_hook\":null,\"allow_import_local\":null,\"description\":null,\"email\":null,\"full_name\":null,\"location\":null,\"login_name\":null,\"max_repo_creation\":null,\"must_change_password\":null,\"password\":null,\"prohibit_login\":null,\"restricted\":null,\"visibility\":null,\"website\":null,\"__unknown\":1}".fromJson[EditUserOption]
        assertTrue(decoded.isRight, decoded == "{\"source_id\":3}".fromJson[EditUserOption])
      },
      test("Email") {
        val decoded = "{\"email\":null,\"primary\":null,\"user_id\":null,\"username\":null,\"verified\":null,\"__unknown\":1}".fromJson[Email]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Email])
      },
      test("ExternalTracker") {
        val decoded = "{\"external_tracker_format\":null,\"external_tracker_regexp_pattern\":null,\"external_tracker_style\":null,\"external_tracker_url\":null,\"__unknown\":1}".fromJson[ExternalTracker]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ExternalTracker])
      },
      test("ExternalWiki") {
        val decoded = "{\"external_wiki_url\":null,\"__unknown\":1}".fromJson[ExternalWiki]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ExternalWiki])
      },
      test("FileCommitResponse") {
        val decoded = "{\"author\":null,\"committer\":null,\"created\":null,\"html_url\":null,\"message\":null,\"parents\":null,\"sha\":null,\"tree\":null,\"url\":null,\"__unknown\":1}".fromJson[FileCommitResponse]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[FileCommitResponse])
      },
      test("FileDeleteResponse") {
        val decoded = "{\"commit\":null,\"content\":null,\"verification\":null,\"__unknown\":1}".fromJson[FileDeleteResponse]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[FileDeleteResponse])
      },
      test("FileLinksResponse") {
        val decoded = "{\"git\":null,\"html\":null,\"self\":null,\"__unknown\":1}".fromJson[FileLinksResponse]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[FileLinksResponse])
      },
      test("FileResponse") {
        val decoded = "{\"commit\":null,\"content\":null,\"verification\":null,\"__unknown\":1}".fromJson[FileResponse]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[FileResponse])
      },
      test("FilesResponse") {
        val decoded = "{\"commit\":null,\"files\":null,\"verification\":null,\"__unknown\":1}".fromJson[FilesResponse]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[FilesResponse])
      },
      test("GPGKey") {
        val decoded = "{\"can_certify\":null,\"can_encrypt_comms\":null,\"can_encrypt_storage\":null,\"can_sign\":null,\"created_at\":null,\"emails\":null,\"expires_at\":null,\"id\":null,\"key_id\":null,\"primary_key_id\":null,\"public_key\":null,\"subkeys\":null,\"verified\":null,\"__unknown\":1}".fromJson[GPGKey]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[GPGKey])
      },
      test("GPGKeyEmail") {
        val decoded = "{\"email\":null,\"verified\":null,\"__unknown\":1}".fromJson[GPGKeyEmail]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[GPGKeyEmail])
      },
      test("GeneralAPISettings") {
        val decoded = "{\"default_git_trees_per_page\":null,\"default_max_blob_size\":null,\"default_max_response_size\":null,\"default_paging_num\":null,\"max_response_items\":null,\"__unknown\":1}".fromJson[GeneralAPISettings]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[GeneralAPISettings])
      },
      test("GeneralAttachmentSettings") {
        val decoded = "{\"allowed_types\":null,\"enabled\":null,\"max_files\":null,\"max_size\":null,\"__unknown\":1}".fromJson[GeneralAttachmentSettings]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[GeneralAttachmentSettings])
      },
      test("GeneralRepoSettings") {
        val decoded = "{\"http_git_disabled\":null,\"lfs_disabled\":null,\"migrations_disabled\":null,\"mirrors_disabled\":null,\"stars_disabled\":null,\"time_tracking_disabled\":null,\"__unknown\":1}".fromJson[GeneralRepoSettings]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[GeneralRepoSettings])
      },
      test("GeneralUISettings") {
        val decoded = "{\"allowed_reactions\":null,\"custom_emojis\":null,\"default_theme\":null,\"__unknown\":1}".fromJson[GeneralUISettings]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[GeneralUISettings])
      },
      test("GenerateRepoOption") {
        val decoded = "{\"name\":\"example\",\"owner\":\"example\",\"avatar\":null,\"default_branch\":null,\"description\":null,\"git_content\":null,\"git_hooks\":null,\"labels\":null,\"private\":null,\"protected_branch\":null,\"topics\":null,\"webhooks\":null,\"__unknown\":1}".fromJson[GenerateRepoOption]
        assertTrue(
          decoded.isRight,
          decoded == "{\"name\":\"example\",\"owner\":\"example\"}".fromJson[GenerateRepoOption]
        )
      },
      test("GetFilesOptions") {
        val decoded = "{\"files\":null,\"__unknown\":1}".fromJson[GetFilesOptions]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[GetFilesOptions])
      },
      test("GitBlobResponse") {
        val decoded = "{\"content\":null,\"encoding\":null,\"lfs_oid\":null,\"lfs_size\":null,\"sha\":null,\"size\":null,\"url\":null,\"__unknown\":1}".fromJson[GitBlobResponse]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[GitBlobResponse])
      },
      test("GitEntry") {
        val decoded = "{\"mode\":null,\"path\":null,\"sha\":null,\"size\":null,\"type\":null,\"url\":null,\"__unknown\":1}".fromJson[GitEntry]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[GitEntry])
      },
      test("GitHook") {
        val decoded = "{\"content\":null,\"is_active\":null,\"name\":null,\"__unknown\":1}".fromJson[GitHook]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[GitHook])
      },
      test("GitObject") {
        val decoded = "{\"sha\":null,\"type\":null,\"url\":null,\"__unknown\":1}".fromJson[GitObject]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[GitObject])
      },
      test("GitTreeResponse") {
        val decoded = "{\"page\":null,\"sha\":null,\"total_count\":null,\"tree\":null,\"truncated\":null,\"url\":null,\"__unknown\":1}".fromJson[GitTreeResponse]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[GitTreeResponse])
      },
      test("GitignoreTemplateInfo") {
        val decoded = "{\"name\":null,\"source\":null,\"__unknown\":1}".fromJson[GitignoreTemplateInfo]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[GitignoreTemplateInfo])
      },
      test("Hook") {
        val decoded = "{\"active\":null,\"authorization_header\":null,\"branch_filter\":null,\"config\":null,\"created_at\":null,\"events\":null,\"id\":null,\"name\":null,\"type\":null,\"updated_at\":null,\"__unknown\":1}".fromJson[Hook]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Hook])
      },
      test("Identity") {
        val decoded = "{\"email\":null,\"name\":null,\"__unknown\":1}".fromJson[Identity]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Identity])
      },
      test("InternalTracker") {
        val decoded = "{\"allow_only_contributors_to_track_time\":null,\"enable_issue_dependencies\":null,\"enable_time_tracker\":null,\"__unknown\":1}".fromJson[InternalTracker]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[InternalTracker])
      },
      test("Issue") {
        val decoded = "{\"assets\":null,\"assignee\":null,\"assignees\":null,\"body\":null,\"closed_at\":null,\"comments\":null,\"content_version\":null,\"created_at\":null,\"due_date\":null,\"html_url\":null,\"id\":null,\"is_locked\":null,\"labels\":null,\"milestone\":null,\"number\":null,\"original_author\":null,\"original_author_id\":null,\"pin_order\":null,\"projects\":null,\"pull_request\":null,\"ref\":null,\"repository\":null,\"state\":null,\"time_estimate\":null,\"title\":null,\"updated_at\":null,\"url\":null,\"user\":null,\"__unknown\":1}".fromJson[Issue]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Issue])
      },
      test("IssueAssigneesOption") {
        val decoded = "{\"assignees\":null,\"__unknown\":1}".fromJson[IssueAssigneesOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[IssueAssigneesOption])
      },
      test("IssueConfig") {
        val decoded = "{\"blank_issues_enabled\":null,\"contact_links\":null,\"__unknown\":1}".fromJson[IssueConfig]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[IssueConfig])
      },
      test("IssueConfigContactLink") {
        val decoded = "{\"about\":null,\"name\":null,\"url\":null,\"__unknown\":1}".fromJson[IssueConfigContactLink]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[IssueConfigContactLink])
      },
      test("IssueConfigValidation") {
        val decoded = "{\"message\":null,\"valid\":null,\"__unknown\":1}".fromJson[IssueConfigValidation]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[IssueConfigValidation])
      },
      test("IssueDeadline") {
        val decoded = "{\"due_date\":null,\"__unknown\":1}".fromJson[IssueDeadline]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[IssueDeadline])
      },
      test("IssueFormField") {
        val decoded = "{\"attributes\":null,\"id\":null,\"type\":null,\"validations\":null,\"visible\":null,\"__unknown\":1}".fromJson[IssueFormField]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[IssueFormField])
      },
      test("IssueLabelsOption") {
        val decoded = "{\"labels\":null,\"__unknown\":1}".fromJson[IssueLabelsOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[IssueLabelsOption])
      },
      test("IssueMeta") {
        val decoded = "{\"index\":null,\"owner\":null,\"repo\":null,\"__unknown\":1}".fromJson[IssueMeta]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[IssueMeta])
      },
      test("IssueTemplate") {
        val decoded = "{\"about\":null,\"assignees\":null,\"body\":null,\"content\":null,\"file_name\":null,\"labels\":null,\"name\":null,\"ref\":null,\"title\":null,\"__unknown\":1}".fromJson[IssueTemplate]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[IssueTemplate])
      },
      test("Label") {
        val decoded = "{\"color\":null,\"description\":null,\"exclusive\":null,\"id\":null,\"is_archived\":null,\"name\":null,\"url\":null,\"__unknown\":1}".fromJson[Label]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Label])
      },
      test("LabelTemplate") {
        val decoded = "{\"color\":null,\"description\":null,\"exclusive\":null,\"name\":null,\"__unknown\":1}".fromJson[LabelTemplate]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[LabelTemplate])
      },
      test("LicenseTemplateInfo") {
        val decoded = "{\"body\":null,\"implementation\":null,\"key\":null,\"name\":null,\"url\":null,\"__unknown\":1}".fromJson[LicenseTemplateInfo]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[LicenseTemplateInfo])
      },
      test("LicensesTemplateListEntry") {
        val decoded = "{\"key\":null,\"name\":null,\"url\":null,\"__unknown\":1}".fromJson[LicensesTemplateListEntry]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[LicensesTemplateListEntry])
      },
      test("LockIssueOption") {
        val decoded = "{\"lock_reason\":null,\"__unknown\":1}".fromJson[LockIssueOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[LockIssueOption])
      },
      test("MarkdownOption") {
        val decoded = "{\"Context\":null,\"Mode\":null,\"Text\":null,\"Wiki\":null,\"__unknown\":1}".fromJson[MarkdownOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[MarkdownOption])
      },
      test("MarkupOption") {
        val decoded = "{\"Context\":null,\"FilePath\":null,\"Mode\":null,\"Text\":null,\"Wiki\":null,\"__unknown\":1}".fromJson[MarkupOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[MarkupOption])
      },
      test("MergePullRequestOption") {
        val decoded = "{\"do\":\"merge\",\"delete_branch_after_merge\":null,\"force_merge\":null,\"head_commit_id\":null,\"merge_commit_id\":null,\"merge_message_field\":null,\"merge_title_field\":null,\"merge_when_checks_succeed\":null,\"__unknown\":1}".fromJson[MergePullRequestOption]
        assertTrue(decoded.isRight, decoded == "{\"do\":\"merge\"}".fromJson[MergePullRequestOption])
      },
      test("MergeUpstreamRequest") {
        val decoded = "{\"branch\":null,\"ff_only\":null,\"__unknown\":1}".fromJson[MergeUpstreamRequest]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[MergeUpstreamRequest])
      },
      test("MergeUpstreamResponse") {
        val decoded = "{\"merge_type\":null,\"__unknown\":1}".fromJson[MergeUpstreamResponse]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[MergeUpstreamResponse])
      },
      test("MigrateRepoOptions") {
        val decoded = "{\"clone_addr\":\"example\",\"repo_name\":\"example\",\"auth_password\":null,\"auth_token\":null,\"auth_username\":null,\"aws_access_key_id\":null,\"aws_secret_access_key\":null,\"description\":null,\"issues\":null,\"labels\":null,\"lfs\":null,\"lfs_endpoint\":null,\"milestones\":null,\"mirror\":null,\"mirror_interval\":null,\"private\":null,\"pull_requests\":null,\"releases\":null,\"repo_owner\":null,\"service\":null,\"uid\":null,\"wiki\":null,\"__unknown\":1}".fromJson[MigrateRepoOptions]
        assertTrue(
          decoded.isRight,
          decoded == "{\"clone_addr\":\"example\",\"repo_name\":\"example\"}".fromJson[MigrateRepoOptions]
        )
      },
      test("Milestone") {
        val decoded = "{\"closed_at\":null,\"closed_issues\":null,\"created_at\":null,\"description\":null,\"due_on\":null,\"id\":null,\"open_issues\":null,\"state\":null,\"title\":null,\"updated_at\":null,\"__unknown\":1}".fromJson[Milestone]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Milestone])
      },
      test("NewIssuePinsAllowed") {
        val decoded = "{\"issues\":null,\"pull_requests\":null,\"__unknown\":1}".fromJson[NewIssuePinsAllowed]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[NewIssuePinsAllowed])
      },
      test("NodeInfo") {
        val decoded = "{\"metadata\":null,\"openRegistrations\":null,\"protocols\":null,\"services\":null,\"software\":null,\"usage\":null,\"version\":null,\"__unknown\":1}".fromJson[NodeInfo]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[NodeInfo])
      },
      test("NodeInfoServices") {
        val decoded = "{\"inbound\":null,\"outbound\":null,\"__unknown\":1}".fromJson[NodeInfoServices]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[NodeInfoServices])
      },
      test("NodeInfoSoftware") {
        val decoded = "{\"homepage\":null,\"name\":null,\"repository\":null,\"version\":null,\"__unknown\":1}".fromJson[NodeInfoSoftware]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[NodeInfoSoftware])
      },
      test("NodeInfoUsage") {
        val decoded = "{\"localComments\":null,\"localPosts\":null,\"users\":null,\"__unknown\":1}".fromJson[NodeInfoUsage]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[NodeInfoUsage])
      },
      test("NodeInfoUsageUsers") {
        val decoded = "{\"activeHalfyear\":null,\"activeMonth\":null,\"total\":null,\"__unknown\":1}".fromJson[NodeInfoUsageUsers]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[NodeInfoUsageUsers])
      },
      test("Note") {
        val decoded = "{\"commit\":null,\"message\":null,\"__unknown\":1}".fromJson[Note]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Note])
      },
      test("NotificationCount") {
        val decoded = "{\"new\":null,\"__unknown\":1}".fromJson[NotificationCount]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[NotificationCount])
      },
      test("NotificationSubject") {
        val decoded = "{\"html_url\":null,\"latest_comment_html_url\":null,\"latest_comment_url\":null,\"state\":null,\"title\":null,\"type\":null,\"url\":null,\"__unknown\":1}".fromJson[NotificationSubject]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[NotificationSubject])
      },
      test("NotificationThread") {
        val decoded = "{\"id\":null,\"pinned\":null,\"repository\":null,\"subject\":null,\"unread\":null,\"updated_at\":null,\"url\":null,\"__unknown\":1}".fromJson[NotificationThread]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[NotificationThread])
      },
      test("OAuth2Application") {
        val decoded = "{\"client_id\":null,\"client_secret\":null,\"confidential_client\":null,\"created\":null,\"id\":null,\"name\":null,\"redirect_uris\":null,\"skip_secondary_authorization\":null,\"__unknown\":1}".fromJson[OAuth2Application]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[OAuth2Application])
      },
      test("Organization") {
        val decoded = "{\"avatar_url\":null,\"description\":null,\"email\":null,\"full_name\":null,\"id\":null,\"location\":null,\"name\":null,\"repo_admin_change_team_access\":null,\"username\":null,\"visibility\":null,\"website\":null,\"__unknown\":1}".fromJson[Organization]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Organization])
      },
      test("OrganizationPermissions") {
        val decoded = "{\"can_create_repository\":null,\"can_read\":null,\"can_write\":null,\"is_admin\":null,\"is_owner\":null,\"__unknown\":1}".fromJson[OrganizationPermissions]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[OrganizationPermissions])
      },
      test("PRBranchInfo") {
        val decoded = "{\"label\":null,\"ref\":null,\"repo\":null,\"repo_id\":null,\"sha\":null,\"__unknown\":1}".fromJson[PRBranchInfo]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[PRBranchInfo])
      },
      test("Package") {
        val decoded = "{\"created_at\":null,\"creator\":null,\"html_url\":null,\"id\":null,\"name\":null,\"owner\":null,\"repository\":null,\"type\":null,\"version\":null,\"__unknown\":1}".fromJson[Package]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Package])
      },
      test("PackageFile") {
        val decoded = "{\"id\":null,\"md5\":null,\"name\":null,\"sha1\":null,\"sha256\":null,\"sha512\":null,\"size\":null,\"__unknown\":1}".fromJson[PackageFile]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[PackageFile])
      },
      test("PayloadCommit") {
        val decoded = "{\"added\":null,\"author\":null,\"committer\":null,\"id\":null,\"message\":null,\"modified\":null,\"removed\":null,\"timestamp\":null,\"url\":null,\"verification\":null,\"__unknown\":1}".fromJson[PayloadCommit]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[PayloadCommit])
      },
      test("PayloadCommitVerification") {
        val decoded = "{\"payload\":null,\"reason\":null,\"signature\":null,\"signer\":null,\"verified\":null,\"__unknown\":1}".fromJson[PayloadCommitVerification]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[PayloadCommitVerification])
      },
      test("PayloadUser") {
        val decoded = "{\"email\":null,\"name\":null,\"username\":null,\"__unknown\":1}".fromJson[PayloadUser]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[PayloadUser])
      },
      test("Permission") {
        val decoded = "{\"admin\":null,\"pull\":null,\"push\":null,\"__unknown\":1}".fromJson[Permission]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Permission])
      },
      test("Project") {
        val decoded = "{\"closed_at\":null,\"created_at\":null,\"creator_id\":null,\"description\":null,\"id\":null,\"is_closed\":null,\"owner_id\":null,\"repo_id\":null,\"title\":null,\"updated_at\":null,\"__unknown\":1}".fromJson[Project]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Project])
      },
      test("PublicKey") {
        val decoded = "{\"created_at\":null,\"fingerprint\":null,\"id\":null,\"key\":null,\"key_type\":null,\"last_used_at\":null,\"read_only\":null,\"title\":null,\"url\":null,\"user\":null,\"__unknown\":1}".fromJson[PublicKey]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[PublicKey])
      },
      test("PullRequest") {
        val decoded = "{\"additions\":null,\"allow_maintainer_edit\":null,\"assignee\":null,\"assignees\":null,\"base\":null,\"body\":null,\"changed_files\":null,\"closed_at\":null,\"comments\":null,\"content_version\":null,\"created_at\":null,\"deletions\":null,\"diff_url\":null,\"draft\":null,\"due_date\":null,\"head\":null,\"html_url\":null,\"id\":null,\"is_locked\":null,\"labels\":null,\"merge_base\":null,\"merge_commit_sha\":null,\"mergeable\":null,\"merged\":null,\"merged_at\":null,\"merged_by\":null,\"milestone\":null,\"number\":null,\"patch_url\":null,\"pin_order\":null,\"requested_reviewers\":null,\"requested_reviewers_teams\":null,\"review_comments\":null,\"state\":null,\"title\":null,\"updated_at\":null,\"url\":null,\"user\":null,\"__unknown\":1}".fromJson[PullRequest]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[PullRequest])
      },
      test("PullRequestMeta") {
        val decoded = "{\"draft\":null,\"html_url\":null,\"merged\":null,\"merged_at\":null,\"__unknown\":1}".fromJson[PullRequestMeta]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[PullRequestMeta])
      },
      test("PullRequestMinimal") {
        val decoded = "{\"base\":null,\"head\":null,\"id\":null,\"number\":null,\"url\":null,\"__unknown\":1}".fromJson[PullRequestMinimal]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[PullRequestMinimal])
      },
      test("PullRequestMinimalHead") {
        val decoded = "{\"ref\":null,\"repo\":null,\"sha\":null,\"__unknown\":1}".fromJson[PullRequestMinimalHead]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[PullRequestMinimalHead])
      },
      test("PullRequestMinimalHeadRepo") {
        val decoded = "{\"id\":null,\"name\":null,\"url\":null,\"__unknown\":1}".fromJson[PullRequestMinimalHeadRepo]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[PullRequestMinimalHeadRepo])
      },
      test("PullReview") {
        val decoded = "{\"body\":null,\"comments_count\":null,\"commit_id\":null,\"dismissed\":null,\"html_url\":null,\"id\":null,\"official\":null,\"pull_request_url\":null,\"stale\":null,\"state\":null,\"submitted_at\":null,\"team\":null,\"updated_at\":null,\"user\":null,\"__unknown\":1}".fromJson[PullReview]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[PullReview])
      },
      test("PullReviewComment") {
        val decoded = "{\"body\":null,\"commit_id\":null,\"created_at\":null,\"diff_hunk\":null,\"html_url\":null,\"id\":null,\"original_commit_id\":null,\"original_position\":null,\"path\":null,\"position\":null,\"pull_request_review_id\":null,\"pull_request_url\":null,\"resolver\":null,\"updated_at\":null,\"user\":null,\"__unknown\":1}".fromJson[PullReviewComment]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[PullReviewComment])
      },
      test("PullReviewRequestOptions") {
        val decoded = "{\"reviewers\":null,\"team_reviewers\":null,\"__unknown\":1}".fromJson[PullReviewRequestOptions]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[PullReviewRequestOptions])
      },
      test("PushMirror") {
        val decoded = "{\"created\":null,\"interval\":null,\"last_error\":null,\"last_update\":null,\"remote_address\":null,\"remote_name\":null,\"repo_name\":null,\"sync_on_commit\":null,\"__unknown\":1}".fromJson[PushMirror]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[PushMirror])
      },
      test("Reaction") {
        val decoded = "{\"content\":null,\"created_at\":null,\"user\":null,\"__unknown\":1}".fromJson[Reaction]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Reaction])
      },
      test("Reference") {
        val decoded = "{\"object\":null,\"ref\":null,\"url\":null,\"__unknown\":1}".fromJson[Reference]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Reference])
      },
      test("Release") {
        val decoded = "{\"assets\":null,\"author\":null,\"body\":null,\"created_at\":null,\"draft\":null,\"html_url\":null,\"id\":null,\"name\":null,\"prerelease\":null,\"published_at\":null,\"tag_name\":null,\"tarball_url\":null,\"target_commitish\":null,\"upload_url\":null,\"url\":null,\"zipball_url\":null,\"__unknown\":1}".fromJson[Release]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Release])
      },
      test("RepoCollaboratorPermission") {
        val decoded = "{\"permission\":null,\"role_name\":null,\"user\":null,\"__unknown\":1}".fromJson[RepoCollaboratorPermission]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[RepoCollaboratorPermission])
      },
      test("RepoCommit") {
        val decoded = "{\"author\":null,\"committer\":null,\"message\":null,\"tree\":null,\"url\":null,\"verification\":null,\"__unknown\":1}".fromJson[RepoCommit]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[RepoCommit])
      },
      test("RepoTopicOptions") {
        val decoded = "{\"topics\":null,\"__unknown\":1}".fromJson[RepoTopicOptions]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[RepoTopicOptions])
      },
      test("RepoTransfer") {
        val decoded = "{\"doer\":null,\"recipient\":null,\"teams\":null,\"__unknown\":1}".fromJson[RepoTransfer]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[RepoTransfer])
      },
      test("Repository") {
        val decoded = "{\"allow_fast_forward_only_merge\":null,\"allow_manual_merge\":null,\"allow_merge_commits\":null,\"allow_merge_update\":null,\"allow_rebase\":null,\"allow_rebase_explicit\":null,\"allow_rebase_update\":null,\"allow_squash_merge\":null,\"archived\":null,\"archived_at\":null,\"autodetect_manual_merge\":null,\"avatar_url\":null,\"branch_count\":null,\"clone_url\":null,\"created_at\":null,\"default_allow_maintainer_edit\":null,\"default_branch\":null,\"default_delete_branch_after_merge\":null,\"default_merge_style\":null,\"default_target_branch\":null,\"default_update_style\":null,\"description\":null,\"empty\":null,\"external_tracker\":null,\"external_wiki\":null,\"fork\":null,\"forks_count\":null,\"full_name\":null,\"has_actions\":null,\"has_code\":null,\"has_issues\":null,\"has_packages\":null,\"has_projects\":null,\"has_pull_requests\":null,\"has_releases\":null,\"has_wiki\":null,\"html_url\":null,\"id\":null,\"ignore_whitespace_conflicts\":null,\"internal\":null,\"internal_tracker\":null,\"language\":null,\"languages_url\":null,\"licenses\":null,\"link\":null,\"mirror\":null,\"mirror_interval\":null,\"mirror_last_sync_at\":null,\"mirror_updated\":null,\"name\":null,\"object_format_name\":null,\"open_issues_count\":null,\"open_pr_counter\":null,\"original_url\":null,\"owner\":null,\"parent\":null,\"permissions\":null,\"private\":null,\"projects_mode\":null,\"release_counter\":null,\"repo_transfer\":null,\"size\":null,\"ssh_url\":null,\"stars_count\":null,\"template\":null,\"topics\":null,\"updated_at\":null,\"url\":null,\"watchers_count\":null,\"website\":null,\"__unknown\":1}".fromJson[Repository]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Repository])
      },
      test("RepositoryMeta") {
        val decoded = "{\"full_name\":null,\"id\":null,\"name\":null,\"owner\":null,\"__unknown\":1}".fromJson[RepositoryMeta]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[RepositoryMeta])
      },
      test("RunDetails") {
        val decoded = "{\"html_url\":null,\"run_url\":null,\"workflow_run_id\":null,\"__unknown\":1}".fromJson[RunDetails]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[RunDetails])
      },
      test("SearchResults") {
        val decoded = "{\"data\":null,\"ok\":null,\"__unknown\":1}".fromJson[SearchResults]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[SearchResults])
      },
      test("Secret") {
        val decoded = "{\"created_at\":null,\"description\":null,\"name\":null,\"__unknown\":1}".fromJson[Secret]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Secret])
      },
      test("ServerVersion") {
        val decoded = "{\"version\":null,\"__unknown\":1}".fromJson[ServerVersion]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[ServerVersion])
      },
      test("StopWatch") {
        val decoded = "{\"created\":null,\"duration\":null,\"issue_index\":null,\"issue_title\":null,\"repo_name\":null,\"repo_owner_name\":null,\"seconds\":null,\"__unknown\":1}".fromJson[StopWatch]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[StopWatch])
      },
      test("SubmitPullReviewOptions") {
        val decoded = "{\"body\":null,\"event\":null,\"__unknown\":1}".fromJson[SubmitPullReviewOptions]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[SubmitPullReviewOptions])
      },
      test("Tag") {
        val decoded = "{\"commit\":null,\"id\":null,\"message\":null,\"name\":null,\"tarball_url\":null,\"zipball_url\":null,\"__unknown\":1}".fromJson[Tag]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Tag])
      },
      test("TagProtection") {
        val decoded = "{\"created_at\":null,\"id\":null,\"name_pattern\":null,\"updated_at\":null,\"whitelist_teams\":null,\"whitelist_usernames\":null,\"__unknown\":1}".fromJson[TagProtection]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[TagProtection])
      },
      test("Team") {
        val decoded = "{\"can_create_org_repo\":null,\"description\":null,\"id\":null,\"includes_all_repositories\":null,\"name\":null,\"organization\":null,\"permission\":null,\"units\":null,\"units_map\":null,\"visibility\":null,\"__unknown\":1}".fromJson[Team]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[Team])
      },
      test("TimelineComment") {
        val decoded = "{\"assignee\":null,\"assignee_team\":null,\"body\":null,\"created_at\":null,\"dependent_issue\":null,\"html_url\":null,\"id\":null,\"issue_url\":null,\"label\":null,\"milestone\":null,\"new_ref\":null,\"new_title\":null,\"old_milestone\":null,\"old_project_id\":null,\"old_ref\":null,\"old_title\":null,\"project_id\":null,\"pull_request_url\":null,\"ref_action\":null,\"ref_comment\":null,\"ref_commit_sha\":null,\"ref_issue\":null,\"removed_assignee\":null,\"resolve_doer\":null,\"review_id\":null,\"tracked_time\":null,\"type\":null,\"updated_at\":null,\"user\":null,\"__unknown\":1}".fromJson[TimelineComment]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[TimelineComment])
      },
      test("TopicListResponse") {
        val decoded = "{\"topics\":null,\"__unknown\":1}".fromJson[TopicListResponse]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[TopicListResponse])
      },
      test("TopicName") {
        val decoded = "{\"topics\":null,\"__unknown\":1}".fromJson[TopicName]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[TopicName])
      },
      test("TopicResponse") {
        val decoded = "{\"created\":null,\"id\":null,\"repo_count\":null,\"topic_name\":null,\"updated\":null,\"__unknown\":1}".fromJson[TopicResponse]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[TopicResponse])
      },
      test("TrackedTime") {
        val decoded = "{\"created\":null,\"id\":null,\"issue\":null,\"issue_id\":null,\"time\":null,\"user_id\":null,\"user_name\":null,\"__unknown\":1}".fromJson[TrackedTime]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[TrackedTime])
      },
      test("TransferRepoOption") {
        val decoded = "{\"new_owner\":\"example\",\"team_ids\":null,\"__unknown\":1}".fromJson[TransferRepoOption]
        assertTrue(decoded.isRight, decoded == "{\"new_owner\":\"example\"}".fromJson[TransferRepoOption])
      },
      test("UpdateBranchProtectionPriories") {
        val decoded = "{\"ids\":null,\"__unknown\":1}".fromJson[UpdateBranchProtectionPriories]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[UpdateBranchProtectionPriories])
      },
      test("UpdateBranchRepoOption") {
        val decoded = "{\"new_commit_id\":\"example\",\"force\":null,\"old_commit_id\":null,\"__unknown\":1}".fromJson[UpdateBranchRepoOption]
        assertTrue(decoded.isRight, decoded == "{\"new_commit_id\":\"example\"}".fromJson[UpdateBranchRepoOption])
      },
      test("UpdateFileOptions") {
        val decoded = "{\"content\":\"example\",\"author\":null,\"branch\":null,\"committer\":null,\"dates\":null,\"force_push\":null,\"from_path\":null,\"message\":null,\"new_branch\":null,\"sha\":null,\"signoff\":null,\"__unknown\":1}".fromJson[UpdateFileOptions]
        assertTrue(decoded.isRight, decoded == "{\"content\":\"example\"}".fromJson[UpdateFileOptions])
      },
      test("UpdateRepoAvatarOption") {
        val decoded = "{\"image\":null,\"__unknown\":1}".fromJson[UpdateRepoAvatarOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[UpdateRepoAvatarOption])
      },
      test("UpdateUserAvatarOption") {
        val decoded = "{\"image\":null,\"__unknown\":1}".fromJson[UpdateUserAvatarOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[UpdateUserAvatarOption])
      },
      test("UpdateVariableOption") {
        val decoded = "{\"value\":\"example\",\"description\":null,\"name\":null,\"__unknown\":1}".fromJson[UpdateVariableOption]
        assertTrue(decoded.isRight, decoded == "{\"value\":\"example\"}".fromJson[UpdateVariableOption])
      },
      test("User") {
        val decoded = "{\"active\":null,\"avatar_url\":null,\"created\":null,\"description\":null,\"email\":null,\"followers_count\":null,\"following_count\":null,\"full_name\":null,\"html_url\":null,\"id\":null,\"is_admin\":null,\"language\":null,\"last_login\":null,\"location\":null,\"login\":null,\"login_name\":null,\"prohibit_login\":null,\"restricted\":null,\"source_id\":null,\"starred_repos_count\":null,\"visibility\":null,\"website\":null,\"__unknown\":1}".fromJson[User]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[User])
      },
      test("UserBadgeOption") {
        val decoded = "{\"badge_slugs\":null,\"__unknown\":1}".fromJson[UserBadgeOption]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[UserBadgeOption])
      },
      test("UserHeatmapData") {
        val decoded = "{\"contributions\":null,\"timestamp\":null,\"__unknown\":1}".fromJson[UserHeatmapData]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[UserHeatmapData])
      },
      test("UserMeta") {
        val decoded = "{\"id\":null,\"login\":null,\"__unknown\":1}".fromJson[UserMeta]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[UserMeta])
      },
      test("UserSettings") {
        val decoded = "{\"description\":null,\"diff_view_style\":null,\"full_name\":null,\"hide_activity\":null,\"hide_email\":null,\"language\":null,\"location\":null,\"theme\":null,\"website\":null,\"__unknown\":1}".fromJson[UserSettings]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[UserSettings])
      },
      test("UserSettingsOptions") {
        val decoded = "{\"description\":null,\"diff_view_style\":null,\"full_name\":null,\"hide_activity\":null,\"hide_email\":null,\"language\":null,\"location\":null,\"theme\":null,\"website\":null,\"__unknown\":1}".fromJson[UserSettingsOptions]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[UserSettingsOptions])
      },
      test("WatchInfo") {
        val decoded = "{\"created_at\":null,\"ignored\":null,\"reason\":null,\"repository_url\":null,\"subscribed\":null,\"url\":null,\"__unknown\":1}".fromJson[WatchInfo]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[WatchInfo])
      },
      test("WikiCommit") {
        val decoded = "{\"author\":null,\"commiter\":null,\"message\":null,\"sha\":null,\"__unknown\":1}".fromJson[WikiCommit]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[WikiCommit])
      },
      test("WikiCommitList") {
        val decoded = "{\"commits\":null,\"count\":null,\"__unknown\":1}".fromJson[WikiCommitList]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[WikiCommitList])
      },
      test("WikiPage") {
        val decoded = "{\"commit_count\":null,\"content_base64\":null,\"footer\":null,\"html_url\":null,\"last_commit\":null,\"sidebar\":null,\"sub_url\":null,\"title\":null,\"__unknown\":1}".fromJson[WikiPage]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[WikiPage])
      },
      test("WikiPageMetaData") {
        val decoded = "{\"html_url\":null,\"last_commit\":null,\"sub_url\":null,\"title\":null,\"__unknown\":1}".fromJson[WikiPageMetaData]
        assertTrue(decoded.isRight, decoded == "{}".fromJson[WikiPageMetaData])
      }
    )
