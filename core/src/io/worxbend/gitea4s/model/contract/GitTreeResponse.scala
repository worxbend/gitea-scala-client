package io.worxbend.gitea4s.model.contract

import zio.json.*

/** GitTreeResponse returns a git tree
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.GitTreeResponse`.
  *
  * @param page Page is the current page number for pagination
  * @param sha SHA is the tree object SHA
  * @param totalCount TotalCount is the total number of entries in the tree
  * @param tree Entries contains the tree entries (files and directories)
  * @param truncated Truncated indicates if the response was truncated due to size
  * @param url URL is the API URL for this tree
  */
final case class GitTreeResponse(
    @jsonField("page") page: Option[Long] = None,
    @jsonField("sha") sha: Option[String] = None,
    @jsonField("total_count") totalCount: Option[Long] = None,
    @jsonField("tree") tree: Option[List[GitEntry]] = None,
    @jsonField("truncated") truncated: Option[Boolean] = None,
    @jsonField("url") url: Option[String] = None
)

object GitTreeResponse:
  given JsonCodec[GitTreeResponse] = DeriveJsonCodec.gen[GitTreeResponse]
