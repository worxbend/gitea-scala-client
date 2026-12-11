package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Organization represents an organization
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.Organization`.
  *
  * @param avatarUrl The URL of the organization's avatar
  * @param description The description of the organization
  * @param email The email address of the organization
  * @param fullName The full display name of the organization
  * @param id The unique identifier of the organization
  * @param location The location of the organization
  * @param name The name of the organization
  * @param repoAdminChangeTeamAccess Whether repository administrators can change team access
  * @param username username of the organization deprecated
  * @param visibility The visibility level of the organization (public, limited, private) public UserVisibilityPublic
  *   limited UserVisibilityLimited private UserVisibilityPrivate. Allowed values: `public`, `limited`, `private`.
  * @param website The website URL of the organization
  */
final case class Organization(
    @jsonField("avatar_url") avatarUrl: Option[String] = None,
    description: Option[String] = None,
    email: Option[String] = None,
    @jsonField("full_name") fullName: Option[String] = None,
    id: Option[Long] = None,
    location: Option[String] = None,
    name: Option[String] = None,
    @jsonField("repo_admin_change_team_access") repoAdminChangeTeamAccess: Option[Boolean] = None,
    username: Option[String] = None,
    visibility: Option[String] = None,
    website: Option[String] = None
)

object Organization:
  given JsonCodec[Organization] = DeriveJsonCodec.gen[Organization]
