package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** The `FileCommitResponse` contract definition.
  *
  * @param htmlUrl HTMLURL is the web URL for viewing this commit
  * @param message Message is the commit message
  * @param parents Parents contains parent commit metadata
  * @param sha SHA is the commit SHA hash
  * @param url URL is the API URL for the commit
  */
final case class FileCommitResponse(
    @jsonField("author") author: Option[CommitUser] = None,
    @jsonField("committer") committer: Option[CommitUser] = None,
    @jsonField("created") created: Option[Instant] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("message") message: Option[String] = None,
    @jsonField("parents") parents: Option[List[CommitMeta]] = None,
    @jsonField("sha") sha: Option[String] = None,
    @jsonField("tree") tree: Option[CommitMeta] = None,
    @jsonField("url") url: Option[String] = None
)

object FileCommitResponse:
  given JsonCodec[FileCommitResponse] = DeriveJsonCodec.gen[FileCommitResponse]
