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
    @jsonField("author") author: Option[User] = None,
    @jsonField("commit") commit: Option[RepoCommit] = None,
    @jsonField("committer") committer: Option[User] = None,
    @jsonField("created") created: Option[Instant] = None,
    @jsonField("files") files: Option[List[CommitAffectedFiles]] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("parents") parents: Option[List[CommitMeta]] = None,
    @jsonField("sha") sha: Option[String] = None,
    @jsonField("stats") stats: Option[CommitStats] = None,
    @jsonField("url") url: Option[String] = None
)

object Commit:
  given JsonCodec[Commit] = DeriveJsonCodec.gen[Commit]
