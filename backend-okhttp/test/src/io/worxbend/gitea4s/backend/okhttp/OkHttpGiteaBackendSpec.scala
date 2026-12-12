package io.worxbend.gitea4s.backend.okhttp

import com.sun.net.httpserver.{HttpExchange, HttpServer}
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.{Auth, User}
import io.worxbend.gitea4s.{CredentialHeaders, GiteaClient, GiteaConfig}
import okhttp3.{
  Address,
  Authenticator,
  ConnectionSpec,
  Credentials,
  Dns,
  OkHttpClient,
  Protocol,
  Request as OkHttpRequest,
  Response as OkHttpResponse,
  Route
}
import sttp.client4.*
import sttp.model.{HeaderNames, Method, Uri}
import zio.{IO, Task, UIO, ZIO, ZLayer}
import zio.test.*

import java.net.{InetSocketAddress, Proxy as JavaProxy, ProxySelector}
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import javax.net.SocketFactory
import scala.concurrent.duration.*

object OkHttpGiteaBackendSpec extends ZIOSpecDefault:
  private val baseUrl = uri"https://gitea.example"
  private val config = GiteaConfig.default(baseUrl, Auth.Anonymous)
  private val expectedUser = User(id = Some(42L), login = Some("octo"))
  private val currentUserBody = """{"id":42,"login":"octo"}""".getBytes(StandardCharsets.UTF_8)
  private val basicCredential =
    s"Basic ${Base64.getEncoder.encodeToString("alice:pw".getBytes(StandardCharsets.UTF_8))}"

  def spec: Spec[TestEnvironment, Any] =
    suite("OkHttpGiteaBackend")(
      test("serves a request through the scoped live client layer") {
        withLocalServer { server =>
          val layer = OkHttpGiteaBackend.configured(GiteaConfig.default(server.url, Auth.Anonymous))
          servedCurrentUser(server, layer).map { served =>
            assertTrue(served.user == expectedUser, served.reachedCurrentUser, served.authorization.isEmpty)
          }
        }
      },
      test("serves a request through a caller-owned OkHttpClient and leaves it running") {
        withLocalServer { server =>
          val localConfig = GiteaConfig.default(server.url, Auth.Anonymous)

          ZIO.acquireReleaseWith(ZIO.attempt(OkHttpClient()))(shutDown) { okHttpClient =>
            for
              served <- servedCurrentUser(server, OkHttpGiteaBackend.usingClient(localConfig, okHttpClient))
              // Sampled before the release: assertTrue reads its operands lazily.
              stillRunning <- ZIO.succeed(!okHttpClient.dispatcher().executorService().isShutdown)
              followUpStatus <- fetchOnce(okHttpClient, server.url)
            yield assertTrue(
              served.user == expectedUser,
              served.reachedCurrentUser,
              stillRunning,
              followUpStatus == 200
            )
          }
        }
      },
      credentialTest("sends the token credential from the token convenience layer", Some("token secret"))(
        OkHttpGiteaBackend.withToken(_, "secret")
      ),
      credentialTest("sends the bearer credential from the OAuth2 convenience layer", Some("Bearer secret"))(
        OkHttpGiteaBackend.withOAuth2(_, "secret")
      ),
      credentialTest("sends the basic credential from the basic convenience layer", Some(basicCredential))(
        OkHttpGiteaBackend.withBasic(_, "alice", "pw")
      ),
      credentialTest("sends no credential from the anonymous convenience layer", None)(OkHttpGiteaBackend.anonymous),
      test("drops the Authorization header when following a redirect to another origin") {
        withLocalServer { target =>
          withServerAnswering(ServerAnswer.RedirectTo(Uri.unsafeParse(s"${target.url}api/v1/user"))) { redirector =>
            for
              user <- currentUser(OkHttpGiteaBackend.withToken(redirector.url, "secret"))
              redirectorRequest <- redirector.lastRequest
              targetRequest <- target.lastRequest
            yield assertTrue(
              user == expectedUser,
              redirectorRequest.flatMap(_.authorization).contains("token secret"),
              targetRequest.exists(_.isCurrentUserRequest),
              targetRequest.flatMap(_.authorization).isEmpty
            )
          }
        }
      },
      test("does not follow a redirect when a one-time password is set") {
        // sttp strips Authorization on a redirect but would forward X-Gitea-OTP,
        // so an OTP config must surface the 3xx instead of following it.
        withLocalServer { target =>
          withServerAnswering(ServerAnswer.RedirectTo(Uri.unsafeParse(s"${target.url}api/v1/user"))) { redirector =>
            val otpConfig = GiteaConfig.withToken(redirector.url, "secret").withOtp(Some("123456"))
            for
              result <- currentUser(OkHttpGiteaBackend.configured(otpConfig)).either
              redirectorRequest <- redirector.lastRequest
              targetRequest <- target.lastRequest
            yield assertTrue(
              result.left.toOption.collect { case GiteaError.ServerError(status, _) => status }.contains(302),
              redirectorRequest.flatMap(_.otp).contains("123456"),
              targetRequest.isEmpty
            )
          }
        }
      },
      test("does not follow a redirect on a borrowed client with followRedirects(true) when a one-time password is set") {
        withLocalServer { target =>
          withServerAnswering(ServerAnswer.RedirectTo(Uri.unsafeParse(s"${target.url}api/v1/user"))) { redirector =>
            val otpConfig = GiteaConfig.withToken(redirector.url, "secret").withOtp(Some("123456"))
            ZIO.acquireReleaseWith(
              ZIO.attempt(OkHttpClient.Builder().followRedirects(true).build())
            )(shutDown) { borrowed =>
              for
                result <- currentUser(OkHttpGiteaBackend.usingClient(otpConfig, borrowed)).either
                redirectorRequest <- redirector.lastRequest
                targetRequest <- target.lastRequest
              yield assertTrue(
                result.left.toOption.collect { case GiteaError.ServerError(status, _) => status }.contains(302),
                redirectorRequest.flatMap(_.otp).contains("123456"),
                targetRequest.isEmpty,
                borrowed.followRedirects()
              )
            }
          }
        }
      },
      test("surfaces TransportError on an end-to-end redirect loop") {
        withServerAnswering(ServerAnswer.RedirectLoop) { server =>
          val localConfig = GiteaConfig.default(server.url, Auth.Anonymous)
          currentUser(OkHttpGiteaBackend.configured(localConfig)).either.map { result =>
            assertTrue(
              result.left.exists {
                case GiteaError.TransportError(_: SttpClientException.TooManyRedirectsException) => true
                case _                                                                          => false
              }
            )
          }
        }
      },
      test("maps a non-2xx error-body response cleanly through configured") {
        val body = """{"message":"user not found"}"""
        withServerAnswering(ServerAnswer.StatusWithBody(404, body)) { server =>
          val localConfig = GiteaConfig.default(server.url, Auth.Anonymous)
          currentUser(OkHttpGiteaBackend.configured(localConfig)).either.map { result =>
            assertTrue(result == Left(GiteaError.NotFound("user not found", body)))
          }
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

        assertTrue(client.callTimeoutMillis().toLong == GiteaConfig.attemptTimeoutCeiling.toMillis)
      },
      test("caps a whole call on a borrowed client that had no limit") {
        // Already carries the read timeout gitea4s wants, so the call timeout
        // is the only reason left to derive a client at all.
        val borrowed = OkHttpClient.Builder().readTimeout(config.timeout.toMillis, TimeUnit.MILLISECONDS).build()

        val derived = OkHttpGiteaBackend.withRequestReadTimeout(borrowed, config)

        assertTrue(
          derived.callTimeoutMillis().toLong == GiteaConfig.attemptTimeoutCeiling.toMillis,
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
      test("uses a borrowed client that already has every gitea4s setting as given") {
        val borrowed = OkHttpClient
          .Builder()
          .readTimeout(config.timeout.toMillis, TimeUnit.MILLISECONDS)
          .callTimeout(42L, TimeUnit.SECONDS)
          .followRedirects(false)
          .followSslRedirects(false)
          .build()

        assertTrue(OkHttpGiteaBackend.withRequestReadTimeout(borrowed, config) eq borrowed)
      },
      test("turns OkHttp's own redirect following off on a borrowed client") {
        // sttp's FollowRedirectsBackend and gitea4s' redirectPolicy decide which
        // redirects are followed; an OkHttp that followed a 3xx itself would
        // forward X-Gitea-OTP to any Location before either sees it.
        val borrowed = OkHttpClient()
        val sslOnly = OkHttpClient.Builder().followRedirects(false).followSslRedirects(true).build()

        val derived = OkHttpGiteaBackend.withRequestReadTimeout(borrowed, config)
        val derivedSslOnly = OkHttpGiteaBackend.withRequestReadTimeout(sslOnly, config)

        assertTrue(
          !derived.followRedirects(),
          !derived.followSslRedirects(),
          !derivedSslOnly.followRedirects(),
          !derivedSslOnly.followSslRedirects(),
          // The caller's own client is never mutated.
          borrowed.followRedirects()
        )
      },
      borrowedTimeoutDefectSpec("dies building a borrowed-client layer when config.timeout is out of bounds", -1.millis),
      borrowedTimeoutDefectSpec("dies building a borrowed-client layer when config.timeout is zero", 0.millis),
      borrowedTimeoutDefectSpec(
        "dies building a borrowed-client layer when config.timeout is sub-millisecond",
        500.micros
      ),
      borrowedTimeoutDefectSpec(
        "dies building a borrowed-client layer when config.timeout is above Int.MaxValue ms",
        FiniteDuration(Int.MaxValue.toLong + 1L, MILLISECONDS)
      ),
      borrowedTimeoutDefectSpec(
        "dies building a borrowed-client layer with zero read timeout when config.timeout is zero",
        0.millis,
        () =>
          OkHttpClient
            .Builder()
            .readTimeout(0L, TimeUnit.MILLISECONDS)
            .callTimeout(42L, TimeUnit.SECONDS)
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
      ),
      ownedTimeoutFailureSpec("fails building an owned-client layer when config.timeout is out of bounds", -1.millis),
      ownedTimeoutFailureSpec("fails building an owned-client layer when config.timeout is zero", 0.millis),
      ownedTimeoutFailureSpec("fails building an owned-client layer when config.timeout is sub-millisecond", 500.micros),
      ownedTimeoutFailureSpec(
        "fails building an owned-client layer when config.timeout is above Int.MaxValue ms",
        FiniteDuration(Int.MaxValue.toLong + 1L, MILLISECONDS)
      ),
      test("accepts boundary config.timeout values when building owned and borrowed layers") {
        val minTimeoutConfig = config.withTimeout(1.millis)
        val maxTimeoutConfig = config.withTimeout(FiniteDuration(Int.MaxValue.toLong, MILLISECONDS))

        ZIO.acquireReleaseWith(ZIO.attempt(OkHttpClient()))(shutDown) { borrowed =>
          for
            minOwned <- ZIO.scoped(OkHttpGiteaBackend.configured(minTimeoutConfig).build).exit
            maxOwned <- ZIO.scoped(OkHttpGiteaBackend.configured(maxTimeoutConfig).build).exit
            minBorrowed <- ZIO.scoped(OkHttpGiteaBackend.usingClient(minTimeoutConfig, borrowed).build).exit
            maxBorrowed <- ZIO.scoped(OkHttpGiteaBackend.usingClient(maxTimeoutConfig, borrowed).build).exit
          yield assertTrue(
            minOwned.isSuccess,
            maxOwned.isSuccess,
            minBorrowed.isSuccess,
            maxBorrowed.isSuccess
          )
        }
      },
      test("answers a first proxy challenge with Basic credentials and preserves existing headers") {
        val firstAttempt = OkHttpRequest.Builder().url(baseUrl.toString).header("X-Custom", "keep").build()

        val retry = proxyAuthenticator.authenticate(null, proxyChallenge(firstAttempt))

        assertTrue(
          Option(retry).flatMap(r => Option(r.header(HeaderNames.ProxyAuthorization))).contains(proxyCredentials),
          Option(retry).flatMap(r => Option(r.header("X-Custom"))).contains("keep")
        )
      },
      test("gives up when the proxy rejects the credentials it was already sent") {
        val rejected = OkHttpRequest
          .Builder()
          .url(baseUrl.toString)
          .header(HeaderNames.ProxyAuthorization, proxyCredentials)
          .build()
        val rejectedLowercase = OkHttpRequest
          .Builder()
          .url(baseUrl.toString)
          .header("proxy-authorization", proxyCredentials)
          .build()

        // OkHttp passes a null route for some challenges; the authenticator must not read it.
        assertTrue(
          Option(proxyAuthenticator.authenticate(null, proxyChallenge(rejected))).isEmpty,
          Option(proxyAuthenticator.authenticate(null, proxyChallenge(rejectedLowercase))).isEmpty
        )
      },
      test("refuses to send proxy credentials on a DIRECT or SOCKS route") {
        val firstAttempt = OkHttpRequest.Builder().url(baseUrl.toString).build()
        val directRoute = proxyRoute(JavaProxy.NO_PROXY)
        val socksRoute = proxyRoute(
          JavaProxy(JavaProxy.Type.SOCKS, InetSocketAddress.createUnresolved("socks.example", 1080))
        )

        assertTrue(
          Option(proxyAuthenticator.authenticate(directRoute, proxyChallenge(firstAttempt))).isEmpty,
          Option(proxyAuthenticator.authenticate(socksRoute, proxyChallenge(firstAttempt))).isEmpty
        )
      },
      test("answers an HTTP proxy route challenge once and gives up when already rejected") {
        val httpRoute = proxyRoute(
          JavaProxy(JavaProxy.Type.HTTP, InetSocketAddress.createUnresolved("proxy.example", 8080))
        )
        val firstAttempt = OkHttpRequest.Builder().url(baseUrl.toString).header("X-Custom", "keep").build()
        val retry = proxyAuthenticator.authenticate(httpRoute, proxyChallenge(firstAttempt))
        val rejected = OkHttpRequest
          .Builder()
          .url(baseUrl.toString)
          .header(HeaderNames.ProxyAuthorization, proxyCredentials)
          .build()

        assertTrue(
          Option(retry).flatMap(r => Option(r.header(HeaderNames.ProxyAuthorization))).contains(proxyCredentials),
          Option(retry).flatMap(r => Option(r.header("X-Custom"))).contains("keep"),
          Option(proxyAuthenticator.authenticate(httpRoute, proxyChallenge(rejected))).isEmpty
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
                status <- fetchOnce(client, serverUrl)
              yield (client, status, client.connectionPool().connectionCount())
            }
            .map { (client, status, pooledInsideScope) =>
              assertTrue(
                // Without a live connection in the pool the eviction assertion
                // below would hold for a client that was never used at all.
                status == 200,
                pooledInsideScope > 0,
                client.connectionPool().connectionCount() == 0,
                client.dispatcher().executorService().isShutdown
              )
            }
        }
      },
      test("cancels an in-flight call on an owned client when the scope closes") {
        val arrived = new java.util.concurrent.CountDownLatch(1)
        val release = new java.util.concurrent.CountDownLatch(1)
        withServerAnswering(ServerAnswer.Hold(arrived, release)) { server =>
          val localConfig = GiteaConfig.default(server.url, Auth.Anonymous)
          ZIO
            .acquireReleaseWith(zio.Scope.make)(_.close(zio.Exit.unit)) { scope =>
              for
                client <- scope.extend(OkHttpGiteaBackend.scopedOwnedClient(localConfig))
                call = client.newCall(OkHttpRequest.Builder().url(server.url.toString).build())
                callResult <- ZIO.acquireReleaseWith(
                  ZIO.attemptBlockingCancelable(call.execute())(ZIO.succeed(call.cancel())).either.fork
                )(_.interrupt) { inFlight =>
                  for
                    arrivedInTime <- ZIO.attemptBlocking(arrived.await(5, TimeUnit.SECONDS))
                    _ <-
                      if arrivedInTime then ZIO.unit
                      else ZIO.fail(new IllegalStateException("Request did not arrive at server within 5 seconds"))
                    _ <- scope.close(zio.Exit.unit)
                    callOutcome <- inFlight.join
                  yield callOutcome
                }
              yield assertTrue(callResult.left.exists(_.isInstanceOf[java.io.IOException]), call.isCanceled)
            }
            .ensuring(ZIO.succeed(release.countDown()))
        }
      },
      test(
        "closing the scope of an owned client layer aborts an in-flight GiteaClient request without harming ZIO's executor"
      ) {
        val arrived = new java.util.concurrent.CountDownLatch(1)
        val release = new java.util.concurrent.CountDownLatch(1)
        withServerAnswering(ServerAnswer.Hold(arrived, release)) { heldServer =>
          val localConfig = GiteaConfig.default(heldServer.url, Auth.Anonymous)
          ZIO
            .acquireReleaseWith(zio.Scope.make)(_.close(zio.Exit.unit)) { scope =>
              for
                env <- scope.extend(OkHttpGiteaBackend.configured(localConfig.withMaxRetries(0)).build)
                client = env.get[GiteaClient]
                fiber <- client.users.me.fork
                reachedServer <- ZIO.attemptBlocking(arrived.await(5, TimeUnit.SECONDS))
                startedNanos <- ZIO.succeed(System.nanoTime())
                _ <- scope.close(zio.Exit.unit)
                exit <- fiber.await
                elapsedMillis = (System.nanoTime() - startedNanos) / 1_000_000L
                stillHeldAtAbort = release.getCount == 1L
                parallelAfterClose <- ZIO.foreachPar(List(1, 2, 3, 4))(n => ZIO.succeed(n * 2))
                followUp <- withLocalServer { freshServer =>
                  servedCurrentUser(
                    freshServer,
                    OkHttpGiteaBackend.configured(GiteaConfig.default(freshServer.url, Auth.Anonymous))
                  )
                }
              yield assertTrue(
                reachedServer,
                stillHeldAtAbort,
                elapsedMillis < 10_000L,
                isTransportFailure(exit),
                parallelAfterClose == List(2, 4, 6, 8),
                followUp.user == expectedUser,
                followUp.reachedCurrentUser
              )
            }
            .ensuring(ZIO.succeed(release.countDown()))
        }
      }
    ) @@ TestAspect.timeout(zio.Duration.fromSeconds(60))

  private val proxyAuthenticator =
    OkHttpGiteaBackend.proxyAuthenticator(BackendOptions.ProxyAuth("proxy-user", "proxy-pw"))
  private val proxyCredentials = Credentials.basic("proxy-user", "proxy-pw")

  private def borrowedTimeoutDefectSpec(
      name: String,
      timeout: FiniteDuration,
      buildClient: () => OkHttpClient = () => OkHttpClient()
  ): Spec[Any, Nothing] =
    test(name) {
      val invalidConfig = GiteaConfig.default(baseUrl, Auth.Token("secret")).withTimeout(timeout)
      val borrowed = buildClient()

      ZIO.scoped(OkHttpGiteaBackend.usingClient(invalidConfig, borrowed).build).exit.ensuring(shutDown(borrowed)).map {
        exit =>
          val defect = exit.causeOption.flatMap(_.dieOption)
          assertTrue(
            defect.exists(_.isInstanceOf[IllegalStateException]),
            defect.flatMap(error => Option(error.getMessage)).forall(!_.contains("secret"))
          )
      }
    }

  private def ownedTimeoutFailureSpec(name: String, timeout: FiniteDuration): Spec[Any, Nothing] =
    test(name) {
      val invalidConfig = GiteaConfig.default(baseUrl, Auth.Token("secret")).withTimeout(timeout)
      ZIO.scoped(OkHttpGiteaBackend.configured(invalidConfig).build).either.map { result =>
        assertTrue(
          result.left.exists(_.isInstanceOf[IllegalStateException]),
          result.left.toOption.flatMap(error => Option(error.getMessage)).forall(!_.contains("secret"))
        )
      }
    }

  /** A 407 answer to `request`, as OkHttp hands it to a proxy authenticator. */
  private def proxyChallenge(request: OkHttpRequest): OkHttpResponse =
    OkHttpResponse
      .Builder()
      .request(request)
      .protocol(Protocol.HTTP_1_1)
      .code(407)
      .message("Proxy Authentication Required")
      .build()

  private def proxyRoute(proxy: JavaProxy): Route =
    val socketAddress = InetSocketAddress.createUnresolved("gitea.example", 443)
    val address = Address(
      "gitea.example",
      443,
      Dns.SYSTEM,
      SocketFactory.getDefault,
      null,
      null,
      null,
      Authenticator.NONE,
      proxy,
      java.util.List.of(Protocol.HTTP_1_1),
      java.util.List.of(ConnectionSpec.CLEARTEXT),
      ProxySelector.getDefault
    )
    Route(address, proxy, socketAddress)

  private def isTransportFailure(exit: zio.Exit[GiteaError, ?]): Boolean =
    exit match
      case zio.Exit.Failure(cause) =>
        cause.failureOption.exists {
          case GiteaError.TransportError(_) => true
          case _                            => false
        }
      case zio.Exit.Success(_) => false

  /** Runs one real request so that a keep-alive connection lands in the pool, returning the HTTP status code. */
  private def fetchOnce(client: OkHttpClient, url: Uri): Task[Int] =
    ZIO.suspendSucceed {
      val call = client.newCall(OkHttpRequest.Builder().url(url.toString).build())
      ZIO.attemptBlockingCancelable {
        val response = call.execute()
        try
          // The connection only goes back to the pool once the body has been read
          // to the end and closed, so drain it rather than discarding the response.
          val _ = response.body().string()
          response.code()
        finally response.close()
      }(ZIO.succeed(call.cancel()))
    }

  /** Releases a caller-owned client the way OkHttp documents: stop the dispatcher, evict the pool. */
  private def shutDown(client: OkHttpClient): UIO[Unit] =
    ZIO.attemptBlocking {
      client.dispatcher().executorService().shutdown()
      client.connectionPool().evictAll()
    }.orDie

  private def currentUser(layer: ZLayer[Any, Throwable, GiteaClient]): IO[GiteaError | Throwable, User] =
    ZIO.serviceWithZIO[GiteaClient](_.users.me).provideLayer(layer)

  /** Fetches the current user through `layer` and pairs it with the request `server` saw. */
  private def servedCurrentUser(
      server: LocalServer,
      layer: ZLayer[Any, Throwable, GiteaClient]
  ): IO[GiteaError | Throwable, ServedUser] =
    currentUser(layer).zipWith(server.lastRequest)(ServedUser(_, _))

  /** Checks that the convenience `layer` reaches the server sending `expectedAuthorization`. */
  private def credentialTest(name: String, expectedAuthorization: Option[String])(
      layer: Uri => ZLayer[Any, Throwable, GiteaClient]
  ): Spec[Any, GiteaError | Throwable] =
    test(name) {
      withLocalServer { server =>
        servedCurrentUser(server, layer(server.url)).map { served =>
          assertTrue(
            served.user == expectedUser,
            served.reachedCurrentUser,
            served.authorization == expectedAuthorization
          )
        }
      }
    }

  private final case class RecordedRequest(
      method: Method,
      path: String,
      authorization: Option[String],
      otp: Option[String]
  ):
    def isCurrentUserRequest: Boolean = method == Method.GET && path == "/api/v1/user"

  /** The user a layer returned and the last request the server recorded for it. */
  private final case class ServedUser(user: User, request: Option[RecordedRequest]):
    def reachedCurrentUser: Boolean = request.exists(_.isCurrentUserRequest)
    def authorization: Option[String] = request.flatMap(_.authorization)

  /** A loopback server that remembers the last request it saw. */
  private final class LocalServer(val url: Uri, recorded: AtomicReference[Option[RecordedRequest]]):
    def lastRequest: UIO[Option[RecordedRequest]] = ZIO.succeed(recorded.get)

  /** Serves the user on any path from a loopback port picked by the OS. */
  private def withLocalServer[E, A](use: LocalServer => IO[E, A]): IO[E | Throwable, A] =
    withServerAnswering(ServerAnswer.CurrentUser)(use)

  /** What a loopback server sends back for every request it receives. */
  private enum ServerAnswer:
    case CurrentUser
    case RedirectTo(location: Uri)
    case RedirectLoop
    case StatusWithBody(status: Int, body: String)
    case Hold(arrived: java.util.concurrent.CountDownLatch, release: java.util.concurrent.CountDownLatch)

  /** Starts a loopback server on a port picked by the OS that sends `answer` for any path. */
  private def withServerAnswering[E, A](answer: ServerAnswer)(use: LocalServer => IO[E, A]): IO[E | Throwable, A] =
    val lastRequest = AtomicReference(Option.empty[RecordedRequest])
    ZIO.acquireReleaseWith(
      ZIO.attempt {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val _ = server.createContext(
          "/",
          exchange =>
            lastRequest.set(Some(recordedRequest(exchange)))
            respond(exchange, answer)
        )
        server.start()
        server
      }
    )(server => ZIO.attemptBlocking(server.stop(0)).orDie)(server =>
      use(LocalServer(Uri.unsafeParse(s"http://127.0.0.1:${server.getAddress.getPort}/"), lastRequest))
    )

  private def recordedRequest(exchange: HttpExchange): RecordedRequest =
    RecordedRequest(
      Method.unsafeApply(exchange.getRequestMethod),
      exchange.getRequestURI.getPath,
      Option(exchange.getRequestHeaders.getFirst(HeaderNames.Authorization)),
      Option(exchange.getRequestHeaders.getFirst(CredentialHeaders.Otp))
    )

  private def respond(exchange: HttpExchange, answer: ServerAnswer): Unit =
    answer match
      case ServerAnswer.CurrentUser =>
        exchange.sendResponseHeaders(200, currentUserBody.length.toLong)
        val out = exchange.getResponseBody
        try out.write(currentUserBody)
        finally out.close()
      case ServerAnswer.RedirectTo(location) =>
        exchange.getResponseHeaders.set(HeaderNames.Location, location.toString)
        exchange.sendResponseHeaders(302, -1L)
        exchange.close()
      case ServerAnswer.RedirectLoop =>
        exchange.getResponseHeaders.set(HeaderNames.Location, "/loop")
        exchange.sendResponseHeaders(302, -1L)
        exchange.close()
      case ServerAnswer.StatusWithBody(status, body) =>
        val bytes = body.getBytes(StandardCharsets.UTF_8)
        exchange.sendResponseHeaders(status, bytes.length.toLong)
        val out = exchange.getResponseBody
        try out.write(bytes)
        finally out.close()
      case ServerAnswer.Hold(arrived, release) =>
        arrived.countDown()
        val _ = release.await(10, TimeUnit.SECONDS)
        exchange.sendResponseHeaders(200, -1L)
        exchange.close()
