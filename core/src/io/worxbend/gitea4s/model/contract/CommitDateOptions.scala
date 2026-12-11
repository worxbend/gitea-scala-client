package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** CommitDateOptions store dates for GIT_AUTHOR_DATE and GIT_COMMITTER_DATE */
final case class CommitDateOptions(
    author: Option[Instant] = None,
    committer: Option[Instant] = None
)

object CommitDateOptions:
  given JsonCodec[CommitDateOptions] = DeriveJsonCodec.gen[CommitDateOptions]
