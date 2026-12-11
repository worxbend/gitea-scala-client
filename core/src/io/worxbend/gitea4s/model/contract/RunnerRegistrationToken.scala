package io.worxbend.gitea4s.model.contract

import zio.json.*

/** RunnerRegistrationToken is the token a Gitea Actions runner registers with
  *
  * Required on the wire: `token`. Construct with named arguments; optional fields default to `None` and are omitted
  * from the JSON.
  *
  * @param token The registration token
  */
final case class RunnerRegistrationToken(
    token: String
):
  override def toString: String = "RunnerRegistrationToken(<redacted>)"

object RunnerRegistrationToken:
  given JsonCodec[RunnerRegistrationToken] = DeriveJsonCodec.gen[RunnerRegistrationToken]
