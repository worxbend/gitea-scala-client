package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.internal.http.HttpEnumLookup

/** Fills the `type` query parameter of `GET /repos/{owner}/{repo}/issues`. */
enum IssueListType(val queryValue: String):
  case Issues extends IssueListType("issues")
  case Pulls extends IssueListType("pulls")

object IssueListType:
  private val lookup = HttpEnumLookup(values, "issue list type", _.queryValue)

  def fromString(value: String): Either[String, IssueListType] = lookup.fromString(value)
