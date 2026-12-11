package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Hand-written counterpart: `io.worxbend.gitea4s.model.RepoCommit`.
  *
  * @param message Message is the commit message
  * @param url URL is the API URL for the commit
  */
final case class RepoCommit(
    author: Option[CommitUser] = None,
    committer: Option[CommitUser] = None,
    message: Option[String] = None,
    tree: Option[CommitMeta] = None,
    url: Option[String] = None,
    verification: Option[PayloadCommitVerification] = None
)

object RepoCommit:
  given JsonCodec[RepoCommit] = DeriveJsonCodec.gen[RepoCommit]
