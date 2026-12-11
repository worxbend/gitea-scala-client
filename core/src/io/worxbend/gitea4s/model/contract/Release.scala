package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** Release represents a repository release
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.Release`.
  *
  * @param assets The files attached to the release
  * @param body The release notes or description
  * @param draft Whether the release is a draft
  * @param htmlUrl The HTML URL to view the release
  * @param id The unique identifier of the release
  * @param name The display title of the release
  * @param prerelease Whether the release is a prerelease
  * @param tagName The name of the git tag associated with the release
  * @param tarballUrl The URL to download the tarball archive
  * @param targetCommitish The target commitish for the release
  * @param uploadUrl The URL template for uploading release assets
  * @param url The API URL of the release
  * @param zipballUrl The URL to download the zip archive
  */
final case class Release(
    @jsonField("assets") assets: Option[List[Attachment]] = None,
    @jsonField("author") author: Option[User] = None,
    @jsonField("body") body: Option[String] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("draft") draft: Option[Boolean] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("prerelease") prerelease: Option[Boolean] = None,
    @jsonField("published_at") publishedAt: Option[Instant] = None,
    @jsonField("tag_name") tagName: Option[String] = None,
    @jsonField("tarball_url") tarballUrl: Option[String] = None,
    @jsonField("target_commitish") targetCommitish: Option[String] = None,
    @jsonField("upload_url") uploadUrl: Option[String] = None,
    @jsonField("url") url: Option[String] = None,
    @jsonField("zipball_url") zipballUrl: Option[String] = None
)

object Release:
  given JsonCodec[Release] = DeriveJsonCodec.gen[Release]
