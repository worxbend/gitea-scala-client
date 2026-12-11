package io.worxbend.gitea4s.backend.zio

import com.sun.net.httpserver.HttpServer
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.{Auth, User}
import io.worxbend.gitea4s.{GiteaClient, GiteaConfig}
import sttp.model.Uri
import zio.{IO, UIO, ZIO, ZLayer}
import zio.test.*

import java.net.InetSocketAddress
import java.net.URI
import java.net.http.HttpResponse.BodyHandlers
import java.net.http.{HttpClient, HttpRequest}
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.concurrent.atomic.AtomicReference

object ZioGiteaBackendSpec extends ZIOSpecDefault:
  private val expectedUser = User(id = Some(42L), login = Some("octo"))
  private val UserRequestLine = ("GET", "/api/v1/user")

  def spec =
    suite("ZioGiteaBackend")(
      test("serves a request through the scoped live client layer") {
        withLocalServer { server =>
          for
            user <- currentUser(ZioGiteaBackend.configured(GiteaConfig.default(server.url, Auth.Anonymous)))
            authorization <- server.authorization
            requestLine <- server.methodAndPath
          yield assertTrue(user == expectedUser, requestLine.contains(UserRequestLine), authorization.isEmpty)
        }
      },
      test("serves a request through a caller-owned Java HttpClient and leaves it usable") {
        withLocalServer { server =>
          val config = GiteaConfig.default(server.url, Auth.Anonymous)
          val httpClient = HttpClient.newHttpClient()

          (for
            user <- currentUser(ZioGiteaBackend.usingClient(config, httpClient))
            requestLine <- server.methodAndPath
            statusAfterLayerClosed <- ZIO.attemptBlocking(
              httpClient
                .send(HttpRequest.newBuilder(URI.create(server.url.toString)).build(), BodyHandlers.discarding())
            )
          yield assertTrue(
            user == expectedUser,
            requestLine.contains(UserRequestLine),
            statusAfterLayerClosed.statusCode == 200
          )).ensuring(ZIO.attemptBlocking(httpClient.close()).orDie)
        }
      },
      test("sends the token credential from the token convenience layer") {
        withLocalServer { server =>
          for
            user <- currentUser(ZioGiteaBackend.withToken(server.url, "secret"))
            authorization <- server.authorization
            requestLine <- server.methodAndPath
          yield assertTrue(
            user == expectedUser,
            requestLine.contains(UserRequestLine),
            authorization.contains("token secret")
          )
        }
      },
      test("sends the basic credential from the basic convenience layer") {
        withLocalServer { server =>
          val encoded = Base64.getEncoder.encodeToString("alice:pw".getBytes(StandardCharsets.UTF_8))
          for
            user <- currentUser(ZioGiteaBackend.withBasic(server.url, "alice", "pw"))
            authorization <- server.authorization
            requestLine <- server.methodAndPath
          yield assertTrue(
            user == expectedUser,
            requestLine.contains(UserRequestLine),
            authorization.contains(s"Basic $encoded")
          )
        }
      },
      test("sends no credential from the anonymous convenience layer") {
        withLocalServer { server =>
          for
            user <- currentUser(ZioGiteaBackend.anonymous(server.url))
            authorization <- server.authorization
            requestLine <- server.methodAndPath
          yield assertTrue(user == expectedUser, requestLine.contains(UserRequestLine), authorization.isEmpty)
        }
      },
      test("drops the Authorization header when following a redirect to another origin") {
        withLocalServer { target =>
          withServerAnswering(ServerAnswer.RedirectTo(Uri.unsafeParse(s"${target.url}api/v1/user"))) { redirector =>
            for
              user <- currentUser(ZioGiteaBackend.withToken(redirector.url, "secret"))
              redirectorAuthorization <- redirector.authorization
              targetRequestLine <- target.methodAndPath
              targetAuthorization <- target.authorization
            yield assertTrue(
              user == expectedUser,
              redirectorAuthorization.contains("token secret"),
              targetRequestLine.contains(UserRequestLine),
              targetAuthorization.isEmpty
            )
          }
        }
      }
    )

  private def currentUser(layer: ZLayer[Any, Throwable, GiteaClient]): IO[GiteaError | Throwable, User] =
    ZIO.serviceWithZIO[GiteaClient](_.users.me).provideLayer(layer)

  private final case class RecordedRequest(method: String, path: String, authorization: Option[String])

  /** A loopback server that remembers the last request it saw. */
  private final class LocalServer(val url: Uri, lastRequest: AtomicReference[Option[RecordedRequest]]):
    def authorization: UIO[Option[String]] = ZIO.succeed(lastRequest.get.flatMap(_.authorization))
    def methodAndPath: UIO[Option[(String, String)]] = ZIO.succeed(lastRequest.get.map(r => (r.method, r.path)))

  private def withLocalServer[E, A](use: LocalServer => IO[E, A]): IO[E | Throwable, A] =
    withServerAnswering(ServerAnswer.CurrentUser)(use)

  /** What a loopback server sends back for every request it receives. */
  private enum ServerAnswer:
    case CurrentUser
    case RedirectTo(location: Uri)

  /** Starts a loopback server on a port picked by the OS that sends `answer` for any path. */
  private def withServerAnswering[E, A](answer: ServerAnswer)(use: LocalServer => IO[E, A]): IO[E | Throwable, A] =
    val lastRequest = AtomicReference(Option.empty[RecordedRequest])
    ZIO.acquireReleaseWith(
      ZIO.attempt {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val _ = server.createContext(
          "/",
          exchange =>
            lastRequest.set(
              Some(
                RecordedRequest(
                  exchange.getRequestMethod,
                  exchange.getRequestURI.getPath,
                  Option(exchange.getRequestHeaders.getFirst("Authorization"))
                )
              )
            )
            answer match
              case ServerAnswer.CurrentUser =>
                val body = """{"id":42,"login":"octo"}""".getBytes(StandardCharsets.UTF_8)
                exchange.sendResponseHeaders(200, body.length.toLong)
                val out = exchange.getResponseBody
                try out.write(body)
                finally out.close()
              case ServerAnswer.RedirectTo(location) =>
                exchange.getResponseHeaders.set("Location", location.toString)
                exchange.sendResponseHeaders(302, -1L)
                exchange.close()
        )
        server.start()
        server
      }
    )(server => ZIO.attemptBlocking(server.stop(0)).orDie)(server =>
      use(LocalServer(Uri.unsafeParse(s"http://127.0.0.1:${server.getAddress.getPort}/"), lastRequest))
    )
