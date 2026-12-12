package io.worxbend.gitea4s

import com.typesafe.config.{Config, ConfigFactory}
import io.worxbend.gitea4s.model.Auth
import io.worxbend.gitea4s.observability.GiteaObserver
import sttp.model.{HeaderNames, Uri}
import zio.{ZIO, ZLayer}

import java.nio.charset.StandardCharsets
import java.util.Base64
import scala.concurrent.duration.*
import scala.util.Try

/** Everything a [[GiteaClient]] needs to reach one Gitea instance.
  *
  * The constructor and the `with*` methods accept any value. The environment
  * and HOCON readers check every setting; call [[validated]] to apply the same
  * checks to a config built in code.
  *
  * @param baseUrl
  *   the instance root, an absolute `http` or `https` URL such as `https://gitea.example`
  * @param auth
  *   how each request authenticates
  * @param timeout
  *   the per-request read timeout. On the JDK backend it is `HttpRequest.timeout`, which bounds the wait for response
  *   headers only; on OkHttp it is the read timeout, which bounds each gap between reads. Either way
  *   [[GiteaConfig.attemptTimeoutCeiling]] backstops one attempt end to end, body included
  * @param pageSize
  *   items requested per page by paginated calls; must be positive
  * @param userAgent
  *   the `User-Agent` header value, or `None` to leave it out of the headers gitea4s sets
  * @param otp
  *   a time-based one-time password sent as `X-Gitea-OTP`, or `None`
  * @param maxRetries
  *   how many times a failed idempotent (GET or HEAD) request is retried; zero disables retries
  * @param observer
  *   receives every completed request; [[io.worxbend.gitea4s.observability.GiteaObserver.noop]] by default
  */
