package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** ActionWorkflow represents a ActionWorkflow
  *
  * @param badgeUrl BadgeURL is the URL for the workflow badge
  * @param htmlUrl HTMLURL is the web URL for viewing the workflow
  * @param id ID is the unique identifier for the workflow
  * @param name Name is the name of the workflow
  * @param path Path is the file path of the workflow
  * @param state State indicates if the workflow is active or disabled
  * @param url URL is the API URL for this workflow
  */
final case class ActionWorkflow(
    @jsonField("badge_url") badgeUrl: Option[String] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("deleted_at") deletedAt: Option[Instant] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("id") id: Option[String] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("path") path: Option[String] = None,
    @jsonField("state") state: Option[String] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    @jsonField("url") url: Option[String] = None
)

object ActionWorkflow:
  given JsonCodec[ActionWorkflow] = DeriveJsonCodec.gen[ActionWorkflow]
