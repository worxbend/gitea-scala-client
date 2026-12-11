package io.worxbend.gitea4s.model.contract

import zio.json.*

/** EditTagProtectionOption options for editing a tag protection
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.EditTagProtectionOption`.
  *
  * @param namePattern The pattern to match tag names for protection
  * @param whitelistTeams List of team names allowed to create/delete protected tags
  * @param whitelistUsernames List of usernames allowed to create/delete protected tags
  */
final case class EditTagProtectionOption(
    @jsonField("name_pattern") namePattern: Option[String] = None,
    @jsonField("whitelist_teams") whitelistTeams: Option[List[String]] = None,
    @jsonField("whitelist_usernames") whitelistUsernames: Option[List[String]] = None
)

object EditTagProtectionOption:
  given JsonCodec[EditTagProtectionOption] = DeriveJsonCodec.gen[EditTagProtectionOption]
