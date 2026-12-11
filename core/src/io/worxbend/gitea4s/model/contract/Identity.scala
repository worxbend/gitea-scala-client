package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Identity for a person's identity like an author or committer
  *
  * @param name Name is the person's name
  */
final case class Identity(
    @jsonField("email") email: Option[String] = None,
    @jsonField("name") name: Option[String] = None
)

object Identity:
  given JsonCodec[Identity] = DeriveJsonCodec.gen[Identity]
