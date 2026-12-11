package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateAccessTokenOption options when create access token
  *
  * Required on the wire: `name`. Construct with named arguments; optional fields default to `None` and are omitted from
  * the JSON.
  */
final case class CreateAccessTokenOption(
    name: String,
    scopes: Option[List[String]] = None
)

object CreateAccessTokenOption:
  given JsonCodec[CreateAccessTokenOption] = DeriveJsonCodec.gen[CreateAccessTokenOption]
