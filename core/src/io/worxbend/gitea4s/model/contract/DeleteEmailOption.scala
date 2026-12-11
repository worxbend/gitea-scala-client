package io.worxbend.gitea4s.model.contract

import zio.json.*

/** DeleteEmailOption options when deleting email addresses
  *
  * @param emails email addresses to delete
  */
final case class DeleteEmailOption(
    @jsonField("emails") emails: Option[List[String]] = None
)

object DeleteEmailOption:
  given JsonCodec[DeleteEmailOption] = DeriveJsonCodec.gen[DeleteEmailOption]
