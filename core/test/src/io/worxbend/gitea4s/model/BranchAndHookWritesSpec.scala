package io.worxbend.gitea4s.model

import zio.json.*
import zio.test.*

object BranchAndHookWritesSpec extends ZIOSpecDefault:
  def spec: Spec[Any, Any] =
    suite("branch and hook models")(
      test("encodes branch preconditions including explicit false") {
        val body = UpdateBranchRepoOption("newsha", Some("oldsha"), Some(false))
        val json = """{"new_commit_id":"newsha","old_commit_id":"oldsha","force":false}"""

        assertTrue(body.toJson == json, json.fromJson[UpdateBranchRepoOption] == Right(body))
      },
      test("encodes branch rename and hook edits") {
        val rename = RenameBranchRepoOption("new")
        val editHook = EditGitHookOption(Some("script"))
        assertTrue(
          rename.toJson == """{"name":"new"}""",
          rename.toJson.fromJson[RenameBranchRepoOption] == Right(rename),
          editHook.toJson == """{"content":"script"}""",
          editHook.toJson.fromJson[EditGitHookOption] == Right(editHook)
        )
      },
      test("decodes Git hook activity and content") {
        val json = """{"name":"pre-receive","is_active":false,"content":"script"}"""
        val expected = GitHook(Some("script"), Some(false), Some("pre-receive"))
        assertTrue(
          json.fromJson[GitHook] == Right(expected),
          expected.toJson.fromJson[GitHook] == Right(expected),
          expected.toJson.contains("\"is_active\":false")
        )
      }
    )
