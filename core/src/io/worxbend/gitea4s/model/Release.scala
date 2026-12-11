package io.worxbend.gitea4s.model

import java.time.Instant

import zio.json.*

final case class Release(
    id: Option[Long] = None,
    author: Option[User] = None,
    name: Option[String] = None,
    @jsonField("tag_name") tagName: Option[String] = None,
    body: Option[String] = None,
    draft: Option[Boolean] = None,
    prerelease: Option[Boolean] = None,
    @jsonField("target_commitish") targetCommitish: Option[String] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("tarball_url") tarballUrl: Option[String] = None,
    @jsonField("zipball_url") zipballUrl: Option[String] = None,
    @jsonField("upload_url") uploadUrl: Option[String] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("published_at") publishedAt: Option[Instant] = None,
    url: Option[String] = None,
    assets: Option[List[contract.Attachment]] = None
)

object Release:
  given JsonCodec[Release] = DeriveJsonCodec.gen[Release]
