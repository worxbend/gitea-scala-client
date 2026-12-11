package io.worxbend.gitea4s.model.contract

import zio.json.*

/** RenameOrgOption options when renaming an organization
  *
  * @param newName New username for this org. This name cannot be in use yet by any other user.
  */
final case class RenameOrgOption(
    @jsonField("new_name") newName: String
)

object RenameOrgOption:
  given JsonCodec[RenameOrgOption] = DeriveJsonCodec.gen[RenameOrgOption]
