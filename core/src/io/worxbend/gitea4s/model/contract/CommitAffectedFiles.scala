package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CommitAffectedFiles store information about files affected by the commit
  *
  * @param filename Filename is the path of the affected file
  * @param status Status indicates how the file was affected (added, modified, deleted)
  */
final case class CommitAffectedFiles(
    @jsonField("filename") filename: Option[String] = None,
    @jsonField("status") status: Option[String] = None
)

object CommitAffectedFiles:
  given JsonCodec[CommitAffectedFiles] = DeriveJsonCodec.gen[CommitAffectedFiles]
