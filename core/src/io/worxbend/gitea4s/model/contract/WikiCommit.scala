package io.worxbend.gitea4s.model.contract

import zio.json.*

/** WikiCommit page commit/revision
  *
  * @param message The commit message
  * @param sha The commit SHA hash
  */
final case class WikiCommit(
    author: Option[CommitUser] = None,
    commiter: Option[CommitUser] = None,
    message: Option[String] = None,
    sha: Option[String] = None
)

object WikiCommit:
  given JsonCodec[WikiCommit] = DeriveJsonCodec.gen[WikiCommit]
