package io.worxbend.gitea4s.model.contract

import zio.json.*
import zio.json.ast.Json

/** NodeInfo contains standardized way of exposing metadata about a server running one of the distributed social
  * networks
  *
  * @param metadata Metadata contains free form key value pairs for software specific values
  * @param openRegistrations OpenRegistrations indicates if new user registrations are accepted
  * @param protocols Protocols lists the protocols supported by this server
  * @param version Version specifies the schema version
  */
final case class NodeInfo(
    @jsonField("metadata") metadata: Option[Json] = None,
    @jsonField("openRegistrations") openRegistrations: Option[Boolean] = None,
    @jsonField("protocols") protocols: Option[List[String]] = None,
    @jsonField("services") services: Option[NodeInfoServices] = None,
    @jsonField("software") software: Option[NodeInfoSoftware] = None,
    @jsonField("usage") usage: Option[NodeInfoUsage] = None,
    @jsonField("version") version: Option[String] = None
)

object NodeInfo:
  given JsonCodec[NodeInfo] = DeriveJsonCodec.gen[NodeInfo]
