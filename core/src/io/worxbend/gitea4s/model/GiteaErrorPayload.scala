package io.worxbend.gitea4s.model

import zio.json.*

final case class GiteaErrorPayload(
    message: Option[String] = None,
    url: Option[String] = None
)

object GiteaErrorPayload:
  given JsonCodec[GiteaErrorPayload] = DeriveJsonCodec.gen[GiteaErrorPayload]
