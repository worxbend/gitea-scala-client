package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** PullReview represents a pull request review
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.PullReview`.
  *
  * @param htmlUrl HTMLURL is the web URL for viewing the review
  * @param pullRequestUrl HTMLPullURL is the web URL for the pull request
  * @param state Allowed values: `APPROVED`, `PENDING`, `COMMENT`, `REQUEST_CHANGES`, `REQUEST_REVIEW`.
  */
final case class PullReview(
    body: Option[String] = None,
    @jsonField("comments_count") commentsCount: Option[Long] = None,
    @jsonField("commit_id") commitId: Option[String] = None,
    dismissed: Option[Boolean] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    id: Option[Long] = None,
    official: Option[Boolean] = None,
    @jsonField("pull_request_url") pullRequestUrl: Option[String] = None,
    stale: Option[Boolean] = None,
    state: Option[String] = None,
    @jsonField("submitted_at") submittedAt: Option[Instant] = None,
    team: Option[Team] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    user: Option[User] = None
)

object PullReview:
  given JsonCodec[PullReview] = DeriveJsonCodec.gen[PullReview]
