package io.worxbend.gitea4s.model.contract

import zio.json.*

/** PayloadUser represents the author or committer of a commit
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.PayloadUser`.
  *
  * @param name Full name of the commit author
  * @param username username of the user
  */
final case class PayloadUser(
    email: Option[String] = None,
    name: Option[String] = None,
    username: Option[String] = None
)

object PayloadUser:
  given JsonCodec[PayloadUser] = DeriveJsonCodec.gen[PayloadUser]
