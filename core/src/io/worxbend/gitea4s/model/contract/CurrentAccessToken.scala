package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** Hand-written counterpart: `io.worxbend.gitea4s.model.CurrentAccessToken`.
  *
  * @param createdAt The timestamp when the token was created
  * @param id The unique identifier of the access token
  * @param lastUsedAt The timestamp when the token was last used
  * @param name The name of the access token
  * @param scopes The scopes granted to this access token
  */
final case class CurrentAccessToken(
    @jsonField("created_at") createdAt: Option[Instant] = None,
    id: Option[Long] = None,
    @jsonField("last_used_at") lastUsedAt: Option[Instant] = None,
    name: Option[String] = None,
    scopes: Option[List[String]] = None,
    user: Option[UserMeta] = None
)

object CurrentAccessToken:
  given JsonCodec[CurrentAccessToken] = DeriveJsonCodec.gen[CurrentAccessToken]
