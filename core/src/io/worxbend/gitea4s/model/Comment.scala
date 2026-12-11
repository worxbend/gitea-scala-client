package io.worxbend.gitea4s.model

import java.time.Instant

import zio.json.*

final case class Comment(
    id: Option[Long] = None,
    body: Option[String] = None,
    user: Option[User] = None,
    @jsonField("issue_url") issueUrl: Option[String] = None,
    @jsonField("pull_request_url") pullRequestUrl: Option[String] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    assets: Option[List[contract.Attachment]] = None,
    @jsonField("original_author") originalAuthor: Option[String] = None,
    @jsonField("original_author_id") originalAuthorId: Option[Long] = None
)

object Comment:
  given JsonCodec[Comment] = DeriveJsonCodec.gen[Comment]

final case class CreateIssueComment(
    body: String
)

object CreateIssueComment:
  given JsonCodec[CreateIssueComment] = DeriveJsonCodec.gen[CreateIssueComment]

final case class EditIssueComment(
    body: String
)

object EditIssueComment:
  given JsonCodec[EditIssueComment] = DeriveJsonCodec.gen[EditIssueComment]

final case class EditReactionOption(
    content: String
)

object EditReactionOption:
  given JsonCodec[EditReactionOption] = DeriveJsonCodec.gen[EditReactionOption]

final case class Reaction(
    content: Option[String] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    user: Option[User] = None
)

object Reaction:
  given JsonCodec[Reaction] = DeriveJsonCodec.gen[Reaction]
