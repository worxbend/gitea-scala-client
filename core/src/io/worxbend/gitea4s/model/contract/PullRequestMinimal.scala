package io.worxbend.gitea4s.model.contract

import zio.json.*

/** PullRequestMinimal is the minimal information about a pull request, as returned in the `pull_requests` field of a
  * workflow run.
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.PullRequestMinimal`.
  */
final case class PullRequestMinimal(
    base: Option[PullRequestMinimalHead] = None,
    head: Option[PullRequestMinimalHead] = None,
    id: Option[Long] = None,
    number: Option[Long] = None,
    url: Option[String] = None
)

object PullRequestMinimal:
  given JsonCodec[PullRequestMinimal] = DeriveJsonCodec.gen[PullRequestMinimal]
