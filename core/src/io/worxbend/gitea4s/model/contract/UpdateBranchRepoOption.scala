package io.worxbend.gitea4s.model.contract

import zio.json.*

/** UpdateBranchRepoOption options when updating a branch reference in a repository
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.UpdateBranchRepoOption`.
  *
  * Required on the wire: `newCommitId`. Construct with named arguments; optional fields default to `None` and are
  * omitted from the JSON.
  *
  * @param force Force update even if the change is not a fast-forward
  * @param newCommitId New commit SHA (or any ref) the branch should point to
  * @param oldCommitId Expected old commit SHA of the branch; if provided it must match the current tip
  */
final case class UpdateBranchRepoOption(
    force: Option[Boolean] = None,
    @jsonField("new_commit_id") newCommitId: String,
    @jsonField("old_commit_id") oldCommitId: Option[String] = None
)

object UpdateBranchRepoOption:
  given JsonCodec[UpdateBranchRepoOption] = DeriveJsonCodec.gen[UpdateBranchRepoOption]
