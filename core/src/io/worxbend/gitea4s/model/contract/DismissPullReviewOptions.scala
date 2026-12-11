package io.worxbend.gitea4s.model.contract

import zio.json.*

/** DismissPullReviewOptions are options to dismiss a pull request review
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.DismissPullReviewOptions`.
  */
final case class DismissPullReviewOptions(
    @jsonField("message") message: Option[String] = None,
    @jsonField("priors") priors: Option[Boolean] = None
)

object DismissPullReviewOptions:
  given JsonCodec[DismissPullReviewOptions] = DeriveJsonCodec.gen[DismissPullReviewOptions]
