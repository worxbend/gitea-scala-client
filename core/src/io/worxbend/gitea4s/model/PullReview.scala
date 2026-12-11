package io.worxbend.gitea4s.model

import java.time.Instant

import zio.json.*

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
    state: Option[PullReviewState] = None,
    @jsonField("submitted_at") submittedAt: Option[Instant] = None,
    team: Option[Team] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    user: Option[User] = None
)

object PullReview:
  given JsonCodec[PullReview] = DeriveJsonCodec.gen[PullReview]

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

final case class CreatePullReviewComment(
    body: Option[String] = None,
    @jsonField("new_position") newPosition: Option[Long] = None,
    @jsonField("old_position") oldPosition: Option[Long] = None,
    path: Option[String] = None
)

object CreatePullReviewComment:
  given JsonCodec[CreatePullReviewComment] = DeriveJsonCodec.gen[CreatePullReviewComment]

final case class CreatePullReviewOptions(
    body: Option[String] = None,
    comments: Option[List[CreatePullReviewComment]] = None,
    @jsonField("commit_id") commitId: Option[String] = None,
    event: Option[PullReviewState] = None
)

object CreatePullReviewOptions:
  given JsonCodec[CreatePullReviewOptions] = DeriveJsonCodec.gen[CreatePullReviewOptions]

final case class SubmitPullReviewOptions(
    body: Option[String] = None,
    event: Option[PullReviewState] = None
)

object SubmitPullReviewOptions:
  given JsonCodec[SubmitPullReviewOptions] = DeriveJsonCodec.gen[SubmitPullReviewOptions]

final case class DismissPullReviewOptions(
    message: Option[String] = None,
    priors: Option[Boolean] = None
)

object DismissPullReviewOptions:
  given JsonCodec[DismissPullReviewOptions] = DeriveJsonCodec.gen[DismissPullReviewOptions]

final case class PullReviewRequestOptions(
    reviewers: Option[List[String]] = None,
    @jsonField("team_reviewers") teamReviewers: Option[List[String]] = None
)

object PullReviewRequestOptions:
  given JsonCodec[PullReviewRequestOptions] = DeriveJsonCodec.gen[PullReviewRequestOptions]

/** Review state: read from `PullReview.state`, sent as `event` when creating or submitting a review.
  *
  * Decoding is lenient in `Option` fields (an unknown value reads as `None`) and strict elsewhere.
  */
enum PullReviewState(val jsonValue: String):
  case Approved extends PullReviewState("APPROVED")
  case Pending extends PullReviewState("PENDING")
  case Comment extends PullReviewState("COMMENT")
  case RequestChanges extends PullReviewState("REQUEST_CHANGES")
  case RequestReview extends PullReviewState("REQUEST_REVIEW")

object PullReviewState:
  private val json = JsonValueLookup(PullReviewState.values, "pull review state", _.jsonValue)

  /** Strict: an unknown value is a `Left` naming the label, for write positions; `Option` fields read it as `None`. */
  def fromString(value: String): Either[String, PullReviewState] = json.fromString(value)

  given JsonCodec[PullReviewState] = json.codec

  /** Unknown values read as `None`; see [[JsonValueLookup.lenientOptionDecoder]]. */
  given JsonDecoder[Option[PullReviewState]] = json.lenientOptionDecoder
