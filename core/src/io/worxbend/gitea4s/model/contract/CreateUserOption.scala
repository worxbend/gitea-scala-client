package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** CreateUserOption create user options
  *
  * @param createdAt For explicitly setting the user creation timestamp. Useful when users are migrated from other
  *   systems. When omitted, the user's creation timestamp will be set to "now".
  * @param fullName The full display name of the user
  * @param loginName identifier of the user, provided by the external authenticator (if configured)
  * @param mustChangePassword Whether the user must change password on first login
  * @param password The plain text password for the user
  * @param restricted Whether the user has restricted access privileges
  * @param sendNotify Whether to send welcome notification email to the user
  * @param sourceId The authentication source ID to associate with the user
  * @param username username of the user
  * @param visibility User visibility level: public, limited, or private public UserVisibilityPublic limited
  *   UserVisibilityLimited private UserVisibilityPrivate
  */
final case class CreateUserOption(
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("email") email: String,
    @jsonField("full_name") fullName: Option[String] = None,
    @jsonField("login_name") loginName: Option[String] = None,
    @jsonField("must_change_password") mustChangePassword: Option[Boolean] = None,
    @jsonField("password") password: Option[String] = None,
    @jsonField("restricted") restricted: Option[Boolean] = None,
    @jsonField("send_notify") sendNotify: Option[Boolean] = None,
    @jsonField("source_id") sourceId: Option[Long] = None,
    @jsonField("username") username: String,
    @jsonField("visibility") visibility: Option[String] = None
):
  override def toString: String = "CreateUserOption(<redacted>)"

object CreateUserOption:
  given JsonCodec[CreateUserOption] = DeriveJsonCodec.gen[CreateUserOption]
