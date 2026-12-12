package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.internal.http.HttpEnumLookup

/** Fills the `style` query parameter of `POST /repos/{owner}/{repo}/pulls/{index}/update`. */
enum PullRequestUpdateStyle(val queryValue: String):
  case Merge extends PullRequestUpdateStyle("merge")
  case Rebase extends PullRequestUpdateStyle("rebase")

object PullRequestUpdateStyle:
  private val lookup = HttpEnumLookup(values, "pull request update style", _.queryValue)

  def fromString(value: String): Either[String, PullRequestUpdateStyle] = lookup.fromString(value)
