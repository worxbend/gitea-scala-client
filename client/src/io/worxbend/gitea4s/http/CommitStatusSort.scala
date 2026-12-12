package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.internal.http.HttpEnumLookup

/** Fills the `sort` query parameter when listing commit statuses by ref or by SHA. */
enum CommitStatusSort(val queryValue: String):
  case Oldest extends CommitStatusSort("oldest")
  case RecentUpdate extends CommitStatusSort("recentupdate")
  case LeastUpdate extends CommitStatusSort("leastupdate")
  case LeastIndex extends CommitStatusSort("leastindex")
  case HighestIndex extends CommitStatusSort("highestindex")

object CommitStatusSort:
  private val lookup = HttpEnumLookup(values, "commit status sort", _.queryValue)

  def fromString(value: String): Either[String, CommitStatusSort] = lookup.fromString(value)
