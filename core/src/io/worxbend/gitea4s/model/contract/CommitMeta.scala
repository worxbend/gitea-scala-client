package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** Hand-written counterpart: `io.worxbend.gitea4s.model.CommitMeta`.
  *
  * @param sha SHA is the commit SHA hash
  * @param url URL is the API URL for the commit
  */
final case class CommitMeta(
    @jsonField("created") created: Option[Instant] = None,
    @jsonField("sha") sha: Option[String] = None,
    @jsonField("url") url: Option[String] = None
)

object CommitMeta:
  given JsonCodec[CommitMeta] = DeriveJsonCodec.gen[CommitMeta]
