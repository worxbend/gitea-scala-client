package io.worxbend.gitea4s.api

import io.worxbend.gitea4s.api.generated.IssuesOperations
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.{
  IssueCommentListParams,
  IssueListParams,
  IssueTrackedTimeListParams,
  RepositoryCommentListParams
}
import io.worxbend.gitea4s.model.{
  AddTimeOption,
  AttachmentUpload,
  Comment,
  CreateIssue,
  EditDeadlineOption,
  EditIssueComment,
  EditIssue,
  EditReactionOption,
  Issue,
  IssueDeadline,
  Label,
  LockIssueOption,
  IssueMeta,
  IssueState,
  Reaction,
  TrackedTime,
  User,
  WatchInfo,
  contract
}
import zio.{Chunk, IO}
import zio.stream.ZStream

/** Issue operations, reached through `client.issues`: issues and their
  * comments, labels, reactions, subscriptions, dependencies, locking, deadlines,
  * tracked time, and stopwatches.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a
  * non-success status, on a transport failure or timeout, and on a body that does not decode.
  * A GET or HEAD that fails with a retryable error is retried up to `GiteaConfig.maxRetries`
  * times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set: a transient
  * transport failure, a 429, or a 500/502/503/504. Other methods are sent once.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a
  * `GiteaError`.
  *
  * Methods returning `ZStream` page through the collection lazily: one request
  * per page, starting at `params.page` (the first page when absent or when the
  * method takes no params), stopping on an empty page or when the server
  * reports no next page. Each page is a separate read of a live collection, so
  * concurrent writes can make an item repeat or be skipped.
  *
  * Methods returning `Chunk` issue one request and return that single response; they do not follow further pages, even
  * when they take `page` and `limit`.
  *
  * Implement this trait for test doubles only; see the implementation policy in [[io.worxbend.gitea4s.GiteaClient]].
  */
