package io.worxbend.gitea4s.model.contract

import zio.json.*

/** IssueTemplate represents an issue template for a repository */
final case class IssueTemplate(
    about: Option[String] = None,
    assignees: Option[IssueTemplateStringSlice] = None,
    body: Option[List[IssueFormField]] = None,
    content: Option[String] = None,
    @jsonField("file_name") fileName: Option[String] = None,
    labels: Option[IssueTemplateStringSlice] = None,
    name: Option[String] = None,
    ref: Option[String] = None,
    title: Option[String] = None
)

object IssueTemplate:
  given JsonCodec[IssueTemplate] = DeriveJsonCodec.gen[IssueTemplate]
