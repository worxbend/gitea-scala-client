package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Hand-written counterpart: `io.worxbend.gitea4s.model.Reference`.
  *
  * @param ref The name of the Git reference (e.g., refs/heads/main)
  * @param url The URL to access this Git reference
  */
final case class Reference(
    `object`: Option[GitObject] = None,
    ref: Option[String] = None,
    url: Option[String] = None
)

object Reference:
  given JsonCodec[Reference] = DeriveJsonCodec.gen[Reference]
