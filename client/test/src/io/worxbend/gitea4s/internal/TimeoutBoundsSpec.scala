package io.worxbend.gitea4s.internal

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.model.Auth
import sttp.model.Uri.UriContext
import zio.test.*

import scala.concurrent.duration.*

object TimeoutBoundsSpec extends ZIOSpecDefault:

  private val baseConfig: GiteaConfig = GiteaConfig.default(uri"https://gitea.example", Auth.Anonymous)

  def spec =
    suite("TimeoutBounds")(
      test("exposes 1ms .. Int.MaxValue ms bounds") {
        assertTrue(
          TimeoutBounds.minMillis == 1L,
          TimeoutBounds.maxMillis == Int.MaxValue.toLong
        )
      },
      test("accepts boundary timeout values and returns whole milliseconds") {
        val minTimeout = 1.millis
        val maxTimeout = FiniteDuration(Int.MaxValue.toLong, MILLISECONDS)

        assertTrue(
          TimeoutBounds.validTimeoutMillis(baseConfig.withTimeout(minTimeout)) == Right(1L),
          TimeoutBounds.validTimeoutMillis(baseConfig.withTimeout(maxTimeout)) == Right(Int.MaxValue.toLong)
        )
      },
      test("rejects out-of-bounds timeouts with the exact diagnostic string") {
        val invalidTimeouts = List(
          -1.millis,
          0.millis,
          500.micros,
          FiniteDuration(Int.MaxValue.toLong + 1L, MILLISECONDS)
        )

        val results = invalidTimeouts.map { timeout =>
          val expected =
            s"Invalid config.timeout ($timeout): must be between ${TimeoutBounds.minMillis}ms and ${TimeoutBounds.maxMillis}ms"
          TimeoutBounds.validTimeoutMillis(baseConfig.withTimeout(timeout)) == Left(expected)
        }

        assertTrue(results.forall(identity))
      }
    )
