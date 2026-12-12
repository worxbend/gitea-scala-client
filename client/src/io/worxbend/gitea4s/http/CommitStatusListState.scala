package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.internal.http.HttpEnumLookup

/** Fills the `state` query parameter when listing commit statuses by ref or by SHA. */
enum CommitStatusListState(val queryValue: String):
  case Pending extends CommitStatusListState("pending")
  case Success extends CommitStatusListState("success")
  case Error extends CommitStatusListState("error")
  case Failure extends CommitStatusListState("failure")
  case Warning extends CommitStatusListState("warning")

object CommitStatusListState:
  private val lookup = HttpEnumLookup(values, "commit status list state", _.queryValue)

  def fromString(value: String): Either[String, CommitStatusListState] = lookup.fromString(value)
