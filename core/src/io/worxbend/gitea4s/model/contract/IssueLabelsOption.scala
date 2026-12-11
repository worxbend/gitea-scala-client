package io.worxbend.gitea4s.model.contract

import zio.json.*
import zio.json.ast.Json

/** IssueLabelsOption a collection of labels
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.IssueLabelsOption`.
  *
  * @param labels Labels can be a list of integers representing label IDs or a list of strings representing label names
  */
final case class IssueLabelsOption(
    @jsonField("labels") labels: Option[List[Json]] = None
)

object IssueLabelsOption:
  given JsonCodec[IssueLabelsOption] = DeriveJsonCodec.gen[IssueLabelsOption]
