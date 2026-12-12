package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.internal.http.HttpEnumLookup

/** Fills the `state` query parameter of `GET /repos/{owner}/{repo}/issues`. */
enum IssueListState(val queryValue: String):
  case Open extends IssueListState("open")
  case Closed extends IssueListState("closed")
  case All extends IssueListState("all")

object IssueListState:
  private val lookup = HttpEnumLookup(values, "issue list state", _.queryValue)

  def fromString(value: String): Either[String, IssueListState] = lookup.fromString(value)
