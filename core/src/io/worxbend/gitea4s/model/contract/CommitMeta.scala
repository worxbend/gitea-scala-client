package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** Hand-written counterpart: `io.worxbend.gitea4s.model.CommitMeta`.
  *
  * @param sha SHA is the commit SHA hash
  * @param url URL is the API URL for the commit
  */
final case class CommitMeta(
    created: Option[Instant] = None,
    sha: Option[String] = None,
    url: Option[String] = None
)

object CommitMeta:
  given JsonCodec[CommitMeta] = DeriveJsonCodec.gen[CommitMeta]
