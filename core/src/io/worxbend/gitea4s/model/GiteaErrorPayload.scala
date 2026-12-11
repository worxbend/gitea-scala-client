package io.worxbend.gitea4s.model

import zio.json.*

/** Gitea's JSON error envelope.
  *
  * A present, non-blank `message` becomes the message of a 4xx `GiteaError`. Otherwise the message comes from the
  * `message` response header, then the status text, then `HTTP <code>`. Whichever wins is capped at
  * [[io.worxbend.gitea4s.error.GiteaError.maxBodyChars GiteaError.maxBodyChars]] characters.
  * `url` is kept for callers; the client does not read it.
  */
final case class GiteaErrorPayload(
    message: Option[String] = None,
    url: Option[String] = None
)

object GiteaErrorPayload:
  given JsonCodec[GiteaErrorPayload] = DeriveJsonCodec.gen[GiteaErrorPayload]
