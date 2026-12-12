package io.worxbend.gitea4s

import io.worxbend.gitea4s.GiteaConfig.Env
import io.worxbend.gitea4s.GiteaConfigParsing.*
import io.worxbend.gitea4s.model.Auth
import sttp.model.Uri

import scala.concurrent.duration.*
import scala.util.Try

/** Reads a [[GiteaConfig]] from environment variables named in [[GiteaConfig.Env]]. */
private[gitea4s] object GiteaConfigEnvReader:

  def read(env: Map[String, String]): Either[GiteaConfigError, GiteaConfig] =
    for
      baseUrl <- requiredBaseUrl(env)
      auth <- authFromEnv(env)
      pageSize <- int(env, Env.pageSize, GiteaConfig.defaultPageSize, IntRequirement.Positive)
      timeout <- finiteDuration(env, Env.timeout, GiteaConfig.defaultTimeout)
      maxRetries <- int(env, Env.maxRetries, GiteaConfig.defaultMaxRetries, IntRequirement.NonNegative)
      userAgent <- optionalRawHeader(env, Env.userAgent)
      otp <- optionalRawHeader(env, Env.otp)
    yield ParsedSettings(
      baseUrl = baseUrl,
      auth = auth,
      timeout = timeout,
      pageSize = pageSize,
      maxRetries = maxRetries,
      userAgent = userAgent,
      otp = otp
    ).toConfig

  private def requiredBaseUrl(env: Map[String, String]): Either[GiteaConfigError, Uri] =
    nonBlank(env, Env.url) match
      case None => Left(GiteaConfigError.MissingRequiredEnv(Env.url))
      case Some(raw) =>
        parseBaseUrl(raw, GiteaConfigError.InvalidEnv(Env.url, baseUrlRequirement))

  private def authFromEnv(env: Map[String, String]): Either[GiteaConfigError, Auth] =
    for
      token <- optionalRawHeader(env, Env.token)
      username <- optionalBasicUsername(env, Env.username)
      password <- optionalHeader(env, Env.password)
      auth <- credentials(token, username, password, CredentialLabels(Env.token, Env.username, Env.password))
    yield auth

  /** Reads a variable whose value becomes header content. */
  private def optionalHeader(env: Map[String, String], name: String): Either[GiteaConfigError, Option[String]] =
    headerSafe(nonBlank(env, name), GiteaConfigError.InvalidEnv(name, _))

  /** Reads an HTTP Basic username variable. */
  private def optionalBasicUsername(env: Map[String, String], name: String): Either[GiteaConfigError, Option[String]] =
    basicUsernameSafe(nonBlank(env, name), GiteaConfigError.InvalidEnv(name, _))

  /** Reads a variable whose value is sent verbatim as a header. */
  private def optionalRawHeader(env: Map[String, String], name: String): Either[GiteaConfigError, Option[String]] =
    rawHeaderSafe(nonBlank(env, name), GiteaConfigError.InvalidEnv(name, _))

  private def int(
      env: Map[String, String],
      name: String,
      defaultValue: Int,
      requirement: IntRequirement
  ): Either[GiteaConfigError, Int] =
    nonBlank(env, name) match
      case None => Right(defaultValue)
      case Some(raw) =>
        raw.toIntOption.filter(requirement.isValid).toRight(GiteaConfigError.InvalidEnv(name, requirement.message))

  private def finiteDuration(
      env: Map[String, String],
      name: String,
      defaultValue: FiniteDuration
  ): Either[GiteaConfigError, FiniteDuration] =
    nonBlank(env, name) match
      case None => Right(defaultValue)
      case Some(raw) =>
        val invalid = GiteaConfigError.InvalidEnv(name, durationRequirement)
        Try(Duration(raw.trim)).toEither.left
          .map(_ => invalid)
          .flatMap(parsed => positiveFinite(parsed, invalid))

  // Trims the returned value, not only the emptiness test. A secret read from a
  // file carries a trailing newline: the JDK rejects such a header value with an
  // exception that quotes the credential, and basic auth base64-encodes the
  // newline into a valid header that the server answers with 401 forever.
  private def nonBlank(env: Map[String, String], name: String): Option[String] =
    env.get(name).map(_.trim).filter(_.nonEmpty)
