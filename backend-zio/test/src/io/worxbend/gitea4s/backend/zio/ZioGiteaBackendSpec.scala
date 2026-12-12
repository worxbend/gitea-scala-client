package io.worxbend.gitea4s.backend.zio

import com.sun.net.httpserver.{HttpExchange, HttpServer}
import io.worxbend.gitea4s.backend.zio.internal.ProxyAuthenticators
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.{Auth, User}
import io.worxbend.gitea4s.{CredentialHeaders, GiteaClient, GiteaConfig}
import sttp.client4.BackendOptions
import sttp.model.{HeaderNames, Method, Uri}
import zio.{Chunk, Exit, IO, Promise, Ref, Scope, Tag, UIO, ZIO, ZLayer, durationInt}
import zio.test.*

import java.net.http.HttpResponse.BodyHandlers
import java.net.http.{HttpClient, HttpRequest}
import java.net.{Authenticator, InetAddress, InetSocketAddress, ProxySelector, URI}
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.concurrent.atomic.{AtomicInteger, AtomicReference}
import java.util.concurrent.{CountDownLatch, TimeUnit}
import scala.concurrent.duration.{FiniteDuration, MICROSECONDS, MILLISECONDS}

object ZioGiteaBackendSpec extends ZIOSpecDefault:
  private val expectedUser = User(id = Some(42L), login = Some("octo"))
  private val currentUserBody = """{"id":42,"login":"octo"}""".getBytes(StandardCharsets.UTF_8)
  private val basicCredential =
    s"Basic ${Base64.getEncoder.encodeToString("alice:pw".getBytes(StandardCharsets.UTF_8))}"

  def spec: Spec[TestEnvironment, Any] =
    suite("ZioGiteaBackend")(
      test("serves a request through the scoped live client layer") {
        withLocalServer { server =>
          val layer = ZioGiteaBackend.configured(GiteaConfig.default(server.url, Auth.Anonymous))
          servedCurrentUser(server, layer).map { served =>
            assertTrue(served.user == expectedUser, served.reachedCurrentUser, served.authorization.isEmpty)
          }
        }
      },
      test("serves a request through a caller-owned Java HttpClient and leaves it usable") {
        withLocalServer { server =>
          val config = GiteaConfig.default(server.url, Auth.Anonymous)

          withBorrowedClient(HttpClient.newHttpClient()) { httpClient =>
            for
              served <- servedCurrentUser(server, ZioGiteaBackend.usingClient(config, httpClient))
              statusAfterLayerClosed <- ZIO.fromCompletableFuture(
                httpClient
                  .sendAsync(HttpRequest.newBuilder(URI.create(server.url.toString)).build(), BodyHandlers.discarding())
              )
            yield assertTrue(
              served.user == expectedUser,
              served.reachedCurrentUser,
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
              bytes <- rawReadme.provideLayer(
                ZLayer.succeed(config) >>> ZioGiteaBackend.downloadsUsingClient(httpClient)
              )
              request <- server.lastRequest
            yield assertTrue(request.map(_.path).contains(rawReadmePath), bytes == Chunk.fromArray(currentUserBody))
          }
        }
      },
      test("streams a raw file through the scoped live downloads layer") {
        withLocalServer { server =>
          for
            bytes <- rawReadme.provideLayer(
              ZioGiteaBackend.downloadsConfigured(GiteaConfig.default(server.url, Auth.Anonymous))
            )
            request <- server.lastRequest
          yield assertTrue(request.map(_.path).contains(rawReadmePath), bytes == Chunk.fromArray(currentUserBody))
        }
      },
      test("dies building a borrowed-client layer when the client follows redirects itself") {
        val config = GiteaConfig.default(Uri.unsafeParse("http://127.0.0.1/"), Auth.Token("secret"))

        ZIO
          .foreach(List(HttpClient.Redirect.NORMAL, HttpClient.Redirect.ALWAYS)) { policy =>
            withBorrowedClient(HttpClient.newBuilder().followRedirects(policy).build()) { httpClient =>
              for
                clientExit <- ZIO.scoped(ZioGiteaBackend.usingClient(config, httpClient).build).exit
                downloadsExit <- ZIO.scoped(ZioGiteaBackend.downloadsUsingClient(config, httpClient).build).exit
              yield assertTrue(
                redirectRejection(clientExit).exists(_.contains("Redirect.NEVER")),
                redirectRejection(downloadsExit).exists(_.contains("Redirect.NEVER")),
                redirectRejection(clientExit).forall(!_.contains("secret")),
                redirectRejection(downloadsExit).forall(!_.contains("secret"))
              )
            }
          }
          .map(results => results.reduce(_ && _))
      },
      borrowedTimeoutDefectSpec("negative", FiniteDuration(-1L, MILLISECONDS)),
      borrowedTimeoutDefectSpec("zero", FiniteDuration(0L, MILLISECONDS)),
      borrowedTimeoutDefectSpec("sub-millisecond", FiniteDuration(500L, MICROSECONDS)),
      borrowedTimeoutDefectSpec("above Int.MaxValue ms", FiniteDuration(Int.MaxValue.toLong + 1L, MILLISECONDS)),
      ownedTimeoutFailureSpec("negative", FiniteDuration(-1L, MILLISECONDS)),
      ownedTimeoutFailureSpec("zero", FiniteDuration(0L, MILLISECONDS)),
      ownedTimeoutFailureSpec("sub-millisecond", FiniteDuration(500L, MICROSECONDS)),
      ownedTimeoutFailureSpec("above Int.MaxValue ms", FiniteDuration(Int.MaxValue.toLong + 1L, MILLISECONDS)),
      test("accepts boundary config.timeout values when building owned and borrowed layers") {
        val minTimeoutConfig = configWithTimeout(FiniteDuration(1L, MILLISECONDS), Auth.Anonymous)
        val maxTimeoutConfig = configWithTimeout(FiniteDuration(Int.MaxValue.toLong, MILLISECONDS), Auth.Anonymous)

        withBorrowedClient(HttpClient.newHttpClient()) { httpClient =>
          for
            minOwned <- ZIO.scoped(ZioGiteaBackend.configured(minTimeoutConfig).build).exit
            maxOwned <- ZIO.scoped(ZioGiteaBackend.configured(maxTimeoutConfig).build).exit
            minBorrowed <- ZIO.scoped(ZioGiteaBackend.usingClient(minTimeoutConfig, httpClient).build).exit
            maxBorrowed <- ZIO.scoped(ZioGiteaBackend.usingClient(maxTimeoutConfig, httpClient).build).exit
            minDownloads <- ZIO.scoped(ZioGiteaBackend.downloadsUsingClient(minTimeoutConfig, httpClient).build).exit
            maxDownloads <- ZIO.scoped(ZioGiteaBackend.downloadsUsingClient(maxTimeoutConfig, httpClient).build).exit
          yield assertTrue(
            minOwned.isSuccess,
            maxOwned.isSuccess,
            minBorrowed.isSuccess,
            maxBorrowed.isSuccess,
            minDownloads.isSuccess,
            maxDownloads.isSuccess
          )
        }
      },
      credentialTest("sends the token credential from the token convenience layer", Some("token secret"))(
        ZioGiteaBackend.withToken(_, "secret")
      ),
      credentialTest("sends the bearer credential from the OAuth2 convenience layer", Some("Bearer secret"))(
        ZioGiteaBackend.withOAuth2(_, "secret")
      ),
      credentialTest("sends the basic credential from the basic convenience layer", Some(basicCredential))(
        ZioGiteaBackend.withBasic(_, "alice", "pw")
      ),
      credentialTest("sends no credential from the anonymous convenience layer", None)(ZioGiteaBackend.anonymous),
      test("proxy authenticator answers matching HTTP proxy challenges case-insensitively") {
        val authenticator =
          ProxyAuthenticators.httpProxy("proxy.example", 8080, BackendOptions.ProxyAuth("proxy-user", "proxy-pw"))
        val exactMatch =
          requestProxyAuth(authenticator, "proxy.example", 8080, Authenticator.RequestorType.PROXY)
        val caseInsensitiveMatch =
          requestProxyAuth(authenticator, "PROXY.EXAMPLE", 8080, Authenticator.RequestorType.PROXY)

        assertTrue(
          Option(exactMatch).exists(auth =>
            auth.getUserName == "proxy-user" && String(auth.getPassword) == "proxy-pw"
          ),
          Option(caseInsensitiveMatch).exists(auth =>
            auth.getUserName == "proxy-user" && String(auth.getPassword) == "proxy-pw"
          )
        )
      },
      test("proxy authenticator refuses mismatched host/port (nonProxyHosts 407) and RequestorType.SERVER") {
        val authenticator =
          ProxyAuthenticators.httpProxy("proxy.example", 8080, BackendOptions.ProxyAuth("proxy-user", "proxy-pw"))

        assertTrue(
          Option(requestProxyAuth(authenticator, "origin.example", 8080, Authenticator.RequestorType.PROXY)).isEmpty,
          Option(requestProxyAuth(authenticator, null, 8080, Authenticator.RequestorType.PROXY)).isEmpty,
          Option(requestProxyAuth(authenticator, "proxy.example", 8443, Authenticator.RequestorType.PROXY)).isEmpty,
          Option(requestProxyAuth(authenticator, "proxy.example", 8080, Authenticator.RequestorType.SERVER)).isEmpty,
          Option(requestProxyAuth(authenticator, "origin.example", 443, Authenticator.RequestorType.SERVER)).isEmpty
        )
      },
      test("authenticates matching HTTP proxy 407 challenge over HttpClient") {
        val proxyAuth = BackendOptions.ProxyAuth("proxy-user", "proxy-pw")
        val attempts = AtomicInteger(0)
        withServerAnswering(ServerAnswer.ProxyChallengeOnce(attempts)) { proxyServer =>
          val proxyPort = proxyServer.url.port.getOrElse(0)
          val httpClient = HttpClient
            .newBuilder()
            .followRedirects(HttpClient.Redirect.NEVER)
            .proxy(ProxySelector.of(InetSocketAddress("127.0.0.1", proxyPort)))
            .authenticator(ProxyAuthenticators.httpProxy("127.0.0.1", proxyPort, proxyAuth))
            .build()

          withBorrowedClient(httpClient) { borrowed =>
            val config = GiteaConfig.anonymous(Uri.unsafeParse("http://gitea.example.test/"))
            for
              user <- currentUser(ZioGiteaBackend.usingClient(config, borrowed))
              lastRequest <- proxyServer.lastRequest
            yield assertTrue(
              user == expectedUser,
              attempts.get == 2,
              lastRequest.flatMap(_.proxyAuthorization).contains(proxyCredential)
            )
          }
        }
      },
      test("does not leak proxy credentials to a nonProxyHosts origin server returning 407") {
        val proxyAuth = BackendOptions.ProxyAuth("proxy-user", "proxy-pw")
        val attempts = AtomicInteger(0)
        withServerAnswering(ServerAnswer.OriginProxyChallenge(attempts)) { originServer =>
          val originPort = originServer.url.port.getOrElse(0)
          val mismatchedProxyPort = if originPort == 65535 then originPort - 1 else originPort + 1
          val nonProxySelector = BackendOptions
            .Proxy(
              "127.0.0.1",
              mismatchedProxyPort,
              BackendOptions.ProxyType.Http,
              nonProxyHosts = List("127.0.0.1")
            )
            .asJavaProxySelector
          val httpClient = HttpClient
            .newBuilder()
            .followRedirects(HttpClient.Redirect.NEVER)
            .proxy(nonProxySelector)
            .authenticator(ProxyAuthenticators.httpProxy("127.0.0.1", mismatchedProxyPort, proxyAuth))
            .build()

          withBorrowedClient(httpClient) { borrowed =>
            val config = GiteaConfig.anonymous(originServer.url).withMaxRetries(0)
            for
              result <- currentUser(ZioGiteaBackend.usingClient(config, borrowed)).either
              lastRequest <- originServer.lastRequest
            yield assertTrue(
              result.left.exists {
                case GiteaError.TransportError(cause) =>
                  Option(cause.getCause).flatMap(c => Option(c.getMessage)).exists(_.contains("No credentials"))
                case _ => false
              },
              attempts.get == 1,
              lastRequest.flatMap(_.proxyAuthorization).isEmpty
            )
          }
        }
      },
      test("drops the Authorization header when following a redirect to another origin") {
        withLocalServer { target =>
          withServerAnswering(ServerAnswer.RedirectTo(Uri.unsafeParse(s"${target.url}api/v1/user"))) { redirector =>
            for
              user <- currentUser(ZioGiteaBackend.withToken(redirector.url, "secret"))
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
              result <- currentUser(ZioGiteaBackend.configured(otpConfig)).either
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
      test("downloads follow cross-origin 302 redirects without forwarding Authorization") {
        withLocalServer { target =>
          withServerAnswering(ServerAnswer.RedirectTo(Uri.unsafeParse(s"${target.url}blob"))) { redirector =>
            val config = GiteaConfig.withToken(redirector.url, "secret")
            for
              bytes <- rawReadme.provideLayer(ZioGiteaBackend.downloadsConfigured(config))
              redirectorRequest <- redirector.lastRequest
              targetRequest <- target.lastRequest
            yield assertTrue(
              bytes == Chunk.fromArray(currentUserBody),
              redirectorRequest.flatMap(_.authorization).contains("token secret"),
              targetRequest.map(_.path).contains("/blob"),
              targetRequest.flatMap(_.authorization).isEmpty
            )
          }
        }
      },
      test("downloads refuse a 302 redirect when a one-time password is set") {
        withLocalServer { target =>
          withServerAnswering(ServerAnswer.RedirectTo(Uri.unsafeParse(s"${target.url}blob"))) { redirector =>
            val otpConfig = GiteaConfig.withToken(redirector.url, "secret").withOtp(Some("123456"))
            for
              result <- rawReadme.provideLayer(ZioGiteaBackend.downloadsConfigured(otpConfig)).either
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
      test("fails with TransportError on a redirect loop for both client and downloads") {
        withServerAnswering(ServerAnswer.RedirectLoop) { server =>
          val config = GiteaConfig.default(server.url, Auth.Anonymous)
          for
            clientResult <- currentUser(ZioGiteaBackend.configured(config)).either
            downloadResult <- rawReadme.provideLayer(ZioGiteaBackend.downloadsConfigured(config)).either
          yield assertTrue(
            clientResult.left.exists {
              case GiteaError.TransportError(_: sttp.client4.SttpClientException.TooManyRedirectsException) => true
              case _                                                                                         => false
            },
            downloadResult.left.exists {
              case GiteaError.TransportError(_: sttp.client4.SttpClientException.TooManyRedirectsException) => true
              case _                                                                                         => false
            }
          )
        }
      },
      test("downloads preserve error body on a 302 response without a Location header") {
        withServerAnswering(ServerAnswer.StatusWithBody(302, "missing location")) { server =>
          val config = GiteaConfig.default(server.url, Auth.Anonymous)
          rawReadme.provideLayer(ZioGiteaBackend.downloadsConfigured(config)).either.map { result =>
            assertTrue(result == Left(GiteaError.ServerError(302, "missing location")))
          }
        }
      },
      scopeCloseAbortsInFlightTest(
        "closing the scope of an owned client layer aborts an in-flight request without harming ZIO's executor",
        url => ZioGiteaBackend.configured(GiteaConfig.default(url, Auth.Anonymous).withMaxRetries(0)),
        _.users.me.unit
      ),
      scopeCloseAbortsInFlightTest(
        "closing the scope of an owned downloads layer aborts an in-flight request without harming ZIO's executor",
        url => ZioGiteaBackend.downloadsConfigured(GiteaConfig.default(url, Auth.Anonymous)),
        _.rawFile("alice", "api", "README.md").runDrain
      ),
      test("interrupting an in-flight download stream after initial bytes unblocks promptly without waiting for EOF") {
        val initialBytes = "chunk-1-payload".getBytes(StandardCharsets.UTF_8)
        withHeldStreamServer(initialBytes) { (server, release) =>
          val config = GiteaConfig.default(server.url, Auth.Anonymous)
          ZIO.scoped {
            for
              downloads <- ZioGiteaBackend.downloadsConfigured(config).build.map(_.get[GiteaDownloads])
              receivedInitial <- Promise.make[Nothing, Unit]
              observedBytes <- Ref.make(Chunk.empty[Byte])
              fiber <- downloads
                .rawFile("alice", "api", "README.md")
                .runForeachChunk { chunk =>
                  observedBytes.updateAndGet(_ ++ chunk).flatMap { total =>
                    if total.length >= initialBytes.length then receivedInitial.succeed(()).unit
                    else ZIO.unit
                  }
                }
                .fork
              _ <- receivedInitial.await
              stillHeldBeforeInterrupt = release.getCount == 1L
              startedNanos <- ZIO.succeed(System.nanoTime())
              exit <- fiber.interrupt
              elapsedMillis = (System.nanoTime() - startedNanos) / 1_000_000L
              stillHeldAfterInterrupt = release.getCount == 1L
              bytesBeforeInterrupt <- observedBytes.get
            yield assertTrue(
              bytesBeforeInterrupt == Chunk.fromArray(initialBytes),
              stillHeldBeforeInterrupt,
              stillHeldAfterInterrupt,
              elapsedMillis < 10_000L,
              exit.isInterrupted
            )
          }
        }
      },
      test("consuming only the first byte via runHead exits promptly without draining the held server response") {
        val initialBytes = "first-byte-payload".getBytes(StandardCharsets.UTF_8)
        withHeldStreamServer(initialBytes) { (server, release) =>
          val config = GiteaConfig.default(server.url, Auth.Anonymous)
          ZIO.scoped {
            for
              downloads <- ZioGiteaBackend.downloadsConfigured(config).build.map(_.get[GiteaDownloads])
              startedNanos <- ZIO.succeed(System.nanoTime())
              head <- downloads.rawFile("alice", "api", "README.md").runHead
              elapsedMillis = (System.nanoTime() - startedNanos) / 1_000_000L
              stillHeldAfterRunHead = release.getCount == 1L
              request <- server.lastRequest
            yield assertTrue(
              head == Some(initialBytes(0)),
              stillHeldAfterRunHead,
              elapsedMillis < 10_000L,
              request.map(_.path).contains(rawReadmePath)
            )
          }
        }
      }
    ) @@ TestAspect.timeout(60.seconds)

  private val rawReadmePath = "/api/v1/repos/alice/api/raw/README.md"
  private val proxyCredential =
    s"Basic ${Base64.getEncoder.encodeToString("proxy-user:proxy-pw".getBytes(StandardCharsets.UTF_8))}"

  private def requestProxyAuth(
      authenticator: Authenticator,
      host: String,
      port: Int,
      requestorType: Authenticator.RequestorType
  ) =
    authenticator.requestPasswordAuthenticationInstance(
      host,
      InetAddress.getLoopbackAddress,
      port,
      "http",
      "proxy",
      "Basic",
      null,
      requestorType
    )

  private val rawReadme: ZIO[GiteaDownloads, GiteaError, Chunk[Byte]] =
    ZIO.serviceWithZIO[GiteaDownloads](_.rawFile("alice", "api", "README.md").runCollect)

  /** The defect a borrowed-client layer died with, if it died. */
  private def defectOf(exit: Exit[Nothing, ?]): Option[Throwable] =
    exit.causeOption.flatMap(_.dieOption)

  /** The defect message a borrowed-client layer died with, if it died. */
  private def redirectRejection(exit: Exit[Nothing, ?]): Option[String] =
    defectOf(exit).flatMap(error => Option(error.getMessage))

  private def configWithTimeout(timeout: FiniteDuration, auth: Auth = Auth.Token("secret")): GiteaConfig =
    GiteaConfig.default(Uri.unsafeParse("http://127.0.0.1/"), auth).withTimeout(timeout)

  private def borrowedTimeoutDefectSpec(label: String, timeout: FiniteDuration): Spec[Any, Throwable] =
    test(s"dies building borrowed-client layers when config.timeout is $label") {
      val invalidConfig = configWithTimeout(timeout)
      withBorrowedClient(HttpClient.newHttpClient()) { httpClient =>
        for
          clientExit <- ZIO.scoped(ZioGiteaBackend.usingClient(invalidConfig, httpClient).build).exit
          downloadsExit <- ZIO.scoped(ZioGiteaBackend.downloadsUsingClient(invalidConfig, httpClient).build).exit
        yield assertTrue(
          defectOf(clientExit).exists(_.isInstanceOf[IllegalArgumentException]),
          defectOf(downloadsExit).exists(_.isInstanceOf[IllegalArgumentException]),
          redirectRejection(clientExit).forall(!_.contains("secret")),
          redirectRejection(downloadsExit).forall(!_.contains("secret"))
        )
      }
    }

  private def ownedTimeoutFailureSpec(label: String, timeout: FiniteDuration): Spec[Any, Nothing] =
    test(s"fails building owned-client layers when config.timeout is $label") {
      val invalidConfig = configWithTimeout(timeout)
      for
        clientResult <- ZIO.scoped(ZioGiteaBackend.configured(invalidConfig).build).either
        downloadsResult <- ZIO.scoped(ZioGiteaBackend.downloadsConfigured(invalidConfig).build).either
      yield assertTrue(
        clientResult.left.exists(_.isInstanceOf[IllegalArgumentException]),
        downloadsResult.left.exists(_.isInstanceOf[IllegalArgumentException]),
        clientResult.left.toOption.flatMap(error => Option(error.getMessage)).forall(!_.contains("secret")),
        downloadsResult.left.toOption.flatMap(error => Option(error.getMessage)).forall(!_.contains("secret"))
      )
    }

  /** Lends a caller-owned JDK client to `use` and closes it afterwards, as its owner would. */
  private def withBorrowedClient[E, A](acquire: => HttpClient)(use: HttpClient => IO[E, A]): IO[E | Throwable, A] =
    ZIO.acquireReleaseWith(ZIO.attempt(acquire))(httpClient => ZIO.attemptBlocking(httpClient.close()).orDie)(use)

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

  private def withHeldStreamServer[E, A](
      initialBytes: Array[Byte]
  )(use: (LocalServer, CountDownLatch) => IO[E, A]): IO[E | Throwable, A] =
    val release = new CountDownLatch(1)
    withServerAnswering(ServerAnswer.HeldStream(initialBytes, release)) { server =>
      use(server, release).ensuring(ZIO.succeed(release.countDown()))
    }

  private def scopeCloseAbortsInFlightTest[A: Tag](
      name: String,
      buildLayer: Uri => ZLayer[Any, Throwable, A],
      runRequest: A => IO[GiteaError, Unit]
  ): Spec[Any, Throwable] =
    test(name) {
      val arrived = new CountDownLatch(1)
      val release = new CountDownLatch(1)
      withServerAnswering(ServerAnswer.HeldUntil(arrived, release)) { heldServer =>
        ZIO
          .acquireReleaseWith(Scope.make)(_.close(Exit.unit)) { scope =>
            for
              env <- scope.extend(buildLayer(heldServer.url).build)
              fiber <- runRequest(env.get[A]).fork
              reachedServer <- ZIO.attemptBlocking(arrived.await(10L, TimeUnit.SECONDS))
              startedNanos <- ZIO.succeed(System.nanoTime())
              _ <- scope.close(Exit.unit)
              exit <- fiber.await
              elapsedMillis = (System.nanoTime() - startedNanos) / 1_000_000L
              stillHeldAtAbort = release.getCount == 1L
              parallelAfterClose <- ZIO.foreachPar(List(1, 2, 3, 4))(n => ZIO.succeed(n * 2))
              followUpExit <- withLocalServer { freshServer =>
                ZIO.serviceWithZIO[A](runRequest).provideLayer(buildLayer(freshServer.url)).exit
              }
            yield assertTrue(
              reachedServer,
              stillHeldAtAbort,
              elapsedMillis < 10_000L,
              isTransportFailure(exit),
              parallelAfterClose == List(2, 4, 6, 8),
              followUpExit.isSuccess
            )
          }
          .ensuring(ZIO.succeed(release.countDown()))
      }
    }

  private def isTransportFailure(exit: Exit[GiteaError, ?]): Boolean =
    exit match
      case Exit.Failure(cause) =>
        cause.failureOption.exists {
          case GiteaError.TransportError(_) => true
          case _                            => false
        }
      case Exit.Success(_) => false

  private final case class RecordedRequest(
      method: Method,
      path: String,
      authorization: Option[String],
      proxyAuthorization: Option[String],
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

  private def withLocalServer[E, A](use: LocalServer => IO[E, A]): IO[E | Throwable, A] =
    withServerAnswering(ServerAnswer.CurrentUser)(use)

  /** What a loopback server sends back for every request it receives. */
  private enum ServerAnswer:
    case CurrentUser
    case ProxyChallengeOnce(attempts: AtomicInteger)
    case OriginProxyChallenge(attempts: AtomicInteger)
    case RedirectTo(location: Uri)
    case RedirectLoop
    case StatusWithBody(status: Int, body: String)
    case HeldUntil(arrived: CountDownLatch, release: CountDownLatch)
    case HeldStream(initialBytes: Array[Byte], release: CountDownLatch)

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
      Option(exchange.getRequestHeaders.getFirst(HeaderNames.ProxyAuthorization)),
      Option(exchange.getRequestHeaders.getFirst(CredentialHeaders.Otp))
    )

  private def respond(exchange: HttpExchange, answer: ServerAnswer): Unit =
    answer match
      case ServerAnswer.CurrentUser =>
        exchange.sendResponseHeaders(200, currentUserBody.length.toLong)
        val out = exchange.getResponseBody
        try out.write(currentUserBody)
        finally out.close()
      case ServerAnswer.ProxyChallengeOnce(attempts) =>
        val attempt = attempts.incrementAndGet()
        if attempt == 1 then
          exchange.getResponseHeaders.set(HeaderNames.ProxyAuthenticate, """Basic realm="proxy"""")
          exchange.sendResponseHeaders(407, -1L)
          exchange.close()
        else
          exchange.sendResponseHeaders(200, currentUserBody.length.toLong)
          val out = exchange.getResponseBody
          try out.write(currentUserBody)
          finally out.close()
      case ServerAnswer.OriginProxyChallenge(attempts) =>
        val _ = attempts.incrementAndGet()
        val bytes = "proxy auth required".getBytes(StandardCharsets.UTF_8)
        exchange.getResponseHeaders.set(HeaderNames.ProxyAuthenticate, """Basic realm="evil"""")
        exchange.sendResponseHeaders(407, bytes.length.toLong)
        val out = exchange.getResponseBody
        try out.write(bytes)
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
      case ServerAnswer.HeldUntil(arrived, release) =>
        arrived.countDown()
        val _ = release.await(30L, TimeUnit.SECONDS)
        exchange.close()
      case ServerAnswer.HeldStream(initialBytes, release) =>
        try
          exchange.sendResponseHeaders(200, 0L)
          val out = exchange.getResponseBody
          out.write(initialBytes)
          out.flush()
          val _ = release.await(30L, TimeUnit.SECONDS)
        finally exchange.close()