trait IssuesApi extends IssuesOperations:
  /** Uploads an attachment to issue comment `id`. `POST /repos/{owner}/{repo}/issues/comments/{id}/assets`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param id numeric comment ID (not the issue index used by [[createIssueAttachment]])
    * @param upload attachment file name and byte payload
    * @param name optional attachment name overriding `upload.fileName`
    */
  def createCommentAttachment(
      owner: String,
      repo: String,
      id: Long,
      upload: AttachmentUpload,
      name: Option[String] = None
  ): IO[GiteaError, contract.Attachment]

  /** Uploads an attachment to issue `index`. `POST /repos/{owner}/{repo}/issues/{index}/assets`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number (not a comment ID as on [[createCommentAttachment]])
    * @param upload attachment file name and byte payload
    * @param name optional attachment name overriding `upload.fileName`
    */
  def createIssueAttachment(
      owner: String,
      repo: String,
      index: Long,
      upload: AttachmentUpload,
      name: Option[String] = None
  ): IO[GiteaError, contract.Attachment]

  /** Adds assignees to an issue. `POST /repos/{owner}/{repo}/issues/{index}/assignees`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    * @param assignees usernames to assign to the issue
    */
  def addAssignees(owner: String, repo: String, index: Long, assignees: Chunk[String]): IO[GiteaError, Issue]

  /** Removes assignees from an issue. `DELETE /repos/{owner}/{repo}/issues/{index}/assignees`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    * @param assignees usernames to unassign from the issue
    */
  def removeAssignees(owner: String, repo: String, index: Long, assignees: Chunk[String]): IO[GiteaError, Issue]

  /** Checks whether `assignee` is assigned to issue `index`.
    * `GET /repos/{owner}/{repo}/issues/{index}/assignees/{assignee}`.
    *
    * Answers through the status code: `true` on 204, `false` on 404. Gitea
    * also returns 404 for a missing or invisible repository or issue, so `false` may
    * mean that instead. Any other status fails with the mapped
    * `GiteaError`. Callers who must tell these cases apart should check that
    * the repository or issue exists first.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    * @param assignee username to check
    */
  def isAssignee(owner: String, repo: String, index: Long, assignee: String): IO[GiteaError, Boolean]

  /** Fetches a single issue by number. `GET /repos/{owner}/{repo}/issues/{index}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    */
  def get(owner: String, repo: String, index: Long): IO[GiteaError, Issue]

  /** Streams issues in a repository. `GET /repos/{owner}/{repo}/issues`.
    *
    * Pages lazily starting at `params.page` (page 1 when absent), stopping on an empty page or when the server reports
    * no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param params optional state, label, query, issue type, milestone, time-range, user, and page filters
    */
  def list(
      owner: String,
      repo: String,
      params: IssueListParams = IssueListParams.default
  ): ZStream[Any, GiteaError, Issue]

  /** Lists pinned issues in a repository. `GET /repos/{owner}/{repo}/issues/pinned`.
    *
    * Issues one request and returns a `Chunk` of pinned issues (the endpoint is not paginated).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def pinned(owner: String, repo: String): IO[GiteaError, Chunk[Issue]]

  /** Creates a new issue. `POST /repos/{owner}/{repo}/issues`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param body issue creation options
    */
  def create(owner: String, repo: String, body: CreateIssue): IO[GiteaError, Issue]

  /** Permanently deletes an issue. `DELETE /repos/{owner}/{repo}/issues/{index}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    */
  def delete(owner: String, repo: String, index: Long): IO[GiteaError, Unit]

  /** Pins an issue in the repository. `POST /repos/{owner}/{repo}/issues/{index}/pin`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    */
  def pin(owner: String, repo: String, index: Long): IO[GiteaError, Unit]

  /** Unpins an issue in the repository. `DELETE /repos/{owner}/{repo}/issues/{index}/pin`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    */
  def unpin(owner: String, repo: String, index: Long): IO[GiteaError, Unit]

  /** Moves a pinned issue to a new display position. `PATCH /repos/{owner}/{repo}/issues/{index}/pin/{position}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    * @param position target 1-based pin position
    */
  def movePin(owner: String, repo: String, index: Long, position: Long): IO[GiteaError, Unit]

  /** Updates an existing issue. `PATCH /repos/{owner}/{repo}/issues/{index}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    * @param body fields to update on the issue
    */
  def edit(owner: String, repo: String, index: Long, body: EditIssue): IO[GiteaError, Issue]

  /** Closes issue `index` via `PATCH /repos/{owner}/{repo}/issues/{index}` (delegating to [[edit]] with
    * `IssueState.Closed`).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    */
  def close(owner: String, repo: String, index: Long): IO[GiteaError, Issue] =
    edit(owner, repo, index, EditIssue(state = Some(IssueState.Closed)))

  /** Lists labels attached to an issue. `GET /repos/{owner}/{repo}/issues/{index}/labels`.
    *
    * Issues one request and returns a `Chunk` of labels on the issue (the endpoint is not paginated).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    */
  def labels(owner: String, repo: String, index: Long): IO[GiteaError, Chunk[Label]]

  /** Replaces all labels on an issue. `PUT /repos/{owner}/{repo}/issues/{index}/labels`.
    *
    * Issues one request and returns the resulting `Chunk` of labels.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    * @param labels numeric label IDs to set on the issue
    */
  def replaceLabels(owner: String, repo: String, index: Long, labels: Chunk[Long]): IO[GiteaError, Chunk[Label]]

  /** Adds labels to an issue. `POST /repos/{owner}/{repo}/issues/{index}/labels`.
    *
    * Issues one request and returns the resulting `Chunk` of labels on the issue.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    * @param labels numeric label IDs to add
    */
  def addLabels(owner: String, repo: String, index: Long, labels: Chunk[Long]): IO[GiteaError, Chunk[Label]]

  /** Removes all labels from an issue. `DELETE /repos/{owner}/{repo}/issues/{index}/labels`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    */
  def clearLabels(owner: String, repo: String, index: Long): IO[GiteaError, Unit]

  /** Removes a single label from an issue. `DELETE /repos/{owner}/{repo}/issues/{index}/labels/{id}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    * @param id numeric label ID
    */
  def removeLabel(owner: String, repo: String, index: Long, id: Long): IO[GiteaError, Unit]

  /** Locks conversation on an issue. `PUT /repos/{owner}/{repo}/issues/{index}/lock`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    * @param body optional lock reason
    */
  def lock(owner: String, repo: String, index: Long, body: LockIssueOption): IO[GiteaError, Unit]

  /** Unlocks conversation on an issue. `DELETE /repos/{owner}/{repo}/issues/{index}/lock`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    */
  def unlock(owner: String, repo: String, index: Long): IO[GiteaError, Unit]

  /** Sets or clears the due date on an issue. `POST /repos/{owner}/{repo}/issues/{index}/deadline`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    * @param body deadline timestamp payload
    */
  def editDeadline(owner: String, repo: String, index: Long, body: EditDeadlineOption): IO[GiteaError, IssueDeadline]

  /** POSTs a new comment with text `body` on issue or pull request `index`.
    * `POST /repos/{owner}/{repo}/issues/{index}/comments`.
    *
    * The overload `comment(owner, repo, id)` without `body` instead GETs an
    * existing comment by its id; prefer [[createComment]], which names the write.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue or pull request number
    * @param body comment text
    */
  def comment(owner: String, repo: String, index: Long, body: String): IO[GiteaError, Comment]

  /** POSTs a new comment with text `body` on issue or pull request `index`.
    * `POST /repos/{owner}/{repo}/issues/{index}/comments`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue or pull request number
    * @param body comment text
    */
  def createComment(owner: String, repo: String, index: Long, body: String): IO[GiteaError, Comment] =
    comment(owner, repo, index, body)

  /** Fetches comments on issue `index` in a single-page request returning `Chunk[Comment]`
    * (`GET /repos/{owner}/{repo}/issues/{index}/comments`; the endpoint is not paginated; for repository-wide paged
    * comments, see [[repositoryComments]]).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    * @param params optional `since` and `before` time filters
    */
  def comments(
      owner: String,
      repo: String,
      index: Long,
      params: IssueCommentListParams = IssueCommentListParams.default
  ): IO[GiteaError, Chunk[Comment]]

  /** Streams issue comments across the entire repository. `GET /repos/{owner}/{repo}/issues/comments`.
    *
    * Pages lazily starting at `params.page` (page 1 when absent), stopping on an empty page or when the server reports
    * no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param params optional `since`, `before`, and page filters
    */
  def repositoryComments(
      owner: String,
      repo: String,
      params: RepositoryCommentListParams = RepositoryCommentListParams.default
  ): ZStream[Any, GiteaError, Comment]

  /** GETs the existing comment `id` (`GET /repos/{owner}/{repo}/issues/comments/{id}`); to post a new comment use
    * [[createComment]].
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param id numeric comment ID (not an issue index)
    */
  def comment(owner: String, repo: String, id: Long): IO[GiteaError, Comment]

  /** Edits an existing issue comment. `PATCH /repos/{owner}/{repo}/issues/comments/{id}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param id numeric comment ID
    * @param body updated comment body
    */
  def editComment(owner: String, repo: String, id: Long, body: EditIssueComment): IO[GiteaError, Comment]

  /** Deletes an issue comment. `DELETE /repos/{owner}/{repo}/issues/comments/{id}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param id numeric comment ID
    */
  def deleteComment(owner: String, repo: String, id: Long): IO[GiteaError, Unit]

  /** Lists reactions on an issue comment. `GET /repos/{owner}/{repo}/issues/comments/{id}/reactions`.
    *
    * Issues one request and returns a `Chunk` of reactions (the endpoint is not paginated).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param id numeric comment ID
    */
  def commentReactions(owner: String, repo: String, id: Long): IO[GiteaError, Chunk[Reaction]]

  /** Adds a reaction to an issue comment. `POST /repos/{owner}/{repo}/issues/comments/{id}/reactions`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param id numeric comment ID
    * @param body reaction content
    */
  def reactToComment(owner: String, repo: String, id: Long, body: EditReactionOption): IO[GiteaError, Reaction]

  /** Removes a reaction from an issue comment. `DELETE /repos/{owner}/{repo}/issues/comments/{id}/reactions`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param id numeric comment ID
    * @param body reaction content to remove
    */
  def deleteCommentReaction(owner: String, repo: String, id: Long, body: EditReactionOption): IO[GiteaError, Unit]

  /** Streams the issues that issue `index` blocks: `GET /repos/{owner}/{repo}/issues/{index}/blocks`.
    * "`index` blocks X" is the same relation as "X depends on `index`"; see [[dependencies]].
    *
    * Pages lazily from page 1 using `GiteaConfig.pageSize` as `limit`, stopping on an empty page or when the server
    * reports no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index blocking issue number
    */
  def blocks(owner: String, repo: String, index: Long): ZStream[Any, GiteaError, Issue]

  /** Makes issue `index` block `blockedIssue`: `POST /repos/{owner}/{repo}/issues/{index}/blocks`.
    * Same relation as `blockedIssue` depending on `index`; see [[addDependency]].
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index blocking issue number
    * @param blockedIssue target issue to mark as blocked
    */
  def block(owner: String, repo: String, index: Long, blockedIssue: IssueMeta): IO[GiteaError, Issue]

  /** Stops issue `index` blocking `blockedIssue`: `DELETE /repos/{owner}/{repo}/issues/{index}/blocks`.
    * Same relation as `blockedIssue` depending on `index`; see [[removeDependency]].
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index blocking issue number
    * @param blockedIssue target issue to unblock
    */
  def unblock(owner: String, repo: String, index: Long, blockedIssue: IssueMeta): IO[GiteaError, Issue]

  /** Streams the issues that issue `index` depends on, i.e. the issues blocking it:
    * `GET /repos/{owner}/{repo}/issues/{index}/dependencies`. See [[blocks]] for the other direction.
    *
    * Pages lazily from page 1 using `GiteaConfig.pageSize` as `limit`, stopping on an empty page or when the server
    * reports no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index dependent issue number
    */
  def dependencies(owner: String, repo: String, index: Long): ZStream[Any, GiteaError, Issue]

  /** Makes issue `index` depend on `dependency`: `POST /repos/{owner}/{repo}/issues/{index}/dependencies`.
    * Same relation as `dependency` blocking `index`; see [[block]].
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index dependent issue number
    * @param dependency issue that `index` depends on
    */
  def addDependency(owner: String, repo: String, index: Long, dependency: IssueMeta): IO[GiteaError, Issue]

  /** Stops issue `index` depending on `dependency`: `DELETE /repos/{owner}/{repo}/issues/{index}/dependencies`.
    * Same relation as `dependency` blocking `index`; see [[unblock]].
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index dependent issue number
    * @param dependency issue to remove as a dependency
    */
  def removeDependency(owner: String, repo: String, index: Long, dependency: IssueMeta): IO[GiteaError, Issue]

  /** Streams reactions on an issue. `GET /repos/{owner}/{repo}/issues/{index}/reactions`.
    *
    * Pages lazily from page 1 using `GiteaConfig.pageSize` as `limit`, stopping on an empty page or when the server
    * reports no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    */
  def reactions(owner: String, repo: String, index: Long): ZStream[Any, GiteaError, Reaction]

  /** Adds a reaction to an issue. `POST /repos/{owner}/{repo}/issues/{index}/reactions`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    * @param body reaction content
    */
  def react(owner: String, repo: String, index: Long, body: EditReactionOption): IO[GiteaError, Reaction]

  /** Removes a reaction from an issue. `DELETE /repos/{owner}/{repo}/issues/{index}/reactions`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    * @param body reaction content to remove
    */
  def deleteReaction(owner: String, repo: String, index: Long, body: EditReactionOption): IO[GiteaError, Unit]

  /** Streams users subscribed to an issue. `GET /repos/{owner}/{repo}/issues/{index}/subscriptions`.
    *
    * Pages lazily from page 1 using `GiteaConfig.pageSize` as `limit`, stopping on an empty page or when the server
    * reports no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    */
  def subscribers(owner: String, repo: String, index: Long): ZStream[Any, GiteaError, User]

  /** Checks whether the authenticated user is subscribed to an issue.
    * `GET /repos/{owner}/{repo}/issues/{index}/subscriptions/check`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    */
  def subscription(owner: String, repo: String, index: Long): IO[GiteaError, WatchInfo]

  /** Subscribes `user` to an issue. `PUT /repos/{owner}/{repo}/issues/{index}/subscriptions/{user}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    * @param user username to subscribe
    */
  def subscribe(owner: String, repo: String, index: Long, user: String): IO[GiteaError, Unit]

  /** Unsubscribes `user` from an issue. `DELETE /repos/{owner}/{repo}/issues/{index}/subscriptions/{user}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    * @param user username to unsubscribe
    */
  def unsubscribe(owner: String, repo: String, index: Long, user: String): IO[GiteaError, Unit]

  /** Streams tracked time entries on an issue. `GET /repos/{owner}/{repo}/issues/{index}/times`.
    *
    * Pages lazily starting at `params.page` (page 1 when absent), stopping on an empty page or when the server reports
    * no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    * @param params optional user, `since`, `before`, and page filters
    */
  def trackedTimes(
      owner: String,
      repo: String,
      index: Long,
      params: IssueTrackedTimeListParams = IssueTrackedTimeListParams.default
  ): ZStream[Any, GiteaError, TrackedTime]

  /** Logs tracked time on an issue. `POST /repos/{owner}/{repo}/issues/{index}/times`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    * @param body tracked time entry to add
    */
  def addTrackedTime(owner: String, repo: String, index: Long, body: AddTimeOption): IO[GiteaError, TrackedTime]

  /** Deletes all tracked time entries on an issue. `DELETE /repos/{owner}/{repo}/issues/{index}/times`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    */
  def resetTrackedTime(owner: String, repo: String, index: Long): IO[GiteaError, Unit]

  /** Deletes a single tracked time entry from an issue. `DELETE /repos/{owner}/{repo}/issues/{index}/times/{id}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    * @param id numeric tracked time entry ID
    */
  def deleteTrackedTime(owner: String, repo: String, index: Long, id: Long): IO[GiteaError, Unit]

  /** Starts a stopwatch on an issue for the authenticated user.
    * `POST /repos/{owner}/{repo}/issues/{index}/stopwatch/start`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    */
  def startStopwatch(owner: String, repo: String, index: Long): IO[GiteaError, Unit]

  /** Stops the active stopwatch on an issue and records the tracked time.
    * `POST /repos/{owner}/{repo}/issues/{index}/stopwatch/stop`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    */
  def stopStopwatch(owner: String, repo: String, index: Long): IO[GiteaError, Unit]

  /** Deletes the active stopwatch on an issue without recording tracked time.
    * `DELETE /repos/{owner}/{repo}/issues/{index}/stopwatch/delete`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index issue number
    */
  def deleteStopwatch(owner: String, repo: String, index: Long): IO[GiteaError, Unit]
