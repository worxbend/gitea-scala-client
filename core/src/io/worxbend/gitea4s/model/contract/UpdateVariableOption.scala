package io.worxbend.gitea4s.model.contract

import zio.json.*

/** UpdateVariableOption the option when updating variable
  *
  * Required on the wire: `value`. Construct with named arguments; optional fields default to `None` and are omitted
  * from the JSON.
  *
  * @param description Description of the variable to update
  * @param name New name for the variable. If the field is empty, the variable name won't be updated.
  * @param value Value of the variable to update
  */
final case class UpdateVariableOption(
    description: Option[String] = None,
    name: Option[String] = None,
    value: String
)

object UpdateVariableOption:
  given JsonCodec[UpdateVariableOption] = DeriveJsonCodec.gen[UpdateVariableOption]
