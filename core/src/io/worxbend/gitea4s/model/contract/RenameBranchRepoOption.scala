package io.worxbend.gitea4s.model.contract

import zio.json.*

/** RenameBranchRepoOption options when renaming a branch in a repository
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.RenameBranchRepoOption`.
  *
  * @param name New branch name
  */
final case class RenameBranchRepoOption(
    @jsonField("name") name: String
)

object RenameBranchRepoOption:
  given JsonCodec[RenameBranchRepoOption] = DeriveJsonCodec.gen[RenameBranchRepoOption]
