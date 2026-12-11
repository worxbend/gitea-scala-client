package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** PullReviewComment represents a comment on a pull request review
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.PullReviewComment`.
  */
final case class PullReviewComment(
    body: Option[String] = None,
    @jsonField("commit_id") commitId: Option[String] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("diff_hunk") diffHunk: Option[String] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    id: Option[Long] = None,
    @jsonField("original_commit_id") originalCommitId: Option[String] = None,
    @jsonField("original_position") originalPosition: Option[Long] = None,
    path: Option[String] = None,
    position: Option[Long] = None,
    @jsonField("pull_request_review_id") pullRequestReviewId: Option[Long] = None,
    @jsonField("pull_request_url") pullRequestUrl: Option[String] = None,
    resolver: Option[User] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    user: Option[User] = None
)

object PullReviewComment:
  given JsonCodec[PullReviewComment] = DeriveJsonCodec.gen[PullReviewComment]
