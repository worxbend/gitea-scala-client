package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** CreatePullRequestOption options when creating a pull request
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.CreatePullRequestOption`.
  *
  * @param allowMaintainerEdit Whether maintainers can edit the pull request
  * @param assignee The primary assignee username
  * @param assignees The list of assignee usernames
  * @param base The base branch for the pull request
  * @param body The description body of the pull request
  * @param head The head branch for the pull request, it could be a branch name on the base repository or a form like
  *   `<username>:<branch>` which refers to the user's fork repository's branch.
  * @param labels The list of label IDs to assign to the pull request
  * @param milestone The milestone ID to assign to the pull request
  * @param reviewers The list of reviewer usernames
  * @param teamReviewers The list of team reviewer names
  * @param title The title of the pull request
  */
final case class CreatePullRequestOption(
    @jsonField("allow_maintainer_edit") allowMaintainerEdit: Option[Boolean] = None,
    @jsonField("assignee") assignee: Option[String] = None,
    @jsonField("assignees") assignees: Option[List[String]] = None,
    @jsonField("base") base: Option[String] = None,
    @jsonField("body") body: Option[String] = None,
    @jsonField("due_date") dueDate: Option[Instant] = None,
    @jsonField("head") head: Option[String] = None,
    @jsonField("labels") labels: Option[List[Long]] = None,
    @jsonField("milestone") milestone: Option[Long] = None,
    @jsonField("reviewers") reviewers: Option[List[String]] = None,
    @jsonField("team_reviewers") teamReviewers: Option[List[String]] = None,
    @jsonField("title") title: Option[String] = None
)

object CreatePullRequestOption:
  given JsonCodec[CreatePullRequestOption] = DeriveJsonCodec.gen[CreatePullRequestOption]
