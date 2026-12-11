package io.worxbend.gitea4s.model.contract

import zio.json.*

/** FilesResponse contains information about multiple files from a repo
  *
  * @param files Files contains the list of file contents and metadata
  */
final case class FilesResponse(
    commit: Option[FileCommitResponse] = None,
    files: Option[List[ContentsResponse]] = None,
    verification: Option[PayloadCommitVerification] = None
)

object FilesResponse:
  given JsonCodec[FilesResponse] = DeriveJsonCodec.gen[FilesResponse]
