package io.worxbend.gitea4s.model.contract

import zio.json.*

/** MarkupOption markup options
  *
  * @param Context URL path for rendering issue, media and file links Expected format:
  *   /subpath/{user}/{repo}/src/{branch, commit, tag}/{identifier/path}/{file/dir}
  * @param FilePath File path for detecting extension in file mode
  * @param Mode Mode to render (markdown, comment, wiki, file)
  * @param Text Text markup to render
  * @param Wiki Is it a wiki page? (use mode=wiki instead) Deprecated: true
  */
final case class MarkupOption(
    Context: Option[String] = None,
    FilePath: Option[String] = None,
    Mode: Option[String] = None,
    Text: Option[String] = None,
    Wiki: Option[Boolean] = None
)

object MarkupOption:
  given JsonCodec[MarkupOption] = DeriveJsonCodec.gen[MarkupOption]
