package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Tag represents a repository tag
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.Tag`.
  *
  * @param id The ID (SHA) of the tag
  * @param message The message associated with the tag
  * @param name The name of the tag
  * @param tarballUrl The URL to download the tarball archive
  * @param zipballUrl The URL to download the zipball archive
  */
final case class Tag(
    @jsonField("commit") commit: Option[CommitMeta] = None,
    @jsonField("id") id: Option[String] = None,
    @jsonField("message") message: Option[String] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("tarball_url") tarballUrl: Option[String] = None,
    @jsonField("zipball_url") zipballUrl: Option[String] = None
)

object Tag:
  given JsonCodec[Tag] = DeriveJsonCodec.gen[Tag]
