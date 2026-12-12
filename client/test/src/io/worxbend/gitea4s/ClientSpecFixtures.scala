package io.worxbend.gitea4s

import io.worxbend.gitea4s.observability.{GiteaObserver, RequestEvent}
import sttp.client4.{Backend, GenericRequest, Response, StringBody}
import sttp.client4.impl.zio.RIOMonadAsyncError
import sttp.client4.testing.{BackendStub, StubBody}
import zio.json.*
import zio.json.ast.Json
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

  /** Outcomes a scripted backend replays in order, one per request. */
  type ResponseScript = Ref[List[Task[Response[StubBody]]]]

  def taskStub: BackendStub[Task] =
    BackendStub[Task](new RIOMonadAsyncError[Any])

  /** A script of request outcomes, failures included, for `scriptedBackend`. */
  def scriptedResults(results: Task[Response[StubBody]]*): UIO[ResponseScript] =
    Ref.make(results.toList)

  /** A script of successful responses, for `scriptedBackend`. */
  def scriptedResponses(responses: Response[StubBody]*): UIO[ResponseScript] =
    scriptedResults(responses.map(ZIO.succeed(_))*)

  /** A backend answering each request with the next entry of `script`; it fails once the script runs out. */
  def scriptedBackend(script: ResponseScript): Backend[Task] =
    scriptedBackend(script, _ => ZIO.unit)

  /** Like `scriptedBackend(script)`, but runs `inspect` on every request first; a failing `inspect` fails the send. */
  def scriptedBackend(script: ResponseScript, inspect: GenericRequest[?, ?] => Task[Unit]): Backend[Task] =
    taskStub.whenAnyRequest.thenRespondF(request => inspect(request) *> nextScripted(script))

  /** Whether the body of `request` is a JSON object holding every field of `expectedFields`, compared structurally. */
  def hasJsonFields(request: GenericRequest[?, ?], expectedFields: String): Boolean =
    val expected = expectedFields
      .fromJson[Json.Obj]
      .fold(
        error => throw IllegalArgumentException(s"Invalid expectedFields JSON in test fixture: $error"),
        identity
      )
    jsonObjectBody(request).exists { actual =>
      expected.fields.forall((name, value) => actual.get(name).contains(value))
    }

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
    Clock.instant.flatMap(now => awaitUntil(pendingRetryDeadlines(now))(_.diff(baseline).size >= count))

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

  /** Lets `retries` jittered backoff sleeps elapse, one at a time.
    *
    * Moves the clock exactly to the pending sleep's deadline rather than by a
    * fixed step: a step long enough for one backoff can also cover the next
    * one when the retried attempt fails fast, which leaves a later wait with
    * no sleep to find.
    */
  def elapseRetrySleeps(retries: Int): UIO[Unit] =
    ZIO.foreachDiscard(1 to retries)(_ => measureNextRetrySleep)

  /** Waits for the next retry sleep, advances the test clock to its deadline, and returns its duration. */
  def measureNextRetrySleep: UIO[Duration] =
    for
      now <- Clock.instant
      deadline <- nextRetryDeadline(now)
      _ <- TestClock.setTime(deadline)
    yield java.time.Duration.between(now, deadline)

  private def nextScripted(script: ResponseScript): Task[Response[StubBody]] =
    script.modify {
      case next :: rest => (next, rest)
      case Nil => (ZIO.fail(IllegalStateException("scripted backend has no remaining responses")), Nil)
    }.flatten

  private def jsonObjectBody(request: GenericRequest[?, ?]): Option[Json.Obj] =
    request.body match
      case StringBody(value, _, _) => value.fromJson[Json.Obj].toOption
      case _ => None

  /** Waits for a retry sleep after `now` to be pending and returns the earliest such deadline. */
  private def nextRetryDeadline(now: Instant): UIO[Instant] =
    (ZIO.yieldNow *> pendingRetryDeadlines(now)).repeatUntil(_.nonEmpty).map(_.min)

  /** The pending sleeps that end after `now` but before the retry delay cap, i.e. retry backoffs. */
  private def pendingRetryDeadlines(now: Instant): UIO[List[Instant]] =
    val latestRetryDeadline = now.plus(retryDelayCap)
    TestClock.sleeps.map(_.filter(deadline => deadline.isAfter(now) && deadline.isBefore(latestRetryDeadline)))

  /** Polls `probe` until `done` holds, yielding before each poll so the fiber under test can progress. */
  private def awaitUntil[A](probe: UIO[A])(done: A => Boolean): UIO[Unit] =
    (ZIO.yieldNow *> probe).repeatUntil(done).unit
