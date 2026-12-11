package io.worxbend.gitea4s.model.contract

import zio.json.*

/** NotificationSubject contains the notification subject (Issue/Pull/Commit)
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.NotificationSubject`.
  *
  * @param htmlUrl HTMLURL is the web URL for the notification subject
  * @param latestCommentHtmlUrl LatestCommentHTMLURL is the web URL for the latest comment
  * @param latestCommentUrl LatestCommentURL is the API URL for the latest comment
  * @param state State indicates the current state of the notification subject open NotifySubjectStateOpen is an open
  *   subject closed NotifySubjectStateClosed is a closed subject merged NotifySubjectStateMerged is a merged pull
  *   request. Allowed values: `open`, `closed`, `merged`.
  * @param title Title is the title of the notification subject
  * @param type Type indicates the type of the notification subject Issue NotifySubjectIssue a issue is subject of an
  *   notification Pull NotifySubjectPull a pull is subject of an notification Commit NotifySubjectCommit a commit is
  *   subject of an notification Repository NotifySubjectRepository a repository is subject of an notification. Allowed
  *   values: `Issue`, `Pull`, `Commit`, `Repository`.
  * @param url URL is the API URL for the notification subject
  */
final case class NotificationSubject(
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("latest_comment_html_url") latestCommentHtmlUrl: Option[String] = None,
    @jsonField("latest_comment_url") latestCommentUrl: Option[String] = None,
    state: Option[String] = None,
    title: Option[String] = None,
    `type`: Option[String] = None,
    url: Option[String] = None
)

object NotificationSubject:
  given JsonCodec[NotificationSubject] = DeriveJsonCodec.gen[NotificationSubject]
