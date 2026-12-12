package io.worxbend.gitea4s.backend.zio.internal

import sttp.client4.BackendOptions

import java.net.{Authenticator, PasswordAuthentication}

/** Proxy `Authenticator` factories that scope credentials to the configured HTTP proxy endpoint. */
private[zio] object ProxyAuthenticators:

  /** Returns an `Authenticator` that supplies `auth` only for `PROXY` challenges from `proxyHost:proxyPort`. */
  def httpProxy(proxyHost: String, proxyPort: Int, auth: BackendOptions.ProxyAuth): Authenticator =
    new Authenticator:
      override protected def getPasswordAuthentication: PasswordAuthentication =
        if getRequestorType == Authenticator.RequestorType.PROXY &&
          Option(getRequestingHost).exists(_.equalsIgnoreCase(proxyHost)) &&
          getRequestingPort == proxyPort
        then new PasswordAuthentication(auth.username, auth.password.toCharArray)
        else null
