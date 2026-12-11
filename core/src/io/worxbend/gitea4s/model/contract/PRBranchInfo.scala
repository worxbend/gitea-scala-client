package io.worxbend.gitea4s.model.contract

import zio.json.*

/** PRBranchInfo information about a branch
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.PRBranchInfo`.
  *
  * @param label The display name of the branch
  * @param ref The git reference of the branch
  * @param repoId The unique identifier of the repository
  * @param sha The commit SHA of the branch head
  */
final case class PRBranchInfo(
    label: Option[String] = None,
    ref: Option[String] = None,
    repo: Option[Repository] = None,
    @jsonField("repo_id") repoId: Option[Long] = None,
    sha: Option[String] = None
)

object PRBranchInfo:
  given JsonCodec[PRBranchInfo] = DeriveJsonCodec.gen[PRBranchInfo]
