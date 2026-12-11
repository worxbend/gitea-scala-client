package io.worxbend.gitea4s.model.contract

import zio.json.*

/** `CreatePushMirrorOption` carries credentials, so its `toString` hides all values.
  *
  * @param interval The sync interval for automatic updates
  * @param remoteAddress The remote repository URL to push to
  * @param remotePassword The password for authentication with the remote repository
  * @param remoteUsername The username for authentication with the remote repository
  * @param syncOnCommit Whether to sync on every commit
  */
final case class CreatePushMirrorOption(
    interval: Option[String] = None,
    @jsonField("remote_address") remoteAddress: Option[String] = None,
    @jsonField("remote_password") remotePassword: Option[String] = None,
    @jsonField("remote_username") remoteUsername: Option[String] = None,
    @jsonField("sync_on_commit") syncOnCommit: Option[Boolean] = None
):
  override def toString: String = "CreatePushMirrorOption(<redacted>)"

object CreatePushMirrorOption:
  given JsonCodec[CreatePushMirrorOption] = DeriveJsonCodec.gen[CreatePushMirrorOption]
