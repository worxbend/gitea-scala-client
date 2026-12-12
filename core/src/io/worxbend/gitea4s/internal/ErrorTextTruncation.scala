package io.worxbend.gitea4s.internal

/** Bounds error text safely at UTF-16 surrogate-pair boundaries. */
private[gitea4s] object ErrorTextTruncation:
  /** Cuts `text` to at most `maxChars` UTF-16 code units without splitting a surrogate pair. */
  def truncate(text: String, maxChars: Int): String =
    if maxChars <= 0 then ""
    else if text.length <= maxChars then text
    else
      val cut =
        if Character.isHighSurrogate(text.charAt(maxChars - 1)) then maxChars - 1
        else maxChars
      text.substring(0, cut)

  /** Returns `cause.getMessage` bounded at `maxChars` when non-blank, or `cause.getClass.getName` otherwise. */
  def throwableMessage(cause: Throwable, maxChars: Int): String =
    Option(cause.getMessage).filter(_.trim.nonEmpty) match
      case Some(msg) => truncate(msg, maxChars)
      case None      => cause.getClass.getName
