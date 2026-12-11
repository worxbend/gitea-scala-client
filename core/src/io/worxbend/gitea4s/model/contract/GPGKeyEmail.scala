package io.worxbend.gitea4s.model.contract

import zio.json.*

/** GPGKeyEmail an email attached to a GPGKey
  *
  * @param email The email address associated with the GPG key
  * @param verified Whether the email address has been verified
  */
final case class GPGKeyEmail(
    @jsonField("email") email: Option[String] = None,
    @jsonField("verified") verified: Option[Boolean] = None
)

object GPGKeyEmail:
  given JsonCodec[GPGKeyEmail] = DeriveJsonCodec.gen[GPGKeyEmail]
