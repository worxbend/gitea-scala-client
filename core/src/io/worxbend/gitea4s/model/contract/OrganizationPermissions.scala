package io.worxbend.gitea4s.model.contract

import zio.json.*

/** OrganizationPermissions list different users permissions on an organization
  *
  * @param canCreateRepository Whether the user can create repositories in the organization
  * @param canRead Whether the user can read the organization
  * @param canWrite Whether the user can write to the organization
  * @param isAdmin Whether the user is an admin of the organization
  * @param isOwner Whether the user is an owner of the organization
  */
final case class OrganizationPermissions(
    @jsonField("can_create_repository") canCreateRepository: Option[Boolean] = None,
    @jsonField("can_read") canRead: Option[Boolean] = None,
    @jsonField("can_write") canWrite: Option[Boolean] = None,
    @jsonField("is_admin") isAdmin: Option[Boolean] = None,
    @jsonField("is_owner") isOwner: Option[Boolean] = None
)

object OrganizationPermissions:
  given JsonCodec[OrganizationPermissions] = DeriveJsonCodec.gen[OrganizationPermissions]
