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
    @jsonField("Context") Context: Option[String] = None,
    @jsonField("FilePath") FilePath: Option[String] = None,
    @jsonField("Mode") Mode: Option[String] = None,
    @jsonField("Text") Text: Option[String] = None,
    @jsonField("Wiki") Wiki: Option[Boolean] = None
)

object MarkupOption:
  given JsonCodec[MarkupOption] = DeriveJsonCodec.gen[MarkupOption]
