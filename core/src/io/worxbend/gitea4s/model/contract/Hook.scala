package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** Hook a hook is a web hook when one repository changed
  *
  * @param active Whether the webhook is active and will be triggered
  * @param authorizationHeader Authorization header to include in webhook requests
  * @param branchFilter Branch filter pattern to determine which branches trigger the webhook
  * @param config Configuration settings for the webhook
  * @param events List of events that trigger this webhook
  * @param id The unique identifier of the webhook
  * @param name Optional human-readable name for the webhook
  * @param type The type of the webhook (e.g., gitea, slack, discord)
  */
final case class Hook(
    @jsonField("active") active: Option[Boolean] = None,
    @jsonField("authorization_header") authorizationHeader: Option[String] = None,
    @jsonField("branch_filter") branchFilter: Option[String] = None,
    @jsonField("config") config: Option[Map[String, String]] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("events") events: Option[List[String]] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("type") `type`: Option[String] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None
):
  override def toString: String = "Hook(<redacted>)"

object Hook:
  given JsonCodec[Hook] = DeriveJsonCodec.gen[Hook]
