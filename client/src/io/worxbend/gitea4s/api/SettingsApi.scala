package io.worxbend.gitea4s.api

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.{GeneralAPISettings, GeneralAttachmentSettings, GeneralRepoSettings, GeneralUISettings}
import zio.IO

/** Public instance settings reported by the Gitea server, reached through `client.settings`.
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
trait SettingsApi:
  /** Fetches the instance's public API settings (such as paging limits). `GET /settings/api`. */
  def api: IO[GiteaError, GeneralAPISettings]

  /** Fetches the instance's public attachment settings (such as size and type limits). `GET /settings/attachment`. */
  def attachments: IO[GiteaError, GeneralAttachmentSettings]

  /** Fetches the instance's public repository settings. `GET /settings/repository`. */
  def repositories: IO[GiteaError, GeneralRepoSettings]

  /** Fetches the instance's public UI settings. `GET /settings/ui`. */
  def ui: IO[GiteaError, GeneralUISettings]
