package io.worxbend.gitea4s.model.contract

import zio.json.*

/** EditGitHookOption options when modifying one Git hook
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.EditGitHookOption`.
  *
  * @param content Content is the new script content for the hook
  */
final case class EditGitHookOption(
    @jsonField("content") content: Option[String] = None
)

object EditGitHookOption:
  given JsonCodec[EditGitHookOption] = DeriveJsonCodec.gen[EditGitHookOption]
