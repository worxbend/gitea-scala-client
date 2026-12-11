package io.worxbend.gitea4s.model.contract

import zio.json.*

/** ChangeFileOperation for creating, updating or deleting a file
  *
  * @param content new or updated file content, it must be base64 encoded
  * @param fromPath old path of the file to move
  * @param operation indicates what to do with the file: "create" for creating a new file, "update" for updating an
  *   existing file, "upload" for creating or updating a file, "rename" for renaming a file, and "delete" for deleting
  *   an existing file.
  * @param path path to the existing or new file
  * @param sha the blob ID (SHA) for the file that already exists, required for changing existing files
  */
final case class ChangeFileOperation(
    @jsonField("content") content: Option[String] = None,
    @jsonField("from_path") fromPath: Option[String] = None,
    @jsonField("operation") operation: String,
    @jsonField("path") path: String,
    @jsonField("sha") sha: Option[String] = None
)

object ChangeFileOperation:
  given JsonCodec[ChangeFileOperation] = DeriveJsonCodec.gen[ChangeFileOperation]
