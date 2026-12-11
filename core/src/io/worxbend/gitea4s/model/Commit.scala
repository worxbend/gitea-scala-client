package io.worxbend.gitea4s.model

import java.time.Instant

import zio.json.*

final case class Commit(
    author: Option[User] = None,
    commit: Option[RepoCommit] = None,
    committer: Option[User] = None,
    created: Option[Instant] = None,
    files: Option[List[CommitAffectedFile]] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    parents: Option[List[CommitMeta]] = None,
    sha: Option[String] = None,
    stats: Option[CommitStats] = None,
    url: Option[String] = None
)

object Commit:
  given JsonCodec[Commit] = DeriveJsonCodec.gen[Commit]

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

final case class CommitAffectedFile(
    filename: Option[String] = None,
    status: Option[String] = None
)

object CommitAffectedFile:
  given JsonCodec[CommitAffectedFile] = DeriveJsonCodec.gen[CommitAffectedFile]

final case class CommitStats(
    additions: Option[Long] = None,
    deletions: Option[Long] = None,
    total: Option[Long] = None
)

object CommitStats:
  given JsonCodec[CommitStats] = DeriveJsonCodec.gen[CommitStats]

final case class CommitMeta(
    sha: Option[String] = None,
    created: Option[Instant] = None,
    url: Option[String] = None
)

object CommitMeta:
  given JsonCodec[CommitMeta] = DeriveJsonCodec.gen[CommitMeta]

final case class CommitUser(
    date: Option[String] = None,
    email: Option[String] = None,
    name: Option[String] = None
)

object CommitUser:
  given JsonCodec[CommitUser] = DeriveJsonCodec.gen[CommitUser]

final case class PayloadCommit(
    id: Option[String] = None,
    message: Option[String] = None,
    url: Option[String] = None,
    timestamp: Option[Instant] = None,
    added: Option[List[String]] = None,
    removed: Option[List[String]] = None,
    modified: Option[List[String]] = None,
    author: Option[PayloadUser] = None,
    committer: Option[PayloadUser] = None,
    verification: Option[PayloadCommitVerification] = None
)

object PayloadCommit:
  given JsonCodec[PayloadCommit] = DeriveJsonCodec.gen[PayloadCommit]

final case class PayloadUser(
    name: Option[String] = None,
    email: Option[String] = None,
    username: Option[String] = None
)

object PayloadUser:
  given JsonCodec[PayloadUser] = DeriveJsonCodec.gen[PayloadUser]

final case class PayloadCommitVerification(
    verified: Option[Boolean] = None,
    reason: Option[String] = None,
    signature: Option[String] = None,
    payload: Option[String] = None,
    signer: Option[PayloadUser] = None
)

object PayloadCommitVerification:
  given JsonCodec[PayloadCommitVerification] = DeriveJsonCodec.gen[PayloadCommitVerification]
