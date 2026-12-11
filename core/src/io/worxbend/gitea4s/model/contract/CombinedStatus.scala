package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CombinedStatus holds the combined state of several statuses for a single commit
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.CombinedStatus`.
  *
  * @param commitUrl CommitURL is the API URL for the commit
  * @param sha SHA is the commit SHA this status applies to
  * @param state State is the overall combined status state pending CommitStatusPending is for when the CommitStatus is
  *   Pending success CommitStatusSuccess is for when the CommitStatus is Success error CommitStatusError is for when
  *   the CommitStatus is Error failure CommitStatusFailure is for when the CommitStatus is Failure warning
  *   CommitStatusWarning is for when the CommitStatus is Warning skipped CommitStatusSkipped is for when CommitStatus
  *   is Skipped
  * @param statuses Statuses contains all individual commit statuses
  * @param totalCount TotalCount is the total number of statuses
  * @param url URL is the API URL for this combined status
  */
final case class CombinedStatus(
    @jsonField("commit_url") commitUrl: Option[String] = None,
    @jsonField("repository") repository: Option[Repository] = None,
    @jsonField("sha") sha: Option[String] = None,
    @jsonField("state") state: Option[String] = None,
    @jsonField("statuses") statuses: Option[List[CommitStatus]] = None,
    @jsonField("total_count") totalCount: Option[Long] = None,
    @jsonField("url") url: Option[String] = None
)

object CombinedStatus:
  given JsonCodec[CombinedStatus] = DeriveJsonCodec.gen[CombinedStatus]
