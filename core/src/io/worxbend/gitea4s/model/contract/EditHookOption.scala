package io.worxbend.gitea4s.model.contract

import zio.json.*

/** EditHookOption options when modify one hook
  *
  * @param active Whether the webhook is active and will be triggered
  * @param authorizationHeader Authorization header to include in webhook requests
  * @param branchFilter Branch filter pattern to determine which branches trigger the webhook
  * @param config Configuration settings for the webhook
  * @param events List of events that trigger this webhook
  * @param name Optional human-readable name
  */
final case class EditHookOption(
    @jsonField("active") active: Option[Boolean] = None,
    @jsonField("authorization_header") authorizationHeader: Option[String] = None,
    @jsonField("branch_filter") branchFilter: Option[String] = None,
    @jsonField("config") config: Option[Map[String, String]] = None,
    @jsonField("events") events: Option[List[String]] = None,
    @jsonField("name") name: Option[String] = None
):
  override def toString: String = "EditHookOption(<redacted>)"

object EditHookOption:
  given JsonCodec[EditHookOption] = DeriveJsonCodec.gen[EditHookOption]
