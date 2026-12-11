package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** ActionArtifact represents a ActionArtifact */
final case class ActionArtifact(
    @jsonField("archive_download_url") archiveDownloadUrl: Option[String] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("expired") expired: Option[Boolean] = None,
    @jsonField("expires_at") expiresAt: Option[Instant] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("size_in_bytes") sizeInBytes: Option[Long] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    @jsonField("url") url: Option[String] = None,
    @jsonField("workflow_run") workflowRun: Option[ActionWorkflowRun] = None
)

object ActionArtifact:
  given JsonCodec[ActionArtifact] = DeriveJsonCodec.gen[ActionArtifact]
