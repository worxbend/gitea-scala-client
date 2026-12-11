package io.worxbend.gitea4s.model.contract

import zio.json.*

/** APIError is an api error with a message
  *
  * @param message Message contains the error description
  * @param url URL contains the documentation URL for this error
  */
final case class APIError(
    @jsonField("message") message: Option[String] = None,
    @jsonField("url") url: Option[String] = None
)

object APIError:
  given JsonCodec[APIError] = DeriveJsonCodec.gen[APIError]
