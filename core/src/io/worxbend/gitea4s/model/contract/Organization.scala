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
  *   limited UserVisibilityLimited private UserVisibilityPrivate
  * @param website The website URL of the organization
  */
final case class Organization(
    @jsonField("avatar_url") avatarUrl: Option[String] = None,
    @jsonField("description") description: Option[String] = None,
    @jsonField("email") email: Option[String] = None,
    @jsonField("full_name") fullName: Option[String] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("location") location: Option[String] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("repo_admin_change_team_access") repoAdminChangeTeamAccess: Option[Boolean] = None,
    @jsonField("username") username: Option[String] = None,
    @jsonField("visibility") visibility: Option[String] = None,
    @jsonField("website") website: Option[String] = None
)

object Organization:
  given JsonCodec[Organization] = DeriveJsonCodec.gen[Organization]
