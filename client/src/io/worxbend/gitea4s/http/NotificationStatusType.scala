package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.internal.http.HttpEnumLookup

/** One value of the repeated `status-types` query parameter of `GET /notifications`. */
enum NotificationStatusType(val queryValue: String):
  case Unread extends NotificationStatusType("unread")
  case Read extends NotificationStatusType("read")
  case Pinned extends NotificationStatusType("pinned")

object NotificationStatusType:
  private val lookup = HttpEnumLookup(values, "notification status type", _.queryValue)

  def fromString(value: String): Either[String, NotificationStatusType] = lookup.fromString(value)
