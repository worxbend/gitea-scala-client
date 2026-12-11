package io.worxbend.gitea4s.api.generated

import java.time.Instant

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

/** Generated Gitea operations.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a
  * non-success status, on a transport failure or timeout, and on a body that does not decode.
  * A GET or HEAD that fails with a retryable error is retried up to `GiteaConfig.maxRetries`
  * times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set: a transient
  * transport failure, a 429, or a 500/502/503/504. Other methods are sent once. An idempotent
  * write opts in by taking its request from the matching `Generated*Requests` builder, calling
  * `copy(retryable = true)` and running it with `GiteaRequestExecutor.send`.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a
  * `GiteaError`.
  *
  * Methods returning `Chunk` issue one request and return that single response; they do not
  * follow further pages, even when they take `page` and `limit`.
  */
trait NotificationsOperations:
  /** Mark notification threads as read, pinned or unread. `PUT /notifications`. */
  def notifyReadList(
      lastReadAt: Option[Instant] = None,
      all: Option[String] = None,
      statusTypes: Option[List[String]] = None,
      toStatus: Option[String] = None
  ): IO[GiteaError, Chunk[contract.NotificationThread]]
  /** Mark notification thread as read by ID. `PATCH /notifications/threads/{id}`. */
  def notifyReadThread(id: String, toStatus: Option[String] = None): IO[GiteaError, contract.NotificationThread]
  /** List users's notification threads on a specific repo. `GET /repos/{owner}/{repo}/notifications`. */
  def notifyGetRepoList(
      owner: String,
      repo: String,
      all: Option[Boolean] = None,
      statusTypes: Option[List[String]] = None,
      subjectType: Option[List[contract.NotificationSubjectType]] = None,
      since: Option[Instant] = None,
      before: Option[Instant] = None,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, Chunk[contract.NotificationThread]]
  /** Mark notification threads as read, pinned or unread on a specific repo. `PUT /repos/{owner}/{repo}/notifications`.
    */
  def notifyReadRepoList(
      owner: String,
      repo: String,
      all: Option[String] = None,
      statusTypes: Option[List[String]] = None,
      toStatus: Option[String] = None,
      lastReadAt: Option[Instant] = None
  ): IO[GiteaError, Chunk[contract.NotificationThread]]
