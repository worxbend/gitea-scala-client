package io.worxbend.gitea4s.model.contract

import zio.json.*

/** GitignoreTemplateInfo name and text of a gitignore template
  *
  * @param name Name is the name of the gitignore template
  * @param source Source contains the content of the gitignore template
  */
final case class GitignoreTemplateInfo(
    name: Option[String] = None,
    source: Option[String] = None
)

object GitignoreTemplateInfo:
  given JsonCodec[GitignoreTemplateInfo] = DeriveJsonCodec.gen[GitignoreTemplateInfo]
