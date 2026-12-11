package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Permission represents a set of permissions
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.Permission`.
  */
final case class Permission(
    admin: Option[Boolean] = None,
    pull: Option[Boolean] = None,
    push: Option[Boolean] = None
)

object Permission:
  given JsonCodec[Permission] = DeriveJsonCodec.gen[Permission]
