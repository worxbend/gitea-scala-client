package io.worxbend.gitea4s.model.contract

import zio.json.*

/** GetFilesOptions options for retrieving metadate and content of multiple files
  *
  * @param files Files is the list of file paths to retrieve
  */
final case class GetFilesOptions(
    @jsonField("files") files: Option[List[String]] = None
)

object GetFilesOptions:
  given JsonCodec[GetFilesOptions] = DeriveJsonCodec.gen[GetFilesOptions]
