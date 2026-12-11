package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Note contains information related to a git note
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.Note`.
  *
  * @param message The content message of the git note
  */
final case class Note(
    commit: Option[Commit] = None,
    message: Option[String] = None
)

object Note:
  given JsonCodec[Note] = DeriveJsonCodec.gen[Note]
