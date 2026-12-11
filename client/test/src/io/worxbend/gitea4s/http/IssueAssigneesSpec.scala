package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.ClientSpecFixtures.{hasJsonFields, taskStub}
import io.worxbend.gitea4s.GiteaClient
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.{CreateRepoOption, IssueAssigneesOption}
import io.worxbend.gitea4s.http.HttpSpecFixtures.*
import sttp.client4.*
import sttp.client4.testing.{ResponseStub, StubBody}
import sttp.model.{Method, StatusCode}
import zio.Chunk
import zio.test.*

object IssueAssigneesSpec extends ZIOSpecDefault:
  private val assignees = IssueAssigneesOption(Chunk("alice", "bob"))
  private val issueAssigneesPath = List("repos", "owner", "repo", "issues", "12", "assignees")

  /** A facade client answering only requests that satisfy `route`; anything else gets a 500, never a 404. */
  private def facadeClient(route: GenericRequest[?, ?] => Boolean, response: Response[StubBody]): GiteaClient =
    GiteaClient.fromBackend(
      config.withMaxRetries(0),
      taskStub.whenRequestMatches(route).thenRespond(response).whenAnyRequest.thenRespondServerError()
    )

  private def isCall(method: Method, path: List[String])(request: GenericRequest[?, ?]): Boolean =
    request.method == method && request.uri.path.endsWith(path)

  def spec =
    suite("issue assignees")(
      test("posts and deletes the same typed JSON body") {
        val added = GiteaRequests.issueAddAssignees(config, "a b", "repo/one", 12, assignees)
        val removed = GiteaRequests.issueRemoveAssignees(config, "a b", "repo/one", 12, assignees)
        val addRequest = added.request
        val removeRequest = removed.request
        val addBody = stringBody(addRequest)
        val removeBody = stringBody(removeRequest)
        val success = respond("""{"number":12,"assignees":[{"login":"alice"}]}""", StatusCode.Created)
        val removedResponse = respond("""{"number":12,"assignees":[]}""", StatusCode.Ok)
        val addedResult = added.decode(addRequest.send(success))
        val removedResult = removed.decode(removeRequest.send(removedResponse))

        assertTrue(
          addRequest.method == Method.POST,
          removeRequest.method == Method.DELETE,
          addRequest.uri.toString == "https://gitea.example/root/api/v1/repos/a%20b/repo%2Fone/issues/12/assignees",
          removeRequest.uri.toString == addRequest.uri.toString,
          addRequest.header("Content-Type").exists(_.startsWith("application/json")),
          removeRequest.header("Authorization").contains("token secret"),
          addBody == """{"assignees":["alice","bob"]}""",
          removeBody == addBody,
          !added.retryable,
          !removed.retryable,
          addedResult.map(_.number) == Right(Some(12L)),
          removedResult.map(_.assignees) == Right(Some(Nil))
        )
      },
      test("only 204 confirms issue assignee membership") {
        val built = GiteaRequests.issueCheckAssignee(config, "owner", "repo", 12, "a/b")
        val request = built.request
        val found = respond("", StatusCode.NoContent)
        val missing = respond("", StatusCode.NotFound)
        val unexpected = respond("<html>login</html>")
        val foundResult = built.decode(request.send(found))
        val missingResult = built.decode(request.send(missing))
        val unexpectedResult = built.decode(request.send(unexpected))

        assertTrue(
          request.method == Method.GET,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/owner/repo/issues/12/assignees/a%2Fb",
          built.retryable,
          foundResult == Right(true),
          missingResult == Right(false),
          unexpectedResult == Left(GiteaError.ServerError(200, "<html>login</html>"))
        )
      },
      test("checks repository assignee membership with escaped path and exact statuses") {
        val built = GiteaRequests.repoCheckAssignee(config, "owner", "repo", "a/b")
        val request = built.request
        val found = respond("", StatusCode.NoContent)
        val missing = respond("", StatusCode.NotFound)
        val unexpected = respond("<html>login</html>")
        val foundResult = built.decode(request.send(found))
        val missingResult = built.decode(request.send(missing))
        val unexpectedResult = built.decode(request.send(unexpected))

        assertTrue(
          request.method == Method.GET,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/owner/repo/assignees/a%2Fb",
          foundResult == Right(true),
          missingResult == Right(false),
          unexpectedResult == Left(GiteaError.ServerError(200, "<html>login</html>"))
        )
      },
      test("the versioned facade reaches the new assignee write") {
        val client = facadeClient(
          request =>
            isCall(Method.POST, issueAssigneesPath)(request) && hasJsonFields(request, """{"assignees":["alice"]}"""),
          ResponseStub.adjust("""{"number":12}""", StatusCode.Created)
        )

        client.issues.addAssignees("owner", "repo", 12, Chunk("alice")).map { issue =>
          assertTrue(issue.number.contains(12L))
        }
      },
      test("the facade removes issue assignees with a JSON body on DELETE") {
        val client = facadeClient(
          request =>
            isCall(Method.DELETE, issueAssigneesPath)(request) && hasJsonFields(request, """{"assignees":["alice"]}"""),
          ResponseStub.adjust("""{"number":12,"assignees":[]}""", StatusCode.Ok)
        )

        client.issues.removeAssignees("owner", "repo", 12, Chunk("alice")).map { issue =>
          assertTrue(issue.number.contains(12L), issue.assignees.exists(_.isEmpty))
        }
      },
      test("the facade reports an issue assignee when the server answers 204") {
        val client = facadeClient(
          isCall(Method.GET, issueAssigneesPath :+ "alice"),
          ResponseStub.adjust("", StatusCode.NoContent)
        )

        assertZIO(client.issues.isAssignee("owner", "repo", 12, "alice").either)(Assertion.equalTo(Right(true)))
      },
      test("the facade reports a non-assignee of an issue when the server answers 404") {
        val client = facadeClient(
          isCall(Method.GET, issueAssigneesPath :+ "mallory"),
          ResponseStub.adjust("", StatusCode.NotFound)
        )

        assertZIO(client.issues.isAssignee("owner", "repo", 12, "mallory").either)(Assertion.equalTo(Right(false)))
      },
      test("the facade reports a repository assignee when the server answers 204") {
        val client = facadeClient(
          isCall(Method.GET, List("repos", "owner", "repo", "assignees", "alice")),
          ResponseStub.adjust("", StatusCode.NoContent)
        )

        assertZIO(client.repos.isAssignee("owner", "repo", "alice").either)(Assertion.equalTo(Right(true)))
      },
      test("the facade reports a non-assignee of a repository when the server answers 404") {
        val client = facadeClient(
          isCall(Method.GET, List("repos", "owner", "repo", "assignees", "mallory")),
          ResponseStub.adjust("", StatusCode.NotFound)
        )

        assertZIO(client.repos.isAssignee("owner", "repo", "mallory").either)(Assertion.equalTo(Right(false)))
      },
      test("the facade loads one git hook by name") {
        val client = facadeClient(
          isCall(Method.GET, List("repos", "owner", "repo", "hooks", "git", "pre-receive")),
          ResponseStub.adjust("""{"name":"pre-receive","is_active":true,"content":"#!/bin/sh"}""")
        )

        client.repos.gitHook("owner", "repo", "pre-receive").map { hook =>
          assertTrue(
            hook.name.contains("pre-receive"),
            hook.isActive.contains(true),
            hook.content.contains("#!/bin/sh")
          )
        }
      },
      test("the facade creates an organization repository through the legacy endpoint") {
        val client = facadeClient(
          request =>
            isCall(Method.POST, List("org", "platform", "repos"))(request) && hasJsonFields(request, """{"name":"api"}"""),
          ResponseStub.adjust("""{"id":5,"name":"api"}""", StatusCode.Created)
        )

        client.orgs.createRepositoryLegacy("platform", CreateRepoOption(name = "api")).map { repository =>
          assertTrue(repository.id.contains(5L), repository.name.contains("api"))
        }
      },
      test("the facade lists the jobs of one workflow run attempt with its filters") {
        val client = facadeClient(
          request =>
            isCall(Method.GET, List("repos", "owner", "repo", "actions", "runs", "7", "attempts", "2", "jobs"))(request) &&
              request.uri.paramsMap == Map("status" -> "success", "limit" -> "5"),
          ResponseStub.adjust("""{"total_count":1,"jobs":[{"id":3}]}""")
        )
        val params = WorkflowAttemptJobsParams(status = Some("success"), limit = Some(5))

        client.actions.runAttemptJobs("owner", "repo", 7, 2, params).map { response =>
          assertTrue(response.totalCount.contains(1L), response.jobs.exists(_.size == 1))
        }
      }
    )
