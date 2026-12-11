package io.worxbend.gitea4s.model.contract

import zio.json.*

/** UpdateFileOptions options for updating or creating a file Note: `author` and `committer` are optional (if only one
  * is given, it will be used for the other, otherwise the authenticated user will be used)
  *
  * @param branch branch (optional) is the base branch for the changes. If not supplied, the default branch is used
  * @param content content must be base64 encoded
  * @param forcePush force_push (optional) will do a force-push if the new branch already exists
  * @param fromPath from_path (optional) is the path of the original file which will be moved/renamed to the path in the
  *   URL
  * @param message message (optional) is the commit message of the changes. If not supplied, a default message will be
  *   used
  * @param newBranch new_branch (optional) will make a new branch from base branch for the changes. If not supplied, the
  *   changes will be committed to the base branch
  * @param sha the blob ID (SHA) for the file that already exists to update, or leave it empty to create a new file
  * @param signoff Add a Signed-off-by trailer by the committer at the end of the commit log message.
  */
final case class UpdateFileOptions(
    @jsonField("author") author: Option[Identity] = None,
    @jsonField("branch") branch: Option[String] = None,
    @jsonField("committer") committer: Option[Identity] = None,
    @jsonField("content") content: String,
    @jsonField("dates") dates: Option[CommitDateOptions] = None,
    @jsonField("force_push") forcePush: Option[Boolean] = None,
    @jsonField("from_path") fromPath: Option[String] = None,
    @jsonField("message") message: Option[String] = None,
    @jsonField("new_branch") newBranch: Option[String] = None,
    @jsonField("sha") sha: Option[String] = None,
    @jsonField("signoff") signoff: Option[Boolean] = None
)

object UpdateFileOptions:
  given JsonCodec[UpdateFileOptions] = DeriveJsonCodec.gen[UpdateFileOptions]
