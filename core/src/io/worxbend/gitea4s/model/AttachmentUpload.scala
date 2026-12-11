package io.worxbend.gitea4s.model

import zio.Chunk

/** File bytes and the filename sent in a multipart attachment upload.
  *
  * `toString` shows the file name and byte count, not the bytes.
  */
final case class AttachmentUpload(fileName: String, content: Chunk[Byte]):
  override def toString: String = s"AttachmentUpload($fileName, ${content.size} bytes)"
