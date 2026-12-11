package io.worxbend.gitea4s.model

import zio.json.*

final case class GitHook(
    content: Option[String] = None,
    @jsonField("is_active") isActive: Option[Boolean] = None,
    name: Option[String] = None
)

object GitHook:
  given JsonCodec[GitHook] = DeriveJsonCodec.gen[GitHook]

final case class EditGitHookOption(content: Option[String] = None)

object EditGitHookOption:
  given JsonCodec[EditGitHookOption] = DeriveJsonCodec.gen[EditGitHookOption]
