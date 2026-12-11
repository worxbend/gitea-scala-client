package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** Secret represents a secret
  *
  * @param description the secret's description
  * @param name the secret's name
  */
final case class Secret(
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("description") description: Option[String] = None,
    @jsonField("name") name: Option[String] = None
)

object Secret:
  given JsonCodec[Secret] = DeriveJsonCodec.gen[Secret]
