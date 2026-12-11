package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** AddTimeOption options for adding time to an issue
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.AddTimeOption`.
  *
  * @param time time in seconds
  * @param userName username of the user who spent the time working on the issue (optional)
  */
final case class AddTimeOption(
    @jsonField("created") created: Option[Instant] = None,
    @jsonField("time") time: Long,
    @jsonField("user_name") userName: Option[String] = None
)

object AddTimeOption:
  given JsonCodec[AddTimeOption] = DeriveJsonCodec.gen[AddTimeOption]
