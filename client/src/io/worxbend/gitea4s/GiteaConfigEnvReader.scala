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
      pageSize <- positiveInt(env, Env.pageSize, GiteaConfig.defaultPageSize)
      timeout <- finiteDuration(env, Env.timeout, GiteaConfig.defaultTimeout)
      maxRetries <- nonNegativeInt(env, Env.maxRetries, GiteaConfig.defaultMaxRetries)
      userAgent <- header(env, Env.userAgent)
      otp <- header(env, Env.otp)
    yield ParsedSettings(baseUrl, auth, timeout, pageSize, maxRetries, userAgent, otp).toConfig

  private def requiredBaseUrl(env: Map[String, String]): Either[GiteaConfigError, Uri] =
    nonBlank(env, Env.url) match
      case None => Left(GiteaConfigError.MissingRequiredEnv(Env.url))
      case Some(raw) =>
        parseBaseUrl(raw, GiteaConfigError.InvalidEnv(Env.url, "must be an absolute HTTP(S) URL"))

  private def authFromEnv(env: Map[String, String]): Either[GiteaConfigError, Auth] =
    for
      token <- header(env, Env.token)
      username <- header(env, Env.username)
      password <- header(env, Env.password)
      auth <- credentials(token, username, password, CredentialLabels(Env.token, Env.username, Env.password))
    yield auth

  /** Reads a variable whose value becomes header content. */
  private def header(env: Map[String, String], name: String): Either[GiteaConfigError, Option[String]] =
    headerSafe(nonBlank(env, name), GiteaConfigError.InvalidEnv(name, _))

  private def positiveInt(env: Map[String, String], name: String, defaultValue: Int): Either[GiteaConfigError, Int] =
    int(env, name, defaultValue, _ > 0, "must be a positive integer")

  private def nonNegativeInt(
      env: Map[String, String],
      name: String,
      defaultValue: Int
  ): Either[GiteaConfigError, Int] =
    int(env, name, defaultValue, _ >= 0, "must be zero or a positive integer")

  private def int(
      env: Map[String, String],
      name: String,
      defaultValue: Int,
      valid: Int => Boolean,
      requirement: String
  ): Either[GiteaConfigError, Int] =
    nonBlank(env, name) match
      case None => Right(defaultValue)
      case Some(raw) =>
        raw.toIntOption.filter(valid).toRight(GiteaConfigError.InvalidEnv(name, requirement))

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
