package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.IssueAssigneesOption
import io.worxbend.gitea4s.http.HttpSpecFixtures.*
import sttp.client4.*
import sttp.client4.testing.ResponseStub
import sttp.model.{Method, StatusCode}
import zio.Chunk
import zio.test.*

object IssueAssigneesSpec extends ZIOSpecDefault:
  private val assignees = IssueAssigneesOption(Chunk("alice", "bob"))
  private val issueAssigneesPath = List("repos", "owner", "repo", "issues", "12", "assignees")

  /** What a membership check decodes from a 204, a 404 and an unexpected 200 login page, in that order. */
  private val expectedMembershipOutcomes: List[Either[GiteaError, Boolean]] =
    List(Right(true), Right(false), Left(GiteaError.ServerError(200, "<html>login</html>")))

  private def membershipOutcomes(built: GiteaRequest[Boolean]): List[Either[GiteaError, Boolean]] =
    List(
      respond("", StatusCode.NoContent),
      respond("", StatusCode.NotFound),
      respond("<html>login</html>")
    ).map(backend => built.decode(built.request.send(backend)))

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

        assertTrue(
          request.method == Method.GET,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/owner/repo/issues/12/assignees/a%2Fb",
          built.retryable,
          membershipOutcomes(built) == expectedMembershipOutcomes
        )
      },
      test("checks repository assignee membership with escaped path and exact statuses") {
        val built = GiteaRequests.repoCheckAssignee(config, "owner", "repo", "a/b")
        val request = built.request

        assertTrue(
          request.method == Method.GET,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/owner/repo/assignees/a%2Fb",
          built.retryable,
          membershipOutcomes(built) == expectedMembershipOutcomes
        )
      },
      test("the versioned facade reaches the new assignee write") {
        val client = facadeClient(
          isJsonCall(Method.POST, issueAssigneesPath, """{"assignees":["alice"]}""") ->
            ResponseStub.adjust("""{"number":12}""", StatusCode.Created)
        )

        client.issues.addAssignees("owner", "repo", 12, Chunk("alice")).map { issue =>
          assertTrue(issue.number.contains(12L))
        }
      },
      test("the facade removes issue assignees with a JSON body on DELETE") {
        val client = facadeClient(
          isJsonCall(Method.DELETE, issueAssigneesPath, """{"assignees":["alice"]}""") ->
            ResponseStub.adjust("""{"number":12,"assignees":[]}""", StatusCode.Ok)
        )

        client.issues.removeAssignees("owner", "repo", 12, Chunk("alice")).map { issue =>
          assertTrue(issue.number.contains(12L), issue.assignees.exists(_.isEmpty))
        }
      },
      test("the facade reports an issue assignee when the server answers 204") {
        val client = facadeClient(
          isCall(Method.GET, issueAssigneesPath :+ "alice") ->
            ResponseStub.adjust("", StatusCode.NoContent)
        )

        assertZIO(client.issues.isAssignee("owner", "repo", 12, "alice").either)(Assertion.equalTo(Right(true)))
      },
      test("the facade reports a non-assignee of an issue when the server answers 404") {
        val client = facadeClient(
          isCall(Method.GET, issueAssigneesPath :+ "mallory") ->
            ResponseStub.adjust("", StatusCode.NotFound)
        )

        assertZIO(client.issues.isAssignee("owner", "repo", 12, "mallory").either)(Assertion.equalTo(Right(false)))
      },
      test("the facade reports a repository assignee when the server answers 204") {
        val client = facadeClient(
          isCall(Method.GET, List("repos", "owner", "repo", "assignees", "alice")) ->
            ResponseStub.adjust("", StatusCode.NoContent)
        )

        assertZIO(client.repos.isAssignee("owner", "repo", "alice").either)(Assertion.equalTo(Right(true)))
      },
      test("the facade reports a non-assignee of a repository when the server answers 404") {
        val client = facadeClient(
          isCall(Method.GET, List("repos", "owner", "repo", "assignees", "mallory")) ->
            ResponseStub.adjust("", StatusCode.NotFound)
        )

        assertZIO(client.repos.isAssignee("owner", "repo", "mallory").either)(Assertion.equalTo(Right(false)))
      }
    )
