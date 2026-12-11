package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.HttpSpecFixtures.*
import io.worxbend.gitea4s.model.{CreateBranchRepoOption, CreateForkOption, CreateRepoOption, EditRepoOption, TransferRepoOption}
import sttp.client4.*
import sttp.client4.testing.ResponseStub
import sttp.model.{Method, StatusCode}
import zio.Chunk
import zio.test.*

object RepositoryLifecycleSpec extends ZIOSpecDefault:
  private val createBody = CreateRepoOption("new-repo", autoInit = Some(true))
  private val createBodyJson = """{"name":"new-repo","auto_init":true}"""

  def spec =
    suite("repository lifecycle")(
      test("creates a current-user repository with a schema-typed body") {
        val built = GiteaRequests.createCurrentUserRepo(config, createBody)
        val request = built.request
        val created = respond("""{"name":"new-repo"}""", StatusCode.Created)
        val conflict = respond("""{"message":"already exists"}""", StatusCode.Conflict)
        val createdResult = built.decode(request.send(created))
        val conflictResult = built.decode(request.send(conflict))

        assertTrue(
          built.endpoint == GiteaEndpoints.createCurrentUserRepo,
          request.method == Method.POST,
          request.uri.toString == "https://gitea.example/root/api/v1/user/repos",
          request.header("Authorization").contains("token secret"),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request) == createBodyJson,
          !built.retryable,
          createdResult.map(_.name) == Right(Some("new-repo")),
          conflictResult == Left(GiteaError.Conflict("already exists", """{"message":"already exists"}"""))
        )
      },
      test("creates an organization repository through modern and legacy paths") {
        val modern = GiteaRequests.createOrgRepo(config, "org/name", createBody)
        val legacy = GiteaRequests.createOrgRepoDeprecated(config, "org/name", createBody)
        val modernRequest = modern.request
        val legacyRequest = legacy.request
        val created = respond("""{"name":"new-repo"}""", StatusCode.Created)
        val modernResult = modern.decode(modernRequest.send(created))
        val legacyResult = legacy.decode(legacyRequest.send(created))

        assertTrue(
          modernRequest.uri.toString == "https://gitea.example/root/api/v1/orgs/org%2Fname/repos",
          legacyRequest.uri.toString == "https://gitea.example/root/api/v1/org/org%2Fname/repos",
          modernRequest.method == Method.POST,
          legacyRequest.method == Method.POST,
          stringBody(modernRequest) == stringBody(legacyRequest),
          modernResult.map(_.name) == Right(Some("new-repo")),
          legacyResult.map(_.name) == Right(Some("new-repo"))
        )
      },
      test("patches repository settings without losing false and rejects an invalid status") {
        val built = GiteaRequests.editRepository(
          config, "a b", "repo/one",
          EditRepoOption(hasIssues = Some(false), mirrorToken = Some("write-only-secret"))
        )
        val request = built.request
        val ok = respond("""{"name":"repo/one"}""")
        val wrongStatus = respond("""{"name":"repo/one"}""", StatusCode.Created)
        val successResult = built.decode(request.send(ok))
        val wrongResult = built.decode(request.send(wrongStatus))

        assertTrue(
          request.method == Method.PATCH,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/a%20b/repo%2Fone",
          stringBody(request) == """{"has_issues":false,"mirror_token":"write-only-secret"}""",
          !built.retryable,
          successResult.map(_.name) == Right(Some("repo/one")),
          wrongResult == Left(GiteaError.ServerError(201, """{"name":"repo/one"}"""))
        )
      },
      test("deletes a repository only on the documented 204") {
        val built = GiteaRequests.deleteRepository(config, "a b", "repo/one")
        val request = built.request
        val noContent = respond("", StatusCode.NoContent)
        val login = respond("<html>login</html>")
        val missing = respond("", StatusCode.NotFound)
        val successResult = built.decode(request.send(noContent))
        val loginResult = built.decode(request.send(login))
        val missingResult = built.decode(request.send(missing))

        assertTrue(
          request.method == Method.DELETE,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/a%20b/repo%2Fone",
          request.body == NoBody,
          !built.retryable,
          successResult == Right(()),
          loginResult == Left(GiteaError.ServerError(200, "<html>login</html>")),
          missingResult == Left(GiteaError.NotFound("Not Found", ""))
        )
      },
      test("forks a repository using the organization option and 202 response") {
        val built = GiteaRequests.createFork(config, "owner", "repo", CreateForkOption(organization = Some("org/name")))
        val request = built.request
        val accepted = respond("""{"name":"repo"}""", StatusCode.Accepted)
        val conflict = respond("""{"message":"exists"}""", StatusCode.Conflict)
        val result = built.decode(request.send(accepted))
        val conflictResult = built.decode(request.send(conflict))

        assertTrue(
          request.method == Method.POST,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/owner/repo/forks",
          stringBody(request) == """{"organization":"org/name"}""",
          result.map(_.name) == Right(Some("repo")),
          conflictResult == Left(GiteaError.Conflict("exists", """{"message":"exists"}"""))
        )
      },
      test("creates a branch from a ref and deletes an escaped branch name") {
        val created = GiteaRequests.createBranch(
          config, "owner", "repo", CreateBranchRepoOption("release/next", oldRefName = Some("refs/heads/main"))
        )
        val deleted = GiteaRequests.deleteBranch(config, "owner", "repo", "release/next")
        val createRequest = created.request
        val deleteRequest = deleted.request
        val createdBackend = respond("""{"name":"release/next"}""", StatusCode.Created)
        val deletedBackend = respond("", StatusCode.NoContent)
        val conflictBackend = respond("""{"message":"branch exists"}""", StatusCode.Conflict)
        val archivedBackend = respond("""{"message":"archived"}""", StatusCode.Locked)
        val createResult = created.decode(createRequest.send(createdBackend))
        val deleteResult = deleted.decode(deleteRequest.send(deletedBackend))
        val conflictResult = created.decode(createRequest.send(conflictBackend))
        val archivedResult = deleted.decode(deleteRequest.send(archivedBackend))

        assertTrue(
          createRequest.method == Method.POST,
          deleteRequest.method == Method.DELETE,
          createRequest.uri.toString == "https://gitea.example/root/api/v1/repos/owner/repo/branches",
          deleteRequest.uri.toString == "https://gitea.example/root/api/v1/repos/owner/repo/branches/release%2Fnext",
          stringBody(createRequest) == """{"new_branch_name":"release/next","old_ref_name":"refs/heads/main"}""",
          deleteRequest.body == NoBody,
          createResult.map(_.name) == Right(Some("release/next")),
          deleteResult == Right(()),
          conflictResult == Left(GiteaError.Conflict("branch exists", """{"message":"branch exists"}""")),
          archivedResult == Left(GiteaError.Locked("archived", """{"message":"archived"}"""))
        )
      },
      test("requests ownership transfer with the team IDs and only accepts 202") {
        val built = GiteaRequests.transferRepository(
          config, "a b", "repo/one", TransferRepoOption("new-owner", Some(Chunk(3L, 5L)))
        )
        val request = built.request
        val accepted = respond("""{"name":"repo/one"}""", StatusCode.Accepted)
        val denied = respond("""{"message":"forbidden"}""", StatusCode.Forbidden)
        val successResult = built.decode(request.send(accepted))
        val deniedResult = built.decode(request.send(denied))

        assertTrue(
          request.method == Method.POST,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/a%20b/repo%2Fone/transfer",
          stringBody(request) == """{"new_owner":"new-owner","team_ids":[3,5]}""",
          !built.retryable,
          successResult.map(_.name) == Right(Some("repo/one")),
          deniedResult == Left(GiteaError.Forbidden("forbidden", """{"message":"forbidden"}"""))
        )
      },
      test("accepts or rejects transfers using no-body POSTs and their distinct success statuses") {
        val accepted = GiteaRequests.acceptRepositoryTransfer(config, "owner", "repo")
        val rejected = GiteaRequests.rejectRepositoryTransfer(config, "owner", "repo")
        val acceptRequest = accepted.request
        val rejectRequest = rejected.request
        val pending = respond("""{"name":"repo"}""", StatusCode.Accepted)
        val ok = respond("""{"name":"repo"}""")
        val acceptedResult = accepted.decode(acceptRequest.send(pending))
        val rejectedResult = rejected.decode(rejectRequest.send(ok))
        val wrongStatus = rejected.decode(rejectRequest.send(pending))

        assertTrue(
          acceptRequest.method == Method.POST,
          rejectRequest.method == Method.POST,
          acceptRequest.uri.toString == "https://gitea.example/root/api/v1/repos/owner/repo/transfer/accept",
          rejectRequest.uri.toString == "https://gitea.example/root/api/v1/repos/owner/repo/transfer/reject",
          acceptRequest.body == NoBody,
          rejectRequest.body == NoBody,
          acceptRequest.header("Content-Type").isEmpty,
          rejectRequest.header("Content-Type").isEmpty,
          acceptedResult.map(_.name) == Right(Some("repo")),
          rejectedResult.map(_.name) == Right(Some("repo")),
          wrongStatus == Left(GiteaError.ServerError(202, """{"name":"repo"}"""))
        )
      },
      test("versioned facade reaches repository and organization writes") {
        val createdRepo = ResponseStub.adjust("""{"name":"new-repo"}""", StatusCode.Created)
        val client = facadeClient(
          isJsonCall(Method.POST, List("user", "repos"), createBodyJson) -> createdRepo,
          isJsonCall(Method.POST, List("orgs", "team", "repos"), createBodyJson) -> createdRepo
        )

        for
          own <- client.repos.createForCurrentUser(createBody)
          org <- client.orgs.createRepository("team", createBody)
        yield assertTrue(own.name.contains("new-repo"), org.name.contains("new-repo"))
      },
      test("the facade creates an organization repository through the legacy endpoint") {
        val client = facadeClient(
          isJsonCall(Method.POST, List("org", "platform", "repos"), """{"name":"api"}""") ->
            ResponseStub.adjust("""{"id":5,"name":"api"}""", StatusCode.Created)
        )

        client.orgs.createRepositoryLegacy("platform", CreateRepoOption(name = "api")).map { repository =>
          assertTrue(repository.id.contains(5L), repository.name.contains("api"))
        }
      },
      test("versioned facade reaches transfer request, acceptance, and rejection") {
        val transferPath = List("repos", "owner", "repo", "transfer")
        val client = facadeClient(
          isJsonCall(Method.POST, transferPath, """{"new_owner":"new-owner"}""") ->
            ResponseStub.adjust("""{"name":"repo"}""", StatusCode.Accepted),
          isCall(Method.POST, transferPath :+ "accept") ->
            ResponseStub.adjust("""{"name":"repo"}""", StatusCode.Accepted),
          isCall(Method.POST, transferPath :+ "reject") -> ResponseStub.adjust("""{"name":"repo"}""")
        )

        for
          requested <- client.repos.transfer("owner", "repo", TransferRepoOption("new-owner"))
          accepted <- client.repos.acceptTransfer("owner", "repo")
          rejected <- client.repos.rejectTransfer("owner", "repo")
        yield assertTrue(
          requested.name.contains("repo"),
          accepted.name.contains("repo"),
          rejected.name.contains("repo")
        )
      }
    )
