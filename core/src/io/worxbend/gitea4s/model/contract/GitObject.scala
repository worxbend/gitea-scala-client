package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Hand-written counterpart: `io.worxbend.gitea4s.model.GitObject`.
  *
  * @param sha The SHA hash of the Git object
  * @param type The type of the Git object (e.g., commit, tag, tree, blob)
  * @param url The URL to access this Git object
  */
final case class GitObject(
    @jsonField("sha") sha: Option[String] = None,
    @jsonField("type") `type`: Option[String] = None,
    @jsonField("url") url: Option[String] = None
)

object GitObject:
  given JsonCodec[GitObject] = DeriveJsonCodec.gen[GitObject]
