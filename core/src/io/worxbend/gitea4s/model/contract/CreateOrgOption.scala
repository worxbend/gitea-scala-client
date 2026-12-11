package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateOrgOption options for creating an organization
  *
  * Required on the wire: `username`. Construct with named arguments; optional fields default to `None` and are omitted
  * from the JSON.
  *
  * @param description The description of the organization
  * @param email The email address of the organization
  * @param fullName The full display name of the organization
  * @param location The location of the organization
  * @param repoAdminChangeTeamAccess Whether repository administrators can change team access
  * @param username username of the organization
  * @param visibility possible values are `public` (default), `limited` or `private` public UserVisibilityPublic limited
  *   UserVisibilityLimited private UserVisibilityPrivate. Allowed values: `public`, `limited`, `private`.
  * @param website The website URL of the organization
  */
final case class CreateOrgOption(
    description: Option[String] = None,
    email: Option[String] = None,
    @jsonField("full_name") fullName: Option[String] = None,
    location: Option[String] = None,
    @jsonField("repo_admin_change_team_access") repoAdminChangeTeamAccess: Option[Boolean] = None,
    username: String,
    visibility: Option[String] = None,
    website: Option[String] = None
)

object CreateOrgOption:
  given JsonCodec[CreateOrgOption] = DeriveJsonCodec.gen[CreateOrgOption]
