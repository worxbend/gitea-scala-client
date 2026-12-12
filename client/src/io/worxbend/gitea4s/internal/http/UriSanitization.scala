package io.worxbend.gitea4s.internal.http

import sttp.model.Uri

/** Strips credential-bearing URI components before requests are sent or stored by config readers. */
private[gitea4s] object UriSanitization:

  // Neither the JDK client nor OkHttp transmits URI userinfo, and Gitea's REST
  // API does not honour it, but sttp renders the authority into every exception
  // message, so a connect failure would surface the password inside a
  // TransportError. Stripping rather than rejecting keeps such a URL working.
  def stripUserInfo(uri: Uri): Uri =
    uri.authority.flatMap(_.userInfo) match
      case None => uri
      case Some(_) => uri.copy(authority = uri.authority.map(_.userInfo(None)))

  /** Strips userinfo, query segments, and fragment from a base URL. */
  def stripBaseUrlCredentials(uri: Uri): Uri =
    val withoutUserInfo = stripUserInfo(uri)
    if withoutUserInfo.querySegments.isEmpty && withoutUserInfo.fragmentSegment.isEmpty then withoutUserInfo
    else withoutUserInfo.copy(querySegments = Vector.empty, fragmentSegment = None)

  /** Strips userinfo and fragment from a request URI, preserving endpoint query parameters. */
  def stripUserInfoAndFragment(uri: Uri): Uri =
    val withoutUserInfo = stripUserInfo(uri)
    if withoutUserInfo.fragmentSegment.isEmpty then withoutUserInfo
    else withoutUserInfo.copy(fragmentSegment = None)
