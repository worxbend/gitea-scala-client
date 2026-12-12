package io.worxbend.gitea4s.model.contract

/** Selects a raw diff or patch for `repoCompareDiff`.
  *
  * When set, the call returns `Right(text)` with the raw output instead of the decoded `Compare`. `value` is the
  * query-string value sent to Gitea.
  */
enum CompareOutput(val value: String):
  case Diff extends CompareOutput("diff")
  case Patch extends CompareOutput("patch")

  /** The wire value, under the name the other query enums use. */
  def queryValue: String = value

object CompareOutput:
  private val byValue: Map[String, CompareOutput] =
    values.iterator.map(entry => entry.value -> entry).toMap

  /** Parses an exact wire value, returning a `Left` error for unrecognised strings. */
  def fromString(value: String): Either[String, CompareOutput] =
    byValue.get(value).toRight(s"Unknown compare output: $value")
