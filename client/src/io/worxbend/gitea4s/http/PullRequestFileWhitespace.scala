package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.internal.http.HttpEnumLookup

/** Fills the `whitespace` query parameter of `GET /repos/{owner}/{repo}/pulls/{index}/files`. */
enum PullRequestFileWhitespace(val queryValue: String):
  case IgnoreAll extends PullRequestFileWhitespace("ignore-all")
  case IgnoreChange extends PullRequestFileWhitespace("ignore-change")
  case IgnoreEol extends PullRequestFileWhitespace("ignore-eol")
  case ShowAll extends PullRequestFileWhitespace("show-all")

object PullRequestFileWhitespace:
  private val lookup = HttpEnumLookup(values, "pull request file whitespace", _.queryValue)

  def fromString(value: String): Either[String, PullRequestFileWhitespace] = lookup.fromString(value)
