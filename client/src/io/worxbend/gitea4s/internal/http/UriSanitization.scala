package io.worxbend.gitea4s.internal.http

import io.worxbend.gitea4s.GiteaConfigParsing
import sttp.model.Uri

/** Strips credential-bearing URI components before requests are sent or stored by config readers. */
private[gitea4s] object UriSanitization:

  /** Strips userinfo, query segments, and fragment from a base URL. */
  def stripBaseUrlCredentials(uri: Uri): Uri =
    val withoutUserInfo = GiteaConfigParsing.stripUserInfo(uri)
    if withoutUserInfo.querySegments.isEmpty && withoutUserInfo.fragmentSegment.isEmpty then withoutUserInfo
    else withoutUserInfo.copy(querySegments = Vector.empty, fragmentSegment = None)

  /** Strips userinfo and fragment from a request URI, preserving endpoint query parameters. */
  def stripUserInfoAndFragment(uri: Uri): Uri =
    val withoutUserInfo = GiteaConfigParsing.stripUserInfo(uri)
    if withoutUserInfo.fragmentSegment.isEmpty then withoutUserInfo
    else withoutUserInfo.copy(fragmentSegment = None)
