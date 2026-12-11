package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateStatusOption holds the information needed to create a new CommitStatus for a Commit
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.CreateStatusOption`.
  *
  * @param context Context is the unique context identifier for the status
  * @param description Description provides a brief description of the status
  * @param state State represents the status state to set (pending, success, error, failure) pending CommitStatusPending
  *   is for when the CommitStatus is Pending success CommitStatusSuccess is for when the CommitStatus is Success error
  *   CommitStatusError is for when the CommitStatus is Error failure CommitStatusFailure is for when the CommitStatus
  *   is Failure warning CommitStatusWarning is for when the CommitStatus is Warning skipped CommitStatusSkipped is for
  *   when CommitStatus is Skipped. Allowed values: `pending`, `success`, `error`, `failure`, `warning`, `skipped`.
  * @param targetUrl TargetURL is the URL to link to for more details
  */
final case class CreateStatusOption(
    context: Option[String] = None,
    description: Option[String] = None,
    state: Option[String] = None,
    @jsonField("target_url") targetUrl: Option[String] = None
)

object CreateStatusOption:
  given JsonCodec[CreateStatusOption] = DeriveJsonCodec.gen[CreateStatusOption]
