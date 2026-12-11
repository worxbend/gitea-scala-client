package io.worxbend.gitea4s.api

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.CurrentAccessToken
import zio.IO

/** Operations on the token currently authenticating the client.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a
  * non-success status, on a transport failure or timeout, and on a body that does not decode.
  * A GET or HEAD that fails with a retryable error is retried up to `GiteaConfig.maxRetries`
  * times; other methods are sent once.
  */
trait TokensApi:
  def current: IO[GiteaError, CurrentAccessToken]

  /** Revokes the current token. Subsequent requests using it cannot authenticate. */
  def revokeCurrent: IO[GiteaError, Unit]
