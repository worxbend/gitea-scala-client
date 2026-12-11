package io.worxbend.gitea4s.model.contract

import zio.json.*

/** IssueMeta basic issue information
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.IssueMeta`.
  *
  * @param owner owner of the issue's repo
  */
final case class IssueMeta(
    index: Option[Long] = None,
    owner: Option[String] = None,
    repo: Option[String] = None
)

object IssueMeta:
  given JsonCodec[IssueMeta] = DeriveJsonCodec.gen[IssueMeta]
