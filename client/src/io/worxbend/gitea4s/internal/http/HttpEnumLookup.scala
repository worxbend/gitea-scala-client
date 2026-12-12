package io.worxbend.gitea4s.internal.http

/** Wire-value lookup for HTTP parameter enums, checking duplicate wire spellings at initialization. */
private[gitea4s] final class HttpEnumLookup[E](values: Array[E], label: String, wireValue: E => String):
  private val byValue: Map[String, E] =
    val pairs = values.toVector.map(value => wireValue(value) -> value)
    val map = pairs.toMap
    require(map.size == pairs.size, s"Duplicate wire value in $label")
    map

  def fromString(value: String): Either[String, E] =
    byValue.get(value).toRight(s"Unknown $label: $value")
