package io.worxbend.gitea4s.internal.http

import scala.annotation.tailrec

/** Reads pagination relations from RFC 8288 Link fields without interpreting targets. */
private[gitea4s] object PaginationLinks:
  private final val ModeOutside = 0
  private final val ModeTarget = 1
  private final val ModeQuoted = 2
  private final val ModeEscaped = 3

  def hasNext(headers: Iterable[String]): Boolean =
    headers.iterator.flatMap(linkValues).exists(hasNextRelation)

  // A malformed trailing link-value is dropped on its own, so it cannot hide
  // a valid next relation earlier in the same field.
  private def linkValues(field: String): List[String] =
    val split = splitOutsideValues(field, ',')
    split.closed ++ split.trailing.toList

  private def hasNextRelation(link: String): Boolean =
    linkParts(link) match
      case target :: parameters if isUriReference(target) =>
        relParameter(parameters).exists(relationTypes(_).exists(_.equalsIgnoreCase("next")))
      case _ => false

  // An unterminated target or quoted parameter makes the whole link-value malformed.
  private def linkParts(link: String): List[String] =
    val split = splitOutsideValues(link, ';')
    split.trailing.fold(Nil)(trailing => split.closed :+ trailing)

  private def isUriReference(segment: String): Boolean =
    segment.startsWith("<") && segment.endsWith(">") && segment.indexOf('>', 1) == segment.length - 1

  private def relParameter(parameters: List[String]): Option[String] =
    @tailrec
    def loop(remaining: List[String]): Option[String] =
      remaining match
        case Nil => None
        case param :: rest =>
          val eq = param.indexOf('=')
          if eq >= 3 && isRelName(param, eq) then Some(param.substring(eq + 1).trim)
          else loop(rest)

    loop(parameters)

  private def isRelName(param: String, eq: Int): Boolean =
    var start = 0
    while start < eq && param.charAt(start) <= ' ' do start += 1
    var end = eq
    while end > start && param.charAt(end - 1) <= ' ' do end -= 1
    end - start == 3 && param.regionMatches(true, start, "rel", 0, 3)

  private def relationTypes(value: String): List[String] =
    if value.startsWith("\"") && value.endsWith("\"") && value.length >= 2 then
      unescapeQuotedString(value.substring(1, value.length - 1))
        .map(splitSpaces)
        .getOrElse(Nil)
    else if value.nonEmpty && !value.exists(_.isWhitespace) && !value.contains('"') then List(value)
    else Nil

  private def splitSpaces(value: String): List[String] =
    val len = value.length
    val tokens = List.newBuilder[String]
    var index = 0
    while index < len do
      while index < len && value.charAt(index) == ' ' do index += 1
      if index < len then
        val start = index
        while index < len && value.charAt(index) != ' ' do index += 1
        val _ = tokens += value.substring(start, index)
    tokens.result()

  private def unescapeQuotedString(inner: String): Option[String] =
    if inner.indexOf('\\') < 0 then
      if inner.indexOf('"') < 0 then Some(inner) else None
    else
      val out = StringBuilder(inner.length)
      @tailrec
      def loop(index: Int): Option[String] =
        if index >= inner.length then Some(out.toString)
        else
          inner.charAt(index) match
            case '"' => None
            case '\\' =>
              if index + 1 < inner.length then
                out.append(inner.charAt(index + 1))
                loop(index + 2)
              else None
            case ch =>
              out.append(ch)
              loop(index + 1)
      loop(0)

  /** Segments closed by a separator, then the trailing segment, absent when it ends inside a target or quoted value. */
  private final case class SplitValues(closed: List[String], trailing: Option[String])

  // Commas and semicolons inside URI targets or quoted parameters are data,
  // not separators. A quoted-pair also prevents its quote from ending a value.
  private def splitOutsideValues(value: String, separator: Char): SplitValues =
    val len = value.length
    val parts = List.newBuilder[String]

    @tailrec
    def loop(index: Int, segmentStart: Int, mode: Int): SplitValues =
      if index >= len then
        val trailing = if mode == ModeOutside then Some(value.substring(segmentStart).trim) else None
        SplitValues(parts.result(), trailing)
      else
        val ch = value.charAt(index)
        mode match
          case ModeEscaped =>
            loop(index + 1, segmentStart, ModeQuoted)
          case ModeQuoted =>
            val nextMode =
              if ch == '\\' then ModeEscaped
              else if ch == '"' then ModeOutside
              else ModeQuoted
            loop(index + 1, segmentStart, nextMode)
          case ModeTarget =>
            val nextMode = if ch == '>' then ModeOutside else ModeTarget
            loop(index + 1, segmentStart, nextMode)
          case _ =>
            if ch == '"' then loop(index + 1, segmentStart, ModeQuoted)
            else if ch == '<' then loop(index + 1, segmentStart, ModeTarget)
            else if ch == separator then
              val _ = parts += value.substring(segmentStart, index).trim
              loop(index + 1, index + 1, ModeOutside)
            else loop(index + 1, segmentStart, ModeOutside)

    loop(0, 0, ModeOutside)
