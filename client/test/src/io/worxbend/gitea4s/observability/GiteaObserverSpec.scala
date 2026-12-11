package io.worxbend.gitea4s.observability

import io.worxbend.gitea4s.ClientSpecFixtures.*
import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.{GiteaEndpoints, GiteaRequests}
import io.worxbend.gitea4s.internal.GiteaRequestExecutor
import sttp.client4.*
import sttp.client4.testing.ResponseStub
import sttp.model.StatusCode
import zio.{Chunk, Ref, Task, ZIO}
import zio.test.*

object GiteaObserverSpec extends ZIOSpecDefault:
  private val config = GiteaConfig.anonymous(uri"https://gitea.example")

  private def stub(body: String, status: StatusCode): Backend[Task] =
    taskStub.whenAnyRequest.thenRespond(ResponseStub.adjust(body, status))

  def spec =
    suite("GiteaObserver")(
      test("notifies a success event with the called endpoint when a request succeeds") {
        val backend = stub("""{"id":1,"login":"alice"}""", StatusCode.Ok)
        for
          ref <- Ref.make(Chunk.empty[RequestEvent])
          _ <- GiteaRequestExecutor(backend, maxRetries = 0, recordingObserver(ref)).send(GiteaRequests.currentUser(config))
          events <- ref.get
        yield assertTrue(
          events.size == 1,
          events.headOption.map(_.endpoint) == Some(GiteaEndpoints.userGetCurrent),
          events.headOption.exists(_.succeeded)
        )
      },
      test("notifies a failure event carrying the GiteaError when a request fails") {
        val backend = stub("""{"message":"missing"}""", StatusCode.NotFound)
        for
          ref <- Ref.make(Chunk.empty[RequestEvent])
          result <- GiteaRequestExecutor(backend, maxRetries = 0, recordingObserver(ref))
            .send(GiteaRequests.currentUser(config))
            .either
          events <- ref.get
        yield assertTrue(
          result.isLeft,
          events.size == 1,
          events.headOption.map(_.outcome).exists {
            case RequestOutcome.Failure(_: GiteaError.NotFound) => true
            case _ => false
          }
        )
      },
      test("the logging observer names the wrapped cause and the status") {
        // The class name alone cannot tell a DNS failure from a TLS error or a
        // 502 from a 403, so the line must carry the error summary and status.
        val lines = scala.collection.mutable.ListBuffer.empty[String]
        val capture = new zio.ZLogger[String, Unit]:
          def apply(
              trace: zio.Trace,
              fiberId: zio.FiberId,
              level: zio.LogLevel,
              message: () => String,
              cause: zio.Cause[Any],
              context: zio.FiberRefs,
              spans: List[zio.LogSpan],
              annotations: Map[String, String]
          ): Unit = { val _ = lines.append(message()) }

        val backend = stub("""{"message":"boom"}""", StatusCode.BadGateway)

        GiteaRequestExecutor(backend, maxRetries = 0, GiteaObserver.logging)
          .send(GiteaRequests.currentUser(config))
          .either
          .map { _ =>
            val logged = lines.mkString("\n")
            assertTrue(
              logged.contains("ServerError(502)"),
              logged.contains("status=502")
            )
          }
          .provideLayer(zio.Runtime.removeDefaultLoggers ++ zio.Runtime.addLogger(capture))
      },
      test("a defecting observer never breaks the underlying request") {
        val backend = stub("""{"id":1,"login":"alice"}""", StatusCode.Ok)
        val boom = GiteaObserver.fromFunction(_ => ZIO.die(new RuntimeException("boom")))
        GiteaRequestExecutor(backend, maxRetries = 0, boom)
          .send(GiteaRequests.currentUser(config))
          .either
          .map(result => assertTrue(result.isRight))
      }
    )
