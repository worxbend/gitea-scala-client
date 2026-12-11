package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Email an email address belonging to a user
  *
  * @param primary Whether this is the primary email address
  * @param userId The unique identifier of the user who owns this email
  * @param username username of the user
  * @param verified Whether the email address has been verified
  */
final case class Email(
    email: Option[String] = None,
    primary: Option[Boolean] = None,
    @jsonField("user_id") userId: Option[Long] = None,
    username: Option[String] = None,
    verified: Option[Boolean] = None
)

object Email:
  given JsonCodec[Email] = DeriveJsonCodec.gen[Email]
