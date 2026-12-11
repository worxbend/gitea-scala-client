package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** Project represents a project
  *
  * @param creatorId CreatorID is the user who created the project
  * @param description Description provides details about the project
  * @param id ID is the unique identifier for the project
  * @param isClosed IsClosed indicates if the project is closed
  * @param ownerId OwnerID is the owner of the project (for org-level projects)
  * @param repoId RepoID is the repository this project belongs to (for repo-level projects)
  * @param title Title is the title of the project
  */
final case class Project(
    @jsonField("closed_at") closedAt: Option[Instant] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("creator_id") creatorId: Option[Long] = None,
    @jsonField("description") description: Option[String] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("is_closed") isClosed: Option[Boolean] = None,
    @jsonField("owner_id") ownerId: Option[Long] = None,
    @jsonField("repo_id") repoId: Option[Long] = None,
    @jsonField("title") title: Option[String] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None
)

object Project:
  given JsonCodec[Project] = DeriveJsonCodec.gen[Project]
