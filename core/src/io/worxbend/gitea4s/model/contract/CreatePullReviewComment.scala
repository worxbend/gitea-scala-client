package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreatePullReviewComment represent a review comment for creation api
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.CreatePullReviewComment`.
  *
  * @param newPosition if comment to new file line or 0
  * @param oldPosition if comment to old file line or 0
  * @param path the tree path
  */
final case class CreatePullReviewComment(
    @jsonField("body") body: Option[String] = None,
    @jsonField("new_position") newPosition: Option[Long] = None,
    @jsonField("old_position") oldPosition: Option[Long] = None,
    @jsonField("path") path: Option[String] = None
)

object CreatePullReviewComment:
  given JsonCodec[CreatePullReviewComment] = DeriveJsonCodec.gen[CreatePullReviewComment]
