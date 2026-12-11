package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** `FileCommitResponse` appears only nested inside other contract models.
  *
  * @param htmlUrl HTMLURL is the web URL for viewing this commit
  * @param message Message is the commit message
  * @param parents Parents contains parent commit metadata
  * @param sha SHA is the commit SHA hash
  * @param url URL is the API URL for the commit
  */
final case class FileCommitResponse(
    author: Option[CommitUser] = None,
    committer: Option[CommitUser] = None,
    created: Option[Instant] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    message: Option[String] = None,
    parents: Option[List[CommitMeta]] = None,
    sha: Option[String] = None,
    tree: Option[CommitMeta] = None,
    url: Option[String] = None
)

object FileCommitResponse:
  given JsonCodec[FileCommitResponse] = DeriveJsonCodec.gen[FileCommitResponse]
