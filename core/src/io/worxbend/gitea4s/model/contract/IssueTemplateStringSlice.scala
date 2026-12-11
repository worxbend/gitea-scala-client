package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Encodes as the bare JSON array value, not as an object with a `value` field. */
final case class IssueTemplateStringSlice(value: List[String])

object IssueTemplateStringSlice:
  given JsonCodec[IssueTemplateStringSlice] = JsonCodec(
    summon[JsonEncoder[List[String]]].contramap(_.value),
    summon[JsonDecoder[List[String]]].map(IssueTemplateStringSlice.apply)
  )
