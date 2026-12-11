package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateActionWorkflowDispatch represents the payload for triggering a workflow dispatch event */
final case class CreateActionWorkflowDispatch(
    @jsonField("inputs") inputs: Option[Map[String, String]] = None,
    @jsonField("ref") ref: String
)

object CreateActionWorkflowDispatch:
  given JsonCodec[CreateActionWorkflowDispatch] = DeriveJsonCodec.gen[CreateActionWorkflowDispatch]
