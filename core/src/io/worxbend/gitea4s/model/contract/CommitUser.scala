package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Hand-written counterpart: `io.worxbend.gitea4s.model.CommitUser`.
  *
  * @param date Date is the commit date in string format
  * @param name Name is the person's name
  */
final case class CommitUser(
    @jsonField("date") date: Option[String] = None,
    @jsonField("email") email: Option[String] = None,
    @jsonField("name") name: Option[String] = None
)

object CommitUser:
  given JsonCodec[CommitUser] = DeriveJsonCodec.gen[CommitUser]
