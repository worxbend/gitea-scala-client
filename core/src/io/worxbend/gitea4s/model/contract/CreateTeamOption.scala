package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateTeamOption options for creating a team
  *
  * @param canCreateOrgRepo Whether the team can create repositories in the organization
  * @param description The description of the team
  * @param includesAllRepositories Whether the team has access to all repositories in the organization
  * @param permission Allowed values: `read`, `write`, `admin`.
  * @param visibility Team visibility within the organization. Defaults to "private". public TeamVisibilityPublic
  *   limited TeamVisibilityLimited private TeamVisibilityPrivate. Allowed values: `public`, `limited`, `private`.
  */
final case class CreateTeamOption(
    @jsonField("can_create_org_repo") canCreateOrgRepo: Option[Boolean] = None,
    description: Option[String] = None,
    @jsonField("includes_all_repositories") includesAllRepositories: Option[Boolean] = None,
    name: String,
    permission: Option[String] = None,
    units: Option[List[String]] = None,
    @jsonField("units_map") unitsMap: Option[Map[String, String]] = None,
    visibility: Option[String] = None
)

object CreateTeamOption:
  given JsonCodec[CreateTeamOption] = DeriveJsonCodec.gen[CreateTeamOption]
