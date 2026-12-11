package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateReleaseOption options when creating a release
  *
  * Required on the wire: `tagName`. Construct with named arguments; optional fields default to `None` and are omitted
  * from the JSON.
  *
  * @param body The release notes or description
  * @param draft Whether to create the release as a draft
  * @param name The display title of the release
  * @param prerelease Whether to mark the release as a prerelease
  * @param tagMessage The message for the git tag
  * @param targetCommitish The target commitish for the release
  */
final case class CreateReleaseOption(
    body: Option[String] = None,
    draft: Option[Boolean] = None,
    name: Option[String] = None,
    prerelease: Option[Boolean] = None,
    @jsonField("tag_message") tagMessage: Option[String] = None,
    @jsonField("tag_name") tagName: String,
    @jsonField("target_commitish") targetCommitish: Option[String] = None
)

object CreateReleaseOption:
  given JsonCodec[CreateReleaseOption] = DeriveJsonCodec.gen[CreateReleaseOption]
