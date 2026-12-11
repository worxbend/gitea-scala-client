package io.worxbend.gitea4s.http

enum NotificationStatusType(val queryValue: String):
  case Unread extends NotificationStatusType("unread")
  case Read extends NotificationStatusType("read")
  case Pinned extends NotificationStatusType("pinned")
