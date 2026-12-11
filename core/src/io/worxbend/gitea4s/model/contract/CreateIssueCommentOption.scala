package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateIssueCommentOption options for creating a comment on an issue
  *
  * Required on the wire: `body`. Construct with named arguments; optional fields default to `None` and are omitted from
  * the JSON.
  */
final case class CreateIssueCommentOption(
    body: String
)

object CreateIssueCommentOption:
  given JsonCodec[CreateIssueCommentOption] = DeriveJsonCodec.gen[CreateIssueCommentOption]
