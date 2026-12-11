package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** PayloadCommit represents a commit
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.PayloadCommit`.
  *
  * @param added List of files added in this commit
  * @param id sha1 hash of the commit
  * @param message The commit message
  * @param modified List of files modified in this commit
  * @param removed List of files removed in this commit
  * @param url The URL to view this commit
  */
final case class PayloadCommit(
    added: Option[List[String]] = None,
    author: Option[PayloadUser] = None,
    committer: Option[PayloadUser] = None,
    id: Option[String] = None,
    message: Option[String] = None,
    modified: Option[List[String]] = None,
    removed: Option[List[String]] = None,
    timestamp: Option[Instant] = None,
    url: Option[String] = None,
    verification: Option[PayloadCommitVerification] = None
)

object PayloadCommit:
  given JsonCodec[PayloadCommit] = DeriveJsonCodec.gen[PayloadCommit]
