package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreatePullReviewOptions are options to create a pull request review
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.CreatePullReviewOptions`.
  *
  * @param event Allowed values: `APPROVED`, `PENDING`, `COMMENT`, `REQUEST_CHANGES`, `REQUEST_REVIEW`.
  */
final case class CreatePullReviewOptions(
    body: Option[String] = None,
    comments: Option[List[CreatePullReviewComment]] = None,
    @jsonField("commit_id") commitId: Option[String] = None,
    event: Option[String] = None
)

object CreatePullReviewOptions:
  given JsonCodec[CreatePullReviewOptions] = DeriveJsonCodec.gen[CreatePullReviewOptions]
