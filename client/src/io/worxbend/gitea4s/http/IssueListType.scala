package io.worxbend.gitea4s.http

/** Fills the `type` query parameter of `GET /repos/{owner}/{repo}/issues`. */
enum IssueListType(val queryValue: String):
  case Issues extends IssueListType("issues")
  case Pulls extends IssueListType("pulls")
