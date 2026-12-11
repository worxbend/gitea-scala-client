package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Hand-written counterpart: `io.worxbend.gitea4s.model.Reference`.
  *
  * @param ref The name of the Git reference (e.g., refs/heads/main)
  * @param url The URL to access this Git reference
  */
final case class Reference(
    @jsonField("object") `object`: Option[GitObject] = None,
    @jsonField("ref") ref: Option[String] = None,
    @jsonField("url") url: Option[String] = None
)

object Reference:
  given JsonCodec[Reference] = DeriveJsonCodec.gen[Reference]
