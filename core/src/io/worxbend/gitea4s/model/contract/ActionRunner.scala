package io.worxbend.gitea4s.model.contract

import zio.json.*

/** ActionRunner represents a Runner */
final case class ActionRunner(
    busy: Option[Boolean] = None,
    disabled: Option[Boolean] = None,
    ephemeral: Option[Boolean] = None,
    id: Option[Long] = None,
    labels: Option[List[ActionRunnerLabel]] = None,
    name: Option[String] = None,
    status: Option[String] = None
)

object ActionRunner:
  given JsonCodec[ActionRunner] = DeriveJsonCodec.gen[ActionRunner]
