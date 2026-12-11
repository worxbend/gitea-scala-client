package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** The `AccessToken` contract definition.
  *
  * @param createdAt The timestamp when the token was created
  * @param id The unique identifier of the access token
  * @param lastUsedAt The timestamp when the token was last used
  * @param name The name of the access token
  * @param scopes The scopes granted to this access token
  * @param sha1 The SHA1 hash of the access token
  * @param tokenLastEight The last eight characters of the token
  */
final case class AccessToken(
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("last_used_at") lastUsedAt: Option[Instant] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("scopes") scopes: Option[List[String]] = None,
    @jsonField("sha1") sha1: Option[String] = None,
    @jsonField("token_last_eight") tokenLastEight: Option[String] = None
):
  override def toString: String = "AccessToken(<redacted>)"

object AccessToken:
  given JsonCodec[AccessToken] = DeriveJsonCodec.gen[AccessToken]
