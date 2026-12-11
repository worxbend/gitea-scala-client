package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateVariableOption the option when creating variable
  *
  * @param description Description of the variable to create
  * @param value Value of the variable to create
  */
final case class CreateVariableOption(
    @jsonField("description") description: Option[String] = None,
    @jsonField("value") value: String
)

object CreateVariableOption:
  given JsonCodec[CreateVariableOption] = DeriveJsonCodec.gen[CreateVariableOption]
