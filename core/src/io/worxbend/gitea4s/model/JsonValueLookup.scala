package io.worxbend.gitea4s.model

import zio.json.*

/** The single wire-value mapping shared by the enums in this package.
  *
  * `private[model]` hides it from Scala callers. It still appears in
  * `api-snapshot/core.txt` because qualified-private compiles to public
  * bytecode; it is not part of the supported API.
  */
private[model] final class JsonValueLookup[A](
    values: Array[A],
    label: String,
    jsonValue: A => String
):
  private val byJsonValue: Map[String, A] =
    values.map(value => jsonValue(value) -> value).toMap

  require(byJsonValue.size == values.length, s"duplicate $label wire values")

  /** Strict: an unrecognised value is an error, because write positions must not send a value Gitea rejects. */
  def fromString(value: String): Either[String, A] =
    byJsonValue.get(value).toRight(s"Unknown $label: $value")

  def codec: JsonCodec[A] =
    summon[JsonCodec[String]].transformOrFail(fromString, jsonValue)

  /** Lenient: an unrecognised value decodes as `None`; `null` and an absent field also decode as `None`.
    *
    * Gitea adds enum members between minor versions. A strict decoder would fail the whole
    * response page, and with it the paginated stream, over one unknown string.
    *
    * Placed in an enum's companion, this instance is more specific than zio-json's
    * `JsonDecoder.option`, so it wins for that enum's `Option` fields.
    */
  def lenientOptionDecoder: JsonDecoder[Option[A]] =
    JsonDecoder.option[String].map(_.flatMap(byJsonValue.get))
