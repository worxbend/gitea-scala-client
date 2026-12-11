package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateReleaseOption options when creating a release
  *
  * @param body The release notes or description
  * @param draft Whether to create the release as a draft
  * @param name The display title of the release
  * @param prerelease Whether to mark the release as a prerelease
  * @param tagMessage The message for the git tag
  * @param targetCommitish The target commitish for the release
  */
final case class CreateReleaseOption(
    @jsonField("body") body: Option[String] = None,
    @jsonField("draft") draft: Option[Boolean] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("prerelease") prerelease: Option[Boolean] = None,
    @jsonField("tag_message") tagMessage: Option[String] = None,
    @jsonField("tag_name") tagName: String,
    @jsonField("target_commitish") targetCommitish: Option[String] = None
)

object CreateReleaseOption:
  given JsonCodec[CreateReleaseOption] = DeriveJsonCodec.gen[CreateReleaseOption]
