package io.worxbend.gitea4s.model.contract

import zio.json.*

/** EditOrgOption options for editing an organization
  *
  * @param description The description of the organization
  * @param email The email address of the organization; use empty string to clear
  * @param fullName The full display name of the organization
  * @param location The location of the organization
  * @param repoAdminChangeTeamAccess Whether repository administrators can change team access
  * @param visibility possible values are `public`, `limited` or `private` public UserVisibilityPublic limited
  *   UserVisibilityLimited private UserVisibilityPrivate
  * @param website The website URL of the organization
  */
final case class EditOrgOption(
    @jsonField("description") description: Option[String] = None,
    @jsonField("email") email: Option[String] = None,
    @jsonField("full_name") fullName: Option[String] = None,
    @jsonField("location") location: Option[String] = None,
    @jsonField("repo_admin_change_team_access") repoAdminChangeTeamAccess: Option[Boolean] = None,
    @jsonField("visibility") visibility: Option[String] = None,
    @jsonField("website") website: Option[String] = None
)

object EditOrgOption:
  given JsonCodec[EditOrgOption] = DeriveJsonCodec.gen[EditOrgOption]
