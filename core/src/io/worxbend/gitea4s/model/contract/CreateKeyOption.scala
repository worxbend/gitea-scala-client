package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateKeyOption options when creating a key
  *
  * @param key An armored SSH key to add
  * @param readOnly Describe if the key has only read access or read/write
  * @param title Title of the key to add
  */
final case class CreateKeyOption(
    @jsonField("key") key: String,
    @jsonField("read_only") readOnly: Option[Boolean] = None,
    @jsonField("title") title: String
)

object CreateKeyOption:
  given JsonCodec[CreateKeyOption] = DeriveJsonCodec.gen[CreateKeyOption]
