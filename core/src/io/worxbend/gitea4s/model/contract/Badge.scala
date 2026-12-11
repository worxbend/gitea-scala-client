package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Badge represents a user badge */
final case class Badge(
    description: Option[String] = None,
    id: Option[Long] = None,
    @jsonField("image_url") imageUrl: Option[String] = None,
    slug: Option[String] = None
)

object Badge:
  given JsonCodec[Badge] = DeriveJsonCodec.gen[Badge]
