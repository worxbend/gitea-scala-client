package io.worxbend.gitea4s.model.contract

import zio.json.*

/** EditUserOption edit user options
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
  *   UserVisibilityLimited private UserVisibilityPrivate
  * @param website The user's personal website URL
  */
final case class EditUserOption(
    @jsonField("active") active: Option[Boolean] = None,
    @jsonField("admin") admin: Option[Boolean] = None,
    @jsonField("allow_create_organization") allowCreateOrganization: Option[Boolean] = None,
    @jsonField("allow_git_hook") allowGitHook: Option[Boolean] = None,
    @jsonField("allow_import_local") allowImportLocal: Option[Boolean] = None,
    @jsonField("description") description: Option[String] = None,
    @jsonField("email") email: Option[String] = None,
    @jsonField("full_name") fullName: Option[String] = None,
    @jsonField("location") location: Option[String] = None,
    @jsonField("login_name") loginName: Option[String] = None,
    @jsonField("max_repo_creation") maxRepoCreation: Option[Long] = None,
    @jsonField("must_change_password") mustChangePassword: Option[Boolean] = None,
    @jsonField("password") password: Option[String] = None,
    @jsonField("prohibit_login") prohibitLogin: Option[Boolean] = None,
    @jsonField("restricted") restricted: Option[Boolean] = None,
    @jsonField("source_id") sourceId: Long,
    @jsonField("visibility") visibility: Option[String] = None,
    @jsonField("website") website: Option[String] = None
):
  override def toString: String = "EditUserOption(<redacted>)"

object EditUserOption:
  given JsonCodec[EditUserOption] = DeriveJsonCodec.gen[EditUserOption]
