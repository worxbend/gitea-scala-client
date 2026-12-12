package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.internal.http.HttpEnumLookup

/** Fills the `{diffType}` path segment of `GET /repos/{owner}/{repo}/pulls/{index}.{diffType}`. */
enum PullRequestDiffType(val pathValue: String):
  case Diff extends PullRequestDiffType("diff")
  case Patch extends PullRequestDiffType("patch")

object PullRequestDiffType:
  private val lookup = HttpEnumLookup(values, "pull request diff type", _.pathValue)

  def fromString(value: String): Either[String, PullRequestDiffType] = lookup.fromString(value)
