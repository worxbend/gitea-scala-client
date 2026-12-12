package io.worxbend.gitea4s.api

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.CurrentAccessToken
import zio.IO

/** Operations on the token currently authenticating the client, reached through `client.tokens`.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a
  * non-success status, on a transport failure or timeout, and on a body that does not decode.
  * A GET or HEAD that fails with a retryable error is retried up to `GiteaConfig.maxRetries`
  * times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set: a transient
  * transport failure, a 429, or a 500/502/503/504. Other methods are sent once.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a
  * `GiteaError`.
  *
  * Implement this trait for test doubles only; see the implementation policy in [[io.worxbend.gitea4s.GiteaClient]].
  */
trait TokensApi:
  /** Fetches metadata for the access token currently authenticating the client. `GET /token`. */
  def current: IO[GiteaError, CurrentAccessToken]

  /** Revokes the current token. `DELETE /token`. Subsequent requests using it cannot authenticate. */
  def revokeCurrent: IO[GiteaError, Unit]
