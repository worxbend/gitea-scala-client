package io.worxbend.gitea4s.backend.zio

import com.sun.net.httpserver.HttpServer
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.{Auth, User}
import io.worxbend.gitea4s.{GiteaClient, GiteaConfig}
import sttp.model.Uri
import zio.{Exit, IO, UIO, ZIO, ZLayer, durationInt}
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

          withBorrowedClient(HttpClient.newHttpClient()) { httpClient =>
            for
              user <- currentUser(ZioGiteaBackend.usingClient(config, httpClient))
              requestLine <- server.methodAndPath
              statusAfterLayerClosed <- ZIO.fromCompletableFuture(
                httpClient
                  .sendAsync(HttpRequest.newBuilder(URI.create(server.url.toString)).build(), BodyHandlers.discarding())
              )
            yield assertTrue(
              user == expectedUser,
              requestLine.contains(UserRequestLine),
              statusAfterLayerClosed.statusCode == 200
            )
          }
        }
      },
      test("reads the configuration from the environment for borrowed-client downloads") {
        withLocalServer { server =>
          val config = GiteaConfig.default(server.url, Auth.Anonymous)

          withBorrowedClient(HttpClient.newHttpClient()) { httpClient =>
            for
              bytes <- ZIO
                .serviceWithZIO[GiteaDownloads](_.rawFile("alice", "api", "README.md").runCollect)
                .provideLayer(ZLayer.succeed(config) >>> ZioGiteaBackend.downloadsUsingClient(httpClient))
              requestLine <- server.methodAndPath
            yield assertTrue(
              requestLine.map(_._2).contains("/api/v1/repos/alice/api/raw/README.md"),
              bytes.nonEmpty
            )
          }
        }
      },
      test("dies building a borrowed-client layer when the client follows redirects itself") {
        val config = GiteaConfig.default(Uri.unsafeParse("http://127.0.0.1/"), Auth.Token("secret"))

        withBorrowedClient(HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build()) { httpClient =>
          for
            clientExit <- ZIO.scoped(ZioGiteaBackend.usingClient(config, httpClient).build).exit
            downloadsExit <- ZIO.scoped(ZioGiteaBackend.downloadsUsingClient(config, httpClient).build).exit
          yield assertTrue(
            redirectRejection(clientExit).exists(_.contains("Redirect.NEVER")),
            redirectRejection(downloadsExit).exists(_.contains("Redirect.NEVER")),
            redirectRejection(clientExit).forall(!_.contains("secret"))
          )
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
    ) @@ TestAspect.timeout(60.seconds)

  /** The defect message a borrowed-client layer died with, if it died. */
  private def redirectRejection(exit: Exit[Nothing, ?]): Option[String] =
    exit.causeOption.flatMap(_.dieOption).map(_.getMessage)

  /** Lends a caller-owned JDK client to `use` and closes it afterwards, as its owner would. */
  private def withBorrowedClient[E, A](acquire: => HttpClient)(use: HttpClient => IO[E, A]): IO[E, A] =
    ZIO.acquireReleaseWith(ZIO.succeed(acquire))(httpClient => ZIO.attemptBlocking(httpClient.close()).orDie)(use)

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
