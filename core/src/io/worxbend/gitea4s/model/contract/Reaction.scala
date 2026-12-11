package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** Reaction contain one reaction
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.Reaction`.
  *
  * @param content The reaction content (e.g., emoji or reaction type)
  */
final case class Reaction(
    @jsonField("content") content: Option[String] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("user") user: Option[User] = None
)

object Reaction:
  given JsonCodec[Reaction] = DeriveJsonCodec.gen[Reaction]
