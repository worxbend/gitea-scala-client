package io.worxbend.gitea4s

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.internal.{ErrorTextTruncation, TimeoutBounds}
import io.worxbend.gitea4s.internal.http.UriSanitization
import io.worxbend.gitea4s.model.Auth
import sttp.model.Uri

import scala.concurrent.duration.*

/** Validation shared by the environment and HOCON readers of [[GiteaConfig]] and by [[GiteaConfig.validated]]. */
private[gitea4s] object GiteaConfigParsing:

  /** Every setting a reader produces, before defaults are applied.
    *
    * Both readers build their config here, so they share one set of defaults.
    */
  final case class ParsedSettings(
      baseUrl: Uri,
      auth: Auth,
      timeout: FiniteDuration,
      pageSize: Int,
      maxRetries: Int,
      userAgent: Option[String],
      otp: Option[String]
  ):
    def toConfig: GiteaConfig =
      val baseConfig = GiteaConfig.default(baseUrl, auth)
      baseConfig.copy(
        timeout = timeout,
        pageSize = pageSize,
        maxRetries = maxRetries,
        userAgent = userAgent.orElse(baseConfig.userAgent),
        otp = otp
      )

  /** A credential label for each setting, as the reader names it in errors. */
  final case class CredentialLabels(token: String, username: String, password: String)

  val durationRequirement: String = "must be a finite duration between 1ms and 24 days such as 30s"

  val baseUrlRequirement: String = "must be an absolute HTTP(S) URL"

  /** The lower bound an integer setting must meet, and how a reader explains a breach. */
  enum IntRequirement(val isValid: Int => Boolean, val message: String):
    case Positive extends IntRequirement(_ > 0, "must be a positive integer")
    case NonNegative extends IntRequirement(_ >= 0, "must be zero or a positive integer")

  def credentials(
      token: Option[String],
      username: Option[String],
      password: Option[String],
      labels: CredentialLabels
  ): Either[GiteaConfigError, Auth] =
    token match
      case Some(value) => Right(Auth.Token(value))
      case None =>
        (username, password) match
          case (Some(user), Some(secret)) => Right(Auth.Basic(user, secret))
          case (None, None) => Right(Auth.Anonymous)
          case _ =>
            Left(
              GiteaConfigError.InvalidCredentialEnv(
                s"${labels.username} and ${labels.password} must be set together when ${labels.token} is absent"
              )
            )

  /** Accepts a timeout both backends can apply, in whole milliseconds.
    *
    * The JDK client turns a sub-millisecond timeout into `PT0S` and throws on
    * every request; OkHttp reads 0 as "no timeout" and throws above
    * `Int.MaxValue` milliseconds (about 24.8 days).
    */
  def positiveFinite(duration: Duration, invalid: GiteaConfigError): Either[GiteaConfigError, FiniteDuration] =
    duration match
      case finite: FiniteDuration
          if finite.toMillis >= TimeoutBounds.minMillis && finite.toMillis <= TimeoutBounds.maxMillis =>
        Right(finite)
      case _ => Left(invalid)

  def parseBaseUrl(raw: String, invalid: GiteaConfigError): Either[GiteaConfigError, Uri] =
    Uri.parse(raw.trim)
      .left
      .map(_ => invalid)
      .filterOrElse(isHttpBaseUrl, invalid)
      .map(UriSanitization.stripBaseUrlCredentials)

  /** Whether `uri` is absolute, names a host, and uses the `http` or `https` scheme. */
  def isHttpBaseUrl(uri: Uri): Boolean =
    val validScheme = uri.scheme.exists(s => s.equalsIgnoreCase("http") || s.equalsIgnoreCase("https"))
    uri.isAbsolute && uri.host.exists(_.nonEmpty) && validScheme

  /** Rejects a value that cannot legally become an HTTP header.
    *
    * Trimming only strips the ends. A CR or LF in the *middle* of a token would
    * otherwise fail later as an untyped `IllegalArgumentException` from the JDK
    * that quotes the credential back, after the request had been retried. On a
    * backend that does not validate, an embedded newline is header injection
    * rather than a crash.
    *
    * Checking at parse time turns that into one typed error, raised where the
    * setting is named. It covers the values that become header content: the
    * credentials, the user agent, and the one-time password.
    *
    * Scope limit: `GiteaConfig.withToken`, `Auth.Token(...)` and the
    * `GiteaConfig` constructor are public and build a config without going
    * through here. The two parsing entry points always check; a config built in
    * code is checked only when the caller asks for [[GiteaConfig.validated]].
    */
  def headerSafe(
      value: Option[String],
      invalid: String => GiteaConfigError
  ): Either[GiteaConfigError, Option[String]] =
    value match
      case Some(raw) if raw.exists(_.isControl) =>
        // Names the setting, never the value: this runs on secrets.
        Left(invalid("must not contain control characters"))
      case other => Right(other)

  /** [[headerSafe]] for a value sent verbatim as a header, such as an access token, user agent, or one-time password.
    *
    * OkHttp 4.12.0 `Headers.checkValue` refuses any header character outside
    * printable US-ASCII (`0x20..0x7E`, plus `\t` which [[headerSafe]] already
    * rejects as a control character) and quotes the offending value—including
    * `X-Gitea-OTP`—in `IllegalArgumentException`. Since [[headerSafe]] already
    * rejects `0x00..0x1F` and `0x7F..0x9F`, rejecting characters above
    * `MaxHeaderAsciiChar` (`'\u007e'`) bounds values to printable US-ASCII.
    * Basic-auth credentials are excluded because they are Base64-encoded, so
    * any non-control character works there.
    */
  def rawHeaderSafe(
      value: Option[String],
      invalid: String => GiteaConfigError
  ): Either[GiteaConfigError, Option[String]] =
    headerSafe(value, invalid).flatMap {
      case Some(raw) if raw.exists(_ > MaxHeaderAsciiChar) =>
        // Names the setting, never the value, like headerSafe.
        Left(invalid("must contain only printable US-ASCII characters"))
      case other => Right(other)
    }

  /** [[headerSafe]] for an HTTP Basic username, which RFC 7617 §2 forbids from containing `:`. */
  def basicUsernameSafe(
      value: Option[String],
      invalid: String => GiteaConfigError
  ): Either[GiteaConfigError, Option[String]] =
    headerSafe(value, invalid).flatMap {
      case Some(raw) if raw.contains(':') =>
        Left(invalid("must not contain ':'"))
      case other => Right(other)
    }

  private val MaxHeaderAsciiChar: Char = '\u007e'

  private def nonBlankSafe(
      value: Option[String],
      invalid: String => GiteaConfigError
  ): Either[GiteaConfigError, Option[String]] =
    value match
      case Some(raw) if raw.trim.isEmpty => Left(invalid("must not be blank"))
      case other => Right(other)

  private def nonBlankRawHeaderSafe(
      value: Option[String],
      invalid: String => GiteaConfigError
  ): Either[GiteaConfigError, Option[String]] =
    nonBlankSafe(value, invalid).flatMap(rawHeaderSafe(_, invalid))

  /** Applies the readers' rules to a config built in code, reporting the first breach.
    *
    * Each failure is an [[GiteaConfigError.InvalidConfig]] whose `path` is the
    * `GiteaConfig` field name (`auth.token`, `auth.username` and
    * `auth.password` for credentials). The config is returned unchanged.
    */
  def validate(config: GiteaConfig): Either[GiteaConfigError, GiteaConfig] =
    def invalid(field: String)(reason: String): GiteaConfigError = GiteaConfigError.InvalidConfig(field, reason)

    for
      _ <- Either.cond(isHttpBaseUrl(config.baseUrl), (), invalid("baseUrl")(baseUrlRequirement))
      _ <- positiveFinite(config.timeout, invalid("timeout")(durationRequirement))
      _ <- meets(config.pageSize, IntRequirement.Positive, invalid("pageSize"))
      _ <- meets(config.maxRetries, IntRequirement.NonNegative, invalid("maxRetries"))
      _ <- headerSafeCredentials(config.auth, invalid)
      _ <- nonBlankRawHeaderSafe(config.userAgent, invalid("userAgent"))
      _ <- nonBlankRawHeaderSafe(config.otp, invalid("otp"))
    yield config

  private def meets(
      value: Int,
      requirement: IntRequirement,
      invalid: String => GiteaConfigError
  ): Either[GiteaConfigError, Int] =
    Either.cond(requirement.isValid(value), value, invalid(requirement.message))

  private def headerSafeCredentials(
      auth: Auth,
      invalid: String => String => GiteaConfigError
  ): Either[GiteaConfigError, Auth] =
    auth match
      case Auth.Token(value) => nonBlankRawHeaderSafe(Some(value), invalid("auth.token")).map(_ => auth)
      case Auth.OAuth2(token) => nonBlankRawHeaderSafe(Some(token), invalid("auth.token")).map(_ => auth)
      case Auth.Basic(username, password) =>
        for
          _ <- nonBlankSafe(Some(username), invalid("auth.username"))
          _ <- basicUsernameSafe(Some(username), invalid("auth.username"))
          _ <- headerSafe(Some(password), invalid("auth.password"))
        yield auth
      case Auth.Anonymous => Right(auth)

  def safeMessage(error: Throwable): String =
    ErrorTextTruncation.throwableMessage(error, GiteaError.maxBodyChars)

  def stripUserInfo(uri: Uri): Uri =
    UriSanitization.stripUserInfo(uri)

  /** `uri` for a `toString`: no userinfo, and every query value and fragment replaced by `***`.
    *
    * A base URL may carry a credential in its query or fragment, such as
    * `?access_token=...` or `#access_token=...`. Query keys stay, so the shape
    * of the URL is still visible. Display only: requests are built from the
    * real URI.
    */
  def redactedForDisplay(uri: Uri): Uri =
    val redactedQuery = uri.querySegments.map {
      case keyValue: Uri.QuerySegment.KeyValue => keyValue.copy(v = Redacted)
      case value: Uri.QuerySegment.Value => value.copy(v = Redacted)
      case plain: Uri.QuerySegment.Plain => plain.copy(v = Redacted)
    }
    UriSanitization.stripUserInfo(uri).copy(
      querySegments = redactedQuery,
      fragmentSegment = uri.fragmentSegment.map(_ => Uri.FragmentSegment(Redacted))
    )

  private val Redacted: String = "***"
