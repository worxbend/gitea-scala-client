package io.worxbend.gitea4s.http

import zio.Chunk

/** Filters for `GET /repos/{owner}/{repo}/archive/{archive}`.
  *
  * @param path paths to include, each sent as a repeated `path` value; empty sends none and archives the whole tree
  */
final case class ArchiveParams(
    path: Chunk[String] = Chunk.empty
)

object ArchiveParams:
  val default: ArchiveParams = ArchiveParams()
