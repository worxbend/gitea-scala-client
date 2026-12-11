package io.worxbend.gitea4s.model.contract

import zio.json.*

/** IssueMeta basic issue information
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.IssueMeta`.
  *
  * @param owner owner of the issue's repo
  */
final case class IssueMeta(
    @jsonField("index") index: Option[Long] = None,
    @jsonField("owner") owner: Option[String] = None,
    @jsonField("repo") repo: Option[String] = None
)

object IssueMeta:
  given JsonCodec[IssueMeta] = DeriveJsonCodec.gen[IssueMeta]
