package io.worxbend.gitea4s.api

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.{
  PullRequestCommitsParams,
  PullRequestDiffType,
  PullRequestFilesParams,
  PullRequestListParams,
  PullRequestUpdateStyle
}
import io.worxbend.gitea4s.model.{
  ChangedFile,
  Commit,
  CreatePullRequestOption,
  CreatePullReviewOptions,
  DismissPullReviewOptions,
  EditPullRequestOption,
  MergePullRequestOption,
  PullRequest,
  PullReview,
  PullReviewComment,
  PullReviewRequestOptions,
  SubmitPullReviewOptions
}
import zio.{Chunk, IO}
import zio.stream.ZStream

/** Pull-request operations, reached through `client.pulls`.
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
  * Methods returning `Chunk` issue one request and return that single
  * response; they do not follow further pages.
  *
  * Implement this trait for test doubles only; see the implementation policy in [[io.worxbend.gitea4s.GiteaClient]].
  */
trait PullRequestsApi:
  /** Replies to review comment `commentId` on pull request `index` (`commentId` is the review comment ID; see `id`
    * on [[resolveReviewComment]]).
    */
  def replyToReviewComment(
      owner: String,
      repo: String,
      index: Long,
      commentId: Long,
      body: String
  ): IO[GiteaError, PullReviewComment]

  def list(
      owner: String,
      repo: String,
      params: PullRequestListParams = PullRequestListParams.default
  ): ZStream[Any, GiteaError, PullRequest]

  def pinned(owner: String, repo: String): IO[GiteaError, Chunk[PullRequest]]

  /** Fetches the pull request matching `base` and `head` (`GET /repos/{owner}/{repo}/pulls/{base}/{head}`).
    *
    * Encodes each of `base` and `head` as a single URL path segment (for example, slashes in branch names are
    * percent-encoded).
    */
  def byBaseHead(owner: String, repo: String, base: String, head: String): IO[GiteaError, PullRequest]

  def forCommit(owner: String, repo: String, sha: String): IO[GiteaError, PullRequest]

  def get(owner: String, repo: String, index: Long): IO[GiteaError, PullRequest]

  def create(owner: String, repo: String, body: CreatePullRequestOption): IO[GiteaError, PullRequest]

  def edit(owner: String, repo: String, index: Long, body: EditPullRequestOption): IO[GiteaError, PullRequest]

  /** Answers through the status code: `true` on 204, `false` on 404. Gitea
    * also returns 404 for a missing or invisible repository or pull request, so `false` may
    * mean that instead. Any other status fails with the mapped
    * `GiteaError`. Callers who must tell these cases apart should check that
    * the repository or pull request exists first.
    */
  def isMerged(owner: String, repo: String, index: Long): IO[GiteaError, Boolean]

  def merge(owner: String, repo: String, index: Long, body: MergePullRequestOption): IO[GiteaError, Unit]

  def cancelAutoMerge(owner: String, repo: String, index: Long): IO[GiteaError, Unit]

  /** Updates pull request `index`'s head branch from its base branch
    * (`POST /repos/{owner}/{repo}/pulls/{index}/update`), using `style` (`merge` or `rebase`) as the `style` query
    * parameter. To edit pull request metadata such as title or state, use [[edit]].
    */
  def update(owner: String, repo: String, index: Long, style: PullRequestUpdateStyle): IO[GiteaError, Unit]

  def requestReviews(
      owner: String,
      repo: String,
      index: Long,
      body: PullReviewRequestOptions
  ): IO[GiteaError, Chunk[PullReview]]

  def cancelReviewRequests(
      owner: String,
      repo: String,
      index: Long,
      body: PullReviewRequestOptions
  ): IO[GiteaError, Unit]

  def reviews(owner: String, repo: String, index: Long): ZStream[Any, GiteaError, PullReview]

  def createReview(
      owner: String,
      repo: String,
      index: Long,
      body: CreatePullReviewOptions
  ): IO[GiteaError, PullReview]

  /** Fetches review `id` on pull request `index` (`id` is the review ID). */
  def review(owner: String, repo: String, index: Long, id: Long): IO[GiteaError, PullReview]

  /** Submits pending review `id` on pull request `index` (`id` is the review ID). */
  def submitReview(
      owner: String,
      repo: String,
      index: Long,
      id: Long,
      body: SubmitPullReviewOptions
  ): IO[GiteaError, PullReview]

  /** Deletes review `id` on pull request `index` (`id` is the review ID). */
  def deleteReview(owner: String, repo: String, index: Long, id: Long): IO[GiteaError, Unit]

  /** Dismisses review `id` on pull request `index` (`id` is the review ID). */
  def dismissReview(
      owner: String,
      repo: String,
      index: Long,
      id: Long,
      body: DismissPullReviewOptions
  ): IO[GiteaError, PullReview]

  /** Undismisses review `id` on pull request `index` (`id` is the review ID). */
  def undismissReview(owner: String, repo: String, index: Long, id: Long): IO[GiteaError, PullReview]

  /** Lists comments belonging to review `id` on pull request `index` (`id` is the review ID). */
  def reviewComments(
      owner: String,
      repo: String,
      index: Long,
      id: Long
  ): IO[GiteaError, Chunk[PullReviewComment]]

  /** Marks review comment `id` as resolved (`id` is the review comment ID, called `commentId` on
    * [[replyToReviewComment]]).
    */
  def resolveReviewComment(owner: String, repo: String, id: Long): IO[GiteaError, Unit]

  /** Marks review comment `id` as unresolved (`id` is the review comment ID, called `commentId` on
    * [[replyToReviewComment]]).
    */
  def unresolveReviewComment(owner: String, repo: String, id: Long): IO[GiteaError, Unit]

  /** Downloads the pull request diff or patch as a `text/plain` `String`.
    *
    * @param diffType selects `.diff` or `.patch` output
    * @param binary when `Some(true)`, includes binary file changes so the output is applicable with `git apply`;
    *   `None` omits the query parameter and uses Gitea's default
    */
  def diffOrPatch(
      owner: String,
      repo: String,
      index: Long,
      diffType: PullRequestDiffType,
      binary: Option[Boolean] = None
  ): IO[GiteaError, String]

  def files(
      owner: String,
      repo: String,
      index: Long,
      params: PullRequestFilesParams = PullRequestFilesParams.default
  ): ZStream[Any, GiteaError, ChangedFile]

  def commits(
      owner: String,
      repo: String,
      index: Long,
      params: PullRequestCommitsParams = PullRequestCommitsParams.default
  ): ZStream[Any, GiteaError, Commit]
