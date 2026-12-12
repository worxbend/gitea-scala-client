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
  /** Replies to a review comment on pull request `index`.
    * `POST /repos/{owner}/{repo}/pulls/{index}/comments/{id}/replies`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number (`index` in the path)
    * @param commentId review comment ID (`id` in the path; see `id` on [[resolveReviewComment]])
    * @param body reply comment text
    */
  def replyToReviewComment(
      owner: String,
      repo: String,
      index: Long,
      commentId: Long,
      body: String
  ): IO[GiteaError, PullReviewComment]

  /** Streams pull requests in a repository. `GET /repos/{owner}/{repo}/pulls`.
    *
    * Pages lazily starting at `params.page` (page 1 when absent), stopping on an empty page or when the server reports
    * no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param params optional state, sort, base-branch, milestone, label, poster, and page filters
    */
  def list(
      owner: String,
      repo: String,
      params: PullRequestListParams = PullRequestListParams.default
  ): ZStream[Any, GiteaError, PullRequest]

  /** Lists pinned pull requests in a repository. `GET /repos/{owner}/{repo}/pulls/pinned`.
    *
    * Issues one request and returns a `Chunk` of pinned pull requests (the endpoint is not paginated).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    */
  def pinned(owner: String, repo: String): IO[GiteaError, Chunk[PullRequest]]

  /** Fetches the pull request matching `base` and `head` (`GET /repos/{owner}/{repo}/pulls/{base}/{head}`).
    *
    * Encodes each of `base` and `head` as a single URL path segment (for example, slashes in branch names are
    * percent-encoded).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param base base branch name
    * @param head head branch name (or `owner:branch` for cross-repository pull requests)
    */
  def byBaseHead(owner: String, repo: String, base: String, head: String): IO[GiteaError, PullRequest]

  /** Fetches the pull request associated with commit `sha`. `GET /repos/{owner}/{repo}/commits/{sha}/pull`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param sha commit SHA
    */
  def forCommit(owner: String, repo: String, sha: String): IO[GiteaError, PullRequest]

  /** Fetches a single pull request by number. `GET /repos/{owner}/{repo}/pulls/{index}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number
    */
  def get(owner: String, repo: String, index: Long): IO[GiteaError, PullRequest]

  /** Creates a pull request. `POST /repos/{owner}/{repo}/pulls`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param body pull request creation options
    */
  def create(owner: String, repo: String, body: CreatePullRequestOption): IO[GiteaError, PullRequest]

  /** Updates an existing pull request. `PATCH /repos/{owner}/{repo}/pulls/{index}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number
    * @param body fields to update on the pull request
    */
  def edit(owner: String, repo: String, index: Long, body: EditPullRequestOption): IO[GiteaError, PullRequest]

  /** Checks whether pull request `index` has been merged. `GET /repos/{owner}/{repo}/pulls/{index}/merge`.
    *
    * Answers through the status code: `true` on 204, `false` on 404. Gitea
    * also returns 404 for a missing or invisible repository or pull request, so `false` may
    * mean that instead. Any other status fails with the mapped
    * `GiteaError`. Callers who must tell these cases apart should check that
    * the repository or pull request exists first.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number
    */
  def isMerged(owner: String, repo: String, index: Long): IO[GiteaError, Boolean]

  /** Merges (or schedules auto-merge for) a pull request. `POST /repos/{owner}/{repo}/pulls/{index}/merge`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number
    * @param body merge strategy, commit message, and merge options
    */
  def merge(owner: String, repo: String, index: Long, body: MergePullRequestOption): IO[GiteaError, Unit]

  /** Cancels scheduled auto-merge on a pull request. `DELETE /repos/{owner}/{repo}/pulls/{index}/merge`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number
    */
  def cancelAutoMerge(owner: String, repo: String, index: Long): IO[GiteaError, Unit]

  /** Updates pull request `index`'s head branch from its base branch
    * (`POST /repos/{owner}/{repo}/pulls/{index}/update`), using `style` (`merge` or `rebase`) as the `style` query
    * parameter. To edit pull request metadata such as title or state, use [[edit]].
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number
    * @param style merge or rebase update strategy
    */
  def update(owner: String, repo: String, index: Long, style: PullRequestUpdateStyle): IO[GiteaError, Unit]

  /** Requests reviews from users or teams on a pull request.
    * `POST /repos/{owner}/{repo}/pulls/{index}/requested_reviewers`.
    *
    * Issues one request and returns a `Chunk` of created review records.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number
    * @param body reviewers and team reviewers to request
    */
  def requestReviews(
      owner: String,
      repo: String,
      index: Long,
      body: PullReviewRequestOptions
  ): IO[GiteaError, Chunk[PullReview]]

  /** Cancels pending review requests on a pull request.
    * `DELETE /repos/{owner}/{repo}/pulls/{index}/requested_reviewers`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number
    * @param body reviewers and team reviewers to remove
    */
  def cancelReviewRequests(
      owner: String,
      repo: String,
      index: Long,
      body: PullReviewRequestOptions
  ): IO[GiteaError, Unit]

  /** Streams reviews on a pull request. `GET /repos/{owner}/{repo}/pulls/{index}/reviews`.
    *
    * Pages lazily from page 1 using `GiteaConfig.pageSize` as `limit`, stopping on an empty page or when the server
    * reports no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number
    */
  def reviews(owner: String, repo: String, index: Long): ZStream[Any, GiteaError, PullReview]

  /** Creates a review on a pull request. `POST /repos/{owner}/{repo}/pulls/{index}/reviews`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number
    * @param body review event, summary body, commit ID, and inline comments
    */
  def createReview(
      owner: String,
      repo: String,
      index: Long,
      body: CreatePullReviewOptions
  ): IO[GiteaError, PullReview]

  /** Fetches review `id` on pull request `index`. `GET /repos/{owner}/{repo}/pulls/{index}/reviews/{id}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number
    * @param id numeric review ID
    */
  def review(owner: String, repo: String, index: Long, id: Long): IO[GiteaError, PullReview]

  /** Submits pending review `id` on pull request `index`. `POST /repos/{owner}/{repo}/pulls/{index}/reviews/{id}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number
    * @param id numeric review ID
    * @param body review verdict and summary message
    */
  def submitReview(
      owner: String,
      repo: String,
      index: Long,
      id: Long,
      body: SubmitPullReviewOptions
  ): IO[GiteaError, PullReview]

  /** Deletes review `id` on pull request `index`. `DELETE /repos/{owner}/{repo}/pulls/{index}/reviews/{id}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number
    * @param id numeric review ID
    */
  def deleteReview(owner: String, repo: String, index: Long, id: Long): IO[GiteaError, Unit]

  /** Dismisses review `id` on pull request `index`. `POST /repos/{owner}/{repo}/pulls/{index}/reviews/{id}/dismissals`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number
    * @param id numeric review ID
    * @param body dismissal reason
    */
  def dismissReview(
      owner: String,
      repo: String,
      index: Long,
      id: Long,
      body: DismissPullReviewOptions
  ): IO[GiteaError, PullReview]

  /** Undismisses review `id` on pull request `index`.
    * `POST /repos/{owner}/{repo}/pulls/{index}/reviews/{id}/undismissals`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number
    * @param id numeric review ID
    */
  def undismissReview(owner: String, repo: String, index: Long, id: Long): IO[GiteaError, PullReview]

  /** Lists comments belonging to review `id` on pull request `index`.
    * `GET /repos/{owner}/{repo}/pulls/{index}/reviews/{id}/comments`.
    *
    * Issues one request and returns a `Chunk` of all comments on that review (the endpoint is not paginated).
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number
    * @param id numeric review ID
    */
  def reviewComments(
      owner: String,
      repo: String,
      index: Long,
      id: Long
  ): IO[GiteaError, Chunk[PullReviewComment]]

  /** Marks review comment `id` as resolved. `POST /repos/{owner}/{repo}/pulls/comments/{id}/resolve`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param id numeric review comment ID (called `commentId` on [[replyToReviewComment]])
    */
  def resolveReviewComment(owner: String, repo: String, id: Long): IO[GiteaError, Unit]

  /** Marks review comment `id` as unresolved. `POST /repos/{owner}/{repo}/pulls/comments/{id}/unresolve`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param id numeric review comment ID (called `commentId` on [[replyToReviewComment]])
    */
  def unresolveReviewComment(owner: String, repo: String, id: Long): IO[GiteaError, Unit]

  /** Downloads the pull request diff or patch as a `text/plain` `String`.
    * `GET /repos/{owner}/{repo}/pulls/{index}.{diffType}`.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number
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

  /** Streams files changed by a pull request. `GET /repos/{owner}/{repo}/pulls/{index}/files`.
    *
    * Pages lazily starting at `params.page` (page 1 when absent), stopping on an empty page or when the server reports
    * no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number
    * @param params optional `skip-to`, `whitespace`, and page filters
    */
  def files(
      owner: String,
      repo: String,
      index: Long,
      params: PullRequestFilesParams = PullRequestFilesParams.default
  ): ZStream[Any, GiteaError, ChangedFile]

  /** Streams commits in a pull request. `GET /repos/{owner}/{repo}/pulls/{index}/commits`.
    *
    * Pages lazily starting at `params.page` (page 1 when absent), stopping on an empty page or when the server reports
    * no next page.
    *
    * @param owner owner of the repository
    * @param repo name of the repository
    * @param index pull request number
    * @param params optional verification, files, and page filters
    */
  def commits(
      owner: String,
      repo: String,
      index: Long,
      params: PullRequestCommitsParams = PullRequestCommitsParams.default
  ): ZStream[Any, GiteaError, Commit]
