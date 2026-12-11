package io.worxbend.gitea4s.model.contract

import zio.json.*

/** RenameUserOption options when renaming a user
  *
  * Required on the wire: `newUsername`. Construct with named arguments; optional fields default to `None` and are
  * omitted from the JSON.
  *
  * @param newUsername New username for this user. This name cannot be in use yet by any other user.
  */
final case class RenameUserOption(
    @jsonField("new_username") newUsername: String
)

object RenameUserOption:
  given JsonCodec[RenameUserOption] = DeriveJsonCodec.gen[RenameUserOption]
