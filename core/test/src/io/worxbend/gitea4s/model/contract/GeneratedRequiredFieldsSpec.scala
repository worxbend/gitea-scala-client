package io.worxbend.gitea4s.model.contract

import zio.json.*
import zio.test.*

object GeneratedRequiredFieldsSpec extends ZIOSpecDefault:
  def spec: Spec[Any, Any] =
    suite("contract models reject a missing or null required field")(
      test("AddTimeOption.time missing") {
        assertTrue("{}".fromJson[AddTimeOption] == Left(".time(missing)"))
      },
      test("AddTimeOption.time null") {
        assertTrue("{\"time\":null}".fromJson[AddTimeOption].left.exists(_.startsWith(".time(")))
      },
      test("ApplyDiffPatchFileOptions.content missing") {
        assertTrue("{}".fromJson[ApplyDiffPatchFileOptions] == Left(".content(missing)"))
      },
      test("ApplyDiffPatchFileOptions.content null") {
        assertTrue("{\"content\":null}".fromJson[ApplyDiffPatchFileOptions].left.exists(_.startsWith(".content(")))
      },
      test("ChangeFileOperation.operation missing") {
        assertTrue("{\"path\":\"example\"}".fromJson[ChangeFileOperation] == Left(".operation(missing)"))
      },
      test("ChangeFileOperation.operation null") {
        assertTrue("{\"operation\":null,\"path\":\"example\"}".fromJson[ChangeFileOperation].left.exists(_.startsWith(".operation(")))
      },
      test("ChangeFileOperation.path missing") {
        assertTrue("{\"operation\":\"create\"}".fromJson[ChangeFileOperation] == Left(".path(missing)"))
      },
      test("ChangeFileOperation.path null") {
        assertTrue("{\"operation\":\"create\",\"path\":null}".fromJson[ChangeFileOperation].left.exists(_.startsWith(".path(")))
      },
      test("ChangeFilesOptions.files missing") {
        assertTrue("{}".fromJson[ChangeFilesOptions] == Left(".files(missing)"))
      },
      test("ChangeFilesOptions.files null") {
        assertTrue("{\"files\":null}".fromJson[ChangeFilesOptions].left.exists(_.startsWith(".files(")))
      },
      test("CreateAccessTokenOption.name missing") {
        assertTrue("{}".fromJson[CreateAccessTokenOption] == Left(".name(missing)"))
      },
      test("CreateAccessTokenOption.name null") {
        assertTrue("{\"name\":null}".fromJson[CreateAccessTokenOption].left.exists(_.startsWith(".name(")))
      },
      test("CreateActionWorkflowDispatch.ref missing") {
        assertTrue("{}".fromJson[CreateActionWorkflowDispatch] == Left(".ref(missing)"))
      },
      test("CreateActionWorkflowDispatch.ref null") {
        assertTrue("{\"ref\":null}".fromJson[CreateActionWorkflowDispatch].left.exists(_.startsWith(".ref(")))
      },
      test("CreateBranchRepoOption.new_branch_name missing") {
        assertTrue("{}".fromJson[CreateBranchRepoOption] == Left(".new_branch_name(missing)"))
      },
      test("CreateBranchRepoOption.new_branch_name null") {
        assertTrue("{\"new_branch_name\":null}".fromJson[CreateBranchRepoOption].left.exists(_.startsWith(".new_branch_name(")))
      },
      test("CreateFileOptions.content missing") {
        assertTrue("{}".fromJson[CreateFileOptions] == Left(".content(missing)"))
      },
      test("CreateFileOptions.content null") {
        assertTrue("{\"content\":null}".fromJson[CreateFileOptions].left.exists(_.startsWith(".content(")))
      },
      test("CreateGPGKeyOption.armored_public_key missing") {
        assertTrue("{}".fromJson[CreateGPGKeyOption] == Left(".armored_public_key(missing)"))
      },
      test("CreateGPGKeyOption.armored_public_key null") {
        assertTrue("{\"armored_public_key\":null}".fromJson[CreateGPGKeyOption].left.exists(_.startsWith(".armored_public_key(")))
      },
      test("CreateHookOption.config missing") {
        assertTrue("{\"type\":\"dingtalk\"}".fromJson[CreateHookOption] == Left(".config(missing)"))
      },
      test("CreateHookOption.config null") {
        assertTrue("{\"config\":null,\"type\":\"dingtalk\"}".fromJson[CreateHookOption].left.exists(_.startsWith(".config(")))
      },
      test("CreateHookOption.type missing") {
        assertTrue("{\"config\":{\"example\":\"example\"}}".fromJson[CreateHookOption] == Left(".type(missing)"))
      },
      test("CreateHookOption.type null") {
        assertTrue("{\"config\":{\"example\":\"example\"},\"type\":null}".fromJson[CreateHookOption].left.exists(_.startsWith(".type(")))
      },
      test("CreateIssueCommentOption.body missing") {
        assertTrue("{}".fromJson[CreateIssueCommentOption] == Left(".body(missing)"))
      },
      test("CreateIssueCommentOption.body null") {
        assertTrue("{\"body\":null}".fromJson[CreateIssueCommentOption].left.exists(_.startsWith(".body(")))
      },
      test("CreateIssueOption.title missing") {
        assertTrue("{}".fromJson[CreateIssueOption] == Left(".title(missing)"))
      },
      test("CreateIssueOption.title null") {
        assertTrue("{\"title\":null}".fromJson[CreateIssueOption].left.exists(_.startsWith(".title(")))
      },
      test("CreateKeyOption.key missing") {
        assertTrue("{\"title\":\"example\"}".fromJson[CreateKeyOption] == Left(".key(missing)"))
      },
      test("CreateKeyOption.key null") {
        assertTrue("{\"key\":null,\"title\":\"example\"}".fromJson[CreateKeyOption].left.exists(_.startsWith(".key(")))
      },
      test("CreateKeyOption.title missing") {
        assertTrue("{\"key\":\"example\"}".fromJson[CreateKeyOption] == Left(".title(missing)"))
      },
      test("CreateKeyOption.title null") {
        assertTrue("{\"key\":\"example\",\"title\":null}".fromJson[CreateKeyOption].left.exists(_.startsWith(".title(")))
      },
      test("CreateLabelOption.color missing") {
        assertTrue("{\"name\":\"example\"}".fromJson[CreateLabelOption] == Left(".color(missing)"))
      },
      test("CreateLabelOption.color null") {
        assertTrue("{\"color\":null,\"name\":\"example\"}".fromJson[CreateLabelOption].left.exists(_.startsWith(".color(")))
      },
      test("CreateLabelOption.name missing") {
        assertTrue("{\"color\":\"example\"}".fromJson[CreateLabelOption] == Left(".name(missing)"))
      },
      test("CreateLabelOption.name null") {
        assertTrue("{\"color\":\"example\",\"name\":null}".fromJson[CreateLabelOption].left.exists(_.startsWith(".name(")))
      },
      test("CreateOrUpdateSecretOption.data missing") {
        assertTrue("{}".fromJson[CreateOrUpdateSecretOption] == Left(".data(missing)"))
      },
      test("CreateOrUpdateSecretOption.data null") {
        assertTrue("{\"data\":null}".fromJson[CreateOrUpdateSecretOption].left.exists(_.startsWith(".data(")))
      },
      test("CreateOrgOption.username missing") {
        assertTrue("{}".fromJson[CreateOrgOption] == Left(".username(missing)"))
      },
      test("CreateOrgOption.username null") {
        assertTrue("{\"username\":null}".fromJson[CreateOrgOption].left.exists(_.startsWith(".username(")))
      },
      test("CreateReleaseOption.tag_name missing") {
        assertTrue("{}".fromJson[CreateReleaseOption] == Left(".tag_name(missing)"))
      },
      test("CreateReleaseOption.tag_name null") {
        assertTrue("{\"tag_name\":null}".fromJson[CreateReleaseOption].left.exists(_.startsWith(".tag_name(")))
      },
      test("CreateRepoOption.name missing") {
        assertTrue("{}".fromJson[CreateRepoOption] == Left(".name(missing)"))
      },
      test("CreateRepoOption.name null") {
        assertTrue("{\"name\":null}".fromJson[CreateRepoOption].left.exists(_.startsWith(".name(")))
      },
      test("CreateTagOption.tag_name missing") {
        assertTrue("{}".fromJson[CreateTagOption] == Left(".tag_name(missing)"))
      },
      test("CreateTagOption.tag_name null") {
        assertTrue("{\"tag_name\":null}".fromJson[CreateTagOption].left.exists(_.startsWith(".tag_name(")))
      },
      test("CreateTeamOption.name missing") {
        assertTrue("{}".fromJson[CreateTeamOption] == Left(".name(missing)"))
      },
      test("CreateTeamOption.name null") {
        assertTrue("{\"name\":null}".fromJson[CreateTeamOption].left.exists(_.startsWith(".name(")))
      },
      test("CreateUserOption.email missing") {
        assertTrue("{\"username\":\"example\"}".fromJson[CreateUserOption] == Left(".email(missing)"))
      },
      test("CreateUserOption.email null") {
        assertTrue("{\"email\":null,\"username\":\"example\"}".fromJson[CreateUserOption].left.exists(_.startsWith(".email(")))
      },
      test("CreateUserOption.username missing") {
        assertTrue("{\"email\":\"example\"}".fromJson[CreateUserOption] == Left(".username(missing)"))
      },
      test("CreateUserOption.username null") {
        assertTrue("{\"email\":\"example\",\"username\":null}".fromJson[CreateUserOption].left.exists(_.startsWith(".username(")))
      },
      test("CreateVariableOption.value missing") {
        assertTrue("{}".fromJson[CreateVariableOption] == Left(".value(missing)"))
      },
      test("CreateVariableOption.value null") {
        assertTrue("{\"value\":null}".fromJson[CreateVariableOption].left.exists(_.startsWith(".value(")))
      },
      test("DeleteFileOptions.sha missing") {
        assertTrue("{}".fromJson[DeleteFileOptions] == Left(".sha(missing)"))
      },
      test("DeleteFileOptions.sha null") {
        assertTrue("{\"sha\":null}".fromJson[DeleteFileOptions].left.exists(_.startsWith(".sha(")))
      },
      test("EditActionRunnerOption.disabled missing") {
        assertTrue("{}".fromJson[EditActionRunnerOption] == Left(".disabled(missing)"))
      },
      test("EditActionRunnerOption.disabled null") {
        assertTrue("{\"disabled\":null}".fromJson[EditActionRunnerOption].left.exists(_.startsWith(".disabled(")))
      },
      test("EditDeadlineOption.due_date missing") {
        assertTrue("{}".fromJson[EditDeadlineOption] == Left(".due_date(missing)"))
      },
      test("EditDeadlineOption.due_date null") {
        assertTrue("{\"due_date\":null}".fromJson[EditDeadlineOption].left.exists(_.startsWith(".due_date(")))
      },
      test("EditIssueCommentOption.body missing") {
        assertTrue("{}".fromJson[EditIssueCommentOption] == Left(".body(missing)"))
      },
      test("EditIssueCommentOption.body null") {
        assertTrue("{\"body\":null}".fromJson[EditIssueCommentOption].left.exists(_.startsWith(".body(")))
      },
      test("EditTeamOption.name missing") {
        assertTrue("{}".fromJson[EditTeamOption] == Left(".name(missing)"))
      },
      test("EditTeamOption.name null") {
        assertTrue("{\"name\":null}".fromJson[EditTeamOption].left.exists(_.startsWith(".name(")))
      },
      test("EditUserOption.source_id missing") {
        assertTrue("{}".fromJson[EditUserOption] == Left(".source_id(missing)"))
      },
      test("EditUserOption.source_id null") {
        assertTrue("{\"source_id\":null}".fromJson[EditUserOption].left.exists(_.startsWith(".source_id(")))
      },
      test("GenerateRepoOption.name missing") {
        assertTrue("{\"owner\":\"example\"}".fromJson[GenerateRepoOption] == Left(".name(missing)"))
      },
      test("GenerateRepoOption.name null") {
        assertTrue("{\"name\":null,\"owner\":\"example\"}".fromJson[GenerateRepoOption].left.exists(_.startsWith(".name(")))
      },
      test("GenerateRepoOption.owner missing") {
        assertTrue("{\"name\":\"example\"}".fromJson[GenerateRepoOption] == Left(".owner(missing)"))
      },
      test("GenerateRepoOption.owner null") {
        assertTrue("{\"name\":\"example\",\"owner\":null}".fromJson[GenerateRepoOption].left.exists(_.startsWith(".owner(")))
      },
      test("MergePullRequestOption.do missing") {
        assertTrue("{}".fromJson[MergePullRequestOption] == Left(".do(missing)"))
      },
      test("MergePullRequestOption.do null") {
        assertTrue("{\"do\":null}".fromJson[MergePullRequestOption].left.exists(_.startsWith(".do(")))
      },
      test("MigrateRepoOptions.clone_addr missing") {
        assertTrue("{\"repo_name\":\"example\"}".fromJson[MigrateRepoOptions] == Left(".clone_addr(missing)"))
      },
      test("MigrateRepoOptions.clone_addr null") {
        assertTrue("{\"clone_addr\":null,\"repo_name\":\"example\"}".fromJson[MigrateRepoOptions].left.exists(_.startsWith(".clone_addr(")))
      },
      test("MigrateRepoOptions.repo_name missing") {
        assertTrue("{\"clone_addr\":\"example\"}".fromJson[MigrateRepoOptions] == Left(".repo_name(missing)"))
      },
      test("MigrateRepoOptions.repo_name null") {
        assertTrue("{\"clone_addr\":\"example\",\"repo_name\":null}".fromJson[MigrateRepoOptions].left.exists(_.startsWith(".repo_name(")))
      },
      test("RenameBranchRepoOption.name missing") {
        assertTrue("{}".fromJson[RenameBranchRepoOption] == Left(".name(missing)"))
      },
      test("RenameBranchRepoOption.name null") {
        assertTrue("{\"name\":null}".fromJson[RenameBranchRepoOption].left.exists(_.startsWith(".name(")))
      },
      test("RenameOrgOption.new_name missing") {
        assertTrue("{}".fromJson[RenameOrgOption] == Left(".new_name(missing)"))
      },
      test("RenameOrgOption.new_name null") {
        assertTrue("{\"new_name\":null}".fromJson[RenameOrgOption].left.exists(_.startsWith(".new_name(")))
      },
      test("RenameUserOption.new_username missing") {
        assertTrue("{}".fromJson[RenameUserOption] == Left(".new_username(missing)"))
      },
      test("RenameUserOption.new_username null") {
        assertTrue("{\"new_username\":null}".fromJson[RenameUserOption].left.exists(_.startsWith(".new_username(")))
      },
      test("TransferRepoOption.new_owner missing") {
        assertTrue("{}".fromJson[TransferRepoOption] == Left(".new_owner(missing)"))
      },
      test("TransferRepoOption.new_owner null") {
        assertTrue("{\"new_owner\":null}".fromJson[TransferRepoOption].left.exists(_.startsWith(".new_owner(")))
      },
      test("UpdateBranchRepoOption.new_commit_id missing") {
        assertTrue("{}".fromJson[UpdateBranchRepoOption] == Left(".new_commit_id(missing)"))
      },
      test("UpdateBranchRepoOption.new_commit_id null") {
        assertTrue("{\"new_commit_id\":null}".fromJson[UpdateBranchRepoOption].left.exists(_.startsWith(".new_commit_id(")))
      },
      test("UpdateFileOptions.content missing") {
        assertTrue("{}".fromJson[UpdateFileOptions] == Left(".content(missing)"))
      },
      test("UpdateFileOptions.content null") {
        assertTrue("{\"content\":null}".fromJson[UpdateFileOptions].left.exists(_.startsWith(".content(")))
      },
      test("UpdateVariableOption.value missing") {
        assertTrue("{}".fromJson[UpdateVariableOption] == Left(".value(missing)"))
      },
      test("UpdateVariableOption.value null") {
        assertTrue("{\"value\":null}".fromJson[UpdateVariableOption].left.exists(_.startsWith(".value(")))
      },
      test("RunnerRegistrationToken.token missing") {
        assertTrue("{}".fromJson[RunnerRegistrationToken] == Left(".token(missing)"))
      },
      test("RunnerRegistrationToken.token null") {
        assertTrue("{\"token\":null}".fromJson[RunnerRegistrationToken].left.exists(_.startsWith(".token(")))
      }
    )
