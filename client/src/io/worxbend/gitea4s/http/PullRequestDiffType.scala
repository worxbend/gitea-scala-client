package io.worxbend.gitea4s.http

/** Fills the `{diffType}` path segment of `GET /repos/{owner}/{repo}/pulls/{index}.{diffType}`. */
enum PullRequestDiffType(val pathValue: String):
  case Diff extends PullRequestDiffType("diff")
  case Patch extends PullRequestDiffType("patch")
