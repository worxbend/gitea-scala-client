package io.worxbend.gitea4s.model.contract

import zio.json.*

/** CreateKeyOption options when creating a key
  *
  * Required on the wire: `key`, `title`. Construct with named arguments; optional fields default to `None` and are
  * omitted from the JSON.
  *
  * @param key An armored SSH key to add
  * @param readOnly Describe if the key has only read access or read/write
  * @param title Title of the key to add
  */
final case class CreateKeyOption(
    key: String,
    @jsonField("read_only") readOnly: Option[Boolean] = None,
    title: String
)

object CreateKeyOption:
  given JsonCodec[CreateKeyOption] = DeriveJsonCodec.gen[CreateKeyOption]
