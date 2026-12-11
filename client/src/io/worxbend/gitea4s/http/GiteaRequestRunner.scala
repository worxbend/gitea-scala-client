package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.internal.GiteaRequestExecutor
import sttp.client4.Backend
import zio.{IO, Task}

/** Runs a [[GiteaRequest]] the way a client built from the same configuration does.
  *
  * Use it to send a request taken from a `Generated*Requests` builder, for
  * example an idempotent write opted into retries with
  * `copy(retryable = true)`. It applies the configuration's retry budget,
  * observer and attempt timeout; see [[GiteaRequest.retryable]] for the
  * failures it retries. The caller owns `backend` and closes it.
  *
  * Build one with [[GiteaRequestRunner.fromConfig]].
  */
final class GiteaRequestRunner private (config: GiteaConfig, backend: Backend[Task]):
  // Built here, not passed in, so the internal executor type stays out of the published constructor.
  private val executor: GiteaRequestExecutor = GiteaRequestExecutor.fromConfig(config, backend)

  /** Sends `request` and decodes its response.
    *
    * The effect is lazy: `request` is built, and sent, each time the effect
    * runs. It fails with `GiteaError` on a non-success status, a transport
    * failure, an attempt timeout or a body that does not decode. Interrupting
    * the effect interrupts the call and any pending retry; it is not reported
    * as a `GiteaError`.
    */
  def send[A](request: => GiteaRequest[A]): IO[GiteaError, A] =
    executor.send(request)

object GiteaRequestRunner:

  /** A runner sending through `backend` with the retry budget and observer of `config`. Building it sends nothing. */
  def fromConfig(config: GiteaConfig, backend: Backend[Task]): GiteaRequestRunner =
    new GiteaRequestRunner(config, backend)
