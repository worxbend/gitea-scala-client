package io.worxbend.gitea4s.model.contract

import zio.json.*
import zio.json.ast.Json

/** FileDeleteResponse contains information about a repo's file that was deleted
  *
  * @param content Content is always null for delete operations
  */
final case class FileDeleteResponse(
    @jsonField("commit") commit: Option[FileCommitResponse] = None,
    @jsonField("content") content: Option[Json] = None,
    @jsonField("verification") verification: Option[PayloadCommitVerification] = None
)

object FileDeleteResponse:
  given JsonCodec[FileDeleteResponse] = DeriveJsonCodec.gen[FileDeleteResponse]
