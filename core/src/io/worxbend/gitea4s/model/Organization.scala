package io.worxbend.gitea4s.model

import zio.json.*

final case class Organization(
    id: Option[Long] = None,
    name: Option[String] = None,
    username: Option[String] = None,
    @jsonField("full_name") fullName: Option[String] = None,
    email: Option[String] = None,
    @jsonField("avatar_url") avatarUrl: Option[String] = None,
    description: Option[String] = None,
    location: Option[String] = None,
    visibility: Option[String] = None,
    website: Option[String] = None,
    @jsonField("repo_admin_change_team_access") repoAdminChangeTeamAccess: Option[Boolean] = None
)

object Organization:
  given JsonCodec[Organization] = DeriveJsonCodec.gen[Organization]

final case class Team(
    id: Option[Long] = None,
    name: Option[String] = None,
    description: Option[String] = None,
    organization: Option[Organization] = None,
    permission: Option[TeamPermission] = None,
    @jsonField("includes_all_repositories") includesAllRepositories: Option[Boolean] = None,
    @jsonField("can_create_org_repo") canCreateOrgRepo: Option[Boolean] = None,
    units: Option[List[String]] = None,
    @jsonField("units_map") unitsMap: Option[Map[String, String]] = None,
    visibility: Option[String] = None
)

object Team:
  given JsonCodec[Team] = DeriveJsonCodec.gen[Team]

/** A team's access level.
  *
  * `TeamPermission.None` shadows `scala.None` under `import TeamPermission.*`: write it qualified and avoid the
  * wildcard import.
  */
enum TeamPermission(val jsonValue: String):
  /** No access. Shadows `scala.None` under a wildcard import; write `TeamPermission.None`. */
  case None extends TeamPermission("none")
  case Read extends TeamPermission("read")
  case Write extends TeamPermission("write")
  case Admin extends TeamPermission("admin")
  case Owner extends TeamPermission("owner")

object TeamPermission:
  private val json = JsonValueLookup(TeamPermission.values, "team permission", _.jsonValue)

  /** Strict: an unknown value is a `Left` naming the label, for write positions; `Option` fields read it as `None`. */
  def fromString(value: String): Either[String, TeamPermission] = json.fromString(value)

  given JsonCodec[TeamPermission] = json.codec

  /** Unknown values read as `None`; see [[JsonValueLookup.lenientOptionDecoder]]. */
  given JsonDecoder[Option[TeamPermission]] = json.lenientOptionDecoder
