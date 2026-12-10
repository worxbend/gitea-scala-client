package io.worxbend.gitea4s

import com.typesafe.config.{Config, ConfigException, ConfigValueType}
import io.worxbend.gitea4s.GiteaConfig.Typesafe
import io.worxbend.gitea4s.GiteaConfigParsing.*
import io.worxbend.gitea4s.model.Auth
import sttp.model.Uri

import scala.concurrent.duration.*
import scala.jdk.CollectionConverters.*
import scala.jdk.DurationConverters.*

/** Reads a [[GiteaConfig]] from a HOCON section keyed as in [[GiteaConfig.Typesafe]]. */
private[gitea4s] object GiteaConfigTypesafeReader:

  /** A setting inside the section at `root`.
    *
    * `local` addresses the value within the section; `qualified` names it in
    * errors the way the user wrote it.
    */
  private final case class SettingKey(root: String, local: String):
    def qualified: String = s"$root.$local"

  def read(config: Config, path: String): Either[GiteaConfigError, GiteaConfig] =
    def key(local: String): SettingKey = SettingKey(path, local)

    for
      section <- typesafeSection(config, path)
      baseUrl <- requiredBaseUrl(section, key(Typesafe.url))
      auth <- authFromConfig(section, path)
      pageSize <- positiveInt(section, key(Typesafe.pageSize), GiteaConfig.defaultPageSize)
      timeout <- finiteDuration(section, key(Typesafe.timeout), GiteaConfig.defaultTimeout)
      maxRetries <- nonNegativeInt(section, key(Typesafe.maxRetries), GiteaConfig.defaultMaxRetries)
      userAgent <- optionalHeader(section, key(Typesafe.userAgent))
      otp <- optionalHeader(section, key(Typesafe.otp))
    yield ParsedSettings(baseUrl, auth, timeout, pageSize, maxRetries, userAgent, otp).toConfig

  // A HOCON syntax error quotes the offending source text back, and that text
  // is frequently adjacent to the token: a missing `=` after `token` yields
  // "Key 'token ghp_SUPERSECRET' may not be followed by token". Report the
  // position instead, which is what a person needs to fix the file. Only parse
  // failures are narrowed: the type errors raised elsewhere in this object name
  // a path and a type and never quote a value.
  def parseFailureMessage(error: Throwable): String =
    error match
      case parse: ConfigException.Parse =>
        val origin = parse.origin
        val line = if origin.lineNumber >= 0 then s":${origin.lineNumber}" else ""
        s"could not parse HOCON at ${origin.description}$line"
      case other => safeMessage(other)

  private def typesafeSection(config: Config, path: String): Either[GiteaConfigError, Config] =
    try
      if config.hasPath(path) then
        val section = config.getConfig(path)
        misspelledKey(section, path).toLeft(section)
      else Left(GiteaConfigError.MissingRequiredConfig(path))
    catch case error: ConfigException => Left(GiteaConfigError.InvalidConfig(path, safeMessage(error)))

  /** The nine settings this reader understands. */
  private val knownKeys: List[String] =
    List(
      Typesafe.url,
      Typesafe.token,
      Typesafe.username,
      Typesafe.password,
      Typesafe.pageSize,
      Typesafe.timeout,
      Typesafe.userAgent,
      Typesafe.otp,
      Typesafe.maxRetries
    )

  /** Catches a setting spelled the way the environment spells it.
    *
    * Typesafe Config does no normalisation, so `maxRetries` in a `gitea4s { }`
    * block is a different key from `max-retries` and would be read by nobody:
    * the config loads cleanly and the setting does nothing. The environment
    * names invite that mistake: someone who knows `GITEA_MAX_RETRIES` writes
    * `maxRetries` or `max_retries` far more readily than `max-retries`.
    *
    * Only *near misses* are rejected: a key that collapses onto a known setting
    * once case and separators are ignored, but is not spelled like it.
    * Genuinely unrelated keys are left alone, because applications legitimately
    * keep their own settings beside these, and failing on those would turn a
    * silent typo into a broken startup for configurations that work today.
    */
  private def misspelledKey(section: Config, path: String): Option[GiteaConfigError] =
    def normalise(key: String): String = key.toLowerCase.filter(_.isLetterOrDigit)

    val knownByNormalised = knownKeys.map(key => normalise(key) -> key).toMap

    section
      .root()
      .keySet()
      .asScala
      .toList
      .sorted
      .flatMap(key => knownByNormalised.get(normalise(key)).filterNot(_ == key).map(key -> _))
      .headOption
      .map { (written, known) =>
        GiteaConfigError.InvalidConfig(
          SettingKey(path, written).qualified,
          s"is not a known setting; did you mean '$known'?"
        )
      }

  private def requiredBaseUrl(config: Config, key: SettingKey): Either[GiteaConfigError, Uri] =
    optionalString(config, key).flatMap {
      case None => Left(GiteaConfigError.MissingRequiredConfig(key.qualified))
      case Some(raw) =>
        parseBaseUrl(raw, GiteaConfigError.InvalidConfig(key.qualified, "must be an absolute HTTP(S) URL"))
    }

  private def authFromConfig(config: Config, rootPath: String): Either[GiteaConfigError, Auth] =
    val tokenKey = SettingKey(rootPath, Typesafe.token)
    val usernameKey = SettingKey(rootPath, Typesafe.username)
    val passwordKey = SettingKey(rootPath, Typesafe.password)
    val labels = CredentialLabels(tokenKey.qualified, usernameKey.qualified, passwordKey.qualified)

    for
      token <- optionalHeader(config, tokenKey)
      username <- optionalHeader(config, usernameKey)
      password <- optionalHeader(config, passwordKey)
      auth <- credentials(token, username, password, labels)
    yield auth

  private def positiveInt(config: Config, key: SettingKey, defaultValue: Int): Either[GiteaConfigError, Int] =
    int(config, key, defaultValue, _ > 0, "must be a positive integer")

  private def nonNegativeInt(config: Config, key: SettingKey, defaultValue: Int): Either[GiteaConfigError, Int] =
    int(config, key, defaultValue, _ >= 0, "must be zero or a positive integer")

  private def int(
      config: Config,
      key: SettingKey,
      defaultValue: Int,
      valid: Int => Boolean,
      requirement: String
  ): Either[GiteaConfigError, Int] =
    optionalInt(config, key).flatMap {
      case None => Right(defaultValue)
      case Some(value) if valid(value) => Right(value)
      case Some(_) => Left(GiteaConfigError.InvalidConfig(key.qualified, requirement))
    }

  private def finiteDuration(
      config: Config,
      key: SettingKey,
      defaultValue: FiniteDuration
  ): Either[GiteaConfigError, FiniteDuration] =
    val invalid = GiteaConfigError.InvalidConfig(key.qualified, durationRequirement)
    if !config.hasPath(key.local) then Right(defaultValue)
    else if isUnitlessDuration(config, key.local) then Left(invalid)
    else
      try positiveFinite(config.getDuration(key.local).toScala, invalid)
      catch case _: ConfigException => Left(invalid)

  /** Whether a HOCON duration was written without a unit.
    *
    * Typesafe Config reads a bare number in duration position as
    * *milliseconds*, so `timeout = 30` would silently give every request a
    * 30-millisecond budget, while the identical `GITEA_TIMEOUT=30` is rejected
    * by the environment reader. Rejecting it keeps both sources consistent and
    * points the user at the config file instead of a stream of timeouts.
    *
    * A quoted `"30"` is read the same way, so strings are checked too: a
    * duration string always ends in a unit letter.
    *
    * Only the unitless case is rejected here. `getDuration` still handles
    * everything else, because HOCON accepts spellings Scala's own `Duration`
    * parser does not (`30 m`, `1 day`), and reading them with a shared grammar
    * would break configuration files that already work.
    */
  private def isUnitlessDuration(config: Config, localPath: String): Boolean =
    config.getValue(localPath).valueType match
      case ConfigValueType.NUMBER => true
      case ConfigValueType.STRING => !config.getString(localPath).trim.lastOption.exists(_.isLetter)
      case _ => false

  /** Reads a HOCON string that will be sent as a header value. */
  private def optionalHeader(config: Config, key: SettingKey): Either[GiteaConfigError, Option[String]] =
    optionalString(config, key)
      .flatMap(value => headerSafe(value, GiteaConfigError.InvalidConfig(key.qualified, _)))

  private def optionalString(config: Config, key: SettingKey): Either[GiteaConfigError, Option[String]] =
    if !config.hasPath(key.local) then Right(None)
    else
      try Right(Option(config.getString(key.local)).map(_.trim).filter(_.nonEmpty))
      catch case error: ConfigException => Left(GiteaConfigError.InvalidConfig(key.qualified, safeMessage(error)))

  private def optionalInt(config: Config, key: SettingKey): Either[GiteaConfigError, Option[Int]] =
    if !config.hasPath(key.local) then Right(None)
    else
      try Right(Some(config.getInt(key.local)))
      catch case _: ConfigException => Left(GiteaConfigError.InvalidConfig(key.qualified, "must be an integer"))
