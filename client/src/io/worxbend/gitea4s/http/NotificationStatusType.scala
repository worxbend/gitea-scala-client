package io.worxbend.gitea4s.http

/** One value of the repeated `status-types` query parameter of `GET /notifications`. */
enum NotificationStatusType(val queryValue: String):
  case Unread extends NotificationStatusType("unread")
  case Read extends NotificationStatusType("read")
  case Pinned extends NotificationStatusType("pinned")
