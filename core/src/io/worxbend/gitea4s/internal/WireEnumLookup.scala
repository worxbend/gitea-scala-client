package io.worxbend.gitea4s.internal

/** Shared wire-value lookup for JSON and HTTP parameter enums, validating uniqueness at initialization. */
private[gitea4s] final class WireEnumLookup[E](values: Array[E], label: String, wireValue: E => String):
  private val byWireValue: Map[String, E] =
    values.iterator.map(v => wireValue(v) -> v).toMap

  require(byWireValue.size == values.length, s"duplicate $label wire values")

  def get(value: String): Option[E] =
    byWireValue.get(value)

  def fromString(value: String): Either[String, E] =
    get(value).toRight(s"Unknown $label: $value")
