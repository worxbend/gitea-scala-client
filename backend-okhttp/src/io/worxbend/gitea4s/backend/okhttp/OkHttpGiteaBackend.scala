package io.worxbend.gitea4s.backend.okhttp

import io.worxbend.gitea4s.internal.TimeoutBounds
import io.worxbend.gitea4s.{GiteaClient, GiteaConfig}
import okhttp3.{Authenticator, Credentials, OkHttpClient, Request as OkHttpRequest, Response as OkHttpResponse, Route}
import sttp.capabilities.Effect
import sttp.client4.impl.zio.RIOMonadAsyncError
import sttp.client4.okhttp.OkHttpFutureBackend
import sttp.client4.{Backend, BackendOptions, GenericRequest, Response}
import sttp.model.{HeaderNames, Uri}
import sttp.monad.MonadError
import zio.{Scope, Task, ZIO, ZLayer}

import java.util.concurrent.TimeUnit
import scala.concurrent.{ExecutionContext, Future}

/** [[io.worxbend.gitea4s.GiteaClient]] layers backed by OkHttp.
  *
  * Every layer here owns or borrows exactly one `OkHttpClient` for its whole
  * lifetime, and every request goes through that one client. The layers that
  * build their own client (everything except the `usingClient` overloads) close
  * it when their scope closes, following OkHttp's documented shutdown: cancel
  * in-flight/queued calls, shut the dispatcher's executor down, and evict the
  * connection pool.
  *
  * ==Fiber interruption does not cancel an in-flight call==
  *
  * Interrupting a fiber that is waiting on a request hands control back to the
  * interrupter immediately, but the underlying OkHttp call keeps running. Two
  * links in the chain drop the cancellation signal. sttp's `FutureMonad.async`
  * builds a `scala.concurrent.Promise`, calls the registration function and
  * throws away the `Canceler` it returns, so the OkHttp backend's
  * `Canceler(() => call.cancel())` is never wired up; and `ZIO.fromFuture`
  * installs a real interrupt handler only for a `zio.CancelableFuture`, which
  * `Promise#future` is not.
  *
  * The consequence is bounded rather than a leak. The orphaned call is capped by
  * OkHttp's call timeout, and when it does finish, sttp reads the body and closes
  * the response on OkHttp's dispatcher thread, which returns the connection to
  * the pool. What is lost is releasing the connection *early*, not releasing it
  * at all.
  *
  * `GiteaConfig.timeout` is not what bounds it. That value is the OkHttp *read*
  * timeout, which limits a single socket read rather than the call, so a server
  * dribbling one byte at a time never trips it. The cap is the separate call
  * timeout this module sets — see `callTimeoutMillis`.
  *
  * Where cancellation latency matters — a request racing a deadline shorter than
  * `GiteaConfig.timeout`, or a fiber that is interrupted often — prefer the
  * `gitea4s-backend-zio` module's `ZioGiteaBackend`, which is built on a native
  * ZIO backend and cancels the request when the fiber is interrupted.
  *
  * ==OkHttp may resend a write on its own==
  *
  * gitea4s retries only GET and HEAD. OkHttp's own `retryOnConnectionFailure`,
  * which defaults to `true` and is left on here, is a separate mechanism: when a
  * pooled connection turns out to be stale, OkHttp may resend the request on a
  * fresh one, and that includes a POST, PATCH or DELETE. Callers that need
  * strict at-most-once writes should pass a client built with
  * `retryOnConnectionFailure(false)` to a `usingClient` overload.
  */
