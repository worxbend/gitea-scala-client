package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Hand-written counterpart: `io.worxbend.gitea4s.model.RepoCommit`.
  *
  * @param message Message is the commit message
  * @param url URL is the API URL for the commit
  */
final case class RepoCommit(
    @jsonField("author") author: Option[CommitUser] = None,
    @jsonField("committer") committer: Option[CommitUser] = None,
    @jsonField("message") message: Option[String] = None,
    @jsonField("tree") tree: Option[CommitMeta] = None,
    @jsonField("url") url: Option[String] = None,
    @jsonField("verification") verification: Option[PayloadCommitVerification] = None
)

object RepoCommit:
  given JsonCodec[RepoCommit] = DeriveJsonCodec.gen[RepoCommit]
