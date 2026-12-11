package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** PushMirror represents information of a push mirror
  *
  * @param interval The sync interval for automatic updates
  * @param lastError The last error message encountered during sync
  * @param remoteAddress The remote repository URL being mirrored to
  * @param remoteName The name of the remote in the git configuration
  * @param repoName The name of the source repository
  * @param syncOnCommit Whether to sync on every commit
  */
final case class PushMirror(
    @jsonField("created") created: Option[Instant] = None,
    @jsonField("interval") interval: Option[String] = None,
    @jsonField("last_error") lastError: Option[String] = None,
    @jsonField("last_update") lastUpdate: Option[Instant] = None,
    @jsonField("remote_address") remoteAddress: Option[String] = None,
    @jsonField("remote_name") remoteName: Option[String] = None,
    @jsonField("repo_name") repoName: Option[String] = None,
    @jsonField("sync_on_commit") syncOnCommit: Option[Boolean] = None
)

object PushMirror:
  given JsonCodec[PushMirror] = DeriveJsonCodec.gen[PushMirror]
