package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** GPGKey a user GPG key to sign commit and tag in repository
  *
  * @param canCertify Whether the key can be used for certification
  * @param canEncryptComms Whether the key can be used for encrypting communications
  * @param canEncryptStorage Whether the key can be used for encrypting storage
  * @param canSign Whether the key can be used for signing
  * @param emails List of email addresses associated with this GPG key
  * @param id The unique identifier of the GPG key
  * @param keyId The key ID of the GPG key
  * @param primaryKeyId The primary key ID of the GPG key
  * @param publicKey The public key content in armored format
  * @param subkeys List of subkeys of this GPG key
  * @param verified Whether the GPG key has been verified
  */
final case class GPGKey(
    @jsonField("can_certify") canCertify: Option[Boolean] = None,
    @jsonField("can_encrypt_comms") canEncryptComms: Option[Boolean] = None,
    @jsonField("can_encrypt_storage") canEncryptStorage: Option[Boolean] = None,
    @jsonField("can_sign") canSign: Option[Boolean] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("emails") emails: Option[List[GPGKeyEmail]] = None,
    @jsonField("expires_at") expiresAt: Option[Instant] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("key_id") keyId: Option[String] = None,
    @jsonField("primary_key_id") primaryKeyId: Option[String] = None,
    @jsonField("public_key") publicKey: Option[String] = None,
    @jsonField("subkeys") subkeys: Option[List[GPGKey]] = None,
    @jsonField("verified") verified: Option[Boolean] = None
)

object GPGKey:
  given JsonCodec[GPGKey] = DeriveJsonCodec.gen[GPGKey]
