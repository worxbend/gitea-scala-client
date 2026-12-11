package io.worxbend.gitea4s.model.contract

import zio.json.*

/** DeleteFileOptions options for deleting a file Note: `author` and `committer` are optional (if only one is given, it
  * will be used for the other, otherwise the authenticated user will be used)
  *
  * @param branch branch (optional) is the base branch for the changes. If not supplied, the default branch is used
  * @param forcePush force_push (optional) will do a force-push if the new branch already exists
  * @param message message (optional) is the commit message of the changes. If not supplied, a default message will be
  *   used
  * @param newBranch new_branch (optional) will make a new branch from base branch for the changes. If not supplied, the
  *   changes will be committed to the base branch
  * @param sha the blob ID (SHA) for the file to delete
  * @param signoff Add a Signed-off-by trailer by the committer at the end of the commit log message.
  */
final case class DeleteFileOptions(
    @jsonField("author") author: Option[Identity] = None,
    @jsonField("branch") branch: Option[String] = None,
    @jsonField("committer") committer: Option[Identity] = None,
    @jsonField("dates") dates: Option[CommitDateOptions] = None,
    @jsonField("force_push") forcePush: Option[Boolean] = None,
    @jsonField("message") message: Option[String] = None,
    @jsonField("new_branch") newBranch: Option[String] = None,
    @jsonField("sha") sha: String,
    @jsonField("signoff") signoff: Option[Boolean] = None
)

object DeleteFileOptions:
  given JsonCodec[DeleteFileOptions] = DeriveJsonCodec.gen[DeleteFileOptions]
