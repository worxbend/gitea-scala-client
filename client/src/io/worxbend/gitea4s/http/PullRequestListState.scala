package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.internal.http.HttpEnumLookup

/** Fills the `state` query parameter of `GET /repos/{owner}/{repo}/pulls`. */
enum PullRequestListState(val queryValue: String):
  case Open extends PullRequestListState("open")
  case Closed extends PullRequestListState("closed")
  case All extends PullRequestListState("all")

object PullRequestListState:
  private val lookup = HttpEnumLookup(values, "pull request list state", _.queryValue)

  def fromString(value: String): Either[String, PullRequestListState] = lookup.fromString(value)
