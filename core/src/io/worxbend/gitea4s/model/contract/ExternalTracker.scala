package io.worxbend.gitea4s.model.contract

import zio.json.*

/** ExternalTracker represents settings for external tracker
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.ExternalTracker`.
  *
  * @param externalTrackerFormat External Issue Tracker URL Format. Use the placeholders {user}, {repo} and {index} for
  *   the username, repository name and issue index.
  * @param externalTrackerRegexpPattern External Issue Tracker issue regular expression
  * @param externalTrackerStyle External Issue Tracker Number Format, either `numeric`, `alphanumeric`, or `regexp`
  * @param externalTrackerUrl URL of external issue tracker.
  */
final case class ExternalTracker(
    @jsonField("external_tracker_format") externalTrackerFormat: Option[String] = None,
    @jsonField("external_tracker_regexp_pattern") externalTrackerRegexpPattern: Option[String] = None,
    @jsonField("external_tracker_style") externalTrackerStyle: Option[String] = None,
    @jsonField("external_tracker_url") externalTrackerUrl: Option[String] = None
)

object ExternalTracker:
  given JsonCodec[ExternalTracker] = DeriveJsonCodec.gen[ExternalTracker]
