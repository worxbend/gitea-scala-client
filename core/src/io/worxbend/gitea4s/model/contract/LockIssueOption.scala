package io.worxbend.gitea4s.model.contract

import zio.json.*

/** LockIssueOption options to lock an issue
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.LockIssueOption`.
  */
final case class LockIssueOption(
    @jsonField("lock_reason") lockReason: Option[String] = None
)

object LockIssueOption:
  given JsonCodec[LockIssueOption] = DeriveJsonCodec.gen[LockIssueOption]
