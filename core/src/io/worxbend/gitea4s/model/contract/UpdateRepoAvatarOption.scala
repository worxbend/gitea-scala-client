package io.worxbend.gitea4s.model.contract

import zio.json.*

/** UpdateRepoAvatarUserOption options when updating the repo avatar
  *
  * @param image image must be base64 encoded
  */
final case class UpdateRepoAvatarOption(
    @jsonField("image") image: Option[String] = None
)

object UpdateRepoAvatarOption:
  given JsonCodec[UpdateRepoAvatarOption] = DeriveJsonCodec.gen[UpdateRepoAvatarOption]
