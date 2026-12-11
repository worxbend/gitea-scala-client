package io.worxbend.gitea4s

import com.typesafe.config.{Config, ConfigFactory}
import io.worxbend.gitea4s.model.Auth
import io.worxbend.gitea4s.observability.GiteaObserver
import sttp.model.Uri
import zio.{ZIO, ZLayer}

import java.nio.charset.StandardCharsets
import java.util.Base64
import scala.concurrent.duration.*
import scala.util.Try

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

  /** Returns a copy with a different per-request read timeout. */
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

  private def buildHeaders(accept: String): Map[String, String] =
    List(
      Some("Accept" -> accept),
      GiteaConfig.authorizationHeader(auth),
      userAgent.map("User-Agent" -> _),
      otp.map(CredentialHeaders.Otp -> _)
    ).flatten.toMap

  /** Redacts the one-time password and any userinfo in the base URL.
    *
    * `auth` redacts itself. `otp` is a bare `Option[String]` on this case
    * class, so without an override the compiler-generated `toString` prints
    * it — and `s"starting with $config"` is the most natural diagnostic line
    * anyone writes. The readers strip userinfo, but a programmatic `baseUrl`
    * may still carry `user:password@`.
    */
  override def toString: String =
    val redactedOtp = otp.map(_ => "***")
    val safeBaseUrl = GiteaConfigParsing.stripUserInfo(baseUrl)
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

  val defaultTimeout: FiniteDuration = 30.seconds
  val defaultPageSize: Int = 50

  /** How many times an idempotent request is retried by default.
    *
    * Only GET and HEAD requests are ever retried, so this cannot duplicate a
    * write. Delays are jittered, capped, and honour `Retry-After` when the
    * server sends one.
    */
  val defaultMaxRetries: Int = 3

  /** Ceiling on one request attempt, end to end, including the response body.
    *
    * [[GiteaConfig.timeout]] bounds the wait for response headers only, so a
    * server that answers at once and then dribbles the body would otherwise
    * hang the call. This is a backstop against a stalled connection, not a
    * latency target, and it is large enough for a slow archive download.
    * It bounds one attempt, not the call: wrap the call in ZIO's `.timeout`
    * for a single deadline across retries. Backends that set a whole-call
    * timeout of their own align it with this value.
    */
  val attemptTimeoutCeiling: java.time.Duration = java.time.Duration.ofMinutes(5)

  def default(baseUrl: Uri, auth: Auth = Auth.Anonymous): GiteaConfig =
    GiteaConfig(
      baseUrl = baseUrl,
      auth = auth,
      timeout = defaultTimeout,
      pageSize = defaultPageSize,
      userAgent = Some("gitea4s"),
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

  def withToken(baseUrl: Uri, token: String): GiteaConfig =
    default(baseUrl, Auth.Token(token))

  def withBasic(baseUrl: Uri, username: String, password: String): GiteaConfig =
    default(baseUrl, Auth.Basic(username, password))

  def anonymous(baseUrl: Uri): GiteaConfig =
    default(baseUrl, Auth.Anonymous)

  def fromEnv(env: Map[String, String]): Either[GiteaConfigError, GiteaConfig] =
    GiteaConfigEnvReader.read(env)

  def fromTypesafeConfig(config: Config, path: String = Typesafe.root): Either[GiteaConfigError, GiteaConfig] =
    GiteaConfigTypesafeReader.read(config, path)

  def fromTypesafeString(hocon: String, path: String = Typesafe.root): Either[GiteaConfigError, GiteaConfig] =
    Try(ConfigFactory.parseString(hocon).resolve()).toEither
      .left
      .map(error => GiteaConfigError.ConfigUnavailable(GiteaConfigTypesafeReader.parseFailureMessage(error)))
      .flatMap(fromTypesafeConfig(_, path))

  def fromEnvironment: ZIO[Any, GiteaConfigError, GiteaConfig] =
    zio.System.envs
      .mapError(error => GiteaConfigError.EnvironmentUnavailable(GiteaConfigParsing.safeMessage(error)))
      .flatMap(env => ZIO.fromEither(fromEnv(env)))

  def layerFromEnv(env: Map[String, String]): ZLayer[Any, GiteaConfigError, GiteaConfig] =
    ZLayer.fromZIO(ZIO.fromEither(fromEnv(env)))

  val environmentLayer: ZLayer[Any, GiteaConfigError, GiteaConfig] =
    ZLayer.fromZIO(fromEnvironment)

  def layerFromTypesafeConfig(
      config: Config,
      path: String = Typesafe.root
  ): ZLayer[Any, GiteaConfigError, GiteaConfig] =
    ZLayer.fromZIO(ZIO.fromEither(fromTypesafeConfig(config, path)))

  def layerFromTypesafeString(
      hocon: String,
      path: String = Typesafe.root
  ): ZLayer[Any, GiteaConfigError, GiteaConfig] =
    ZLayer.fromZIO(ZIO.fromEither(fromTypesafeString(hocon, path)))

  val typesafeLayer: ZLayer[Any, GiteaConfigError, GiteaConfig] =
    ZLayer.fromZIO(
      ZIO
        .attemptBlocking(ConfigFactory.load().resolve())
        .mapError(error => GiteaConfigError.ConfigUnavailable(GiteaConfigTypesafeReader.parseFailureMessage(error)))
        .flatMap(config => ZIO.fromEither(fromTypesafeConfig(config)))
    )