object OkHttpGiteaBackend:

  /** A [[GiteaClient]] over an `OkHttpClient` this layer builds, owns and shuts
    * down when its scope closes. Building the layer sends no request.
    */
  val live: ZLayer[GiteaConfig, Throwable, GiteaClient] =
    clientLayer(scopedOwnedClient)

  /** [[live]] with the configuration supplied directly; the client is owned the same way. */
  def configured(config: GiteaConfig): ZLayer[Any, Throwable, GiteaClient] =
    ZLayer.succeed(config) >>> live

  /** [[configured]] with `GiteaConfig.withToken`; the client is owned the same way. */
  def withToken(baseUrl: Uri, token: String): ZLayer[Any, Throwable, GiteaClient] =
    configured(GiteaConfig.withToken(baseUrl, token))

  /** [[configured]] with `GiteaConfig.withOAuth2`; the client is owned the same way. */
  def withOAuth2(baseUrl: Uri, token: String): ZLayer[Any, Throwable, GiteaClient] =
    configured(GiteaConfig.withOAuth2(baseUrl, token))

  /** [[configured]] with `GiteaConfig.withBasic`; the client is owned the same way. */
  def withBasic(baseUrl: Uri, username: String, password: String): ZLayer[Any, Throwable, GiteaClient] =
    configured(GiteaConfig.withBasic(baseUrl, username, password))

  /** [[configured]] with `GiteaConfig.anonymous`; the client is owned the same way. */
  def anonymous(baseUrl: Uri): ZLayer[Any, Throwable, GiteaClient] =
    configured(GiteaConfig.anonymous(baseUrl))

  /** A [[GiteaClient]] over a caller-owned `OkHttpClient`, which gitea4s borrows
    * and never shuts down; the caller closes it after the layer's scope ends.
    * Building the layer sends no request.
    *
    * gitea4s derives a client that shares the caller's dispatcher, connection
    * pool and TLS setup, but overrides the read timeout (set to
    * `GiteaConfig.timeout`), fills in a call timeout when the caller left it
    * unset, and turns OkHttp's own redirect following off — see
    * `withRequestReadTimeout`. The caller's instance is not mutated.
    *
    * A timeout that OkHttp rejects (call `GiteaConfig.validated` first) makes
    * the layer die when it is built, because the layer's error type is `Nothing`.
    */
  def usingClient(okHttpClient: OkHttpClient): ZLayer[GiteaConfig, Nothing, GiteaClient] =
    clientLayer(config => ZIO.attempt(withRequestReadTimeout(okHttpClient, config)).orDie)

  /** `usingClient(okHttpClient)` with the configuration supplied directly; the client stays borrowed. */
  def usingClient(config: GiteaConfig, okHttpClient: OkHttpClient): ZLayer[Any, Nothing, GiteaClient] =
    ZLayer.succeed(config) >>> usingClient(okHttpClient)

  /** Wires one acquired `OkHttpClient` into a [[GiteaClient]] for the layer's scope.
    *
    * `acquire` decides ownership: an owned client registers its own shutdown in
    * the scope, a borrowed one does not.
    */
  private def clientLayer[E](acquire: GiteaConfig => ZIO[Scope, E, OkHttpClient]): ZLayer[GiteaConfig, E, GiteaClient] =
    ZLayer.scoped {
      for
        config <- ZIO.service[GiteaConfig]
        executionContext <- backendExecutionContext
        client <- acquire(config)
        // Deliberate defect: sttp failing to wrap an already built client is a bug, not a request error.
        delegate <- ZIO.attempt(OkHttpFutureBackend.usingClient(client)(using executionContext)).orDie
        backend <- scopedBackend(delegate)
      yield GiteaClient.fromBackend(config, backend)
    }

  /** The execution context handed to sttp's `Future` machinery.
    *
    * sttp runs the tail of every response description through
    * `FutureMonad.eval`, which is `Future(...)` on whatever `ExecutionContext`
    * is in scope — for a JSON response that is the UTF-8 decode of the body.
    * `ExecutionContext.global` would send that work to the JVM-wide fork-join
    * pool regardless of the executor the caller configured with
    * `Runtime.setExecutor`. Taking the executor from ZIO keeps the work inside
    * the runtime the caller set up. The amount of work is small — one
    * `new String(bytes, charset)` per response — so this is about isolation, not
    * throughput: an application that confines gitea4s to a bounded pool gets
    * that confinement.
    *
    * The executor is read once, when the layer is built, because that is when
    * sttp's backend (and the `FutureMonad` inside it) is constructed.
    */
  private def backendExecutionContext: ZIO[Any, Nothing, ExecutionContext] =
    ZIO.executor.map(_.asExecutionContext)

  /** Builds the single `OkHttpClient` that a self-contained layer owns.
    *
    * Before every call sttp compares the client's read timeout against the
    * request's in `OkHttpBackend.updateClientIfCustomReadTimeout` and, when they
    * differ, rebuilds the client — copying the interceptor lists and re-deriving
    * the certificate pinner. Every gitea4s request carries `config.timeout`
    * (30 seconds unless overridden), whereas `OkHttpFutureBackend()` builds its
    * client with sttp's one-minute default, so that default would cost a client
    * copy per request. Giving the client the same read timeout the requests
    * carry makes the comparison an equality, and no copy happens.
    *
    * The rest mirrors sttp's `OkHttpBackend.defaultClient`, which cannot be
    * called from outside its own package. Redirects are handled by the
    * `FollowRedirectsBackend` wrapper sttp puts around this backend, so OkHttp
    * must not follow them as well; and the proxy is read from the same
    * `BackendOptions.Default` that sttp would have used, which means the JVM's
    * standard `http.proxyHost` / `socksProxyHost` system properties keep
    * working for anyone behind a corporate proxy.
    *
    * Package-private rather than private so the spec can assert on the client's
    * settings; it is not part of the published Scala API.
    */
  private[okhttp] def ownedClient(config: GiteaConfig): OkHttpClient =
    val options = BackendOptions.Default

    val builder = withGiteaSettings(OkHttpClient.Builder(), validatedReadTimeoutMillis(config))
      .connectTimeout(options.connectionTimeout.toMillis, TimeUnit.MILLISECONDS)
      .callTimeout(callTimeoutMillis, TimeUnit.MILLISECONDS)

    val withProxy = options.proxy.fold(builder) { proxy =>
      val routed = builder.proxySelector(proxy.asJavaProxySelector)
      proxy.auth.fold(routed)(auth => routed.proxyAuthenticator(proxyAuthenticator(auth)))
    }

    withProxy.build()

  /** Answers a proxy's 407 with Basic credentials, once.
    *
    * Package-private rather than private so the spec can exercise the retry
    * guard; it is not part of the published Scala API.
    */
  private[okhttp] def proxyAuthenticator(auth: BackendOptions.ProxyAuth): Authenticator =
    val credential = Credentials.basic(auth.username, auth.password)
    new Authenticator:
      override def authenticate(route: Route, response: OkHttpResponse): OkHttpRequest =
        val request = response.request()
        val nonHttpProxyRoute = Option(route) match
          case Some(selected) => selected.proxy().`type`() != java.net.Proxy.Type.HTTP
          case None           => false
        val alreadyRejected = Option(request.header(HeaderNames.ProxyAuthorization)).isDefined
        // OkHttp's Authenticator contract: null means give up. Only HTTP proxies
        // may receive these credentials (OkHttp invokes proxyAuthenticator on
        // any 407, including direct/SOCKS routes), and re-sending rejected
        // credentials would loop to OkHttp's follow-up cap.
        if nonHttpProxyRoute || alreadyRejected then null
        else
          request
            .newBuilder()
            .header(HeaderNames.ProxyAuthorization, credential)
            .build()

  /** Applies gitea4s' required client settings to a caller-supplied client.
    *
    * Three settings are overridden on the derived client:
    *
    *  - the read timeout, for the same reason as in [[ownedClient]]: without
    *    it sttp rebuilds the caller's client once per request;
    *  - the call timeout, only when the caller left it unset (see
    *    `callTimeoutMillis`);
    *  - redirects, which OkHttp must not follow itself. sttp's
    *    `FollowRedirectsBackend` and gitea4s' `redirectPolicy` decide which
    *    redirects are followed; an OkHttp that follows a 3xx on its own would
    *    forward `X-Gitea-OTP` to any `Location` before they see it.
    *
    * Ownership
    * does not change. `newBuilder` copies the dispatcher, the connection pool,
    * the interceptors and the TLS configuration by reference, so the derived
    * client is the caller's client in every respect that matters — including
    * that shutting theirs down shuts this one down too, and that gitea4s never
    * shuts down either.
    *
    * Package-private rather than private so the spec can assert on the derived
    * client's settings, the same reason [[ownedClient]] is; it is not part of
    * the published Scala API.
    */
  private[okhttp] def withRequestReadTimeout(client: OkHttpClient, config: GiteaConfig): OkHttpClient =
    val readTimeoutMillis = validatedReadTimeoutMillis(config)
    val readTimeoutMatches = client.readTimeoutMillis().toLong == readTimeoutMillis
    // Only when the caller left it at OkHttp's default of 0, which means "no
    // limit". A caller who chose their own call timeout keeps it.
    val needsCallTimeout = client.callTimeoutMillis() == 0
    val followsRedirects = client.followRedirects() || client.followSslRedirects()

    if readTimeoutMatches && !needsCallTimeout && !followsRedirects then client
    else
      val builder = withGiteaSettings(client.newBuilder(), readTimeoutMillis)
      (if needsCallTimeout then builder.callTimeout(callTimeoutMillis, TimeUnit.MILLISECONDS) else builder).build()

  /** The read timeout in milliseconds, and no redirects followed by OkHttp itself.
    *
    * Every client gitea4s sends through needs both; see [[ownedClient]] and
    * [[withRequestReadTimeout]] for why.
    */
  private def withGiteaSettings(builder: OkHttpClient.Builder, readTimeoutMillis: Long): OkHttpClient.Builder =
    builder
      .readTimeout(readTimeoutMillis, TimeUnit.MILLISECONDS)
      .followRedirects(false)
      .followSslRedirects(false)

  /** Ensures `config.timeout` is a positive whole-millisecond value OkHttp will not treat as infinite (`0`). */
  private def validatedReadTimeoutMillis(config: GiteaConfig): Long =
    TimeoutBounds.validTimeoutMillis(config) match
      case Right(millis) => millis
      case Left(msg)     => throw new IllegalStateException(msg)

  /** A ceiling on one whole OkHttp call, which OkHttp does not set by default.
    *
    * See `GiteaConfig.attemptTimeoutCeiling` for why the ceiling exists and why
    * it is used instead of `GiteaConfig.timeout`. It matters more here than
    * elsewhere: this backend cannot cancel an orphaned call (see the note on
    * the object above), and OkHttp's dispatcher queues requests per host
    * without bound, so a handful of stuck calls stalls every request behind them.
    */
  private val callTimeoutMillis: Long =
    GiteaConfig.attemptTimeoutCeiling.toMillis

  /** Acquires the layer's own client and shuts it down when the scope closes.
    *
    * Package-private rather than private so the spec can run the whole acquire
    * and release cycle against a real connection; it is not part of the
    * published Scala API.
    */
  private[okhttp] def scopedOwnedClient(config: GiteaConfig): ZIO[Scope, Throwable, OkHttpClient] =
    ZIO.acquireRelease(ZIO.attemptBlocking(ownedClient(config)))(client => ZIO.attemptBlocking(shutdown(client)).orDie)

  /** OkHttp's documented shutdown, for a client nobody outside this layer holds:
    * cancel in-flight/queued calls, shut the dispatcher's executor down, and
    * evict the connection pool.
    *
    * sttp's `OkHttpBackend.close` only shuts the dispatcher's executor service
    * down. Cancelling calls first prevents orphaned in-flight calls from
    * keeping sockets open until `attemptTimeoutCeiling`, and evicting the pool
    * closes idle keep-alive sockets immediately instead of waiting five minutes.
    */
  private def shutdown(client: OkHttpClient): Unit =
    client.dispatcher().cancelAll()
    client.dispatcher().executorService().shutdown()
    client.connectionPool().evictAll()

  private def scopedBackend(delegate: Backend[Future]): ZIO[Scope, Nothing, Backend[Task]] =
    // The backend never owns the OkHttpClient, so close is a no-op today; an
    // unexpected failure is surfaced as a defect, as in `scopedOwnedClient`.
    ZIO.acquireRelease(ZIO.succeed(FutureToZioBackend(delegate)))(_.close().orDie)

  private final class FutureToZioBackend(delegate: Backend[Future]) extends Backend[Task]:
    private val taskMonad = new RIOMonadAsyncError[Any]()

    override def send[T](request: GenericRequest[T, Effect[Task]]): Task[Response[T]] =
      // `Effect[F]` reaches a request only through a stream or websocket response
      // description, and this backend can express neither: the delegate is a
      // plain `Backend[Future]` with no stream or websocket capability. So the
      // request never mentions `Task` at runtime and the cast is a no-op — the
      // same one sttp's `MapEffect` performs on its `case _ => r` fall-through,
      // which is the only branch this backend could ever take.
      ZIO.fromFuture(_ => delegate.send(request.asInstanceOf[GenericRequest[T, Effect[Future]]]))

    override def close(): Task[Unit] =
      ZIO.fromFuture(_ => delegate.close()).unit

    override def monad: MonadError[Task] =
      taskMonad
