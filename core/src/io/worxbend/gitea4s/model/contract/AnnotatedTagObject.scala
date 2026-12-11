package io.worxbend.gitea4s.model.contract

import zio.json.*

/** AnnotatedTagObject contains meta information of the tag object
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.AnnotatedTagObject`.
  *
  * @param sha The SHA hash of the tagged object
  * @param type The type of the tagged object (e.g., commit, tree)
  * @param url The URL to access the tagged object
  */
final case class AnnotatedTagObject(
    @jsonField("sha") sha: Option[String] = None,
    @jsonField("type") `type`: Option[String] = None,
    @jsonField("url") url: Option[String] = None
)

object AnnotatedTagObject:
  given JsonCodec[AnnotatedTagObject] = DeriveJsonCodec.gen[AnnotatedTagObject]
