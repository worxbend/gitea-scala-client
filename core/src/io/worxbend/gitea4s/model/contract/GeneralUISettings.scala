package io.worxbend.gitea4s.model.contract

import zio.json.*

/** GeneralUISettings contains global ui settings exposed by API
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.GeneralUISettings`.
  *
  * @param allowedReactions AllowedReactions contains the list of allowed emoji reactions
  * @param customEmojis CustomEmojis contains the list of custom emojis
  * @param defaultTheme DefaultTheme is the default UI theme
  */
final case class GeneralUISettings(
    @jsonField("allowed_reactions") allowedReactions: Option[List[String]] = None,
    @jsonField("custom_emojis") customEmojis: Option[List[String]] = None,
    @jsonField("default_theme") defaultTheme: Option[String] = None
)

object GeneralUISettings:
  given JsonCodec[GeneralUISettings] = DeriveJsonCodec.gen[GeneralUISettings]
