package io.worxbend.gitea4s.api

import io.worxbend.gitea4s.api.generated.NotificationsOperations
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.NotificationListParams
import io.worxbend.gitea4s.model.{NotificationCount, NotificationThread}
import zio.IO
import zio.stream.ZStream

/** Notification operations, reached through `client.notifications`.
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
trait NotificationsApi extends NotificationsOperations:
  /** Streams notification threads for the authenticated user. `GET /notifications`.
    *
    * Pages lazily through the collection starting at `params.page` (page 1 when absent), stopping on an empty page or
    * when the server reports no next page.
    *
    * @param params optional status, subject-type, time-range, and page filters
    */
  def list(
      params: NotificationListParams = NotificationListParams.default
  ): ZStream[Any, GiteaError, NotificationThread]

  /** Fetches the count of unread notification threads for the authenticated user. `GET /notifications/new`. */
  def unreadCount: IO[GiteaError, NotificationCount]

  /** Fetches a single notification thread by ID. `GET /notifications/threads/{id}`.
    *
    * @param id notification thread ID
    */
  def thread(id: String): IO[GiteaError, NotificationThread]
