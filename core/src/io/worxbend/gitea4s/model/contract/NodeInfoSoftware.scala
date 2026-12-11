package io.worxbend.gitea4s.model.contract

import zio.json.*

/** NodeInfoSoftware contains Metadata about server software in use
  *
  * @param homepage Homepage is the URL to the homepage of this server software
  * @param name Name is the canonical name of this server software
  * @param repository Repository is the URL to the source code repository
  * @param version Version is the version of this server software
  */
final case class NodeInfoSoftware(
    homepage: Option[String] = None,
    name: Option[String] = None,
    repository: Option[String] = None,
    version: Option[String] = None
)

object NodeInfoSoftware:
  given JsonCodec[NodeInfoSoftware] = DeriveJsonCodec.gen[NodeInfoSoftware]
