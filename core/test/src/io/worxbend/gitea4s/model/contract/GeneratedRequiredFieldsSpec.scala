package io.worxbend.gitea4s.model.contract

import zio.json.*
import zio.test.*

object GeneratedRequiredFieldsSpec extends ZIOSpecDefault:
  def spec =
    suite("contract models reject a missing or null required field")(
      test("AddTimeOption.time missing") {
        assertTrue("{}".fromJson[AddTimeOption] == Left(".time(missing)"))
      },
      test("AddTimeOption.time null") {
        assertTrue("{\"time\":null}".fromJson[AddTimeOption].isLeft)
      },
      test("ApplyDiffPatchFileOptions.content missing") {
        assertTrue("{}".fromJson[ApplyDiffPatchFileOptions] == Left(".content(missing)"))
      },
      test("ApplyDiffPatchFileOptions.content null") {
        assertTrue("{\"content\":null}".fromJson[ApplyDiffPatchFileOptions].isLeft)
      },
      test("ChangeFileOperation.operation missing") {
        assertTrue("{\"path\":\"example\"}".fromJson[ChangeFileOperation] == Left(".operation(missing)"))
      },
      test("ChangeFileOperation.operation null") {
        assertTrue("{\"operation\":null,\"path\":\"example\"}".fromJson[ChangeFileOperation].isLeft)
      },
      test("ChangeFileOperation.path missing") {
        assertTrue("{\"operation\":\"create\"}".fromJson[ChangeFileOperation] == Left(".path(missing)"))
      },
      test("ChangeFileOperation.path null") {
        assertTrue("{\"operation\":\"create\",\"path\":null}".fromJson[ChangeFileOperation].isLeft)
      },
      test("ChangeFilesOptions.files missing") {
        assertTrue("{}".fromJson[ChangeFilesOptions] == Left(".files(missing)"))
      },
      test("ChangeFilesOptions.files null") {
        assertTrue("{\"files\":null}".fromJson[ChangeFilesOptions].isLeft)
      },
      test("CreateAccessTokenOption.name missing") {
        assertTrue("{}".fromJson[CreateAccessTokenOption] == Left(".name(missing)"))
      },
      test("CreateAccessTokenOption.name null") {
        assertTrue("{\"name\":null}".fromJson[CreateAccessTokenOption].isLeft)
      },
      test("CreateActionWorkflowDispatch.ref missing") {
        assertTrue("{}".fromJson[CreateActionWorkflowDispatch] == Left(".ref(missing)"))
      },
      test("CreateActionWorkflowDispatch.ref null") {
        assertTrue("{\"ref\":null}".fromJson[CreateActionWorkflowDispatch].isLeft)
      },
      test("CreateBranchRepoOption.new_branch_name missing") {
        assertTrue("{}".fromJson[CreateBranchRepoOption] == Left(".new_branch_name(missing)"))
      },
      test("CreateBranchRepoOption.new_branch_name null") {
        assertTrue("{\"new_branch_name\":null}".fromJson[CreateBranchRepoOption].isLeft)
      },
      test("CreateFileOptions.content missing") {
        assertTrue("{}".fromJson[CreateFileOptions] == Left(".content(missing)"))
      },
      test("CreateFileOptions.content null") {
        assertTrue("{\"content\":null}".fromJson[CreateFileOptions].isLeft)
      },
      test("CreateGPGKeyOption.armored_public_key missing") {
        assertTrue("{}".fromJson[CreateGPGKeyOption] == Left(".armored_public_key(missing)"))
      },
      test("CreateGPGKeyOption.armored_public_key null") {
        assertTrue("{\"armored_public_key\":null}".fromJson[CreateGPGKeyOption].isLeft)
      },
      test("CreateHookOption.config missing") {
        assertTrue("{\"type\":\"dingtalk\"}".fromJson[CreateHookOption] == Left(".config(missing)"))
      },
      test("CreateHookOption.config null") {
        assertTrue("{\"config\":null,\"type\":\"dingtalk\"}".fromJson[CreateHookOption].isLeft)
      },
      test("CreateHookOption.type missing") {
        assertTrue("{\"config\":{\"example\":\"example\"}}".fromJson[CreateHookOption] == Left(".type(missing)"))
      },
      test("CreateHookOption.type null") {
        assertTrue("{\"config\":{\"example\":\"example\"},\"type\":null}".fromJson[CreateHookOption].isLeft)
      },
      test("CreateIssueCommentOption.body missing") {
        assertTrue("{}".fromJson[CreateIssueCommentOption] == Left(".body(missing)"))
      },
      test("CreateIssueCommentOption.body null") {
        assertTrue("{\"body\":null}".fromJson[CreateIssueCommentOption].isLeft)
      },
      test("CreateIssueOption.title missing") {
        assertTrue("{}".fromJson[CreateIssueOption] == Left(".title(missing)"))
      },
      test("CreateIssueOption.title null") {
        assertTrue("{\"title\":null}".fromJson[CreateIssueOption].isLeft)
      },
      test("CreateKeyOption.key missing") {
        assertTrue("{\"title\":\"example\"}".fromJson[CreateKeyOption] == Left(".key(missing)"))
      },
      test("CreateKeyOption.key null") {
        assertTrue("{\"key\":null,\"title\":\"example\"}".fromJson[CreateKeyOption].isLeft)
      },
      test("CreateKeyOption.title missing") {
        assertTrue("{\"key\":\"example\"}".fromJson[CreateKeyOption] == Left(".title(missing)"))
      },
      test("CreateKeyOption.title null") {
        assertTrue("{\"key\":\"example\",\"title\":null}".fromJson[CreateKeyOption].isLeft)
      },
      test("CreateLabelOption.color missing") {
        assertTrue("{\"name\":\"example\"}".fromJson[CreateLabelOption] == Left(".color(missing)"))
      },
      test("CreateLabelOption.color null") {
        assertTrue("{\"color\":null,\"name\":\"example\"}".fromJson[CreateLabelOption].isLeft)
      },
      test("CreateLabelOption.name missing") {
        assertTrue("{\"color\":\"example\"}".fromJson[CreateLabelOption] == Left(".name(missing)"))
      },
      test("CreateLabelOption.name null") {
        assertTrue("{\"color\":\"example\",\"name\":null}".fromJson[CreateLabelOption].isLeft)
      },
      test("CreateOrUpdateSecretOption.data missing") {
        assertTrue("{}".fromJson[CreateOrUpdateSecretOption] == Left(".data(missing)"))
      },
      test("CreateOrUpdateSecretOption.data null") {
        assertTrue("{\"data\":null}".fromJson[CreateOrUpdateSecretOption].isLeft)
      },
      test("CreateOrgOption.username missing") {
        assertTrue("{}".fromJson[CreateOrgOption] == Left(".username(missing)"))
      },
      test("CreateOrgOption.username null") {
        assertTrue("{\"username\":null}".fromJson[CreateOrgOption].isLeft)
      },
      test("CreateReleaseOption.tag_name missing") {
        assertTrue("{}".fromJson[CreateReleaseOption] == Left(".tag_name(missing)"))
      },
      test("CreateReleaseOption.tag_name null") {
        assertTrue("{\"tag_name\":null}".fromJson[CreateReleaseOption].isLeft)
      },
      test("CreateRepoOption.name missing") {
        assertTrue("{}".fromJson[CreateRepoOption] == Left(".name(missing)"))
      },
      test("CreateRepoOption.name null") {
        assertTrue("{\"name\":null}".fromJson[CreateRepoOption].isLeft)
      },
      test("CreateTagOption.tag_name missing") {
        assertTrue("{}".fromJson[CreateTagOption] == Left(".tag_name(missing)"))
      },
      test("CreateTagOption.tag_name null") {
        assertTrue("{\"tag_name\":null}".fromJson[CreateTagOption].isLeft)
      },
      test("CreateTeamOption.name missing") {
        assertTrue("{}".fromJson[CreateTeamOption] == Left(".name(missing)"))
      },
      test("CreateTeamOption.name null") {
        assertTrue("{\"name\":null}".fromJson[CreateTeamOption].isLeft)
      },
      test("CreateUserOption.email missing") {
        assertTrue("{\"username\":\"example\"}".fromJson[CreateUserOption] == Left(".email(missing)"))
      },
      test("CreateUserOption.email null") {
        assertTrue("{\"email\":null,\"username\":\"example\"}".fromJson[CreateUserOption].isLeft)
      },
      test("CreateUserOption.username missing") {
        assertTrue("{\"email\":\"example\"}".fromJson[CreateUserOption] == Left(".username(missing)"))
      },
      test("CreateUserOption.username null") {
        assertTrue("{\"email\":\"example\",\"username\":null}".fromJson[CreateUserOption].isLeft)
      },
      test("CreateVariableOption.value missing") {
        assertTrue("{}".fromJson[CreateVariableOption] == Left(".value(missing)"))
      },
      test("CreateVariableOption.value null") {
        assertTrue("{\"value\":null}".fromJson[CreateVariableOption].isLeft)
      },
      test("DeleteFileOptions.sha missing") {
        assertTrue("{}".fromJson[DeleteFileOptions] == Left(".sha(missing)"))
      },
      test("DeleteFileOptions.sha null") {
        assertTrue("{\"sha\":null}".fromJson[DeleteFileOptions].isLeft)
      },
      test("EditActionRunnerOption.disabled missing") {
        assertTrue("{}".fromJson[EditActionRunnerOption] == Left(".disabled(missing)"))
      },
      test("EditActionRunnerOption.disabled null") {
        assertTrue("{\"disabled\":null}".fromJson[EditActionRunnerOption].isLeft)
      },
      test("EditDeadlineOption.due_date missing") {
        assertTrue("{}".fromJson[EditDeadlineOption] == Left(".due_date(missing)"))
      },
      test("EditDeadlineOption.due_date null") {
        assertTrue("{\"due_date\":null}".fromJson[EditDeadlineOption].isLeft)
      },
      test("EditIssueCommentOption.body missing") {
        assertTrue("{}".fromJson[EditIssueCommentOption] == Left(".body(missing)"))
      },
      test("EditIssueCommentOption.body null") {
        assertTrue("{\"body\":null}".fromJson[EditIssueCommentOption].isLeft)
      },
      test("EditTeamOption.name missing") {
        assertTrue("{}".fromJson[EditTeamOption] == Left(".name(missing)"))
      },
      test("EditTeamOption.name null") {
        assertTrue("{\"name\":null}".fromJson[EditTeamOption].isLeft)
      },
      test("EditUserOption.source_id missing") {
        assertTrue("{}".fromJson[EditUserOption] == Left(".source_id(missing)"))
      },
      test("EditUserOption.source_id null") {
        assertTrue("{\"source_id\":null}".fromJson[EditUserOption].isLeft)
      },
      test("GenerateRepoOption.name missing") {
        assertTrue("{\"owner\":\"example\"}".fromJson[GenerateRepoOption] == Left(".name(missing)"))
      },
      test("GenerateRepoOption.name null") {
        assertTrue("{\"name\":null,\"owner\":\"example\"}".fromJson[GenerateRepoOption].isLeft)
      },
      test("GenerateRepoOption.owner missing") {
        assertTrue("{\"name\":\"example\"}".fromJson[GenerateRepoOption] == Left(".owner(missing)"))
      },
      test("GenerateRepoOption.owner null") {
        assertTrue("{\"name\":\"example\",\"owner\":null}".fromJson[GenerateRepoOption].isLeft)
      },
      test("MergePullRequestOption.do missing") {
        assertTrue("{}".fromJson[MergePullRequestOption] == Left(".do(missing)"))
      },
      test("MergePullRequestOption.do null") {
        assertTrue("{\"do\":null}".fromJson[MergePullRequestOption].isLeft)
      },
      test("MigrateRepoOptions.clone_addr missing") {
        assertTrue("{\"repo_name\":\"example\"}".fromJson[MigrateRepoOptions] == Left(".clone_addr(missing)"))
      },
      test("MigrateRepoOptions.clone_addr null") {
        assertTrue("{\"clone_addr\":null,\"repo_name\":\"example\"}".fromJson[MigrateRepoOptions].isLeft)
      },
      test("MigrateRepoOptions.repo_name missing") {
        assertTrue("{\"clone_addr\":\"example\"}".fromJson[MigrateRepoOptions] == Left(".repo_name(missing)"))
      },
      test("MigrateRepoOptions.repo_name null") {
        assertTrue("{\"clone_addr\":\"example\",\"repo_name\":null}".fromJson[MigrateRepoOptions].isLeft)
      },
      test("RenameBranchRepoOption.name missing") {
        assertTrue("{}".fromJson[RenameBranchRepoOption] == Left(".name(missing)"))
      },
      test("RenameBranchRepoOption.name null") {
        assertTrue("{\"name\":null}".fromJson[RenameBranchRepoOption].isLeft)
      },
      test("RenameOrgOption.new_name missing") {
        assertTrue("{}".fromJson[RenameOrgOption] == Left(".new_name(missing)"))
      },
      test("RenameOrgOption.new_name null") {
        assertTrue("{\"new_name\":null}".fromJson[RenameOrgOption].isLeft)
      },
      test("RenameUserOption.new_username missing") {
        assertTrue("{}".fromJson[RenameUserOption] == Left(".new_username(missing)"))
      },
      test("RenameUserOption.new_username null") {
        assertTrue("{\"new_username\":null}".fromJson[RenameUserOption].isLeft)
      },
      test("TransferRepoOption.new_owner missing") {
        assertTrue("{}".fromJson[TransferRepoOption] == Left(".new_owner(missing)"))
      },
      test("TransferRepoOption.new_owner null") {
        assertTrue("{\"new_owner\":null}".fromJson[TransferRepoOption].isLeft)
      },
      test("UpdateBranchRepoOption.new_commit_id missing") {
        assertTrue("{}".fromJson[UpdateBranchRepoOption] == Left(".new_commit_id(missing)"))
      },
      test("UpdateBranchRepoOption.new_commit_id null") {
        assertTrue("{\"new_commit_id\":null}".fromJson[UpdateBranchRepoOption].isLeft)
      },
      test("UpdateFileOptions.content missing") {
        assertTrue("{}".fromJson[UpdateFileOptions] == Left(".content(missing)"))
      },
      test("UpdateFileOptions.content null") {
        assertTrue("{\"content\":null}".fromJson[UpdateFileOptions].isLeft)
      },
      test("UpdateVariableOption.value missing") {
        assertTrue("{}".fromJson[UpdateVariableOption] == Left(".value(missing)"))
      },
      test("UpdateVariableOption.value null") {
        assertTrue("{\"value\":null}".fromJson[UpdateVariableOption].isLeft)
      }
    )
