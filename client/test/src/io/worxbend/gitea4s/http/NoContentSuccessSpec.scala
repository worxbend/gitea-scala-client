package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.{Auth, EditReactionOption, LockIssueOption, PullReviewRequestOptions}
import sttp.client4.*
import sttp.client4.testing.{BackendStub, ResponseStub}
import sttp.model.StatusCode
import zio.test.*

object NoContentSuccessSpec extends ZIOSpecDefault:
  private val config = GiteaConfig.default(uri"https://gitea.example/root", Auth.Token("secret"))
  private val reviewers = PullReviewRequestOptions(reviewers = Some(List("alice")))
  private val reaction = EditReactionOption("+1")
  private val lock = LockIssueOption(lockReason = Some("off-topic"))

  private val calls: List[(String, GiteaRequest[Unit])] = List(
    "cancelScheduledAutoMerge" -> GiteaRequests.cancelScheduledAutoMerge(config, "owner", "repo", 7),
    "resolvePullReviewComment" -> GiteaRequests.resolvePullReviewComment(config, "owner", "repo", 7),
    "unresolvePullReviewComment" -> GiteaRequests.unresolvePullReviewComment(config, "owner", "repo", 7),
    "deletePullReviewRequests" -> GiteaRequests.deletePullReviewRequests(config, "owner", "repo", 7, reviewers),
    "deletePullReview" -> GiteaRequests.deletePullReview(config, "owner", "repo", 7, 9),
    "deleteIssue" -> GiteaRequests.deleteIssue(config, "owner", "repo", 7),
    "pinIssue" -> GiteaRequests.pinIssue(config, "owner", "repo", 7),
    "unpinIssue" -> GiteaRequests.unpinIssue(config, "owner", "repo", 7),
    "moveIssuePin" -> GiteaRequests.moveIssuePin(config, "owner", "repo", 7, 1),
    "deleteIssueComment" -> GiteaRequests.deleteIssueComment(config, "owner", "repo", 7),
    "deleteIssueCommentReaction" -> GiteaRequests.deleteIssueCommentReaction(config, "owner", "repo", 7, reaction),
    "clearIssueLabels" -> GiteaRequests.clearIssueLabels(config, "owner", "repo", 7),
    "removeIssueLabel" -> GiteaRequests.removeIssueLabel(config, "owner", "repo", 7, 3),
    "lockIssue" -> GiteaRequests.lockIssue(config, "owner", "repo", 7, lock),
    "unlockIssue" -> GiteaRequests.unlockIssue(config, "owner", "repo", 7),
    "deleteIssueReaction" -> GiteaRequests.deleteIssueReaction(config, "owner", "repo", 7, reaction),
    "resetIssueTrackedTime" -> GiteaRequests.resetIssueTrackedTime(config, "owner", "repo", 7),
    "deleteIssueTrackedTime" -> GiteaRequests.deleteIssueTrackedTime(config, "owner", "repo", 7, 4),
    "deleteIssueStopwatch" -> GiteaRequests.deleteIssueStopwatch(config, "owner", "repo", 7)
  )

  def spec =
    suite("204-only writes")(
      test("a 200 login page is not success") {
        val login = BackendStub.synchronous.whenAnyRequest.thenRespond(
          ResponseStub.adjust("<html>login</html>", StatusCode.Ok)
        )
        val noContent = BackendStub.synchronous.whenAnyRequest.thenRespond(
          ResponseStub.adjust("", StatusCode.NoContent)
        )
        val acceptedLogin = calls.collect {
          case (name, built) if built.decode(built.request.send(login)).isRight => name
        }
        val rejectedNoContent = calls.collect {
          case (name, built) if built.decode(built.request.send(noContent)).isLeft => name
        }

        assertTrue(calls.length == 19, acceptedLogin == Nil, rejectedNoContent == Nil)
      },
      test("a 200 HTML body on deleteIssue is an error and the body is kept") {
        val html = "<html>login</html>"
        val login = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(html, StatusCode.Ok))
        val built = GiteaRequests.deleteIssue(config, "owner", "repo", 7)
        val decoded = built.decode(built.request.send(login))

        assertTrue(decoded == Left(GiteaError.ServerError(200, html)))
      }
    )
