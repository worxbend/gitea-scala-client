package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Branch represents a repository branch
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.Branch`.
  *
  * @param effectiveBranchProtectionName EffectiveBranchProtectionName is the name of the effective branch protection
  *   rule
  * @param enableStatusCheck EnableStatusCheck indicates if status checks are enabled
  * @param name Name is the branch name
  * @param protected Protected indicates if the branch is protected
  * @param requiredApprovals RequiredApprovals is the number of required approvals for pull requests
  * @param statusCheckContexts StatusCheckContexts contains the list of required status check contexts
  * @param userCanMerge UserCanMerge indicates if the current user can merge to this branch
  * @param userCanPush UserCanPush indicates if the current user can push to this branch
  */
final case class Branch(
    @jsonField("commit") commit: Option[PayloadCommit] = None,
    @jsonField("effective_branch_protection_name") effectiveBranchProtectionName: Option[String] = None,
    @jsonField("enable_status_check") enableStatusCheck: Option[Boolean] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("protected") `protected`: Option[Boolean] = None,
    @jsonField("required_approvals") requiredApprovals: Option[Long] = None,
    @jsonField("status_check_contexts") statusCheckContexts: Option[List[String]] = None,
    @jsonField("user_can_merge") userCanMerge: Option[Boolean] = None,
    @jsonField("user_can_push") userCanPush: Option[Boolean] = None
)

object Branch:
  given JsonCodec[Branch] = DeriveJsonCodec.gen[Branch]
