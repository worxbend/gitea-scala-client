package io.worxbend.gitea4s.api

import io.worxbend.gitea4s.api.generated.UsersOperations
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.UserSearchParams
import io.worxbend.gitea4s.model.{StopWatch, User}
import zio.IO
import zio.stream.ZStream

/** User operations, reached through `client.users`: the authenticated user
  * ([[me]]), user lookup and search, followers/following, and active stopwatches.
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
trait UsersApi extends UsersOperations:
  def me: IO[GiteaError, User]

  def get(username: String): IO[GiteaError, User]

  def followers(username: String): ZStream[Any, GiteaError, User]

  def following(username: String): ZStream[Any, GiteaError, User]

  def search(params: UserSearchParams = UserSearchParams.default): ZStream[Any, GiteaError, User]

  def stopwatches: ZStream[Any, GiteaError, StopWatch]
