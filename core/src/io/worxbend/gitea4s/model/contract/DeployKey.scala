package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** DeployKey a deploy key
  *
  * @param fingerprint Fingerprint is the key's fingerprint
  * @param id ID is the unique identifier for the deploy key
  * @param key Key contains the actual SSH key content
  * @param keyId KeyID is the associated public key ID
  * @param readOnly ReadOnly indicates if the key has read-only access
  * @param title Title is the human-readable name for the key
  * @param url URL is the API URL for this deploy key
  */
final case class DeployKey(
    @jsonField("created_at") createdAt: Option[Instant] = None,
    fingerprint: Option[String] = None,
    id: Option[Long] = None,
    key: Option[String] = None,
    @jsonField("key_id") keyId: Option[Long] = None,
    @jsonField("read_only") readOnly: Option[Boolean] = None,
    repository: Option[Repository] = None,
    title: Option[String] = None,
    url: Option[String] = None
)

object DeployKey:
  given JsonCodec[DeployKey] = DeriveJsonCodec.gen[DeployKey]
