package io.worxbend.gitea4s.api.generated

import java.time.Instant

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

/** Generated Gitea Notifications operations, also reached through `client.notifications`, whose `NotificationsApi`
  * extends this trait.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a non-success status, on a
  * transport failure or timeout, and on a body that does not decode. A GET or HEAD that fails with a retryable error is
  * retried up to `GiteaConfig.maxRetries` times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set:
  * a transient transport failure, a 429, or a 500/502/503/504. Other methods are sent once. An idempotent write opts in
  * by taking its request from `GeneratedNotificationsRequests`, calling `copy(retryable = true)` and running it with
  * [[io.worxbend.gitea4s.http.GiteaRequestRunner]]: `GiteaRequestRunner.fromConfig(config, backend).send(...)`.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a `GiteaError`.
  *
  * Methods returning `Chunk` issue one request and return that single response; they do not follow further pages, even
  * when they take `page` and `limit`.
  *
  * Implement this trait for test doubles only; see the implementation policy in [[io.worxbend.gitea4s.GiteaClient]].
  */
trait NotificationsOperations:
  /** Mark notification threads as read, pinned or unread. `PUT /notifications`.
    *
    * @param lastReadAt Describes the last point that notifications were checked. Anything updated since this time will
    *   not be updated.
    * @param all If true, mark all notifications on this repo. Default value is false
    * @param statusTypes Mark notifications with the provided status types. Options are: unread, read and/or pinned.
    *   Defaults to unread.
    * @param toStatus Status to mark notifications as, Defaults to read.
    */
  def notifyReadList(
      lastReadAt: Option[Instant] = None,
      all: Option[String] = None,
      statusTypes: Option[List[String]] = None,
      toStatus: Option[String] = None
  ): IO[GiteaError, Chunk[contract.NotificationThread]]

  /** Mark notification thread as read by ID. `PATCH /notifications/threads/{id}`.
    *
    * @param id id of notification thread
    * @param toStatus Status to mark notifications as
    */
  def notifyReadThread(id: String, toStatus: Option[String] = None): IO[GiteaError, contract.NotificationThread]

  /** List users's notification threads on a specific repo. `GET /repos/{owner}/{repo}/notifications`.
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param all If true, show notifications marked as read. Default value is false
    * @param statusTypes Show notifications with the provided status types. Options are: unread, read and/or pinned.
    *   Defaults to unread & pinned
    * @param subjectType filter notifications by subject type. Allowed values: `issue`, `pull`, `commit`, `repository`.
    * @param since Only show notifications updated after the given time. This is a timestamp in RFC 3339 format
    * @param before Only show notifications updated before the given time. This is a timestamp in RFC 3339 format
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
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
    *
    * @param owner owner of the repo
    * @param repo name of the repo
    * @param all If true, mark all notifications on this repo. Default value is false
    * @param statusTypes Mark notifications with the provided status types. Options are: unread, read and/or pinned.
    *   Defaults to unread.
    * @param toStatus Status to mark notifications as. Defaults to read.
    * @param lastReadAt Describes the last point that notifications were checked. Anything updated since this time will
    *   not be updated.
    */
  def notifyReadRepoList(
      owner: String,
      repo: String,
      all: Option[String] = None,
      statusTypes: Option[List[String]] = None,
      toStatus: Option[String] = None,
      lastReadAt: Option[Instant] = None
  ): IO[GiteaError, Chunk[contract.NotificationThread]]
