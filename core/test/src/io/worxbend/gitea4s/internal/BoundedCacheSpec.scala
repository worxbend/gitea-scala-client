package io.worxbend.gitea4s.internal

import zio.ZIO
import zio.test.*

import java.util.concurrent.{Callable, CountDownLatch, Executors, TimeUnit}
import java.util.concurrent.atomic.AtomicInteger

object BoundedCacheSpec extends ZIOSpecDefault:
  private final class Box(val label: String)

  def spec =
    suite("BoundedCache")(
      test("reuses cached entries without re-evaluating create") {
        val cache = BoundedCache[String, Box](maxEntries = 4)
        val evaluations = new AtomicInteger(0)

        def create(label: String): Box =
          val _ = evaluations.incrementAndGet()
          new Box(label)

        val first = cache.getOrElseCreate("k")(create("a"))
        val second = cache.getOrElseCreate("k")(create("b"))

        assertTrue(
          first eq second,
          first.label == "a",
          evaluations.get() == 1
        )
      },
      test("bounds retained entries to maxEntries while still creating on overflow") {
        val cache = BoundedCache[String, Box](maxEntries = 2)
        val evaluations = new AtomicInteger(0)

        def create(label: String): Box =
          val _ = evaluations.incrementAndGet()
          new Box(label)

        val k1 = cache.getOrElseCreate("k1")(create("v1"))
        val k2 = cache.getOrElseCreate("k2")(create("v2"))
        val overflow1 = cache.getOrElseCreate("k3")(create("v3-a"))
        val overflow2 = cache.getOrElseCreate("k3")(create("v3-b"))

        assertTrue(
          cache.getOrElseCreate("k1")(create("unused")) eq k1,
          cache.getOrElseCreate("k2")(create("unused")) eq k2,
          overflow1 ne overflow2,
          overflow1.label == "v3-a",
          overflow2.label == "v3-b",
          evaluations.get() == 4
        )
      },
      test("rejects negative maxEntries and supports zero-capacity uncached mode") {
        val negative = scala.util.Try(BoundedCache[String, Box](-1))
        val zeroCache = BoundedCache[String, Box](0)
        val a = zeroCache.getOrElseCreate("k")(new Box("a"))
        val b = zeroCache.getOrElseCreate("k")(new Box("b"))

        assertTrue(
          negative.isFailure,
          a ne b
        )
      },
      test("concurrent misses for the same key create and share one instance") {
        val cache = BoundedCache[String, Box](maxEntries = 4)
        val evaluations = new AtomicInteger(0)
        val workers = 8
        val ready = new CountDownLatch(workers)
        val start = new CountDownLatch(1)

        def request: Callable[Box] =
          () =>
            ready.countDown()
            if !start.await(10, TimeUnit.SECONDS) then
              throw IllegalStateException("BoundedCache test workers did not start")
            cache.getOrElseCreate("shared") {
              val _ = evaluations.incrementAndGet()
              new Box("shared")
            }

        ZIO.acquireReleaseWith(ZIO.succeed(Executors.newFixedThreadPool(workers)))(executor =>
          ZIO.succeed(executor.shutdownNow()).unit
        ) { executor =>
          ZIO.attemptBlocking {
            val futures = Vector.fill(workers)(executor.submit(request))
            val allReady = ready.await(10, TimeUnit.SECONDS)
            start.countDown()
            val results = futures.map(_.get(10, TimeUnit.SECONDS))
            val distinct = results.count(box => box ne results.head)
            assertTrue(allReady, evaluations.get() == 1, distinct == 0)
          }.ensuring(ZIO.succeed(start.countDown()))
        }
      }
    )
