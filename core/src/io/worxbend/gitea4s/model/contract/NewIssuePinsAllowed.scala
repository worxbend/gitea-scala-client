package io.worxbend.gitea4s.model.contract

import zio.json.*

/** NewIssuePinsAllowed represents an API response that says if new Issue Pins are allowed
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.NewIssuePinsAllowed`.
  */
final case class NewIssuePinsAllowed(
    @jsonField("issues") issues: Option[Boolean] = None,
    @jsonField("pull_requests") pullRequests: Option[Boolean] = None
)

object NewIssuePinsAllowed:
  given JsonCodec[NewIssuePinsAllowed] = DeriveJsonCodec.gen[NewIssuePinsAllowed]
