package io.worxbend.gitea4s.internal.observability

import io.worxbend.gitea4s.observability.{GiteaObserver, RequestEvent}
import zio.{UIO, ZIO}

/** Isolates a left observer in `GiteaObserver.++` outside the public trait bytecode. */
private[gitea4s] object GiteaObserverSequence:
  def isolateLeft(observer: GiteaObserver, event: RequestEvent): UIO[Unit] =
    // `catchAllCause` isolates both defects and self-interruption (`ZIO.interrupt`)
    // so a faulty left observer cannot skip `that`, while external `fiber.interrupt`
    // leaves the fiber marked interrupted and still aborts before the right observer runs.
    ZIO.suspendSucceed(observer.onComplete(event)).catchAllCause(_ => ZIO.unit)
