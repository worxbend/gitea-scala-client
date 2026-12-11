package io.worxbend.gitea4s.model.contract

import zio.json.*

/** EditIssueCommentOption options for editing a comment */
final case class EditIssueCommentOption(
    body: String
)

object EditIssueCommentOption:
  given JsonCodec[EditIssueCommentOption] = DeriveJsonCodec.gen[EditIssueCommentOption]
