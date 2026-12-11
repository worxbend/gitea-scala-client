package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Team represents a team in an organization
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.Team`.
  *
  * @param canCreateOrgRepo Whether the team can create repositories in the organization
  * @param description The description of the team
  * @param id The unique identifier of the team
  * @param includesAllRepositories Whether the team has access to all repositories in the organization
  * @param name The name of the team
  * @param visibility Team visibility within the organization. "private" teams are only listable by members and org
  *   owners; "limited" teams are listable by any organization member; "public" teams are listable by any signed-in
  *   user. public TeamVisibilityPublic limited TeamVisibilityLimited private TeamVisibilityPrivate
  */
final case class Team(
    @jsonField("can_create_org_repo") canCreateOrgRepo: Option[Boolean] = None,
    @jsonField("description") description: Option[String] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("includes_all_repositories") includesAllRepositories: Option[Boolean] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("organization") organization: Option[Organization] = None,
    @jsonField("permission") permission: Option[String] = None,
    @jsonField("units") units: Option[List[String]] = None,
    @jsonField("units_map") unitsMap: Option[Map[String, String]] = None,
    @jsonField("visibility") visibility: Option[String] = None
)

object Team:
  given JsonCodec[Team] = DeriveJsonCodec.gen[Team]
