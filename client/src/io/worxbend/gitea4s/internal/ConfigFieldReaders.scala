package io.worxbend.gitea4s.internal

import io.worxbend.gitea4s.{GiteaConfigError, GiteaConfigParsing}
import io.worxbend.gitea4s.GiteaConfigParsing.*
import io.worxbend.gitea4s.model.Auth

/** Shared header-safe field readers and credential extraction pipeline for config readers. */
private[gitea4s] final class ConfigFieldReaders[K](
    read: K => Either[GiteaConfigError, Option[String]],
    label: K => String,
    invalid: (K, String) => GiteaConfigError
):
  /** Reads an optional field whose value becomes header content. */
  def optionalHeader(key: K): Either[GiteaConfigError, Option[String]] =
    read(key).flatMap(headerSafe(_, invalid(key, _)))

  /** Reads an optional HTTP Basic username field. */
  def optionalBasicUsername(key: K): Either[GiteaConfigError, Option[String]] =
    read(key).flatMap(basicUsernameSafe(_, invalid(key, _)))

  /** Reads an optional field whose value is sent verbatim as a header. */
  def optionalRawHeader(key: K): Either[GiteaConfigError, Option[String]] =
    read(key).flatMap(rawHeaderSafe(_, invalid(key, _)))

  /** Extracts authentication credentials from token, username, and password fields. */
  def credentials(tokenKey: K, usernameKey: K, passwordKey: K): Either[GiteaConfigError, Auth] =
    val labels = CredentialLabels(label(tokenKey), label(usernameKey), label(passwordKey))
    for
      token <- optionalRawHeader(tokenKey)
      username <- optionalBasicUsername(usernameKey)
      password <- optionalHeader(passwordKey)
      auth <- GiteaConfigParsing.credentials(token, username, password, labels)
    yield auth
