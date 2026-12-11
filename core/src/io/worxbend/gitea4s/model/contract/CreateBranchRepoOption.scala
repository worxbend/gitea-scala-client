package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateBranchRepoOption options when creating a branch in a repository
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.CreateBranchRepoOption`.
  *
  * Required on the wire: `newBranchName`. Construct with named arguments; optional fields default to `None` and are
  * omitted from the JSON.
  *
  * @param newBranchName Name of the branch to create
  * @param oldBranchName Deprecated: true Name of the old branch to create from
  * @param oldRefName Name of the old branch/tag/commit to create from
  */
final case class CreateBranchRepoOption(
    @jsonField("new_branch_name") newBranchName: String,
    @jsonField("old_branch_name") oldBranchName: Option[String] = None,
    @jsonField("old_ref_name") oldRefName: Option[String] = None
)

object CreateBranchRepoOption:
  given JsonCodec[CreateBranchRepoOption] = DeriveJsonCodec.gen[CreateBranchRepoOption]
