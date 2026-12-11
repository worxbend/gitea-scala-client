package io.worxbend.gitea4s.model.contract

import zio.json.*

/** NodeInfoUsageUsers contains statistics about the users of this server
  *
  * @param activeHalfyear ActiveHalfyear is the amount of users that signed in at least once in the last 180 days
  * @param activeMonth ActiveMonth is the amount of users that signed in at least once in the last 30 days
  * @param total Total is the total amount of users on this server
  */
final case class NodeInfoUsageUsers(
    activeHalfyear: Option[Long] = None,
    activeMonth: Option[Long] = None,
    total: Option[Long] = None
)

object NodeInfoUsageUsers:
  given JsonCodec[NodeInfoUsageUsers] = DeriveJsonCodec.gen[NodeInfoUsageUsers]
