package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateTagProtectionOption options for creating a tag protection
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.CreateTagProtectionOption`.
  *
  * @param namePattern The pattern to match tag names for protection
  * @param whitelistTeams List of team names allowed to create/delete protected tags
  * @param whitelistUsernames List of usernames allowed to create/delete protected tags
  */
final case class CreateTagProtectionOption(
    @jsonField("name_pattern") namePattern: Option[String] = None,
    @jsonField("whitelist_teams") whitelistTeams: Option[List[String]] = None,
    @jsonField("whitelist_usernames") whitelistUsernames: Option[List[String]] = None
)

object CreateTagProtectionOption:
  given JsonCodec[CreateTagProtectionOption] = DeriveJsonCodec.gen[CreateTagProtectionOption]
