package io.worxbend.gitea4s

/** The content types this client negotiates.
  *
  * A closed type makes a mismatched content type a compile error rather than a
  * request that quietly asks for the wrong thing.
  */
private[gitea4s] enum Accept(val headerValue: String):
  case Json extends Accept("application/json")
  case OctetStream extends Accept("application/octet-stream")
  case TextPlain extends Accept("text/plain")
  case Html extends Accept("text/html")