final case class GiteaConfig(
    baseUrl: Uri,
    auth: Auth,
    timeout: FiniteDuration,
    pageSize: Int,
    userAgent: Option[String],
    otp: Option[String],
    maxRetries: Int,
    observer: GiteaObserver = GiteaObserver.noop
):
  /** Returns a copy with the base URL replaced. */
  def withBaseUrl(value: Uri): GiteaConfig = copy(baseUrl = value)

  /** Returns a copy authenticating differently. */
  def withAuth(value: Auth): GiteaConfig = copy(auth = value)

  /** Returns a copy with a different per-request read timeout; see the `timeout` parameter for what it bounds. */
  def withTimeout(value: FiniteDuration): GiteaConfig = copy(timeout = value)

  /** Returns a copy requesting a different number of items per page. */
  def withPageSize(value: Int): GiteaConfig = copy(pageSize = value)

  /** Returns a copy sending a different `User-Agent`. */
  def withUserAgent(value: Option[String]): GiteaConfig = copy(userAgent = value)

  /** Returns a copy sending the given one-time password as `X-Gitea-OTP`. */
  def withOtp(value: Option[String]): GiteaConfig = copy(otp = value)

  /** Returns a copy retrying failed idempotent requests a different number of times. */
  def withMaxRetries(value: Int): GiteaConfig = copy(maxRetries = value)

  /** Returns a copy reporting completed requests to the given observer. */
  def withObserver(value: GiteaObserver): GiteaConfig = copy(observer = value)

  /** This config, if it passes the checks the environment and HOCON readers apply.
    *
    * The base URL must be an absolute `http` or `https` URL with a host; the
    * timeout must lie between 1ms and `Int.MaxValue` milliseconds; `pageSize`
    * must be positive and `maxRetries` zero or more; credentials, `userAgent`
    * and `otp` must not contain control characters; tokens, `userAgent`, and
    * `otp` must contain only printable US-ASCII characters; and an HTTP Basic username
    * must not contain `:`. The first breach is reported as
    * [[GiteaConfigError.InvalidConfig]] naming the field, never its value. The
    * config is returned unchanged; unlike the readers, userinfo in the base URL
    * is not stripped.
    */
  def validated: Either[GiteaConfigError, GiteaConfig] = GiteaConfigParsing.validate(this)

  /** The request headers for a given `Accept` value, derived once per config.
    *
    * Every input except `accept` is fixed for the lifetime of a config, so
    * there is no reason to rebuild these per request. For
    * [[io.worxbend.gitea4s.model.Auth.Basic]] that matters beyond the object
    * count: deriving the header on each call would leave a fresh cleartext
    * `username:password` string and its backing byte array on the heap every
    * time, multiplying the copies a heap dump or a swap file could recover.
    *
    * `Accept` is a closed type, so this match is total and a new content type
    * cannot silently skip the memoisation.
    */
  private[gitea4s] def headersAccepting(accept: Accept): Map[String, String] =
    accept match
      case Accept.Json => jsonHeaders
      case Accept.OctetStream => octetStreamHeaders
      case Accept.TextPlain => textPlainHeaders
      case Accept.Html => htmlHeaders

  private[gitea4s] lazy val jsonHeaders: Map[String, String] = buildHeaders(Accept.Json.headerValue)
  private[gitea4s] lazy val octetStreamHeaders: Map[String, String] = buildHeaders(Accept.OctetStream.headerValue)
  private[gitea4s] lazy val textPlainHeaders: Map[String, String] = buildHeaders(Accept.TextPlain.headerValue)
  private[gitea4s] lazy val htmlHeaders: Map[String, String] = buildHeaders(Accept.Html.headerValue)

  private lazy val sharedHeaders: Map[String, String] =
    List(
      GiteaConfig.authorizationHeader(auth),
      userAgent.map(HeaderNames.UserAgent -> _),
      otp.map(CredentialHeaders.Otp -> _)
    ).flatten.toMap

  private def buildHeaders(accept: String): Map[String, String] =
    sharedHeaders + (HeaderNames.Accept -> accept)

  /** Redacts the one-time password, and any userinfo, query values, and fragment in the base URL.
    *
    * `auth` redacts itself. `otp` is a bare `Option[String]` on this case
    * class, so without an override the compiler-generated `toString` prints
    * it — and `s"starting with $config"` is the most natural diagnostic line
    * anyone writes. The readers strip userinfo, but a programmatic `baseUrl`
    * may still carry `user:password@`, `?access_token=`, or `#access_token=`.
    */
  override def toString: String =
    val redactedOtp = otp.map(_ => "***")
    val safeBaseUrl = GiteaConfigParsing.redactedForDisplay(baseUrl)
    s"GiteaConfig($safeBaseUrl, $auth, $timeout, $pageSize, $userAgent, $redactedOtp, $maxRetries, $observer)"

