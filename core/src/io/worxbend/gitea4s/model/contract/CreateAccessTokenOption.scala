package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateAccessTokenOption options when create access token */
final case class CreateAccessTokenOption(
    name: String,
    scopes: Option[List[String]] = None
)

object CreateAccessTokenOption:
  given JsonCodec[CreateAccessTokenOption] = DeriveJsonCodec.gen[CreateAccessTokenOption]
