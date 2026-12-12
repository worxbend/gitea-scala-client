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
  */
trait IssuesApi extends IssuesOperations:
  /** Uploads an attachment to issue comment `id` (`id` is the comment ID, not the issue index used by
    * [[createIssueAttachment]]).
    */
  def createCommentAttachment(
      owner: String,
      repo: String,
      id: Long,
      upload: AttachmentUpload,
      name: Option[String] = None
  ): IO[GiteaError, contract.Attachment]

  /** Uploads an attachment to issue `index` (`index` is the issue index, not a comment ID as on
    * [[createCommentAttachment]]).
    */
  def createIssueAttachment(
      owner: String,
      repo: String,
      index: Long,
      upload: AttachmentUpload,
      name: Option[String] = None
  ): IO[GiteaError, contract.Attachment]

  def addAssignees(owner: String, repo: String, index: Long, assignees: Chunk[String]): IO[GiteaError, Issue]
  def removeAssignees(owner: String, repo: String, index: Long, assignees: Chunk[String]): IO[GiteaError, Issue]
  /** Answers through the status code: `true` on 204, `false` on 404. Gitea
    * also returns 404 for a missing or invisible repository or issue, so `false` may
    * mean that instead. Any other status fails with the mapped
    * `GiteaError`. Callers who must tell these cases apart should check that
    * the repository or issue exists first.
    */
  def isAssignee(owner: String, repo: String, index: Long, assignee: String): IO[GiteaError, Boolean]

  def get(owner: String, repo: String, index: Long): IO[GiteaError, Issue]

  def list(
      owner: String,
      repo: String,
      params: IssueListParams = IssueListParams.default
  ): ZStream[Any, GiteaError, Issue]

  def pinned(owner: String, repo: String): IO[GiteaError, Chunk[Issue]]

  def create(owner: String, repo: String, body: CreateIssue): IO[GiteaError, Issue]

  /** Permanently deletes an issue. */
  def delete(owner: String, repo: String, index: Long): IO[GiteaError, Unit]

  def pin(owner: String, repo: String, index: Long): IO[GiteaError, Unit]

  def unpin(owner: String, repo: String, index: Long): IO[GiteaError, Unit]

  def movePin(owner: String, repo: String, index: Long, position: Long): IO[GiteaError, Unit]

  def edit(owner: String, repo: String, index: Long, body: EditIssue): IO[GiteaError, Issue]

  /** Closes issue `index` via `PATCH /repos/{owner}/{repo}/issues/{index}` (delegating to [[edit]] with
    * `IssueState.Closed`).
    */
  def close(owner: String, repo: String, index: Long): IO[GiteaError, Issue]

  def labels(owner: String, repo: String, index: Long): IO[GiteaError, Chunk[Label]]

  def replaceLabels(owner: String, repo: String, index: Long, labels: Chunk[Long]): IO[GiteaError, Chunk[Label]]

  def addLabels(owner: String, repo: String, index: Long, labels: Chunk[Long]): IO[GiteaError, Chunk[Label]]

  def clearLabels(owner: String, repo: String, index: Long): IO[GiteaError, Unit]

  def removeLabel(owner: String, repo: String, index: Long, id: Long): IO[GiteaError, Unit]

  def lock(owner: String, repo: String, index: Long, body: LockIssueOption): IO[GiteaError, Unit]

  def unlock(owner: String, repo: String, index: Long): IO[GiteaError, Unit]

  def editDeadline(owner: String, repo: String, index: Long, body: EditDeadlineOption): IO[GiteaError, IssueDeadline]

  /** POSTs a new comment with text `body` on issue or pull request `index`.
    *
    * The overload `comment(owner, repo, id)` without `body` instead GETs an
    * existing comment by its id; prefer [[createComment]], which names the write.
    */
  def comment(owner: String, repo: String, index: Long, body: String): IO[GiteaError, Comment]

  /** POSTs a new comment with text `body` on issue or pull request `index`. */
  def createComment(owner: String, repo: String, index: Long, body: String): IO[GiteaError, Comment] =
    comment(owner, repo, index, body)

  /** Fetches comments on issue `index` in a single-page request returning `Chunk[Comment]` (the endpoint is not
    * paginated; for repository-wide paged comments, see [[repositoryComments]]).
    */
  def comments(
      owner: String,
      repo: String,
      index: Long,
      params: IssueCommentListParams = IssueCommentListParams.default
  ): IO[GiteaError, Chunk[Comment]]

  def repositoryComments(
      owner: String,
      repo: String,
      params: RepositoryCommentListParams = RepositoryCommentListParams.default
  ): ZStream[Any, GiteaError, Comment]

  /** GETs the existing comment `id`; to post a new comment use [[createComment]]. */
  def comment(owner: String, repo: String, id: Long): IO[GiteaError, Comment]

  def editComment(owner: String, repo: String, id: Long, body: EditIssueComment): IO[GiteaError, Comment]

  def deleteComment(owner: String, repo: String, id: Long): IO[GiteaError, Unit]

  def commentReactions(owner: String, repo: String, id: Long): IO[GiteaError, Chunk[Reaction]]

  def reactToComment(owner: String, repo: String, id: Long, body: EditReactionOption): IO[GiteaError, Reaction]

  def deleteCommentReaction(owner: String, repo: String, id: Long, body: EditReactionOption): IO[GiteaError, Unit]

  /** Streams the issues that issue `index` blocks: `GET /repos/{owner}/{repo}/issues/{index}/blocks`.
    * "`index` blocks X" is the same relation as "X depends on `index`"; see [[dependencies]].
    */
  def blocks(owner: String, repo: String, index: Long): ZStream[Any, GiteaError, Issue]

  /** Makes issue `index` block `blockedIssue`: `POST /repos/{owner}/{repo}/issues/{index}/blocks`.
    * Same relation as `blockedIssue` depending on `index`; see [[addDependency]].
    */
  def block(owner: String, repo: String, index: Long, blockedIssue: IssueMeta): IO[GiteaError, Issue]

  /** Stops issue `index` blocking `blockedIssue`: `DELETE /repos/{owner}/{repo}/issues/{index}/blocks`.
    * Same relation as `blockedIssue` depending on `index`; see [[removeDependency]].
    */
  def unblock(owner: String, repo: String, index: Long, blockedIssue: IssueMeta): IO[GiteaError, Issue]

  /** Streams the issues that issue `index` depends on, i.e. the issues blocking it:
    * `GET /repos/{owner}/{repo}/issues/{index}/dependencies`. See [[blocks]] for the other direction.
    */
  def dependencies(owner: String, repo: String, index: Long): ZStream[Any, GiteaError, Issue]

  /** Makes issue `index` depend on `dependency`: `POST /repos/{owner}/{repo}/issues/{index}/dependencies`.
    * Same relation as `dependency` blocking `index`; see [[block]].
    */
  def addDependency(owner: String, repo: String, index: Long, dependency: IssueMeta): IO[GiteaError, Issue]

  /** Stops issue `index` depending on `dependency`: `DELETE /repos/{owner}/{repo}/issues/{index}/dependencies`.
    * Same relation as `dependency` blocking `index`; see [[unblock]].
    */
  def removeDependency(owner: String, repo: String, index: Long, dependency: IssueMeta): IO[GiteaError, Issue]

  def reactions(owner: String, repo: String, index: Long): ZStream[Any, GiteaError, Reaction]

  def react(owner: String, repo: String, index: Long, body: EditReactionOption): IO[GiteaError, Reaction]

  def deleteReaction(owner: String, repo: String, index: Long, body: EditReactionOption): IO[GiteaError, Unit]

  def subscribers(owner: String, repo: String, index: Long): ZStream[Any, GiteaError, User]

  def subscription(owner: String, repo: String, index: Long): IO[GiteaError, WatchInfo]

  def subscribe(owner: String, repo: String, index: Long, user: String): IO[GiteaError, Unit]

  def unsubscribe(owner: String, repo: String, index: Long, user: String): IO[GiteaError, Unit]

  def trackedTimes(
      owner: String,
      repo: String,
      index: Long,
      params: IssueTrackedTimeListParams = IssueTrackedTimeListParams.default
  ): ZStream[Any, GiteaError, TrackedTime]

  def addTrackedTime(owner: String, repo: String, index: Long, body: AddTimeOption): IO[GiteaError, TrackedTime]

  /** Deletes all tracked time entries on an issue. */
  def resetTrackedTime(owner: String, repo: String, index: Long): IO[GiteaError, Unit]

  def deleteTrackedTime(owner: String, repo: String, index: Long, id: Long): IO[GiteaError, Unit]

  def startStopwatch(owner: String, repo: String, index: Long): IO[GiteaError, Unit]

  def stopStopwatch(owner: String, repo: String, index: Long): IO[GiteaError, Unit]

  def deleteStopwatch(owner: String, repo: String, index: Long): IO[GiteaError, Unit]
