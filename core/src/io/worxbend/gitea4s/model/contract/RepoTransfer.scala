package io.worxbend.gitea4s.model.contract

import zio.json.*

/** RepoTransfer represents a pending repo transfer */
final case class RepoTransfer(
    doer: Option[User] = None,
    recipient: Option[User] = None,
    teams: Option[List[Team]] = None
)

object RepoTransfer:
  given JsonCodec[RepoTransfer] = DeriveJsonCodec.gen[RepoTransfer]
