package io.worxbend.gitea4s

import io.worxbend.gitea4s.observability.{GiteaObserver, RequestEvent}
import sttp.client4.impl.zio.RIOMonadAsyncError
import sttp.client4.testing.BackendStub
import zio.test.TestClock
import zio.{Chunk, Clock, Duration, Ref, Task, UIO, ZIO}

import java.time.Instant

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
    awaitRetrySleeps(count, baseline = Nil)

  /** The sleeps pending right now; take it before forking a call and pass it to `awaitRetrySleeps`.
    *
    * The test clock keeps an interrupted sleep, so a call that runs after an
    * earlier one in the same test could otherwise count a sleep that earlier
    * call left behind.
    */
  def pendingSleeps: UIO[List[Instant]] =
    TestClock.sleeps

  /** Waits until `count` retry sleeps that are not in `baseline` are pending. */
  def awaitRetrySleeps(count: Int, baseline: List[Instant]): UIO[Unit] =
    Clock.instant.flatMap { now =>
      val latestRetryDeadline = now.plus(retryDelayCap)
      awaitUntil(TestClock.sleeps)(
        _.diff(baseline).count(deadline => deadline.isAfter(now) && deadline.isBefore(latestRetryDeadline)) >= count
      )
    }

  /** Waits until a sleep ending within `window` of now is pending, ignoring longer ones such as the attempt timeout. */
  def awaitSleepWithin(window: Duration): UIO[Unit] =
    Clock.instant.flatMap { now =>
      val latestDeadline = now.plus(window)
      awaitUntil(TestClock.sleeps)(_.exists(deadline => deadline.isAfter(now) && !deadline.isAfter(latestDeadline)))
    }

  /** Waits until any sleep, such as the attempt timeout or the observer budget, is pending on the test clock. */
  def awaitPendingSleep: UIO[Unit] =
    awaitPendingSleeps(1)

  /** Waits until at least `count` sleeps of any length are pending on the test clock. */
  def awaitPendingSleeps(count: Int): UIO[Unit] =
    awaitUntil(TestClock.sleeps)(_.size >= count)

  /** Waits until `counter` reaches at least `count`. */
  def awaitCount(counter: Ref[Int], count: Int): UIO[Unit] =
    awaitUntil(counter.get)(_ >= count)

  /** Lets `retries` jittered backoff sleeps elapse; each is at most a few hundred milliseconds. */
  def elapseRetrySleeps(retries: Int): UIO[Unit] =
    ZIO.foreachDiscard(1 to retries)(_ => awaitRetrySleep *> TestClock.adjust(Duration.fromSeconds(1)))

  /** Polls `probe` until `done` holds, yielding before each poll so the fiber under test can progress. */
  private def awaitUntil[A](probe: UIO[A])(done: A => Boolean): UIO[Unit] =
    (ZIO.yieldNow *> probe).repeatUntil(done).unit
