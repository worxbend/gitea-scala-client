package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** Hand-written counterpart: `io.worxbend.gitea4s.model.Commit`.
  *
  * @param files Files contains information about files affected by the commit
  * @param htmlUrl HTMLURL is the web URL for viewing the commit
  * @param parents Parents contains the parent commit information
  * @param sha SHA is the commit SHA hash
  * @param url URL is the API URL for the commit
  */
final case class Commit(
    author: Option[User] = None,
    commit: Option[RepoCommit] = None,
    committer: Option[User] = None,
    created: Option[Instant] = None,
    files: Option[List[CommitAffectedFiles]] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    parents: Option[List[CommitMeta]] = None,
    sha: Option[String] = None,
    stats: Option[CommitStats] = None,
    url: Option[String] = None
)

object Commit:
  given JsonCodec[Commit] = DeriveJsonCodec.gen[Commit]
