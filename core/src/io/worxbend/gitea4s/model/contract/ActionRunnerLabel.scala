package io.worxbend.gitea4s.model.contract

import zio.json.*

/** ActionRunnerLabel represents a Runner Label */
final case class ActionRunnerLabel(
    id: Option[Long] = None,
    name: Option[String] = None,
    `type`: Option[String] = None
)

object ActionRunnerLabel:
  given JsonCodec[ActionRunnerLabel] = DeriveJsonCodec.gen[ActionRunnerLabel]
