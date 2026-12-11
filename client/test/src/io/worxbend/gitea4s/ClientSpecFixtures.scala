package io.worxbend.gitea4s

import io.worxbend.gitea4s.observability.{GiteaObserver, RequestEvent}
import sttp.client4.impl.zio.RIOMonadAsyncError
import sttp.client4.testing.BackendStub
import zio.test.TestClock
import zio.{Chunk, Clock, Duration, Ref, Task, UIO}

/** Shared fixtures for specs that drive the client through a stubbed `Task` backend.
  *
  * The retry helpers exist because a forked call that retries sleeps on the
  * test clock. Advancing the clock before that sleep is registered moves time
  * past nothing, and the fiber then waits forever, so every adjustment has to
  * wait for the sleep first.
  */
private[gitea4s] object ClientSpecFixtures:
  /** The longest retry delay the executor will schedule; anything later is the attempt timeout. */
  private val retryDelayCap: Duration = Duration.fromSeconds(61)

  def taskStub: BackendStub[Task] =
    BackendStub[Task](new RIOMonadAsyncError[Any])

  def recordingObserver(events: Ref[Chunk[RequestEvent]]): GiteaObserver =
    GiteaObserver.fromFunction(event => events.update(_ :+ event))

  /** Waits until one retry sleep is pending on the test clock. */
  def awaitRetrySleep: UIO[Unit] =
    awaitRetrySleeps(1)

  /** Waits until `count` retry sleeps are pending, for tests that fork several retrying calls at once. */
  def awaitRetrySleeps(count: Int): UIO[Unit] =
    Clock.instant.flatMap { now =>
      val latestRetryDeadline = now.plus(retryDelayCap)
      TestClock.sleeps
        .repeatUntil(_.count(deadline => deadline.isAfter(now) && deadline.isBefore(latestRetryDeadline)) >= count)
        .unit
    }

  /** Waits until any sleep, such as the attempt timeout, is pending on the test clock. */
  def awaitAttemptTimeout: UIO[Unit] =
    TestClock.sleeps.repeatUntil(_.nonEmpty).unit

  /** Lets `retries` jittered backoff sleeps elapse; each is at most a few hundred milliseconds. */
  def elapseRetrySleeps(retries: Int): UIO[Unit] =
    (awaitRetrySleep *> TestClock.adjust(Duration.fromSeconds(1))).repeatN(retries - 1)
