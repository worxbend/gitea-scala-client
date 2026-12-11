package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Hand-written counterpart: `io.worxbend.gitea4s.model.UserMeta`.
  *
  * @param id The unique identifier of the user
  * @param login The username of the user
  */
final case class UserMeta(
    id: Option[Long] = None,
    login: Option[String] = None
)

object UserMeta:
  given JsonCodec[UserMeta] = DeriveJsonCodec.gen[UserMeta]
