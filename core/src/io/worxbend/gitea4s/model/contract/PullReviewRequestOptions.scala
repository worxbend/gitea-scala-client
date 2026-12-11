package io.worxbend.gitea4s.model.contract

import zio.json.*

/** PullReviewRequestOptions are options to add or remove pull request review requests
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.PullReviewRequestOptions`.
  */
final case class PullReviewRequestOptions(
    @jsonField("reviewers") reviewers: Option[List[String]] = None,
    @jsonField("team_reviewers") teamReviewers: Option[List[String]] = None
)

object PullReviewRequestOptions:
  given JsonCodec[PullReviewRequestOptions] = DeriveJsonCodec.gen[PullReviewRequestOptions]
