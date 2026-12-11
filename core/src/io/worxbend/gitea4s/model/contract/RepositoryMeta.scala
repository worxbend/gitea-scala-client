package io.worxbend.gitea4s.model.contract

import zio.json.*

/** RepositoryMeta basic repository information
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.RepositoryMeta`.
  */
final case class RepositoryMeta(
    @jsonField("full_name") fullName: Option[String] = None,
    id: Option[Long] = None,
    name: Option[String] = None,
    owner: Option[String] = None
)

object RepositoryMeta:
  given JsonCodec[RepositoryMeta] = DeriveJsonCodec.gen[RepositoryMeta]
