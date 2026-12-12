package io.worxbend.gitea4s

import com.typesafe.config.{Config, ConfigException, ConfigValueType}
import io.worxbend.gitea4s.GiteaConfig.Typesafe
import io.worxbend.gitea4s.GiteaConfigParsing.*
import io.worxbend.gitea4s.internal.TimeoutBounds
import io.worxbend.gitea4s.model.Auth
import sttp.model.Uri

import java.util.Locale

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
      auth <- authFromConfig(section, key(Typesafe.token), key(Typesafe.username), key(Typesafe.password))
      pageSize <- int(section, key(Typesafe.pageSize), GiteaConfig.defaultPageSize, IntRequirement.Positive)
      timeout <- finiteDuration(section, key(Typesafe.timeout), GiteaConfig.defaultTimeout)
      maxRetries <- int(section, key(Typesafe.maxRetries), GiteaConfig.defaultMaxRetries, IntRequirement.NonNegative)
      userAgent <- optionalRawHeader(section, key(Typesafe.userAgent))
      otp <- optionalRawHeader(section, key(Typesafe.otp))
    yield ParsedSettings(
      baseUrl = baseUrl,
      auth = auth,
      timeout = timeout,
      pageSize = pageSize,
      maxRetries = maxRetries,
      userAgent = userAgent,
      otp = otp
    ).toConfig

  // A HOCON syntax error quotes the offending source text back, and that text
  // is frequently adjacent to the token: a missing `=` after `token` yields
  // "Key 'token ghp_SUPERSECRET' may not be followed by token". Report the
  // position instead, which is what a person needs to fix the file. Missing
  // errors name a path without quoting a value, and an unresolved substitution
  // names only the substitution. `WrongType`, `NotResolved`, and any other
  // value-bearing `ConfigException` subtypes embed raw HOCON fragments
  // (such as `ConfigConcatenation` or `ConfigDelayedMerge` pieces), so they
  // are mapped to fixed non-quoting text.
  def parseFailureMessage(error: Throwable): String =
    error match
      case configError: ConfigException => safeConfigReason(configError)
      case other => safeMessage(other)

  private def safeConfigReason(error: ConfigException): String =
    error match
      case _: ConfigException.NotResolved => "must be resolved before reading"
      case _: ConfigException.UnresolvedSubstitution | _: ConfigException.Missing | _: ConfigException.IO =>
        safeMessage(error)
      case wrongType: ConfigException.WrongType => withOrigin(wrongType, "has the wrong type")
      case parse: ConfigException.Parse => withOrigin(parse, "could not parse HOCON")
      case _: ConfigException.BadValue => "has an invalid value"
      case other => withOrigin(other, "is invalid")

  private def withOrigin(error: ConfigException, summary: String): String =
    Option(error.origin)
      .map(origin => s"$summary at ${origin.description}")
      .getOrElse(summary)

  private def fallbackReason(defaultReason: String)(error: ConfigException): String =
    error match
      case _: ConfigException.NotResolved | _: ConfigException.UnresolvedSubstitution | _: ConfigException.IO =>
        safeConfigReason(error)
      case _ => defaultReason

  private def typesafeSection(config: Config, path: String): Either[GiteaConfigError, Config] =
    readSetting(path, safeConfigReason) {
      if config.hasPath(path) then
        val section = config.getConfig(path)
        misspelledKey(section, path).toLeft(section)
      else Left(GiteaConfigError.MissingRequiredConfig(path))
    }.flatten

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
  private def normaliseKey(key: String): String =
    key.toLowerCase(Locale.ROOT).filter(_.isLetterOrDigit)

  private val knownByNormalised: Map[String, String] =
    Typesafe.settingKeys.map(key => normaliseKey(key) -> key).toMap

  private def misspelledKey(section: Config, path: String): Option[GiteaConfigError] =
    section
      .root()
      .keySet()
      .asScala
      .toList
      .sorted
      .flatMap(key => knownByNormalised.get(normaliseKey(key)).filterNot(_ == key).map(key -> _))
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
        parseBaseUrl(raw, GiteaConfigError.InvalidConfig(key.qualified, baseUrlRequirement))
    }

  private def authFromConfig(
      config: Config,
      tokenKey: SettingKey,
      usernameKey: SettingKey,
      passwordKey: SettingKey
  ): Either[GiteaConfigError, Auth] =
    val labels = CredentialLabels(tokenKey.qualified, usernameKey.qualified, passwordKey.qualified)

    for
      token <- optionalRawHeader(config, tokenKey)
      username <- optionalBasicUsername(config, usernameKey)
      password <- optionalHeader(config, passwordKey)
      auth <- credentials(token, username, password, labels)
    yield auth

  private def int(
      config: Config,
      key: SettingKey,
      defaultValue: Int,
      requirement: IntRequirement
  ): Either[GiteaConfigError, Int] =
    optionalInt(config, key).flatMap {
      case None => Right(defaultValue)
      case Some(value) if requirement.isValid(value) => Right(value)
      case Some(_) => Left(GiteaConfigError.InvalidConfig(key.qualified, requirement.message))
    }

  private val MinDuration: java.time.Duration = java.time.Duration.ofMillis(TimeoutBounds.minMillis)
  private val MaxDuration: java.time.Duration = java.time.Duration.ofMillis(TimeoutBounds.maxMillis)

  private def finiteDuration(
      config: Config,
      key: SettingKey,
      defaultValue: FiniteDuration
  ): Either[GiteaConfigError, FiniteDuration] =
    val invalid = GiteaConfigError.InvalidConfig(key.qualified, durationRequirement)
    readSetting(key.qualified, fallbackReason(durationRequirement)) {
      if !config.hasPath(key.local) then None else Some(config.getValue(key.local))
    }.flatMap {
      case None => Right(defaultValue)
      case Some(value) if isBlankStringValue(value) => Right(defaultValue)
      case Some(value) if isUnitlessDurationValue(value) => Left(invalid)
      case Some(_) =>
        readSetting(key.qualified, fallbackReason(durationRequirement))(config.getDuration(key.local)).flatMap {
          parsed =>
            if parsed.compareTo(MinDuration) >= 0 && parsed.compareTo(MaxDuration) <= 0 then Right(parsed.toScala)
            else Left(invalid)
        }
    }

  private def isBlankStringValue(value: com.typesafe.config.ConfigValue): Boolean =
    value.valueType == ConfigValueType.STRING && value.unwrapped.asInstanceOf[String].trim.isEmpty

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
  private def isUnitlessDurationValue(value: com.typesafe.config.ConfigValue): Boolean =
    value.valueType match
      case ConfigValueType.NUMBER => true
      case ConfigValueType.STRING => !value.unwrapped.asInstanceOf[String].trim.lastOption.exists(_.isLetter)
      case _ => false

  /** Reads a HOCON string that will be sent as a header value. */
  private def optionalHeader(config: Config, key: SettingKey): Either[GiteaConfigError, Option[String]] =
    optionalString(config, key)
      .flatMap(value => headerSafe(value, GiteaConfigError.InvalidConfig(key.qualified, _)))

  /** Reads a HOCON string for an HTTP Basic username. */
  private def optionalBasicUsername(config: Config, key: SettingKey): Either[GiteaConfigError, Option[String]] =
    optionalString(config, key)
      .flatMap(value => basicUsernameSafe(value, GiteaConfigError.InvalidConfig(key.qualified, _)))

  /** Reads a HOCON string that will be sent verbatim as a header value. */
  private def optionalRawHeader(config: Config, key: SettingKey): Either[GiteaConfigError, Option[String]] =
    optionalString(config, key)
      .flatMap(value => rawHeaderSafe(value, GiteaConfigError.InvalidConfig(key.qualified, _)))

  private def optionalString(config: Config, key: SettingKey): Either[GiteaConfigError, Option[String]] =
    readSetting(key.qualified, safeConfigReason) {
      if !config.hasPath(key.local) then None
      else Option(config.getString(key.local)).map(_.trim).filter(_.nonEmpty)
    }

  private def optionalInt(config: Config, key: SettingKey): Either[GiteaConfigError, Option[Int]] =
    val intReason = "must be an integer"
    val invalid: GiteaConfigError = GiteaConfigError.InvalidConfig(key.qualified, intReason)
    readSetting(key.qualified, fallbackReason(intReason)) {
      if !config.hasPath(key.local) then None else Some(config.getValue(key.local))
    }.flatMap {
      case None => Right(None)
      case Some(value) =>
        value.valueType match
          case ConfigValueType.NUMBER =>
            value.unwrapped match
              case n: java.lang.Integer => Right(Some(n.intValue))
              case n: java.lang.Long if n.longValue >= Int.MinValue && n.longValue <= Int.MaxValue =>
                Right(Some(n.intValue))
              case _ => Left(invalid)
          case ConfigValueType.STRING =>
            val trimmed = value.unwrapped.asInstanceOf[String].trim
            if trimmed.isEmpty then Right(None)
            else trimmed.toIntOption.map(Some(_)).toRight(invalid)
          case _ => Left(invalid)
    }

  /** Runs one Typesafe Config read, reporting a [[ConfigException]] against `qualifiedKey`. */
  private def readSetting[A](qualifiedKey: String, reason: ConfigException => String)(
      read: => A
  ): Either[GiteaConfigError, A] =
    try Right(read)
    catch case error: ConfigException => Left(GiteaConfigError.InvalidConfig(qualifiedKey, reason(error)))
