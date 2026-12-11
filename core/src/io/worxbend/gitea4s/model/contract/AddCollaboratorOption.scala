package io.worxbend.gitea4s.model.contract

import zio.json.*

/** AddCollaboratorOption options when adding a user as a collaborator of a repository
  *
  * @param permission Permission level to grant the collaborator read RepoWritePermissionRead write
  *   RepoWritePermissionWrite admin RepoWritePermissionAdmin
  */
final case class AddCollaboratorOption(
    @jsonField("permission") permission: Option[String] = None
)

object AddCollaboratorOption:
  given JsonCodec[AddCollaboratorOption] = DeriveJsonCodec.gen[AddCollaboratorOption]
