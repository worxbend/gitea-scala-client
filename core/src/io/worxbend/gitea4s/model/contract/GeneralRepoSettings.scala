package io.worxbend.gitea4s.model.contract

import zio.json.*

/** GeneralRepoSettings contains global repository settings exposed by API
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.GeneralRepoSettings`.
  *
  * @param httpGitDisabled HTTPGitDisabled indicates if HTTP Git operations are disabled
  * @param lfsDisabled LFSDisabled indicates if Git LFS support is disabled
  * @param migrationsDisabled MigrationsDisabled indicates if repository migrations are disabled
  * @param mirrorsDisabled MirrorsDisabled indicates if repository mirroring is disabled
  * @param starsDisabled StarsDisabled indicates if repository starring is disabled
  * @param timeTrackingDisabled TimeTrackingDisabled indicates if time tracking is disabled
  */
final case class GeneralRepoSettings(
    @jsonField("http_git_disabled") httpGitDisabled: Option[Boolean] = None,
    @jsonField("lfs_disabled") lfsDisabled: Option[Boolean] = None,
    @jsonField("migrations_disabled") migrationsDisabled: Option[Boolean] = None,
    @jsonField("mirrors_disabled") mirrorsDisabled: Option[Boolean] = None,
    @jsonField("stars_disabled") starsDisabled: Option[Boolean] = None,
    @jsonField("time_tracking_disabled") timeTrackingDisabled: Option[Boolean] = None
)

object GeneralRepoSettings:
  given JsonCodec[GeneralRepoSettings] = DeriveJsonCodec.gen[GeneralRepoSettings]
