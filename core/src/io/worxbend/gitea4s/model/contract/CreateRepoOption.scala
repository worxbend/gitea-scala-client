package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateRepoOption options when creating repository
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.CreateRepoOption`.
  *
  * Required on the wire: `name`. Construct with named arguments; optional fields default to `None` and are omitted from
  * the JSON.
  *
  * @param autoInit Whether the repository should be auto-initialized?
  * @param defaultBranch DefaultBranch of the repository (used when initializes and in template)
  * @param description Description of the repository to create
  * @param gitignores Gitignores to use
  * @param issueLabels Label-Set to use
  * @param license License to use
  * @param name Name of the repository to create
  * @param objectFormatName ObjectFormatName of the underlying git repository, empty string for default (sha1) sha1
  *   ObjectFormatSHA1 sha256 ObjectFormatSHA256. Allowed values: `sha1`, `sha256`.
  * @param private Whether the repository is private
  * @param readme Readme of the repository to create
  * @param template Whether the repository is template
  * @param trustModel TrustModel of the repository. Allowed values: `default`, `collaborator`, `committer`,
  *   `collaboratorcommitter`.
  */
final case class CreateRepoOption(
    @jsonField("auto_init") autoInit: Option[Boolean] = None,
    @jsonField("default_branch") defaultBranch: Option[String] = None,
    description: Option[String] = None,
    gitignores: Option[String] = None,
    @jsonField("issue_labels") issueLabels: Option[String] = None,
    license: Option[String] = None,
    name: String,
    @jsonField("object_format_name") objectFormatName: Option[String] = None,
    `private`: Option[Boolean] = None,
    readme: Option[String] = None,
    template: Option[Boolean] = None,
    @jsonField("trust_model") trustModel: Option[String] = None
)

object CreateRepoOption:
  given JsonCodec[CreateRepoOption] = DeriveJsonCodec.gen[CreateRepoOption]
