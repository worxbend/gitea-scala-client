package io.worxbend.gitea4s.model.contract

import zio.json.*

/** UserSettings represents user settings
  *
  * @param hideEmail Privacy
  */
final case class UserSettings(
    description: Option[String] = None,
    @jsonField("diff_view_style") diffViewStyle: Option[String] = None,
    @jsonField("full_name") fullName: Option[String] = None,
    @jsonField("hide_activity") hideActivity: Option[Boolean] = None,
    @jsonField("hide_email") hideEmail: Option[Boolean] = None,
    language: Option[String] = None,
    location: Option[String] = None,
    theme: Option[String] = None,
    website: Option[String] = None
)

object UserSettings:
  given JsonCodec[UserSettings] = DeriveJsonCodec.gen[UserSettings]
