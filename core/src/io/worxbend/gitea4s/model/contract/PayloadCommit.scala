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
    @jsonField("added") added: Option[List[String]] = None,
    @jsonField("author") author: Option[PayloadUser] = None,
    @jsonField("committer") committer: Option[PayloadUser] = None,
    @jsonField("id") id: Option[String] = None,
    @jsonField("message") message: Option[String] = None,
    @jsonField("modified") modified: Option[List[String]] = None,
    @jsonField("removed") removed: Option[List[String]] = None,
    @jsonField("timestamp") timestamp: Option[Instant] = None,
    @jsonField("url") url: Option[String] = None,
    @jsonField("verification") verification: Option[PayloadCommitVerification] = None
)

object PayloadCommit:
  given JsonCodec[PayloadCommit] = DeriveJsonCodec.gen[PayloadCommit]
