package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateOrUpdateSecretOption options when creating or updating secret
  *
  * Required on the wire: `data`. Construct with named arguments; optional fields default to `None` and are omitted from
  * the JSON.
  *
  * @param data Data of the secret to update
  * @param description Description of the secret to update
  */
final case class CreateOrUpdateSecretOption(
    data: String,
    description: Option[String] = None
):
  override def toString: String = "CreateOrUpdateSecretOption(<redacted>)"

object CreateOrUpdateSecretOption:
  given JsonCodec[CreateOrUpdateSecretOption] = DeriveJsonCodec.gen[CreateOrUpdateSecretOption]
