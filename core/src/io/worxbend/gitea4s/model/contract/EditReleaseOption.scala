package io.worxbend.gitea4s.model.contract

import zio.json.*

/** EditReleaseOption options when editing a release
  *
  * @param body The new release notes or description
  * @param draft Whether to change the draft status
  * @param name The new display title of the release
  * @param prerelease Whether to change the prerelease status
  * @param tagName The new name of the git tag
  * @param targetCommitish The new target commitish for the release
  */
final case class EditReleaseOption(
    @jsonField("body") body: Option[String] = None,
    @jsonField("draft") draft: Option[Boolean] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("prerelease") prerelease: Option[Boolean] = None,
    @jsonField("tag_name") tagName: Option[String] = None,
    @jsonField("target_commitish") targetCommitish: Option[String] = None
)

object EditReleaseOption:
  given JsonCodec[EditReleaseOption] = DeriveJsonCodec.gen[EditReleaseOption]
