package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** Read or sent by `orgListActivityFeeds`, `repoListActivityFeeds`, `orgListTeamActivityFeeds`,
  * `userListActivityFeeds`.
  *
  * @param actUserId The ID of the user who performed the action
  * @param commentId The ID of the comment associated with the activity (if applicable)
  * @param content Additional content or details about the activity
  * @param created The date and time when the activity occurred
  * @param id The unique identifier of the activity
  * @param isPrivate Whether this activity is from a private repository
  * @param opType the type of action. Allowed values: `create_repo`, `rename_repo`, `star_repo`, `watch_repo`,
  *   `commit_repo`, `create_issue`, `create_pull_request`, `transfer_repo`, `push_tag`, `comment_issue`,
  *   `merge_pull_request`, `close_issue`, `reopen_issue`, `close_pull_request`, `reopen_pull_request`, `delete_tag`,
  *   `delete_branch`, `mirror_sync_push`, `mirror_sync_create`, `mirror_sync_delete`, `approve_pull_request`,
  *   `reject_pull_request`, `comment_pull`, `publish_release`, `pull_review_dismissed`,
  *   `pull_request_ready_for_review`, `auto_merge_pull_request`.
  * @param refName The name of the git reference (branch/tag) associated with the activity
  * @param repoId The ID of the repository associated with the activity
  * @param userId The ID of the user who receives/sees this activity
  */
final case class Activity(
    @jsonField("act_user") actUser: Option[User] = None,
    @jsonField("act_user_id") actUserId: Option[Long] = None,
    comment: Option[Comment] = None,
    @jsonField("comment_id") commentId: Option[Long] = None,
    content: Option[String] = None,
    created: Option[Instant] = None,
    id: Option[Long] = None,
    @jsonField("is_private") isPrivate: Option[Boolean] = None,
    @jsonField("op_type") opType: Option[String] = None,
    @jsonField("ref_name") refName: Option[String] = None,
    repo: Option[Repository] = None,
    @jsonField("repo_id") repoId: Option[Long] = None,
    @jsonField("user_id") userId: Option[Long] = None
)

object Activity:
  given JsonCodec[Activity] = DeriveJsonCodec.gen[Activity]
