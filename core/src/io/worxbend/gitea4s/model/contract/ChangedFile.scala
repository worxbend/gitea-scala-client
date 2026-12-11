package io.worxbend.gitea4s.model.contract

import zio.json.*

/** ChangedFile store information about files affected by the pull request
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.ChangedFile`.
  *
  * @param additions The number of lines added to the file
  * @param changes The total number of changes to the file
  * @param contentsUrl The API URL to get the file contents
  * @param deletions The number of lines deleted from the file
  * @param filename The name of the changed file
  * @param htmlUrl The HTML URL to view the file changes
  * @param previousFilename The previous filename if the file was renamed
  * @param rawUrl The raw URL to download the file
  * @param status The status of the file change (added, modified, deleted, etc.)
  */
final case class ChangedFile(
    @jsonField("additions") additions: Option[Long] = None,
    @jsonField("changes") changes: Option[Long] = None,
    @jsonField("contents_url") contentsUrl: Option[String] = None,
    @jsonField("deletions") deletions: Option[Long] = None,
    @jsonField("filename") filename: Option[String] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("previous_filename") previousFilename: Option[String] = None,
    @jsonField("raw_url") rawUrl: Option[String] = None,
    @jsonField("status") status: Option[String] = None
)

object ChangedFile:
  given JsonCodec[ChangedFile] = DeriveJsonCodec.gen[ChangedFile]
