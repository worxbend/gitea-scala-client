package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** TagProtection represents a tag protection
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.TagProtection`.
  *
  * @param id The unique identifier of the tag protection
  * @param namePattern The pattern to match tag names for protection
  * @param whitelistTeams List of team names allowed to create/delete protected tags
  * @param whitelistUsernames List of usernames allowed to create/delete protected tags
  */
final case class TagProtection(
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("name_pattern") namePattern: Option[String] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    @jsonField("whitelist_teams") whitelistTeams: Option[List[String]] = None,
    @jsonField("whitelist_usernames") whitelistUsernames: Option[List[String]] = None
)

object TagProtection:
  given JsonCodec[TagProtection] = DeriveJsonCodec.gen[TagProtection]
