package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateForkOption options for creating a fork
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.CreateForkOption`.
  *
  * @param name name of the forked repository
  * @param organization organization name, if forking into an organization
  */
final case class CreateForkOption(
    @jsonField("name") name: Option[String] = None,
    @jsonField("organization") organization: Option[String] = None
)

object CreateForkOption:
  given JsonCodec[CreateForkOption] = DeriveJsonCodec.gen[CreateForkOption]
