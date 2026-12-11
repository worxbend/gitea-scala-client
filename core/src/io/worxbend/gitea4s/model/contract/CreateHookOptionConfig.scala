package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateHookOptionConfig has all config options in it required are "content_type" and "url" Required */
final case class CreateHookOptionConfig(value: Map[String, String]):
  override def toString: String = "CreateHookOptionConfig(<redacted>)"

object CreateHookOptionConfig:
  given JsonCodec[CreateHookOptionConfig] = JsonCodec(
    summon[JsonEncoder[Map[String, String]]].contramap(_.value),
    summon[JsonDecoder[Map[String, String]]].map(CreateHookOptionConfig.apply)
  )
