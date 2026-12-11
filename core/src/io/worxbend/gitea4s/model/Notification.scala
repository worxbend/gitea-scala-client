package io.worxbend.gitea4s.model

import java.time.Instant

import zio.json.*

final case class NotificationCount(
    @jsonField("new") unread: Option[Long] = None
)

object NotificationCount:
  given JsonCodec[NotificationCount] = DeriveJsonCodec.gen[NotificationCount]

final case class NotificationSubject(
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("latest_comment_html_url") latestCommentHtmlUrl: Option[String] = None,
    @jsonField("latest_comment_url") latestCommentUrl: Option[String] = None,
    state: Option[NotificationSubjectState] = None,
    title: Option[String] = None,
    @jsonField("type") subjectType: Option[NotificationSubjectType] = None,
    url: Option[String] = None
)

object NotificationSubject:
  given JsonCodec[NotificationSubject] = DeriveJsonCodec.gen[NotificationSubject]

final case class NotificationThread(
    id: Option[Long] = None,
    pinned: Option[Boolean] = None,
    repository: Option[Repository] = None,
    subject: Option[NotificationSubject] = None,
    unread: Option[Boolean] = None,
    @jsonField("updated_at") updatedAt: Option[Instant] = None,
    url: Option[String] = None
)

object NotificationThread:
  given JsonCodec[NotificationThread] = DeriveJsonCodec.gen[NotificationThread]

enum NotificationSubjectState(val jsonValue: String):
  case Open extends NotificationSubjectState("open")
  case Closed extends NotificationSubjectState("closed")
  case Merged extends NotificationSubjectState("merged")

object NotificationSubjectState:
  private val json = JsonValueLookup(NotificationSubjectState.values, "notification subject state", _.jsonValue)

  /** Strict: an unknown value is a `Left` naming the label, for write positions; `Option` fields read it as `None`. */
  def fromString(value: String): Either[String, NotificationSubjectState] = json.fromString(value)

  given JsonCodec[NotificationSubjectState] = json.codec

  /** Unknown values read as `None`; see [[JsonValueLookup.lenientOptionDecoder]]. */
  given JsonDecoder[Option[NotificationSubjectState]] = json.lenientOptionDecoder

enum NotificationSubjectType(val jsonValue: String, val queryValue: String):
  case Issue extends NotificationSubjectType("Issue", "issue")
  case Pull extends NotificationSubjectType("Pull", "pull")
  case Commit extends NotificationSubjectType("Commit", "commit")
  case Repository extends NotificationSubjectType("Repository", "repository")

object NotificationSubjectType:
  private val json = JsonValueLookup(NotificationSubjectType.values, "notification subject type", _.jsonValue)

  /** Strict: an unknown value is a `Left` naming the label, for write positions; `Option` fields read it as `None`. */
  def fromString(value: String): Either[String, NotificationSubjectType] = json.fromString(value)

  given JsonCodec[NotificationSubjectType] = json.codec

  /** Unknown values read as `None`; see [[JsonValueLookup.lenientOptionDecoder]]. */
  given JsonDecoder[Option[NotificationSubjectType]] = json.lenientOptionDecoder
