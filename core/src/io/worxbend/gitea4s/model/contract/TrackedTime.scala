package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** TrackedTime worked time for an issue / pr
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.TrackedTime`.
  *
  * @param id ID is the unique identifier for the tracked time entry
  * @param issueId deprecated (only for backwards compatibility)
  * @param time Time in seconds
  * @param userId deprecated (only for backwards compatibility)
  * @param userName username of the user
  */
final case class TrackedTime(
    @jsonField("created") created: Option[Instant] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("issue") issue: Option[Issue] = None,
    @jsonField("issue_id") issueId: Option[Long] = None,
    @jsonField("time") time: Option[Long] = None,
    @jsonField("user_id") userId: Option[Long] = None,
    @jsonField("user_name") userName: Option[String] = None
)

object TrackedTime:
  given JsonCodec[TrackedTime] = DeriveJsonCodec.gen[TrackedTime]
