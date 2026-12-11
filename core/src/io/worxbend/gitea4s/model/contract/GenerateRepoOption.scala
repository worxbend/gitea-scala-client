package io.worxbend.gitea4s.model.contract

import zio.json.*

/** GenerateRepoOption options when creating a repository using a template
  *
  * Required on the wire: `name`, `owner`. Construct with named arguments; optional fields default to `None` and are
  * omitted from the JSON.
  *
  * @param avatar include avatar of the template repo
  * @param defaultBranch Default branch of the new repository
  * @param description Description of the repository to create
  * @param gitContent include git content of default branch in template repo
  * @param gitHooks include git hooks in template repo
  * @param labels include labels in template repo
  * @param owner the organization's name or individual user's name who will own the new repository
  * @param private Whether the repository is private
  * @param protectedBranch include protected branches in template repo
  * @param topics include topics in template repo
  * @param webhooks include webhooks in template repo
  */
final case class GenerateRepoOption(
    avatar: Option[Boolean] = None,
    @jsonField("default_branch") defaultBranch: Option[String] = None,
    description: Option[String] = None,
    @jsonField("git_content") gitContent: Option[Boolean] = None,
    @jsonField("git_hooks") gitHooks: Option[Boolean] = None,
    labels: Option[Boolean] = None,
    name: String,
    owner: String,
    `private`: Option[Boolean] = None,
    @jsonField("protected_branch") protectedBranch: Option[Boolean] = None,
    topics: Option[Boolean] = None,
    webhooks: Option[Boolean] = None
)

object GenerateRepoOption:
  given JsonCodec[GenerateRepoOption] = DeriveJsonCodec.gen[GenerateRepoOption]
