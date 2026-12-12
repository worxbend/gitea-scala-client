package io.worxbend.gitea4s.backend.zio

import io.worxbend.gitea4s.backend.zio.internal.ProxyAuthenticators
import io.worxbend.gitea4s.internal.TimeoutBounds
import io.worxbend.gitea4s.{GiteaClient, GiteaConfig}
import sttp.capabilities.zio.ZioStreams
import sttp.client4.httpclient.zio.HttpClientZioBackend
import sttp.client4.{BackendOptions, WebSocketStreamBackend}
import sttp.model.Uri
import zio.{Executor, IO, Scope, Tag, Task, UIO, ZIO, ZLayer}

import java.net.http.HttpClient
import java.time.Duration

/** ZIO layers for a [[GiteaClient]] and [[GiteaDownloads]] over the JDK
  * `java.net.http.HttpClient`.
  *
  * The JDK backend is native to ZIO: interrupting a call cancels the
  * in-flight HTTP exchange, and it can stream bodies, which is why
  * [[GiteaDownloads]] lives here. A download interrupted before its response
  * headers arrive waits for them, bounded by `GiteaConfig.timeout` per
  * request, including each redirect that is followed, and is cancelled at
  * once after that. `OkHttpGiteaBackend` (module
  * `gitea4s-backend-okhttp`) fits applications already built on OkHttp, but
  * an interrupted fiber there leaves the call running until OkHttp's call
  * timeout, and it offers no streaming downloads.
  */
