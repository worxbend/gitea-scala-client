package io.worxbend.gitea4s.model.contract

import zio.json.*

/** Read or sent by `repoValidateIssueConfig`. */
final case class IssueConfigValidation(
    message: Option[String] = None,
    valid: Option[Boolean] = None
)

object IssueConfigValidation:
  given JsonCodec[IssueConfigValidation] = DeriveJsonCodec.gen[IssueConfigValidation]
