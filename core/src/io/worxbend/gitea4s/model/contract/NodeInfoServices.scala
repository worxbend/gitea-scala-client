package io.worxbend.gitea4s.model.contract

import zio.json.*

/** NodeInfoServices contains the third party sites this server can connect to via their application API
  *
  * @param inbound Inbound lists services that can deliver content to this server
  * @param outbound Outbound lists services this server can deliver content to
  */
final case class NodeInfoServices(
    @jsonField("inbound") inbound: Option[List[String]] = None,
    @jsonField("outbound") outbound: Option[List[String]] = None
)

object NodeInfoServices:
  given JsonCodec[NodeInfoServices] = DeriveJsonCodec.gen[NodeInfoServices]
