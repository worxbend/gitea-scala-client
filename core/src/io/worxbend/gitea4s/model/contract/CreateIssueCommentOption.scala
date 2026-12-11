package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateIssueCommentOption options for creating a comment on an issue */
final case class CreateIssueCommentOption(
    body: String
)

object CreateIssueCommentOption:
  given JsonCodec[CreateIssueCommentOption] = DeriveJsonCodec.gen[CreateIssueCommentOption]
