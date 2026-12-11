package io.worxbend.gitea4s.model.contract

import zio.json.*

/** RepoCollaboratorPermission to get repository permission for a collaborator
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.RepoCollaboratorPermission`.
  *
  * @param permission Permission level of the collaborator none AccessLevelNameNone read AccessLevelNameRead write
  *   AccessLevelNameWrite admin AccessLevelNameAdmin owner AccessLevelNameOwner
  * @param roleName RoleName is the name of the permission role
  */
final case class RepoCollaboratorPermission(
    @jsonField("permission") permission: Option[String] = None,
    @jsonField("role_name") roleName: Option[String] = None,
    @jsonField("user") user: Option[User] = None
)

object RepoCollaboratorPermission:
  given JsonCodec[RepoCollaboratorPermission] = DeriveJsonCodec.gen[RepoCollaboratorPermission]
