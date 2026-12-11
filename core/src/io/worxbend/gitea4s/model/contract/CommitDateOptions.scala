package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** CommitDateOptions store dates for GIT_AUTHOR_DATE and GIT_COMMITTER_DATE */
final case class CommitDateOptions(
    @jsonField("author") author: Option[Instant] = None,
    @jsonField("committer") committer: Option[Instant] = None
)

object CommitDateOptions:
  given JsonCodec[CommitDateOptions] = DeriveJsonCodec.gen[CommitDateOptions]
