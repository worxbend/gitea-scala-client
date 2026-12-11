package io.worxbend.gitea4s.model.contract

import zio.json.*

/** UpdateBranchProtectionPriories a list to update the branch protection rule priorities */
final case class UpdateBranchProtectionPriories(
    @jsonField("ids") ids: Option[List[Long]] = None
)

object UpdateBranchProtectionPriories:
  given JsonCodec[UpdateBranchProtectionPriories] = DeriveJsonCodec.gen[UpdateBranchProtectionPriories]
