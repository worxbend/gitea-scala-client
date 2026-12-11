package io.worxbend.gitea4s.model

import zio.json.*

final case class Label(
    id: Option[Long] = None,
    name: Option[String] = None,
    color: Option[String] = None,
    description: Option[String] = None,
    exclusive: Option[Boolean] = None,
    @jsonField("is_archived") isArchived: Option[Boolean] = None,
    url: Option[String] = None
)

object Label:
  given JsonCodec[Label] = DeriveJsonCodec.gen[Label]
