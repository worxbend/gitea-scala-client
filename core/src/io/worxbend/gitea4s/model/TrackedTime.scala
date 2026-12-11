package io.worxbend.gitea4s.model

import java.time.Instant

import zio.json.*

/** Tracked time to add to an issue.
  *
  * @param time the duration in seconds; [[AddTimeOption.seconds]] builds one by that name
  */
final case class AddTimeOption(
    time: Long,
    created: Option[Instant] = None,
    @jsonField("user_name") userName: Option[String] = None
):
  def seconds: Long = time

object AddTimeOption:
  def seconds(seconds: Long): AddTimeOption =
    AddTimeOption(time = seconds)

  given JsonCodec[AddTimeOption] = DeriveJsonCodec.gen[AddTimeOption]

final case class TrackedTime(
    created: Option[Instant] = None,
    id: Option[Long] = None,
    issue: Option[Issue] = None,
    @jsonField("issue_id") issueId: Option[Long] = None,
    time: Option[Long] = None,
    @jsonField("user_id") userId: Option[Long] = None,
    @jsonField("user_name") userName: Option[String] = None
):
  def seconds: Option[Long] = time

object TrackedTime:
  given JsonCodec[TrackedTime] = DeriveJsonCodec.gen[TrackedTime]

final case class StopWatch(
    created: Option[Instant] = None,
    duration: Option[String] = None,
    @jsonField("issue_index") issueIndex: Option[Long] = None,
    @jsonField("issue_title") issueTitle: Option[String] = None,
    @jsonField("repo_name") repoName: Option[String] = None,
    @jsonField("repo_owner_name") repoOwnerName: Option[String] = None,
    seconds: Option[Long] = None
)

object StopWatch:
  given JsonCodec[StopWatch] = DeriveJsonCodec.gen[StopWatch]
