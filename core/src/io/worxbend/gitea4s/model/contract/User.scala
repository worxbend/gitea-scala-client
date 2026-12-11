package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** User represents a user
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.User`.
  *
  * @param active Is user active
  * @param avatarUrl URL to the user's avatar
  * @param description the user's description
  * @param followersCount user counts
  * @param fullName the user's full name
  * @param htmlUrl URL to the user's gitea page
  * @param id the user's id
  * @param isAdmin Is the user an administrator
  * @param language User locale
  * @param location the user's location
  * @param login login of the user, same as `username`
  * @param loginName identifier of the user, provided by the external authenticator (if configured)
  * @param prohibitLogin Is user login prohibited
  * @param restricted Is user restricted
  * @param sourceId The ID of the user's Authentication Source
  * @param visibility User visibility level option: public, limited, private public UserVisibilityPublic limited
  *   UserVisibilityLimited private UserVisibilityPrivate
  * @param website the user's website
  */
final case class User(
    @jsonField("active") active: Option[Boolean] = None,
    @jsonField("avatar_url") avatarUrl: Option[String] = None,
    @jsonField("created") created: Option[Instant] = None,
    @jsonField("description") description: Option[String] = None,
    @jsonField("email") email: Option[String] = None,
    @jsonField("followers_count") followersCount: Option[Long] = None,
    @jsonField("following_count") followingCount: Option[Long] = None,
    @jsonField("full_name") fullName: Option[String] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("is_admin") isAdmin: Option[Boolean] = None,
    @jsonField("language") language: Option[String] = None,
    @jsonField("last_login") lastLogin: Option[Instant] = None,
    @jsonField("location") location: Option[String] = None,
    @jsonField("login") login: Option[String] = None,
    @jsonField("login_name") loginName: Option[String] = None,
    @jsonField("prohibit_login") prohibitLogin: Option[Boolean] = None,
    @jsonField("restricted") restricted: Option[Boolean] = None,
    @jsonField("source_id") sourceId: Option[Long] = None,
    @jsonField("starred_repos_count") starredReposCount: Option[Long] = None,
    @jsonField("visibility") visibility: Option[String] = None,
    @jsonField("website") website: Option[String] = None
)

object User:
  given JsonCodec[User] = DeriveJsonCodec.gen[User]
