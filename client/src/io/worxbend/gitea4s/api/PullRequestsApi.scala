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
  */
trait PullRequestsApi:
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

  def review(owner: String, repo: String, index: Long, id: Long): IO[GiteaError, PullReview]

  def submitReview(
      owner: String,
      repo: String,
      index: Long,
      id: Long,
      body: SubmitPullReviewOptions
  ): IO[GiteaError, PullReview]

  def deleteReview(owner: String, repo: String, index: Long, id: Long): IO[GiteaError, Unit]

  def dismissReview(
      owner: String,
      repo: String,
      index: Long,
      id: Long,
      body: DismissPullReviewOptions
  ): IO[GiteaError, PullReview]

  def undismissReview(owner: String, repo: String, index: Long, id: Long): IO[GiteaError, PullReview]

  def reviewComments(
      owner: String,
      repo: String,
      index: Long,
      id: Long
  ): IO[GiteaError, Chunk[PullReviewComment]]

  def resolveReviewComment(owner: String, repo: String, id: Long): IO[GiteaError, Unit]

  def unresolveReviewComment(owner: String, repo: String, id: Long): IO[GiteaError, Unit]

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
