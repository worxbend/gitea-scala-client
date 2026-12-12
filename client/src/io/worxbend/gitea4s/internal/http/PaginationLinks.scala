package io.worxbend.gitea4s.internal.http

import scala.annotation.tailrec

/** Reads pagination relations from RFC 8288 Link fields without interpreting targets. */
private[gitea4s] object PaginationLinks:
  private object Patterns:
    val Spaces: scala.util.matching.Regex = " +".r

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
    parameters.iterator
      .map(_.split("=", 2))
      .collectFirst { case Array(name, value) if name.trim.equalsIgnoreCase("rel") => value.trim }

  private def relationTypes(value: String): List[String] =
    if value.startsWith("\"") && value.endsWith("\"") && value.length >= 2 then
      unescapeQuotedString(value.substring(1, value.length - 1))
        .map(Patterns.Spaces.split(_).toList)
        .getOrElse(Nil)
    else if value.nonEmpty && !value.exists(_.isWhitespace) && !value.contains('"') then List(value)
    else Nil

  private def unescapeQuotedString(inner: String): Option[String] =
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

  private enum ScanMode:
    case Outside
    case Target
    case Quoted
    case Escaped

  private final case class LinkScan(position: Int, parts: List[String], mode: ScanMode)

  /** Segments closed by a separator, then the trailing segment, absent when it ends inside a target or quoted value. */
  private final case class SplitValues(closed: List[String], trailing: Option[String])

  // Commas and semicolons inside URI targets or quoted parameters are data,
  // not separators. A quoted-pair also prevents its quote from ending a value.
  private def splitOutsideValues(value: String, separator: Char): SplitValues =
    val scan =
      value.indices.foldLeft(LinkScan(0, List.empty[String], ScanMode.Outside)): (scan, index) =>
        advance(scan, value, index, separator)
    val trailing = Option.when(scan.mode == ScanMode.Outside)(value.substring(scan.position).trim)
    SplitValues(scan.parts.reverse, trailing)

  private def advance(scan: LinkScan, value: String, index: Int, separator: Char): LinkScan =
    val character = value.charAt(index)
    scan.mode match
      case ScanMode.Escaped =>
        scan.copy(mode = ScanMode.Quoted)
      case ScanMode.Quoted =>
        character match
          case '\\' => scan.copy(mode = ScanMode.Escaped)
          case '"'  => scan.copy(mode = ScanMode.Outside)
          case _    => scan
      case ScanMode.Target =>
        if character == '>' then scan.copy(mode = ScanMode.Outside) else scan
      case ScanMode.Outside =>
        character match
          case '"' => scan.copy(mode = ScanMode.Quoted)
          case '<' => scan.copy(mode = ScanMode.Target)
          case _ if character == separator => closeSegment(scan, value, index)
          case _ => scan

  private def closeSegment(scan: LinkScan, value: String, index: Int): LinkScan =
    val segment = value.substring(scan.position, index).trim
    scan.copy(position = index + 1, parts = segment :: scan.parts)
