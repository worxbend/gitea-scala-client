package io.worxbend.gitea4s.model.contract

import zio.json.*

/** FileResponse contains information about a repo's file */
final case class FileResponse(
    commit: Option[FileCommitResponse] = None,
    content: Option[ContentsResponse] = None,
    verification: Option[PayloadCommitVerification] = None
)

object FileResponse:
  given JsonCodec[FileResponse] = DeriveJsonCodec.gen[FileResponse]
