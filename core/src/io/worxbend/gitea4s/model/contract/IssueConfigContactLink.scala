package io.worxbend.gitea4s.model.contract

import zio.json.*

/** `IssueConfigContactLink` appears only nested inside other contract models. */
final case class IssueConfigContactLink(
    about: Option[String] = None,
    name: Option[String] = None,
    url: Option[String] = None
)

object IssueConfigContactLink:
  given JsonCodec[IssueConfigContactLink] = DeriveJsonCodec.gen[IssueConfigContactLink]
