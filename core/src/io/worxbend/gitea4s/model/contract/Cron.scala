package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** Cron represents a Cron task
  *
  * @param execTimes The total number of times this cron task has been executed
  * @param name The name of the cron task
  * @param next The next scheduled execution time
  * @param prev The previous execution time
  * @param schedule The cron schedule expression (e.g., "0 0 * * *")
  */
final case class Cron(
    @jsonField("exec_times") execTimes: Option[Long] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("next") next: Option[Instant] = None,
    @jsonField("prev") prev: Option[Instant] = None,
    @jsonField("schedule") schedule: Option[String] = None
)

object Cron:
  given JsonCodec[Cron] = DeriveJsonCodec.gen[Cron]
