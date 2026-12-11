package io.worxbend.gitea4s.backend.zio

import com.sun.net.httpserver.HttpServer
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.{Auth, User}
import io.worxbend.gitea4s.{GiteaClient, GiteaConfig}
import sttp.model.Uri
import zio.{IO, UIO, ZIO, ZLayer}
import zio.test.*

import java.net.InetSocketAddress
import java.net.http.HttpClient
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.concurrent.atomic.AtomicReference

object ZioGiteaBackendSpec extends ZIOSpecDefault:
  private val expectedUser = User(id = Some(42L), login = Some("octo"))

  def spec =
    suite("ZioGiteaBackend")(
      test("serves a request through the scoped live client layer") {
        withLocalServer { server =>
          for
            user <- currentUser(ZioGiteaBackend.configured(GiteaConfig.default(server.url, Auth.Anonymous)))
            authorization <- server.authorization
          yield assertTrue(user == expectedUser, authorization.isEmpty)
        }
      },
      test("serves a request through a caller-owned Java HttpClient") {
        withLocalServer { server =>
          val config = GiteaConfig.default(server.url, Auth.Anonymous)

          currentUser(ZioGiteaBackend.usingClient(config, HttpClient.newHttpClient()))
            .map(user => assertTrue(user == expectedUser))
        }
      },
      test("sends the token credential from the token convenience layer") {
        withLocalServer { server =>
          for
            user <- currentUser(ZioGiteaBackend.withToken(server.url, "secret"))
            authorization <- server.authorization
          yield assertTrue(user == expectedUser, authorization.contains("token secret"))
        }
      },
      test("sends the basic credential from the basic convenience layer") {
        withLocalServer { server =>
          val encoded = Base64.getEncoder.encodeToString("alice:pw".getBytes(StandardCharsets.UTF_8))
          for
            user <- currentUser(ZioGiteaBackend.withBasic(server.url, "alice", "pw"))
            authorization <- server.authorization
          yield assertTrue(user == expectedUser, authorization.contains(s"Basic $encoded"))
        }
      },
      test("sends no credential from the anonymous convenience layer") {
        withLocalServer { server =>
          for
            user <- currentUser(ZioGiteaBackend.anonymous(server.url))
            authorization <- server.authorization
          yield assertTrue(user == expectedUser, authorization.isEmpty)
        }
      }
    )

  private def currentUser(layer: ZLayer[Any, Throwable, GiteaClient]): IO[GiteaError | Throwable, User] =
    ZIO.serviceWithZIO[GiteaClient](_.users.me).provideLayer(layer)

  /** A loopback server that answers every path with one user and remembers the last `Authorization`. */
  private final class LocalServer(val url: Uri, lastAuthorization: AtomicReference[Option[String]]):
    def authorization: UIO[Option[String]] = ZIO.succeed(lastAuthorization.get)

  private def withLocalServer[E, A](use: LocalServer => IO[E, A]): IO[E | Throwable, A] =
    val lastAuthorization = AtomicReference(Option.empty[String])
    ZIO.acquireReleaseWith(
      ZIO.attempt {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val _ = server.createContext(
          "/",
          exchange =>
            lastAuthorization.set(Option(exchange.getRequestHeaders.getFirst("Authorization")))
            val body = """{"id":42,"login":"octo"}""".getBytes(StandardCharsets.UTF_8)
            exchange.sendResponseHeaders(200, body.length.toLong)
            val out = exchange.getResponseBody
            try out.write(body)
            finally out.close()
        )
        server.start()
        server
      }
    )(server => ZIO.succeed(server.stop(0)))(server =>
      use(LocalServer(Uri.unsafeParse(s"http://127.0.0.1:${server.getAddress.getPort}/"), lastAuthorization))
    )
