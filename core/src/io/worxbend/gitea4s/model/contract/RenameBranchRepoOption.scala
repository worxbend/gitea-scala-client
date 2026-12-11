package io.worxbend.gitea4s.model.contract

import zio.json.*

/** RenameBranchRepoOption options when renaming a branch in a repository
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.RenameBranchRepoOption`.
  *
  * Required on the wire: `name`. Construct with named arguments; optional fields default to `None` and are omitted from
  * the JSON.
  *
  * @param name New branch name
  */
final case class RenameBranchRepoOption(
    name: String
)

object RenameBranchRepoOption:
  given JsonCodec[RenameBranchRepoOption] = DeriveJsonCodec.gen[RenameBranchRepoOption]
