package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.internal.http.HttpEnumLookup

/** Fills the `sort` query parameter of `GET /repos/{owner}/{repo}/pulls`. */
enum PullRequestSort(val queryValue: String):
  case Oldest extends PullRequestSort("oldest")
  case RecentUpdate extends PullRequestSort("recentupdate")
  case RecentClose extends PullRequestSort("recentclose")
  case LeastUpdate extends PullRequestSort("leastupdate")
  case MostComment extends PullRequestSort("mostcomment")
  case LeastComment extends PullRequestSort("leastcomment")
  case Priority extends PullRequestSort("priority")

object PullRequestSort:
  private val lookup = HttpEnumLookup(values, "pull request sort", _.queryValue)

  def fromString(value: String): Either[String, PullRequestSort] = lookup.fromString(value)
