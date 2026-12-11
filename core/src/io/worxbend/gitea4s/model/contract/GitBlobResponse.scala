package io.worxbend.gitea4s.model.contract

import zio.json.*

/** GitBlobResponse represents a git blob
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.GitBlobResponse`.
  *
  * @param content The content of the git blob (may be base64 encoded)
  * @param encoding The encoding used for the content (e.g., "base64")
  * @param lfsOid The LFS object ID if this blob is stored in LFS
  * @param lfsSize The size of the LFS object if this blob is stored in LFS
  * @param sha The SHA hash of the git blob
  * @param size The size of the git blob in bytes
  * @param url The URL to access this git blob
  */
final case class GitBlobResponse(
    @jsonField("content") content: Option[String] = None,
    @jsonField("encoding") encoding: Option[String] = None,
    @jsonField("lfs_oid") lfsOid: Option[String] = None,
    @jsonField("lfs_size") lfsSize: Option[Long] = None,
    @jsonField("sha") sha: Option[String] = None,
    @jsonField("size") size: Option[Long] = None,
    @jsonField("url") url: Option[String] = None
)

object GitBlobResponse:
  given JsonCodec[GitBlobResponse] = DeriveJsonCodec.gen[GitBlobResponse]
