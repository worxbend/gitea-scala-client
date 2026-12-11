package io.worxbend.gitea4s.model.contract

import zio.json.*

/** SubmitPullReviewOptions are options to submit a pending pull request review
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.SubmitPullReviewOptions`.
  *
  * @param event Allowed values: `APPROVED`, `PENDING`, `COMMENT`, `REQUEST_CHANGES`, `REQUEST_REVIEW`.
  */
final case class SubmitPullReviewOptions(
    body: Option[String] = None,
    event: Option[String] = None
)

object SubmitPullReviewOptions:
  given JsonCodec[SubmitPullReviewOptions] = DeriveJsonCodec.gen[SubmitPullReviewOptions]
