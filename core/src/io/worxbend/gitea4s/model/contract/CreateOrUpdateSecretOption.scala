package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateOrUpdateSecretOption options when creating or updating secret
  *
  * @param data Data of the secret to update
  * @param description Description of the secret to update
  */
final case class CreateOrUpdateSecretOption(
    @jsonField("data") data: String,
    @jsonField("description") description: Option[String] = None
):
  override def toString: String = "CreateOrUpdateSecretOption(<redacted>)"

object CreateOrUpdateSecretOption:
  given JsonCodec[CreateOrUpdateSecretOption] = DeriveJsonCodec.gen[CreateOrUpdateSecretOption]
