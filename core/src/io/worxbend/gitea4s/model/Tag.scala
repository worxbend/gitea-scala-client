package io.worxbend.gitea4s.model

import java.time.Instant

import zio.json.*

final case class Tag(
    id: Option[String] = None,
    name: Option[String] = None,
    message: Option[String] = None,
    commit: Option[CommitMeta] = None,
    @jsonField("tarball_url") tarballUrl: Option[String] = None,
    @jsonField("zipball_url") zipballUrl: Option[String] = None
)

object Tag:
  given JsonCodec[Tag] = DeriveJsonCodec.gen[Tag]

final case class TagProtection(
    @jsonField("created_at") createdAt: Option[Instant] = None,
    id: Option[Long] = None,
    @jsonField("name_pattern") namePattern: Option[String] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    @jsonField("whitelist_teams") whitelistTeams: Option[List[String]] = None,
    @jsonField("whitelist_usernames") whitelistUsernames: Option[List[String]] = None
)

object TagProtection:
  given JsonCodec[TagProtection] = DeriveJsonCodec.gen[TagProtection]
