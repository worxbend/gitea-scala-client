package io.worxbend.gitea4s.model.contract

import zio.json.*

/** InternalTracker represents settings for internal tracker
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.InternalTracker`.
  *
  * @param allowOnlyContributorsToTrackTime Let only contributors track time (Built-in issue tracker)
  * @param enableIssueDependencies Enable dependencies for issues and pull requests (Built-in issue tracker)
  * @param enableTimeTracker Enable time tracking (Built-in issue tracker)
  */
final case class InternalTracker(
    @jsonField("allow_only_contributors_to_track_time") allowOnlyContributorsToTrackTime: Option[Boolean] = None,
    @jsonField("enable_issue_dependencies") enableIssueDependencies: Option[Boolean] = None,
    @jsonField("enable_time_tracker") enableTimeTracker: Option[Boolean] = None
)

object InternalTracker:
  given JsonCodec[InternalTracker] = DeriveJsonCodec.gen[InternalTracker]
