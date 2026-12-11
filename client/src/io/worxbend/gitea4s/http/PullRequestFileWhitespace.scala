package io.worxbend.gitea4s.http

/** Fills the `whitespace` query parameter of `GET /repos/{owner}/{repo}/pulls/{index}/files`. */
enum PullRequestFileWhitespace(val queryValue: String):
  case IgnoreAll extends PullRequestFileWhitespace("ignore-all")
  case IgnoreChange extends PullRequestFileWhitespace("ignore-change")
  case IgnoreEol extends PullRequestFileWhitespace("ignore-eol")
  case ShowAll extends PullRequestFileWhitespace("show-all")
