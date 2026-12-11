package io.worxbend.gitea4s.model

/** Selects the `.diff` or `.patch` suffix of a commit or pull-request download path.
  *
  * The lower-case case names are kept for source compatibility.
  */
enum CommitDiffType(val pathValue: String):
  case diff extends CommitDiffType("diff")
  case patch extends CommitDiffType("patch")
