package io.worxbend.gitea4s.model.contract

import zio.json.*

/** RepoCollaboratorPermission to get repository permission for a collaborator
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.RepoCollaboratorPermission`.
  *
  * @param permission Permission level of the collaborator none AccessLevelNameNone read AccessLevelNameRead write
  *   AccessLevelNameWrite admin AccessLevelNameAdmin owner AccessLevelNameOwner. Allowed values: `none`, `read`,
  *   `write`, `admin`, `owner`.
  * @param roleName RoleName is the name of the permission role
  */
final case class RepoCollaboratorPermission(
    permission: Option[String] = None,
    @jsonField("role_name") roleName: Option[String] = None,
    user: Option[User] = None
)

object RepoCollaboratorPermission:
  given JsonCodec[RepoCollaboratorPermission] = DeriveJsonCodec.gen[RepoCollaboratorPermission]
