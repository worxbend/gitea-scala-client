package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.HttpSpecFixtures.*
import io.worxbend.gitea4s.model.{EditGitHookOption, RenameBranchRepoOption, UpdateBranchRepoOption}
import sttp.client4.*
import sttp.client4.testing.ResponseStub
import sttp.model.{Method, StatusCode}
import zio.test.*

object BranchAndGitHookSpec extends ZIOSpecDefault:
  private val repoPath = List("repos", "owner", "repo")
  private val gitHooksPath = repoPath :+ "hooks" :+ "git"

  def spec =
    suite("branch and Git hook operations")(
      test("gets one escaped branch and maps not found") {
        val built = GiteaRequests.getBranch(config, "org team", "repo", "release/next")
        val request = built.request
        val found = built.decode(request.send(respond("""{"name":"release/next"}""")))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))

        assertTrue(
          request.method == Method.GET,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/org%20team/repo/branches/release%2Fnext",
          request.header("Authorization").contains("token secret"),
          built.retryable,
          found.map(_.name) == Right(Some("release/next")),
          missing == Left(GiteaError.NotFound("Not Found", ""))
        )
      },
      test("updates a branch with a typed commit precondition and requires 204") {
        val built = GiteaRequests.updateBranch(
          config, "owner", "repo", "main", UpdateBranchRepoOption("newsha", Some("oldsha"), Some(false))
        )
        val request = built.request
        val updated = built.decode(request.send(respond("", StatusCode.NoContent)))
        val login = built.decode(request.send(respond("<html>login</html>")))
        val conflict = built.decode(request.send(respond("""{"message":"conflict"}""", StatusCode.Conflict)))

        assertTrue(
          request.method == Method.PUT,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/owner/repo/branches/main",
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request) == """{"new_commit_id":"newsha","old_commit_id":"oldsha","force":false}""",
          !built.retryable,
          updated == Right(()),
          login == Left(GiteaError.ServerError(200, "<html>login</html>")),
          conflict == Left(GiteaError.Conflict("conflict", """{"message":"conflict"}"""))
        )
      },
      test("renames a branch with a JSON body and requires 204") {
        val built = GiteaRequests.renameBranch(config, "owner", "repo", "feature/old", RenameBranchRepoOption("feature/new"))
        val request = built.request
        val renamed = built.decode(request.send(respond("", StatusCode.NoContent)))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))

        assertTrue(
          request.method == Method.PATCH,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/owner/repo/branches/feature%2Fold",
          stringBody(request) == """{"name":"feature/new"}""",
          !built.retryable,
          renamed == Right(()),
          missing == Left(GiteaError.NotFound("Not Found", ""))
        )
      },
      test("lists and gets Git hooks with typed responses") {
        val hooks = GiteaRequests.listGitHooks(config, "owner", "repo")
        val hook = GiteaRequests.getGitHook(config, "owner", "repo", "pre/receive")
        val hooksRequest = hooks.request
        val hookRequest = hook.request
        val listed = hooks.decode(hooksRequest.send(respond("""[{"name":"pre-receive","is_active":false}]""")))
        val found = hook.decode(hookRequest.send(respond("""{"name":"pre-receive","content":"script"}""")))
        val missing = hook.decode(hookRequest.send(respond("", StatusCode.NotFound)))

        assertTrue(
          hooksRequest.method == Method.GET,
          hooksRequest.uri.toString == "https://gitea.example/root/api/v1/repos/owner/repo/hooks/git",
          hookRequest.uri.toString == "https://gitea.example/root/api/v1/repos/owner/repo/hooks/git/pre%2Freceive",
          listed.map(_.headOption.flatMap(_.isActive)) == Right(Some(false)),
          found.map(_.content) == Right(Some("script")),
          missing == Left(GiteaError.NotFound("Not Found", ""))
        )
      },
      test("edits and deletes Git hooks with the documented statuses") {
        val edit = GiteaRequests.editGitHook(config, "owner", "repo", "pre-receive", EditGitHookOption(Some("#!/bin/sh")))
        val delete = GiteaRequests.deleteGitHook(config, "owner", "repo", "pre-receive")
        val editRequest = edit.request
        val deleteRequest = delete.request
        val edited = edit.decode(editRequest.send(respond("""{"content":"#!/bin/sh","is_active":true}""")))
        val wrongStatus = edit.decode(editRequest.send(respond("""{"content":"script"}""", StatusCode.Created)))
        val deleted = delete.decode(deleteRequest.send(respond("", StatusCode.NoContent)))
        val login = delete.decode(deleteRequest.send(respond("<html>login</html>")))

        assertTrue(
          editRequest.method == Method.PATCH,
          editRequest.uri.toString == "https://gitea.example/root/api/v1/repos/owner/repo/hooks/git/pre-receive",
          stringBody(editRequest) == """{"content":"#!/bin/sh"}""",
          edited.map(_.isActive) == Right(Some(true)),
          wrongStatus == Left(GiteaError.ServerError(201, """{"content":"script"}""")),
          deleteRequest.method == Method.DELETE,
          deleteRequest.body == NoBody,
          !delete.retryable,
          deleted == Right(()),
          login == Left(GiteaError.ServerError(200, "<html>login</html>"))
        )
      },
      test("versioned facade reaches the branch and hook methods") {
        val client = facadeClient(
          isCall(Method.GET, repoPath :+ "branches" :+ "main") -> ResponseStub.adjust("""{"name":"main"}"""),
          isCall(Method.GET, gitHooksPath) -> ResponseStub.adjust("""[{"name":"pre-receive"}]""")
        )

        for
          branch <- client.repos.getBranch("owner", "repo", "main")
          hooks <- client.repos.gitHooks("owner", "repo")
        yield assertTrue(branch.name.contains("main"), hooks.headOption.flatMap(_.name).contains("pre-receive"))
      },
      test("the facade loads one git hook by name") {
        val client = facadeClient(
          isCall(Method.GET, gitHooksPath :+ "pre-receive") ->
            ResponseStub.adjust("""{"name":"pre-receive","is_active":true,"content":"#!/bin/sh"}""")
        )

        client.repos.gitHook("owner", "repo", "pre-receive").map { hook =>
          assertTrue(
            hook.name.contains("pre-receive"),
            hook.isActive.contains(true),
            hook.content.contains("#!/bin/sh")
          )
        }
      }
    )
