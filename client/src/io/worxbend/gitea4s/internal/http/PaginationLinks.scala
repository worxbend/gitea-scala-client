package io.worxbend.gitea4s.internal.http

/** Reads pagination relations from RFC 8288 Link fields without interpreting targets. */
private[gitea4s] object PaginationLinks:
  private object Patterns:
    val QuotedPair: scala.util.matching.Regex = """\\(.)""".r
    val Spaces: scala.util.matching.Regex = " +".r

  def hasNext(headers: Iterable[String]): Boolean =
    headers.iterator.flatMap(splitOutsideValues(_, ',')).exists(hasNextRelation)

  private def hasNextRelation(link: String): Boolean =
    splitOutsideValues(link, ';') match
      case target :: parameters if isUriReference(target) =>
        relParameter(parameters).exists(relationTypes(_).exists(_.equalsIgnoreCase("next")))
      case _ => false

  private def isUriReference(segment: String): Boolean =
    segment.startsWith("<") && segment.endsWith(">")

  private def relParameter(parameters: List[String]): Option[String] =
    parameters.iterator
      .map(_.split("=", 2))
      .collectFirst { case Array(name, value) if name.trim.equalsIgnoreCase("rel") => value.trim }

  private def relationTypes(value: String): List[String] =
    if value.startsWith("\"") && value.endsWith("\"") && value.length >= 2 then
      Patterns.Spaces.split(Patterns.QuotedPair.replaceAllIn(value.substring(1, value.length - 1), "$1")).toList
    else if value.nonEmpty && !value.exists(_.isWhitespace) && !value.contains('"') then List(value)
    else Nil

  private enum ScanMode:
    case Outside
    case Target
    case Quoted
    case Escaped

  private final case class LinkScan(position: Int, parts: List[String], mode: ScanMode)

  // Commas and semicolons inside URI targets or quoted parameters are data,
  // not separators. A quoted-pair also prevents its quote from ending a value.
  private def splitOutsideValues(value: String, separator: Char): List[String] =
    val scan =
      value.indices.foldLeft(LinkScan(0, List.empty[String], ScanMode.Outside)):
        (scan, index) =>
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
                case _ if character == separator =>
                  val segment = value.substring(scan.position, index).trim
                  scan.copy(position = index + 1, parts = segment :: scan.parts)
                case _ => scan
    if scan.mode == ScanMode.Outside then (value.substring(scan.position).trim :: scan.parts).reverse
    else Nil
