package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** Comment represents a comment on a commit or issue
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.Comment`.
  *
  * @param assets Attachments contains files attached to the comment
  * @param body Body contains the comment text content
  * @param htmlUrl HTMLURL is the web URL for viewing the comment
  * @param id ID is the unique identifier for the comment
  * @param issueUrl IssueURL is the API URL for the issue
  * @param originalAuthor OriginalAuthor is the original author name (for imported comments)
  * @param originalAuthorId OriginalAuthorID is the original author ID (for imported comments)
  * @param pullRequestUrl PRURL is the API URL for the pull request (if applicable)
  */
final case class Comment(
    @jsonField("assets") assets: Option[List[Attachment]] = None,
    @jsonField("body") body: Option[String] = None,
    @jsonField("created_at") createdAt: Option[Instant] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("id") id: Option[Long] = None,
    @jsonField("issue_url") issueUrl: Option[String] = None,
    @jsonField("original_author") originalAuthor: Option[String] = None,
    @jsonField("original_author_id") originalAuthorId: Option[Long] = None,
    @jsonField("pull_request_url") pullRequestUrl: Option[String] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    @jsonField("user") user: Option[User] = None
)

object Comment:
  given JsonCodec[Comment] = DeriveJsonCodec.gen[Comment]
