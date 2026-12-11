package io.worxbend.gitea4s.model.contract

import zio.json.*

/** GitHook represents a Git repository hook
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.GitHook`.
  *
  * @param content Content contains the script content of the hook
  * @param isActive IsActive indicates if the hook is active
  * @param name Name is the name of the Git hook
  */
final case class GitHook(
    @jsonField("content") content: Option[String] = None,
    @jsonField("is_active") isActive: Option[Boolean] = None,
    @jsonField("name") name: Option[String] = None
)

object GitHook:
  given JsonCodec[GitHook] = DeriveJsonCodec.gen[GitHook]
