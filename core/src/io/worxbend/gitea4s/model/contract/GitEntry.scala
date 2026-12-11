package io.worxbend.gitea4s.model.contract

import zio.json.*

/** GitEntry represents a git tree
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.GitEntry`.
  *
  * @param mode Mode is the file mode (permissions)
  * @param path Path is the file or directory path
  * @param sha SHA is the Git object SHA
  * @param size Size is the file size in bytes
  * @param type Type indicates if this is a file, directory, or symlink
  * @param url URL is the API URL for this tree entry
  */
final case class GitEntry(
    @jsonField("mode") mode: Option[String] = None,
    @jsonField("path") path: Option[String] = None,
    @jsonField("sha") sha: Option[String] = None,
    @jsonField("size") size: Option[Long] = None,
    @jsonField("type") `type`: Option[String] = None,
    @jsonField("url") url: Option[String] = None
)

object GitEntry:
  given JsonCodec[GitEntry] = DeriveJsonCodec.gen[GitEntry]
