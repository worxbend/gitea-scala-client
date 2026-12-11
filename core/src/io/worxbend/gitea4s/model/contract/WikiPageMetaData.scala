package io.worxbend.gitea4s.model.contract

import zio.json.*

/** WikiPageMetaData wiki page meta information
  *
  * @param htmlUrl The HTML URL to view the wiki page
  * @param subUrl The sub URL path for the wiki page
  * @param title The title of the wiki page
  */
final case class WikiPageMetaData(
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("last_commit") lastCommit: Option[WikiCommit] = None,
    @jsonField("sub_url") subUrl: Option[String] = None,
    @jsonField("title") title: Option[String] = None
)

object WikiPageMetaData:
  given JsonCodec[WikiPageMetaData] = DeriveJsonCodec.gen[WikiPageMetaData]
