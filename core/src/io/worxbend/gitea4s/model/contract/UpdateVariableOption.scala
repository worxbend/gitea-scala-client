package io.worxbend.gitea4s.model.contract

import zio.json.*

/** UpdateVariableOption the option when updating variable
  *
  * @param description Description of the variable to update
  * @param name New name for the variable. If the field is empty, the variable name won't be updated.
  * @param value Value of the variable to update
  */
final case class UpdateVariableOption(
    @jsonField("description") description: Option[String] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("value") value: String
)

object UpdateVariableOption:
  given JsonCodec[UpdateVariableOption] = DeriveJsonCodec.gen[UpdateVariableOption]
