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
  *
  * Implement this trait for test doubles only; see the implementation policy in [[io.worxbend.gitea4s.GiteaClient]].
  */
trait UsersApi extends UsersOperations:
  /** Fetches the authenticated user's profile. `GET /user`. */
  def me: IO[GiteaError, User]

  /** Fetches a user by login name. `GET /users/{username}`.
    *
    * @param username login name of the user
    */
  def get(username: String): IO[GiteaError, User]

  /** Streams a user's followers. `GET /users/{username}/followers`.
    *
    * Pages lazily from page 1 using `GiteaConfig.pageSize` as `limit`, stopping on an empty page or when the server
    * reports no next page.
    *
    * @param username login name of the user
    */
  def followers(username: String): ZStream[Any, GiteaError, User]

  /** Streams the users that `username` follows. `GET /users/{username}/following`.
    *
    * Pages lazily from page 1 using `GiteaConfig.pageSize` as `limit`, stopping on an empty page or when the server
    * reports no next page.
    *
    * @param username login name of the user
    */
  def following(username: String): ZStream[Any, GiteaError, User]

  /** Streams users matching the search filters. `GET /users/search`.
    *
    * Pages lazily starting at `params.page` (page 1 when absent), stopping on an empty page or when the server reports
    * no next page.
    *
    * @param params optional search query, user ID, and page filters
    */
  def search(params: UserSearchParams = UserSearchParams.default): ZStream[Any, GiteaError, User]

  /** Streams active stopwatches for the authenticated user. `GET /user/stopwatches`.
    *
    * Pages lazily from page 1 using `GiteaConfig.pageSize` as `limit`, stopping on an empty page or when the server
    * reports no next page.
    */
  def stopwatches: ZStream[Any, GiteaError, StopWatch]
