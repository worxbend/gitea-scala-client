package io.worxbend.gitea4s.model.contract

import zio.json.*

/** EditIssueCommentOption options for editing a comment
  *
  * Required on the wire: `body`. Construct with named arguments; optional fields default to `None` and are omitted from
  * the JSON.
  */
final case class EditIssueCommentOption(
    body: String
)

object EditIssueCommentOption:
  given JsonCodec[EditIssueCommentOption] = DeriveJsonCodec.gen[EditIssueCommentOption]
