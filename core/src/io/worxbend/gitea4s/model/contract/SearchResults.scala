package io.worxbend.gitea4s.model.contract

import zio.json.*

/** SearchResults results of a successful search
  *
  * @param data Data contains the repository search results
  * @param ok OK indicates if the search was successful
  */
final case class SearchResults(
    data: Option[List[Repository]] = None,
    ok: Option[Boolean] = None
)

object SearchResults:
  given JsonCodec[SearchResults] = DeriveJsonCodec.gen[SearchResults]
