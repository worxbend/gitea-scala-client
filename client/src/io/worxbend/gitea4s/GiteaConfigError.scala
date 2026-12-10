package io.worxbend.gitea4s

sealed trait GiteaConfigError extends Product with Serializable:
  def message: String
  override final def toString: String = message

object GiteaConfigError:
  final case class MissingRequiredEnv(name: String) extends GiteaConfigError:
    val message: String = s"$name is required"

  final case class InvalidEnv(name: String, reason: String) extends GiteaConfigError:
    val message: String = s"$name $reason"

  final case class InvalidCredentialEnv(reason: String) extends GiteaConfigError:
    val message: String = reason

  final case class EnvironmentUnavailable(reason: String) extends GiteaConfigError:
    val message: String = s"environment variables are unavailable: $reason"

  final case class MissingRequiredConfig(path: String) extends GiteaConfigError:
    val message: String = s"$path is required"

  final case class InvalidConfig(path: String, reason: String) extends GiteaConfigError:
    val message: String = s"$path $reason"

  final case class ConfigUnavailable(reason: String) extends GiteaConfigError:
    val message: String = s"typesafe config is unavailable: $reason"
