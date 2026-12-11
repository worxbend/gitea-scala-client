package io.worxbend.gitea4s.model.contract

import zio.json.*

/** AnnotatedTag represents an annotated tag
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.AnnotatedTag`.
  *
  * @param message The message associated with the annotated tag
  * @param sha The SHA hash of the annotated tag
  * @param tag The name of the annotated tag
  * @param url The URL to access the annotated tag
  */
final case class AnnotatedTag(
    message: Option[String] = None,
    `object`: Option[AnnotatedTagObject] = None,
    sha: Option[String] = None,
    tag: Option[String] = None,
    tagger: Option[CommitUser] = None,
    url: Option[String] = None,
    verification: Option[PayloadCommitVerification] = None
)

object AnnotatedTag:
  given JsonCodec[AnnotatedTag] = DeriveJsonCodec.gen[AnnotatedTag]
