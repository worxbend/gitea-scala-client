package io.worxbend.gitea4s.model.contract

import zio.json.*

/** ExternalWiki represents setting for external wiki
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.ExternalWiki`.
  *
  * @param externalWikiUrl URL of external wiki.
  */
final case class ExternalWiki(
    @jsonField("external_wiki_url") externalWikiUrl: Option[String] = None
)

object ExternalWiki:
  given JsonCodec[ExternalWiki] = DeriveJsonCodec.gen[ExternalWiki]
