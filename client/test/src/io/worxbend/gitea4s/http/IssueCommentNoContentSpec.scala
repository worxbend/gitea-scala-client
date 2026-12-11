package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.HttpSpecFixtures.*
import io.worxbend.gitea4s.model.EditIssueComment
import sttp.model.StatusCode
import zio.test.*

/** Gitea answers 204 for a comment id that exists but is not a plain comment. */
object IssueCommentNoContentSpec extends ZIOSpecDefault:
  private val notPlainComment = GiteaError.DecodeError("comment 7 is not a plain comment (204 No Content)", "")

  private def decodeNoContent[A](built: GiteaRequest[A]): Either[GiteaError, A] =
    built.decode(built.request.send(respond("", StatusCode.NoContent)))

  def spec =
    suite("issue comment 204 answers")(
      test("GET of a non-plain comment names the 204 instead of failing to decode an empty body") {
        assertTrue(decodeNoContent(GiteaRequests.issueComment(config, "owner", "repo", 7)) == Left(notPlainComment))
      },
      test("PATCH of a non-plain comment names the 204 instead of failing to decode an empty body") {
        val built = GiteaRequests.editIssueComment(config, "owner", "repo", 7, EditIssueComment("edited"))

        assertTrue(decodeNoContent(built) == Left(notPlainComment))
      },
      test("a 200 comment still decodes") {
        val built = GiteaRequests.issueComment(config, "owner", "repo", 7)
        val decoded = built.decode(built.request.send(respond("""{"id":7,"body":"hi"}""")))

        assertTrue(decoded.map(_.id) == Right(Some(7L)))
      }
    )
