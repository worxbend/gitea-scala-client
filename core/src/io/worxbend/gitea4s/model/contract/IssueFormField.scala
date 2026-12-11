package io.worxbend.gitea4s.model.contract

import zio.json.*
import zio.json.ast.Json

/** IssueFormField represents a form field */
final case class IssueFormField(
    attributes: Option[Map[String, Json]] = None,
    id: Option[String] = None,
    `type`: Option[String] = None,
    validations: Option[Map[String, Json]] = None,
    visible: Option[List[String]] = None
)

object IssueFormField:
  given JsonCodec[IssueFormField] = DeriveJsonCodec.gen[IssueFormField]
