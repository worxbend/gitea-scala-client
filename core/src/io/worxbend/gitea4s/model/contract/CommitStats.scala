package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CommitStats is statistics for a RepoCommit
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.CommitStats`.
  *
  * @param additions Additions is the number of lines added
  * @param deletions Deletions is the number of lines deleted
  * @param total Total is the total number of lines changed
  */
final case class CommitStats(
    additions: Option[Long] = None,
    deletions: Option[Long] = None,
    total: Option[Long] = None
)

object CommitStats:
  given JsonCodec[CommitStats] = DeriveJsonCodec.gen[CommitStats]
