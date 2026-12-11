package io.worxbend.gitea4s.http

/** Fills the `style` query parameter of `POST /repos/{owner}/{repo}/pulls/{index}/update`. */
enum PullRequestUpdateStyle(val queryValue: String):
  case Merge extends PullRequestUpdateStyle("merge")
  case Rebase extends PullRequestUpdateStyle("rebase")
