package io.worxbend.gitea4s.model.contract

import zio.json.*
import zio.json.ast.Json

/** FileDeleteResponse contains information about a repo's file that was deleted
  *
  * @param content Content is always null for delete operations
  */
final case class FileDeleteResponse(
    commit: Option[FileCommitResponse] = None,
    content: Option[Json] = None,
    verification: Option[PayloadCommitVerification] = None
)

object FileDeleteResponse:
  given JsonCodec[FileDeleteResponse] = DeriveJsonCodec.gen[FileDeleteResponse]
