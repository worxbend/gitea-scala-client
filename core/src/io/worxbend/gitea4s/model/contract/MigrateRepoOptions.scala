package io.worxbend.gitea4s.model.contract

import zio.json.*

/** MigrateRepoOptions options for migrating repository's this is used to interact with api v1
  *
  * Required on the wire: `cloneAddr`, `repoName`. Construct with named arguments; optional fields default to `None` and
  * are omitted from the JSON.
  *
  * @param repoOwner the organization's name or individual user's name who will own the migrated repository
  * @param service Allowed values: `git`, `github`, `gitea`, `gitlab`, `gogs`, `onedev`, `gitbucket`, `codebase`,
  *   `codecommit`.
  * @param uid deprecated (only for backwards compatibility, use repo_owner instead)
  */
final case class MigrateRepoOptions(
    @jsonField("auth_password") authPassword: Option[String] = None,
    @jsonField("auth_token") authToken: Option[String] = None,
    @jsonField("auth_username") authUsername: Option[String] = None,
    @jsonField("aws_access_key_id") awsAccessKeyId: Option[String] = None,
    @jsonField("aws_secret_access_key") awsSecretAccessKey: Option[String] = None,
    @jsonField("clone_addr") cloneAddr: String,
    description: Option[String] = None,
    issues: Option[Boolean] = None,
    labels: Option[Boolean] = None,
    lfs: Option[Boolean] = None,
    @jsonField("lfs_endpoint") lfsEndpoint: Option[String] = None,
    milestones: Option[Boolean] = None,
    mirror: Option[Boolean] = None,
    @jsonField("mirror_interval") mirrorInterval: Option[String] = None,
    `private`: Option[Boolean] = None,
    @jsonField("pull_requests") pullRequests: Option[Boolean] = None,
    releases: Option[Boolean] = None,
    @jsonField("repo_name") repoName: String,
    @jsonField("repo_owner") repoOwner: Option[String] = None,
    service: Option[String] = None,
    uid: Option[Long] = None,
    wiki: Option[Boolean] = None
):
  override def toString: String = "MigrateRepoOptions(<redacted>)"

object MigrateRepoOptions:
  given JsonCodec[MigrateRepoOptions] = DeriveJsonCodec.gen[MigrateRepoOptions]
