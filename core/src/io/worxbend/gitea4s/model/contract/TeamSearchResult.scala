package io.worxbend.gitea4s.model.contract

import zio.json.*

/** The `{data, ok}` envelope of `GET /orgs/{org}/teams/search`.
  *
  * The Gitea spec declares this response inline rather than as a definition, so the model is hand-written.
  *
  * @param data teams matching the search query
  * @param ok whether the search succeeded
  */
final case class TeamSearchResult(data: Option[List[Team]] = None, ok: Option[Boolean] = None)

object TeamSearchResult:
  given JsonCodec[TeamSearchResult] = DeriveJsonCodec.gen[TeamSearchResult]
