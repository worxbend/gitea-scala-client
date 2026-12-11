package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreatePullReviewCommentReplyOptions are options to reply to a pull request review comment
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.CreatePullReviewCommentReplyOptions`.
  */
final case class CreatePullReviewCommentReplyOptions(
    @jsonField("body") body: Option[String] = None
)

object CreatePullReviewCommentReplyOptions:
  given JsonCodec[CreatePullReviewCommentReplyOptions] = DeriveJsonCodec.gen[CreatePullReviewCommentReplyOptions]
