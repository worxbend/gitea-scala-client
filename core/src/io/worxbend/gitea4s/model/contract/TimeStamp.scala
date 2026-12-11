package io.worxbend.gitea4s.model.contract

import zio.json.*

/** TimeStamp defines a timestamp
  *
  * Encodes as the bare JSON integer value, not as an object with a `value` field.
  */
final case class TimeStamp(value: Long)

object TimeStamp:
  given JsonCodec[TimeStamp] = JsonCodec(
    summon[JsonEncoder[Long]].contramap(_.value),
    summon[JsonDecoder[Long]].map(TimeStamp.apply)
  )