object GiteaConfig:
  object Env:
    val url: String = "GITEA_URL"
    val token: String = "GITEA_TOKEN"
    val username: String = "GITEA_USERNAME"
    val password: String = "GITEA_PASSWORD"
    val pageSize: String = "GITEA_PAGE_SIZE"
    val timeout: String = "GITEA_TIMEOUT"
    val maxRetries: String = "GITEA_MAX_RETRIES"
    val userAgent: String = "GITEA_USER_AGENT"

    /** The `X-Gitea-OTP` header value.
      *
      * Mirrors the HOCON `otp` setting.
      * Be aware of what it can and cannot do: `X-Gitea-OTP` carries a
      * *time-based* one-time password, so a value fixed in the environment is
      * stale within about thirty seconds. It suits a short-lived command, not a
      * long-running process.
      */
    val otp: String = "GITEA_OTP"

  object Typesafe:
    val root: String = "gitea4s"
    val url: String = "url"
    val token: String = "token"
    val username: String = "username"
    val password: String = "password"
    val pageSize: String = "page-size"
    val timeout: String = "timeout"
    val userAgent: String = "user-agent"
    val otp: String = "otp"
    val maxRetries: String = "max-retries"

    /** Every setting key inside the [[root]] section. */
    private[gitea4s] val settingKeys: List[String] =
      List(url, token, username, password, pageSize, timeout, userAgent, otp, maxRetries)

  val defaultTimeout: FiniteDuration = 30.seconds
  val defaultPageSize: Int = 50

  /** How many times an idempotent request is retried by default.
    *
    * Only GET and HEAD requests are ever retried, so gitea4s' own retries
    * cannot duplicate a write. Delays are jittered, capped, and honour
    * `Retry-After` when the server sends one.
    *
    * The transport can still resend: OkHttp's `retryOnConnectionFailure`,
    * on by default, may repeat any request, including a write, after a stale
    * pooled connection fails. See `OkHttpGiteaBackend` for how to turn it off.
    */
  val defaultMaxRetries: Int = 3

  /** The `User-Agent` header value a default config sends. */
  val defaultUserAgent: String = "gitea4s"

  /** Ceiling on one request attempt, end to end, including the response body.
    *
    * [[GiteaConfig.timeout]] bounds the wait for response headers on the JDK
    * backend and each gap between reads on OkHttp, so a server that answers at
    * once and then dribbles the body would otherwise hang the call. This is a
    * backstop against a stalled connection, not a latency target, and it is
    * large enough for a slow archive download.
    * It bounds one attempt, not the call: wrap the call in ZIO's `.timeout`
    * for a single deadline across retries. Backends that set a whole-call
    * timeout of their own align it with this value.
    */
  val attemptTimeoutCeiling: java.time.Duration = java.time.Duration.ofMinutes(5)

  /** A config with the default timeout, page size, retries and `User-Agent`, and no OTP. Performs no validation. */
  def default(baseUrl: Uri, auth: Auth = Auth.Anonymous): GiteaConfig =
    GiteaConfig(
      baseUrl = baseUrl,
      auth = auth,
      timeout = defaultTimeout,
      pageSize = defaultPageSize,
      userAgent = Some(defaultUserAgent),
      otp = None,
      maxRetries = defaultMaxRetries
    )

  private[gitea4s] def authorizationHeader(auth: Auth): Option[(String, String)] =
    auth match
      case Auth.Token(value) => Some(CredentialHeaders.Authorization -> s"token $value")
      case Auth.OAuth2(token) => Some(CredentialHeaders.Authorization -> s"Bearer $token")
      case Auth.Basic(username, password) =>
        val raw = s"$username:$password".getBytes(StandardCharsets.UTF_8)
        Some(CredentialHeaders.Authorization -> s"Basic ${Base64.getEncoder.encodeToString(raw)}")
      case Auth.Anonymous => None

  /** A [[default]] config authenticating with a personal access token. Performs no validation. */
  def withToken(baseUrl: Uri, token: String): GiteaConfig =
    default(baseUrl, Auth.Token(token))

  /** A [[default]] config authenticating with an OAuth2 bearer token. Performs no validation. */
  def withOAuth2(baseUrl: Uri, token: String): GiteaConfig =
    default(baseUrl, Auth.OAuth2(token))

  /** A [[default]] config authenticating with HTTP Basic credentials. Performs no validation. */
  def withBasic(baseUrl: Uri, username: String, password: String): GiteaConfig =
    default(baseUrl, Auth.Basic(username, password))

  /** A [[default]] config sending no credentials. Performs no validation. */
  def anonymous(baseUrl: Uri): GiteaConfig =
    default(baseUrl, Auth.Anonymous)

  /** Reads a config from variables named in [[Env]]; a blank value counts as absent.
    *
    * Fails with [[GiteaConfigError.MissingRequiredEnv]] when `GITEA_URL` is
    * absent, [[GiteaConfigError.InvalidEnv]] for a value that fails its check,
    * and [[GiteaConfigError.InvalidCredentialEnv]] when only one of username and
    * password is set without a token. A token wins over username and password.
    */
  def fromEnv(env: Map[String, String]): Either[GiteaConfigError, GiteaConfig] =
    GiteaConfigEnvReader.read(env)

  /** Reads a config from the HOCON section at `path`, keyed as in [[Typesafe]]; a blank value counts as absent.
    *
    * Fails with [[GiteaConfigError.MissingRequiredConfig]] when the section or
    * its `url` is absent, [[GiteaConfigError.InvalidConfig]] for a value that
    * fails its check or a near-miss key such as `maxRetries`, and
    * [[GiteaConfigError.InvalidCredentialEnv]] for an incomplete username and
    * password pair.
    */
  def fromTypesafeConfig(config: Config, path: String = Typesafe.root): Either[GiteaConfigError, GiteaConfig] =
    GiteaConfigTypesafeReader.read(config, path)

  /** Parses and resolves `hocon`, then reads it as [[fromTypesafeConfig]] does.
    *
    * A parse or resolve failure is [[GiteaConfigError.ConfigUnavailable]]; its
    * message gives the position, never the offending text.
    *
    * Resolving lets a substitution such as `${?VAR}` fall back to the process
    * environment at call time, so the result is not a pure function of `hocon`.
    */
  def fromTypesafeString(hocon: String, path: String = Typesafe.root): Either[GiteaConfigError, GiteaConfig] =
    Try(ConfigFactory.parseString(hocon).resolve()).toEither
      .left
      .map(error => GiteaConfigError.ConfigUnavailable(GiteaConfigTypesafeReader.parseFailureMessage(error)))
      .flatMap(fromTypesafeConfig(_, path))

  /** Reads the process environment through `zio.System`, then applies [[fromEnv]].
    *
    * Fails with [[GiteaConfigError.EnvironmentUnavailable]] when the
    * environment cannot be read, or with any error [[fromEnv]] returns.
    */
  def fromEnvironment: ZIO[Any, GiteaConfigError, GiteaConfig] =
    zio.System.envs
      .mapError(error => GiteaConfigError.EnvironmentUnavailable(GiteaConfigParsing.safeMessage(error)))
      .flatMap(env => ZIO.fromEither(fromEnv(env)))

  /** [[fromEnv]] as a layer. */
  def layerFromEnv(env: Map[String, String]): ZLayer[Any, GiteaConfigError, GiteaConfig] =
    ZLayer.fromZIO(ZIO.fromEither(fromEnv(env)))

  /** [[fromEnvironment]] as a layer. */
  val environmentLayer: ZLayer[Any, GiteaConfigError, GiteaConfig] =
    ZLayer.fromZIO(fromEnvironment)

  /** [[fromTypesafeConfig]] as a layer. */
  def layerFromTypesafeConfig(
      config: Config,
      path: String = Typesafe.root
  ): ZLayer[Any, GiteaConfigError, GiteaConfig] =
    ZLayer.fromZIO(ZIO.fromEither(fromTypesafeConfig(config, path)))

  /** [[fromTypesafeString]] as a layer.
    *
    * Like [[fromTypesafeString]], a substitution such as `${?VAR}` falls back to
    * the process environment when the layer is built.
    */
  def layerFromTypesafeString(
      hocon: String,
      path: String = Typesafe.root
  ): ZLayer[Any, GiteaConfigError, GiteaConfig] =
    ZLayer.fromZIO(ZIO.fromEither(fromTypesafeString(hocon, path)))

  /** Loads the application config with `ConfigFactory.load()`, then reads the [[Typesafe.root]] section.
    *
    * The load reads files and system properties, so it runs on ZIO's blocking
    * pool. A load or resolve failure is [[GiteaConfigError.ConfigUnavailable]];
    * otherwise it fails as [[fromTypesafeConfig]] does.
    */
  val typesafeLayer: ZLayer[Any, GiteaConfigError, GiteaConfig] =
    ZLayer.fromZIO(
      ZIO
        .attemptBlocking(ConfigFactory.load().resolve())
        .mapError(error => GiteaConfigError.ConfigUnavailable(GiteaConfigTypesafeReader.parseFailureMessage(error)))
        .flatMap(config => ZIO.fromEither(fromTypesafeConfig(config)))
    )
