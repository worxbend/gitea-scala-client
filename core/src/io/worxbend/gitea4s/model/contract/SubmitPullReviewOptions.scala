package io.worxbend.gitea4s.model.contract

import zio.json.*

/** SubmitPullReviewOptions are options to submit a pending pull request review
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.SubmitPullReviewOptions`.
  */
final case class SubmitPullReviewOptions(
    @jsonField("body") body: Option[String] = None,
    @jsonField("event") event: Option[String] = None
)

object SubmitPullReviewOptions:
  given JsonCodec[SubmitPullReviewOptions] = DeriveJsonCodec.gen[SubmitPullReviewOptions]
