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
    @jsonField("email") email: Option[String] = None,
    @jsonField("primary") primary: Option[Boolean] = None,
    @jsonField("user_id") userId: Option[Long] = None,
    @jsonField("username") username: Option[String] = None,
    @jsonField("verified") verified: Option[Boolean] = None
)

object Email:
  given JsonCodec[Email] = DeriveJsonCodec.gen[Email]
