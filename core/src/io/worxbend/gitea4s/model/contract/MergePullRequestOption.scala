package io.worxbend.gitea4s.model.contract

import zio.json.*

/** MergePullRequestForm form for merging Pull Request
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.MergePullRequestOption`.
  *
  * Required on the wire: `do`. Construct with named arguments; optional fields default to `None` and are omitted from
  * the JSON.
  *
  * @param do Allowed values: `merge`, `rebase`, `rebase-merge`, `squash`, `fast-forward-only`, `manually-merged`.
  */
final case class MergePullRequestOption(
    @jsonField("delete_branch_after_merge") deleteBranchAfterMerge: Option[Boolean] = None,
    `do`: String,
    @jsonField("force_merge") forceMerge: Option[Boolean] = None,
    @jsonField("head_commit_id") headCommitId: Option[String] = None,
    @jsonField("merge_commit_id") mergeCommitId: Option[String] = None,
    @jsonField("merge_message_field") mergeMessageField: Option[String] = None,
    @jsonField("merge_title_field") mergeTitleField: Option[String] = None,
    @jsonField("merge_when_checks_succeed") mergeWhenChecksSucceed: Option[Boolean] = None
)

object MergePullRequestOption:
  given JsonCodec[MergePullRequestOption] = DeriveJsonCodec.gen[MergePullRequestOption]
