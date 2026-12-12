package io.worxbend.gitea4s

/** Why a [[GiteaConfig]] could not be built from the environment or from HOCON.
  *
  * `message` is the human-readable text, also returned by `toString`. It names
  * the offending setting and never quotes a credential value.
  */
sealed trait GiteaConfigError extends Product with Serializable:
  def message: String
  override final def toString: String = message

object GiteaConfigError:

  /** A required environment variable, named by `name`, is absent or blank. Raised by the environment reader. */
  final case class MissingRequiredEnv(name: String) extends GiteaConfigError:
    val message: String = s"$name is required"

  /** The environment variable `name` holds a value that fails `reason`. Raised by the environment reader. */
  final case class InvalidEnv(name: String, reason: String) extends GiteaConfigError:
    val message: String = s"$name $reason"

  /** The credential settings do not form one authentication mode.
    *
    * Raised by both the environment and the HOCON reader, despite the name:
    * `reason` names the settings involved, as environment variable names or as
    * qualified HOCON paths depending on the source.
    */
  final case class InvalidCredentialEnv(reason: String) extends GiteaConfigError:
    val message: String = reason

  /** The process environment could not be read at all. Raised by [[GiteaConfig.fromEnvironment]]. */
  final case class EnvironmentUnavailable(reason: String) extends GiteaConfigError:
    val message: String = s"environment variables are unavailable: $reason"

  /** A required HOCON section or setting at `path` is absent. Raised by the HOCON reader. */
  final case class MissingRequiredConfig(path: String) extends GiteaConfigError:
    val message: String = s"$path is required"

  /** The setting or field at `path` holds a value that fails `reason`. Raised by the HOCON reader and `GiteaConfig.validated`. */
  final case class InvalidConfig(path: String, reason: String) extends GiteaConfigError:
    val message: String = s"$path $reason"

  /** The HOCON source could not be loaded or parsed. Raised by the HOCON string and default-load entry points. */
  final case class ConfigUnavailable(reason: String) extends GiteaConfigError:
    val message: String = s"typesafe config is unavailable: $reason"
