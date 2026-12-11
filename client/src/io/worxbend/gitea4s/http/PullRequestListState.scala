package io.worxbend.gitea4s.http

/** Fills the `state` query parameter of `GET /repos/{owner}/{repo}/pulls`. */
enum PullRequestListState(val queryValue: String):
  case Open extends PullRequestListState("open")
  case Closed extends PullRequestListState("closed")
  case All extends PullRequestListState("all")
