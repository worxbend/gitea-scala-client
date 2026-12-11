package io.worxbend.gitea4s.model.contract

import zio.json.*

/** PullRequestMinimal is the minimal information about a pull request, as returned in the `pull_requests` field of a
  * workflow run.
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.PullRequestMinimal`.
  */
final case class PullRequestMinimal(
    @jsonField("base") base: Option[PullRequestMinimalHead] = None,
    @jsonField("head") head: Option[PullRequestMinimalHead] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("number") number: Option[Long] = None,
    @jsonField("url") url: Option[String] = None
)

object PullRequestMinimal:
  given JsonCodec[PullRequestMinimal] = DeriveJsonCodec.gen[PullRequestMinimal]
