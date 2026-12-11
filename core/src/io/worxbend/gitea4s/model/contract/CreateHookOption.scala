package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateHookOption options when create a hook
  *
  * Required on the wire: `config`, `type`. Construct with named arguments; optional fields default to `None` and are
  * omitted from the JSON.
  *
  * @param authorizationHeader Authorization header to include in webhook requests
  * @param branchFilter Branch filter pattern to determine which branches trigger the webhook
  * @param events List of events that will trigger this webhook
  * @param name Optional human-readable name for the webhook
  * @param type Allowed values: `dingtalk`, `discord`, `gitea`, `gogs`, `msteams`, `slack`, `telegram`, `feishu`,
  *   `wechatwork`, `packagist`.
  */
final case class CreateHookOption(
    active: Option[Boolean] = None,
    @jsonField("authorization_header") authorizationHeader: Option[String] = None,
    @jsonField("branch_filter") branchFilter: Option[String] = None,
    config: CreateHookOptionConfig,
    events: Option[List[String]] = None,
    name: Option[String] = None,
    `type`: String
):
  override def toString: String = "CreateHookOption(<redacted>)"

object CreateHookOption:
  given JsonCodec[CreateHookOption] = DeriveJsonCodec.gen[CreateHookOption]
