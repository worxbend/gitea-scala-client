package io.worxbend.gitea4s.model.contract

import zio.json.*

/** TransferRepoOption options when transfer a repository's ownership
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.TransferRepoOption`.
  *
  * Required on the wire: `newOwner`. Construct with named arguments; optional fields default to `None` and are omitted
  * from the JSON.
  *
  * @param teamIds ID of the team or teams to add to the repository. Teams can only be added to organization-owned
  *   repositories.
  */
final case class TransferRepoOption(
    @jsonField("new_owner") newOwner: String,
    @jsonField("team_ids") teamIds: Option[List[Long]] = None
)

object TransferRepoOption:
  given JsonCodec[TransferRepoOption] = DeriveJsonCodec.gen[TransferRepoOption]
