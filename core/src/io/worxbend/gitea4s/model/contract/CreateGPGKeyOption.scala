package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateGPGKeyOption options create user GPG key
  *
  * @param armoredPublicKey An armored GPG key to add
  * @param armoredSignature An optional armored signature for the GPG key
  */
final case class CreateGPGKeyOption(
    @jsonField("armored_public_key") armoredPublicKey: String,
    @jsonField("armored_signature") armoredSignature: Option[String] = None
)

object CreateGPGKeyOption:
  given JsonCodec[CreateGPGKeyOption] = DeriveJsonCodec.gen[CreateGPGKeyOption]
