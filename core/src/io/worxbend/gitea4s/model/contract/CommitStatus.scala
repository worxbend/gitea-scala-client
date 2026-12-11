package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** CommitStatus holds a single status of a single Commit
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.CommitStatus`.
  *
  * @param context Context is the unique context identifier for the status
  * @param description Description provides a brief description of the status
  * @param id ID is the unique identifier for the commit status
  * @param status State represents the status state (pending, success, error, failure) pending CommitStatusPending is
  *   for when the CommitStatus is Pending success CommitStatusSuccess is for when the CommitStatus is Success error
  *   CommitStatusError is for when the CommitStatus is Error failure CommitStatusFailure is for when the CommitStatus
  *   is Failure warning CommitStatusWarning is for when the CommitStatus is Warning skipped CommitStatusSkipped is for
  *   when CommitStatus is Skipped
  * @param targetUrl TargetURL is the URL to link to for more details
  * @param url URL is the API URL for this status
  */
final case class CommitStatus(
    @jsonField("context") context: Option[String] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("creator") creator: Option[User] = None,
    @jsonField("description") description: Option[String] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("status") status: Option[String] = None,
    @jsonField("target_url") targetUrl: Option[String] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    @jsonField("url") url: Option[String] = None
)

object CommitStatus:
  given JsonCodec[CommitStatus] = DeriveJsonCodec.gen[CommitStatus]
