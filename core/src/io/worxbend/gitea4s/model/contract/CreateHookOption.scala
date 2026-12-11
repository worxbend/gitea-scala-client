package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateHookOption options when create a hook
  *
  * @param authorizationHeader Authorization header to include in webhook requests
  * @param branchFilter Branch filter pattern to determine which branches trigger the webhook
  * @param events List of events that will trigger this webhook
  * @param name Optional human-readable name for the webhook
  */
final case class CreateHookOption(
    @jsonField("active") active: Option[Boolean] = None,
    @jsonField("authorization_header") authorizationHeader: Option[String] = None,
    @jsonField("branch_filter") branchFilter: Option[String] = None,
    @jsonField("config") config: CreateHookOptionConfig,
    @jsonField("events") events: Option[List[String]] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("type") `type`: String
):
  override def toString: String = "CreateHookOption(<redacted>)"

object CreateHookOption:
  given JsonCodec[CreateHookOption] = DeriveJsonCodec.gen[CreateHookOption]
