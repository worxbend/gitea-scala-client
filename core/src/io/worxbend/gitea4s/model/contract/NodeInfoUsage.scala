package io.worxbend.gitea4s.model.contract

import zio.json.*

/** NodeInfoUsage contains usage statistics for this server
  *
  * @param localComments LocalComments is the total amount of comments made by users local to this server
  * @param localPosts LocalPosts is the total amount of posts made by users local to this server
  */
final case class NodeInfoUsage(
    @jsonField("localComments") localComments: Option[Long] = None,
    @jsonField("localPosts") localPosts: Option[Long] = None,
    @jsonField("users") users: Option[NodeInfoUsageUsers] = None
)

object NodeInfoUsage:
  given JsonCodec[NodeInfoUsage] = DeriveJsonCodec.gen[NodeInfoUsage]
