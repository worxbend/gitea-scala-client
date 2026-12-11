package io.worxbend.gitea4s.model.contract

import zio.json.*

final case class IssueConfigContactLink(
    about: Option[String] = None,
    name: Option[String] = None,
    url: Option[String] = None
)

object IssueConfigContactLink:
  given JsonCodec[IssueConfigContactLink] = DeriveJsonCodec.gen[IssueConfigContactLink]
