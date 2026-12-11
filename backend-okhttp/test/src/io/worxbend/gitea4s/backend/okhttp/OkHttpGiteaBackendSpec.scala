package io.worxbend.gitea4s.backend.okhttp

import com.sun.net.httpserver.HttpServer
import io.worxbend.gitea4s.internal.GiteaRequestExecutor
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.{Auth, User}
import io.worxbend.gitea4s.{GiteaClient, GiteaConfig}
import okhttp3.{OkHttpClient, Request as OkHttpRequest}
import sttp.client4.*
import sttp.model.Uri
import zio.{IO, Task, UIO, ZIO, ZLayer}
import zio.test.*

import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import scala.concurrent.duration.*

object OkHttpGiteaBackendSpec extends ZIOSpecDefault:
  private val baseUrl = uri"https://gitea.example"
  private val config = GiteaConfig.default(baseUrl, Auth.Anonymous)
  private val expectedUser = User(id = Some(42L), login = Some("octo"))

  def spec =
    suite("OkHttpGiteaBackend")(
      test("serves a request through the scoped live client layer") {
        withLocalServer { server =>
          for
            user <- currentUser(OkHttpGiteaBackend.configured(GiteaConfig.default(server.url, Auth.Anonymous)))
            authorization <- server.authorization
          yield assertTrue(user == expectedUser, authorization.isEmpty)
        }
      },
      test("serves a request through a caller-owned OkHttpClient and leaves it running") {
        withLocalServer { server =>
          val okHttpClient = OkHttpClient()
          val localConfig = GiteaConfig.default(server.url, Auth.Anonymous)

          currentUser(OkHttpGiteaBackend.usingClient(localConfig, okHttpClient)).map { user =>
            assertTrue(user == expectedUser, !okHttpClient.dispatcher().executorService().isShutdown)
          }
        }
      },
      test("sends the token credential from the token convenience layer") {
        withLocalServer { server =>
          for
            user <- currentUser(OkHttpGiteaBackend.withToken(server.url, "secret"))
            authorization <- server.authorization
          yield assertTrue(user == expectedUser, authorization.contains("token secret"))
        }
      },
      test("sends the basic credential from the basic convenience layer") {
        withLocalServer { server =>
          val encoded = Base64.getEncoder.encodeToString("alice:pw".getBytes(StandardCharsets.UTF_8))
          for
            user <- currentUser(OkHttpGiteaBackend.withBasic(server.url, "alice", "pw"))
            authorization <- server.authorization
          yield assertTrue(user == expectedUser, authorization.contains(s"Basic $encoded"))
        }
      },
      test("sends no credential from the anonymous convenience layer") {
        withLocalServer { server =>
          for
            user <- currentUser(OkHttpGiteaBackend.anonymous(server.url))
            authorization <- server.authorization
          yield assertTrue(user == expectedUser, authorization.isEmpty)
        }
      },
      test("gives its client the read timeout that requests will ask for") {
        // sttp compares the request's read timeout against the client's in
        // `OkHttpBackend.updateClientIfCustomReadTimeout` and, when they differ,
        // builds a throwaway client for that one call. gitea4s puts
        // `config.timeout` on every request, so the client has to carry the same
        // value for that comparison to come out equal and the copy to be skipped.
        val timeout = 17.seconds
        val client = OkHttpGiteaBackend.ownedClient(config.withTimeout(timeout))
        val request = basicRequest.get(baseUrl).readTimeout(timeout)

        assertTrue(
          client.readTimeoutMillis().toLong == request.options.readTimeout.toMillis,
          // sttp wraps this backend in a `FollowRedirectsBackend`, so OkHttp
          // must leave redirects alone, exactly as sttp's own default client does.
          !client.followRedirects(),
          !client.followSslRedirects()
        )
      },
      test("caps a whole call on the client it owns") {
        // OkHttp's call timeout defaults to 0, which means no limit at all.
        // `readTimeout` bounds one socket read, so a server emitting a byte
        // just inside that window keeps a call alive forever — and this
        // backend cannot cancel an orphaned call, while OkHttp's dispatcher
        // queues everything behind the five it runs per host.
        val client = OkHttpGiteaBackend.ownedClient(config)

        assertTrue(client.callTimeoutMillis().toLong == GiteaRequestExecutor.defaultAttemptTimeout.toMillis)
      },
      test("caps a whole call on a borrowed client that had no limit") {
        // Already carries the read timeout gitea4s wants, so the call timeout
        // is the only reason left to derive a client at all.
        val borrowed = OkHttpClient.Builder().readTimeout(config.timeout.toMillis, TimeUnit.MILLISECONDS).build()

        val derived = OkHttpGiteaBackend.withRequestReadTimeout(borrowed, config)

        assertTrue(
          derived.callTimeoutMillis().toLong == GiteaRequestExecutor.defaultAttemptTimeout.toMillis,
          // The caller's own client is never mutated.
          borrowed.callTimeoutMillis() == 0
        )
      },
      test("leaves a borrowed client's own call timeout alone") {
        // Ownership does not change, so a caller who chose a call timeout
        // keeps it — gitea4s only fills in the unset default.
        val chosen = 42.seconds
        val borrowed = OkHttpClient
          .Builder()
          .callTimeout(chosen.toMillis, TimeUnit.MILLISECONDS)
          .build()

        val derived = OkHttpGiteaBackend.withRequestReadTimeout(borrowed, config)

        assertTrue(
          derived.callTimeoutMillis().toLong == chosen.toMillis,
          derived.readTimeoutMillis().toLong == config.timeout.toMillis
        )
      },
      test("evicts the connection pool of the client it owns when the scope closes") {
        withLocalServer { server =>
          val serverUrl = server.url
          val localConfig = GiteaConfig.default(serverUrl, Auth.Anonymous)

          ZIO
            .scoped {
              for
                client <- OkHttpGiteaBackend.scopedOwnedClient(localConfig)
                _ <- fetchOnce(client, serverUrl)
              yield (client, client.connectionPool().connectionCount())
            }
            .map { (client, pooledInsideScope) =>
              assertTrue(
                // Without a live connection in the pool the eviction assertion
                // below would hold for a client that was never used at all.
                pooledInsideScope > 0,
                client.connectionPool().connectionCount() == 0,
                client.dispatcher().executorService().isShutdown
              )
            }
        }
      }
    )

  /** Runs one real request so that a keep-alive connection lands in the pool. */
  private def fetchOnce(client: OkHttpClient, url: Uri): Task[Unit] =
    ZIO.attemptBlocking {
      val response = client.newCall(OkHttpRequest.Builder().url(url.toString).build()).execute()
      try
        // The connection only goes back to the pool once the body has been read
        // to the end and closed, so drain it rather than discarding the response.
        val _ = response.body().string()
      finally response.close()
    }

  private def currentUser(layer: ZLayer[Any, Throwable, GiteaClient]): IO[GiteaError | Throwable, User] =
    ZIO.serviceWithZIO[GiteaClient](_.users.me).provideLayer(layer)

  /** A loopback server that answers every path with one user and remembers the last `Authorization`. */
  private final class LocalServer(val url: Uri, lastAuthorization: AtomicReference[Option[String]]):
    def authorization: UIO[Option[String]] = ZIO.succeed(lastAuthorization.get)

  /** Serves the user on any path from a loopback port picked by the OS. */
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
