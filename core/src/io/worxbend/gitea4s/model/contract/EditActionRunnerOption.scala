package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Read or sent by `updateAdminRunner`, `updateOrgRunner`, `updateRepoRunner`, `updateUserRunner`.
  *
  * Required on the wire: `disabled`. Construct with named arguments; optional fields default to `None` and are omitted
  * from the JSON.
  */
final case class EditActionRunnerOption(
    disabled: Boolean
)

object EditActionRunnerOption:
  given JsonCodec[EditActionRunnerOption] = DeriveJsonCodec.gen[EditActionRunnerOption]
