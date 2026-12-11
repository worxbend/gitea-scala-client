package io.worxbend.gitea4s.http

/** Fills the `state` query parameter when listing commit statuses by ref or by SHA. */
enum CommitStatusListState(val queryValue: String):
  case Pending extends CommitStatusListState("pending")
  case Success extends CommitStatusListState("success")
  case Error extends CommitStatusListState("error")
  case Failure extends CommitStatusListState("failure")
  case Warning extends CommitStatusListState("warning")
