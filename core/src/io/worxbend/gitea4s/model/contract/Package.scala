package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** Package represents a package
  *
  * @param htmlUrl The HTML URL to view the package
  * @param id The unique identifier of the package
  * @param name The name of the package
  * @param type The type of the package (e.g., npm, maven, docker)
  * @param version The version of the package
  */
final case class Package(
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("creator") creator: Option[User] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("owner") owner: Option[User] = None,
    @jsonField("repository") repository: Option[Repository] = None,
    @jsonField("type") `type`: Option[String] = None,
    @jsonField("version") version: Option[String] = None
)

object Package:
  given JsonCodec[Package] = DeriveJsonCodec.gen[Package]
