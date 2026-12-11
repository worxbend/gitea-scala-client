package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** StopWatch represent a running stopwatch
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.StopWatch`.
  *
  * @param duration Duration is a human-readable duration string
  * @param issueIndex IssueIndex is the index number of the associated issue
  * @param issueTitle IssueTitle is the title of the associated issue
  * @param repoName RepoName is the name of the repository
  * @param repoOwnerName RepoOwnerName is the name of the repository owner
  * @param seconds Seconds is the total elapsed time in seconds
  */
final case class StopWatch(
    @jsonField("created") created: Option[Instant] = None,
    @jsonField("duration") duration: Option[String] = None,
    @jsonField("issue_index") issueIndex: Option[Long] = None,
    @jsonField("issue_title") issueTitle: Option[String] = None,
    @jsonField("repo_name") repoName: Option[String] = None,
    @jsonField("repo_owner_name") repoOwnerName: Option[String] = None,
    @jsonField("seconds") seconds: Option[Long] = None
)

object StopWatch:
  given JsonCodec[StopWatch] = DeriveJsonCodec.gen[StopWatch]
