package io.worxbend.gitea4s.api.generated

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.IO

trait NotificationsOperations:
  /** Mark notification threads as read, pinned or unread. `PUT /notifications`; fails with GiteaError on a non-success status. */
  def notifyReadList(lastReadAt: Option[java.time.Instant] = None, all: Option[String] = None, statusTypes: Option[List[String]] = None, toStatus: Option[String] = None): IO[GiteaError, zio.Chunk[contract.NotificationThread]]
  /** Mark notification thread as read by ID. `PATCH /notifications/threads/{id}`; fails with GiteaError on a non-success status. */
  def notifyReadThread(id: String, toStatus: Option[String] = None): IO[GiteaError, contract.NotificationThread]
  /** List users's notification threads on a specific repo. `GET /repos/{owner}/{repo}/notifications`; fails with GiteaError on a non-success status. */
  def notifyGetRepoList(owner: String, repo: String, all: Option[Boolean] = None, statusTypes: Option[List[String]] = None, subjectType: Option[List[contract.NotificationSubjectType]] = None, since: Option[java.time.Instant] = None, before: Option[java.time.Instant] = None, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, zio.Chunk[contract.NotificationThread]]
  /** Mark notification threads as read, pinned or unread on a specific repo. `PUT /repos/{owner}/{repo}/notifications`; fails with GiteaError on a non-success status. */
  def notifyReadRepoList(owner: String, repo: String, all: Option[String] = None, statusTypes: Option[List[String]] = None, toStatus: Option[String] = None, lastReadAt: Option[java.time.Instant] = None): IO[GiteaError, zio.Chunk[contract.NotificationThread]]
