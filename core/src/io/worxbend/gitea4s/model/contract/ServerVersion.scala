package io.worxbend.gitea4s.model.contract

import zio.json.*

/** ServerVersion wraps the version of the server
  *
  * @param version Version is the server version string
  */
final case class ServerVersion(
    @jsonField("version") version: Option[String] = None
)

object ServerVersion:
  given JsonCodec[ServerVersion] = DeriveJsonCodec.gen[ServerVersion]
