package io.worxbend.gitea4s.model.contract

import zio.json.*

/** ActionVariable return value of the query API
  *
  * @param data the value of the variable
  * @param description the description of the variable
  * @param name the name of the variable
  * @param ownerId the owner to which the variable belongs
  * @param repoId the repository to which the variable belongs
  */
final case class ActionVariable(
    @jsonField("data") data: Option[String] = None,
    @jsonField("description") description: Option[String] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("owner_id") ownerId: Option[Long] = None,
    @jsonField("repo_id") repoId: Option[Long] = None
)

object ActionVariable:
  given JsonCodec[ActionVariable] = DeriveJsonCodec.gen[ActionVariable]
