package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateActionWorkflowDispatch represents the payload for triggering a workflow dispatch event
  *
  * Required on the wire: `ref`. Construct with named arguments; optional fields default to `None` and are omitted from
  * the JSON.
  */
final case class CreateActionWorkflowDispatch(
    inputs: Option[Map[String, String]] = None,
    ref: String
)

object CreateActionWorkflowDispatch:
  given JsonCodec[CreateActionWorkflowDispatch] = DeriveJsonCodec.gen[CreateActionWorkflowDispatch]