object ZioGiteaBackend:

  /** A [[GiteaClient]] over a JDK `HttpClient` backend this layer builds, owns
    * and closes when its scope closes. Building the layer sends no request.
    */
  val live: ZLayer[GiteaConfig, Throwable, GiteaClient] =
    scopedBackendLayer(GiteaClient.fromBackend)

  /** [[live]] with the configuration supplied directly; the backend is owned the same way. */
  def configured(config: GiteaConfig): ZLayer[Any, Throwable, GiteaClient] =
    ZLayer.succeed(config) >>> live

  /** [[configured]] with `GiteaConfig.withToken`; the backend is owned the same way. */
  def withToken(baseUrl: Uri, token: String): ZLayer[Any, Throwable, GiteaClient] =
    configured(GiteaConfig.withToken(baseUrl, token))

  /** [[configured]] with `GiteaConfig.withOAuth2`; the backend is owned the same way. */
  def withOAuth2(baseUrl: Uri, token: String): ZLayer[Any, Throwable, GiteaClient] =
    configured(GiteaConfig.withOAuth2(baseUrl, token))

  /** [[configured]] with `GiteaConfig.withBasic`; the backend is owned the same way. */
  def withBasic(baseUrl: Uri, username: String, password: String): ZLayer[Any, Throwable, GiteaClient] =
    configured(GiteaConfig.withBasic(baseUrl, username, password))

  /** [[configured]] with `GiteaConfig.anonymous`; the backend is owned the same way. */
  def anonymous(baseUrl: Uri): ZLayer[Any, Throwable, GiteaClient] =
    configured(GiteaConfig.anonymous(baseUrl))

  /** A [[GiteaClient]] over a caller-owned JDK `HttpClient`, which gitea4s
    * borrows and never closes. Building the layer sends no request.
    *
    * An `HttpClient` cannot be reconfigured, so gitea4s uses it as given. It
    * must keep `HttpClient.Redirect.NEVER` (the JDK default): sttp's
    * `FollowRedirectsBackend` and gitea4s' redirect policy decide which
    * redirects are followed, and a client that follows them itself would
    * forward `X-Gitea-OTP` to the redirect target. A client that follows
    * redirects, or an out-of-bounds `GiteaConfig.timeout` (outside 1ms to
    * `Int.MaxValue` ms; call `GiteaConfig.validated` first), makes the layer
    * die when it is built.
    */
  def usingClient(httpClient: HttpClient): ZLayer[GiteaConfig, Nothing, GiteaClient] =
    borrowedBackendLayer(httpClient)(GiteaClient.fromBackend)

  /** `usingClient(httpClient)` with the configuration supplied directly; the client stays borrowed. */
  def usingClient(config: GiteaConfig, httpClient: HttpClient): ZLayer[Any, Nothing, GiteaClient] =
    ZLayer.succeed(config) >>> usingClient(httpClient)

  /** A streaming-downloads service over a ZioStreams backend this layer owns
    * and closes when its scope closes. Building the layer sends no request.
    */
  val downloads: ZLayer[GiteaConfig, Throwable, GiteaDownloads] =
    scopedBackendLayer(ZioGiteaDownloads(_, _))

  /** [[downloads]] with the configuration supplied directly; the backend is owned the same way. */
  def downloadsConfigured(config: GiteaConfig): ZLayer[Any, Throwable, GiteaDownloads] =
    ZLayer.succeed(config) >>> downloads

  /** Streaming downloads over a caller-owned JDK `HttpClient`, borrowed and
    * never closed, under the same `Redirect.NEVER` requirement as `usingClient`.
    */
  def downloadsUsingClient(httpClient: HttpClient): ZLayer[GiteaConfig, Nothing, GiteaDownloads] =
    borrowedBackendLayer(httpClient)(ZioGiteaDownloads(_, _))

  /** `downloadsUsingClient(httpClient)` with the configuration supplied directly; the client stays borrowed. */
  def downloadsUsingClient(config: GiteaConfig, httpClient: HttpClient): ZLayer[Any, Nothing, GiteaDownloads] =
    ZLayer.succeed(config) >>> downloadsUsingClient(httpClient)

  /** Builds a service over a caller-owned client, which the layer borrows and never closes. */
  private def borrowedBackendLayer[A: Tag](httpClient: HttpClient)(
      build: (GiteaConfig, WebSocketStreamBackend[Task, ZioStreams]) => A
  ): ZLayer[GiteaConfig, Nothing, A] =
    ZLayer.fromZIO {
      for
        config <- ZIO.service[GiteaConfig]
        _ <- requireValidTimeout(config).orDie
        _ <- requireNoClientRedirects(httpClient)
      yield build(config, HttpClientZioBackend.usingClient(httpClient))
    }

  /** Ensures `config.timeout` is a positive whole-millisecond value the JDK client will not reject as `PT0S`. */
  private def requireValidTimeout(config: GiteaConfig): IO[IllegalArgumentException, Unit] =
    TimeoutBounds.validTimeoutMillis(config) match
      case Right(_)  => ZIO.unit
      case Left(msg) => ZIO.fail(new IllegalArgumentException(msg))

  /** Dies unless the client leaves redirects to gitea4s, which strips credentials across origins. */
  private def requireNoClientRedirects(httpClient: HttpClient): UIO[Unit] =
    ZIO.suspendSucceed {
      val redirect = httpClient.followRedirects()
      if redirect == HttpClient.Redirect.NEVER then ZIO.unit
      else
        ZIO.dieMessage(
          s"A borrowed HttpClient must use HttpClient.Redirect.NEVER, not $redirect: " +
            "gitea4s follows redirects itself so credentials are not forwarded to another origin"
        )
    }

  /** Builds a service over a backend this layer owns and closes with its scope. */
  private def scopedBackendLayer[A: Tag](
      build: (GiteaConfig, WebSocketStreamBackend[Task, ZioStreams]) => A
  ): ZLayer[GiteaConfig, Throwable, A] =
    ZLayer.scoped {
      for
        config <- ZIO.service[GiteaConfig]
        _ <- requireValidTimeout(config)
        client <- acquireOwnedClient
      yield build(config, HttpClientZioBackend.usingClient(client))
    }

  /** Acquires a JDK `HttpClient` on ZIO's runtime executor and shuts down only the client on scope close. */
  private def acquireOwnedClient: ZIO[Scope, Throwable, HttpClient] =
    for
      executor <- ZIO.executor
      client <- ZIO.acquireRelease(ZIO.attemptBlocking(buildOwnedClient(executor)))(closeOwnedClient)
    yield client

  /** Mirrors sttp's `HttpClientBackend.defaultClient` (`private[client4]`) while retaining `HttpClient` ownership. */
  private def buildOwnedClient(executor: Executor): HttpClient =
    val base = HttpClient
      .newBuilder()
      .followRedirects(HttpClient.Redirect.NEVER)
      .connectTimeout(Duration.ofMillis(BackendOptions.Default.connectionTimeout.toMillis))
      .executor(executor.asJava)
    val withProxy = BackendOptions.Default.proxy.fold(base) { proxy =>
      val proxyConfigured = base.proxy(proxy.asJavaProxySelector)
      if proxy.proxyType == BackendOptions.ProxyType.Http then
        proxy.auth.fold(proxyConfigured) { auth =>
          proxyConfigured.authenticator(ProxyAuthenticators.httpProxy(proxy.host, proxy.port, auth))
        }
      else proxyConfigured
    }
    withProxy.build()

  private def closeOwnedClient(client: HttpClient): UIO[Unit] =
    ZIO.attemptBlocking {
      client.shutdownNow()
      client.close()
    }.orDie
