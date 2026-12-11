package io.worxbend.gitea4s.model

import java.time.Instant

import zio.json.*

final case class User(
    id: Option[Long] = None,
    login: Option[String] = None,
    @jsonField("login_name") loginName: Option[String] = None,
    @jsonField("full_name") fullName: Option[String] = None,
    email: Option[String] = None,
    @jsonField("avatar_url") avatarUrl: Option[String] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("is_admin") isAdmin: Option[Boolean] = None,
    active: Option[Boolean] = None,
    restricted: Option[Boolean] = None,
    visibility: Option[String] = None,
    website: Option[String] = None,
    location: Option[String] = None,
    description: Option[String] = None,
    language: Option[String] = None,
    @jsonField("followers_count") followersCount: Option[Long] = None,
    @jsonField("following_count") followingCount: Option[Long] = None,
    @jsonField("starred_repos_count") starredReposCount: Option[Long] = None,
    created: Option[Instant] = None,
    @jsonField("last_login") lastLogin: Option[Instant] = None,
    @jsonField("prohibit_login") prohibitLogin: Option[Boolean] = None,
    @jsonField("source_id") sourceId: Option[Long] = None
)

object User:
  given JsonCodec[User] = DeriveJsonCodec.gen[User]

final case class Permission(
    admin: Option[Boolean] = None,
    pull: Option[Boolean] = None,
    push: Option[Boolean] = None
)

object Permission:
  given JsonCodec[Permission] = DeriveJsonCodec.gen[Permission]

final case class RepoCollaboratorPermission(
    permission: Option[String] = None,
    @jsonField("role_name") roleName: Option[String] = None,
    user: Option[User] = None
)

object RepoCollaboratorPermission:
  given JsonCodec[RepoCollaboratorPermission] = DeriveJsonCodec.gen[RepoCollaboratorPermission]
