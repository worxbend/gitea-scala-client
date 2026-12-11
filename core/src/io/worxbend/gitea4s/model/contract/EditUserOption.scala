package io.worxbend.gitea4s.model.contract

import zio.json.*

/** EditUserOption edit user options
  *
  * Required on the wire: `sourceId`. Construct with named arguments; optional fields default to `None` and are omitted
  * from the JSON.
  *
  * @param active Whether the user account is active
  * @param admin Whether the user has administrator privileges
  * @param allowCreateOrganization Whether the user can create organizations
  * @param allowGitHook Whether the user can use Git hooks
  * @param allowImportLocal Whether the user can import local repositories
  * @param description The user's personal description or bio
  * @param fullName The full display name of the user
  * @param location The user's location or address
  * @param loginName identifier of the user, provided by the external authenticator (if configured)
  * @param maxRepoCreation Maximum number of repositories the user can create
  * @param mustChangePassword Whether the user must change password on next login
  * @param password The plain text password for the user
  * @param prohibitLogin Whether the user is prohibited from logging in
  * @param restricted Whether the user has restricted access privileges
  * @param visibility User visibility level: public, limited, or private public UserVisibilityPublic limited
  *   UserVisibilityLimited private UserVisibilityPrivate. Allowed values: `public`, `limited`, `private`.
  * @param website The user's personal website URL
  */
final case class EditUserOption(
    active: Option[Boolean] = None,
    admin: Option[Boolean] = None,
    @jsonField("allow_create_organization") allowCreateOrganization: Option[Boolean] = None,
    @jsonField("allow_git_hook") allowGitHook: Option[Boolean] = None,
    @jsonField("allow_import_local") allowImportLocal: Option[Boolean] = None,
    description: Option[String] = None,
    email: Option[String] = None,
    @jsonField("full_name") fullName: Option[String] = None,
    location: Option[String] = None,
    @jsonField("login_name") loginName: Option[String] = None,
    @jsonField("max_repo_creation") maxRepoCreation: Option[Long] = None,
    @jsonField("must_change_password") mustChangePassword: Option[Boolean] = None,
    password: Option[String] = None,
    @jsonField("prohibit_login") prohibitLogin: Option[Boolean] = None,
    restricted: Option[Boolean] = None,
    @jsonField("source_id") sourceId: Long,
    visibility: Option[String] = None,
    website: Option[String] = None
):
  override def toString: String = "EditUserOption(<redacted>)"

object EditUserOption:
  given JsonCodec[EditUserOption] = DeriveJsonCodec.gen[EditUserOption]
