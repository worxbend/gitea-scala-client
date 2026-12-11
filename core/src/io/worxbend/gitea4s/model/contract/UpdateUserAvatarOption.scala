package io.worxbend.gitea4s.model.contract

import zio.json.*

/** UpdateUserAvatarUserOption options when updating the user avatar
  *
  * @param image image must be base64 encoded
  */
final case class UpdateUserAvatarOption(
    @jsonField("image") image: Option[String] = None
)

object UpdateUserAvatarOption:
  given JsonCodec[UpdateUserAvatarOption] = DeriveJsonCodec.gen[UpdateUserAvatarOption]
