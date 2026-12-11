package io.worxbend.gitea4s.model

import zio.json.*

final case class UpdateBranchRepoOption(
    @jsonField("new_commit_id") newCommitId: String,
    @jsonField("old_commit_id") oldCommitId: Option[String] = None,
    force: Option[Boolean] = None
)

object UpdateBranchRepoOption:
  given JsonCodec[UpdateBranchRepoOption] = DeriveJsonCodec.gen[UpdateBranchRepoOption]

final case class RenameBranchRepoOption(name: String)

object RenameBranchRepoOption:
  given JsonCodec[RenameBranchRepoOption] = DeriveJsonCodec.gen[RenameBranchRepoOption]
