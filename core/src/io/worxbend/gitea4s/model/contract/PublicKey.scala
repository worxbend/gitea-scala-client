package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** PublicKey publickey is a user key to push code to repository
  *
  * @param fingerprint Fingerprint is the key's fingerprint
  * @param id ID is the unique identifier for the public key
  * @param key Key contains the actual SSH public key content
  * @param keyType KeyType indicates the type of the SSH key
  * @param lastUsedAt Updated is the time when the key was last used
  * @param readOnly ReadOnly indicates if the key has read-only access
  * @param title Title is the human-readable name for the key
  * @param url URL is the API URL for this key
  */
final case class PublicKey(
    @jsonField("created_at") createdAt: Option[Instant] = None,
    fingerprint: Option[String] = None,
    id: Option[Long] = None,
    key: Option[String] = None,
    @jsonField("key_type") keyType: Option[String] = None,
    @jsonField("last_used_at") lastUsedAt: Option[Instant] = None,
    @jsonField("read_only") readOnly: Option[Boolean] = None,
    title: Option[String] = None,
    url: Option[String] = None,
    user: Option[User] = None
)

object PublicKey:
  given JsonCodec[PublicKey] = DeriveJsonCodec.gen[PublicKey]
