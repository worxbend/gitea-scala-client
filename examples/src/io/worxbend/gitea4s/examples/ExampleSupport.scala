package io.worxbend.gitea4s.examples

import io.worxbend.gitea4s.backend.zio.ZioGiteaBackend
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.ApiReference
import io.worxbend.gitea4s.{GiteaClient, GiteaConfig, GiteaConfigError}
import zio.{Console, System, ZIO}

import java.io.IOException

import java.util.stream.IntStream

/** Owner and name of the repository an example reads, taken from the environment. */
private[examples] final case class RepositoryRef(owner: String, repo: String):
  def fullName: String = s"$owner/$repo"

private[examples] object ExampleSupport:
  /** Every way an example can fail: bad config, a Gitea call, or backend start-up. */
  type ExampleFailure = GiteaConfigError | GiteaError | Throwable

  /** Items an example lists from a paged endpoint. */
  val sampleSize: Int = 25

  private val ownerEnv: String = "GITEA_OWNER"
  private val repoEnv: String = "GITEA_REPO"

  private val referenceLine: String = s"gitea4s targets Gitea API ${ApiReference.gitea1273.version}"

  private val credentialsHint: String =
    "Set GITEA_URL with GITEA_TOKEN or GITEA_USERNAME/GITEA_PASSWORD to run the live example."

  /** Runs one example against a live server, or explains why it cannot.
    *
    * `use` returns output lines; `hints` explain extra environment variables
    * when credentials are absent. Failures are printed and propagated so the
    * process exits unsuccessfully.
    */
  def runExample(failureLabel: String, hints: String*)(
      use: GiteaClient => ZIO[Any, GiteaError, Seq[String]]
  ): ZIO[Any, ExampleFailure, Unit] =
    runWithEnvironment(failureLabel, hints*)((client, _) => use(client))

  /** Like `runExample`, but `use` also receives the environment read once at start-up through `zio.System`. */
  private def runWithEnvironment(failureLabel: String, hints: String*)(
      use: (GiteaClient, Map[String, String]) => ZIO[Any, GiteaError, Seq[String]]
  ): ZIO[Any, ExampleFailure, Unit] =
    System.envs.flatMap(environment => runWithConfig(failureLabel, hints, environment)(use))

  private def runWithConfig(failureLabel: String, hints: Seq[String], environment: Map[String, String])(
      use: (GiteaClient, Map[String, String]) => ZIO[Any, GiteaError, Seq[String]]
  ): ZIO[Any, ExampleFailure, Unit] =
    liveConfigFromEnv(environment) match
      case Right(None) =>
        printLines(referenceLine +: hints.prepended(credentialsHint))

      case Left(error) =>
        Console.printLine(referenceLine) *>
          Console.printLineError(s"Cannot read live Gitea config: ${error.message}") *>
          ZIO.fail(error)

      case Right(Some(config)) =>
        Console.printLine(referenceLine) *>
          ZIO
            .serviceWithZIO[GiteaClient](client => use(client, environment))
            .provideLayer(ZioGiteaBackend.configured(config))
            .foldZIO(
              error =>
                Console.printLineError(s"$failureLabel failed: ${describeFailure(error)}") *> ZIO.fail(error),
              printLines
            )

  /** Runs an example that reads the repository named by `GITEA_OWNER` and `GITEA_REPO`.
    *
    * `purpose` completes the hint "Set GITEA_OWNER and GITEA_REPO to ...", printed both when credentials are absent
    * and when the repository is not configured.
    */
  def runRepositoryExample(failureLabel: String, purpose: String)(
      use: (GiteaClient, RepositoryRef) => ZIO[Any, GiteaError, Seq[String]]
  ): ZIO[Any, ExampleFailure, Unit] =
    runConfiguredExample(failureLabel, s"Set $ownerEnv and $repoEnv to $purpose.", repositoryFromEnv)(use)

  /** Runs an example that needs the environment variable `envName`.
    *
    * `purpose` completes the hint "Set <envName> to ...", printed both when credentials are absent and when the
    * variable is not configured.
    */
  def runEnvExample(failureLabel: String, envName: String, purpose: String)(
      use: (GiteaClient, String) => ZIO[Any, GiteaError, Seq[String]]
  ): ZIO[Any, ExampleFailure, Unit] =
    runConfiguredExample(failureLabel, s"Set $envName to $purpose.", nonBlank(_, envName))(use)

  /** A counted heading followed by one bullet line per item. */
  def listing[A](title: String, items: Seq[A])(summary: A => String): Seq[String] =
    s"$title: ${items.size}" +: items.map(item => s"- ${summary(item)}")

  /** The repository named by `GITEA_OWNER` and `GITEA_REPO`, when both are set. */
  private def repositoryFromEnv(environment: Map[String, String]): Option[RepositoryRef] =
    for
      owner <- nonBlank(environment, ownerEnv)
      repo <- nonBlank(environment, repoEnv)
    yield RepositoryRef(owner, repo)

  private def liveConfigFromEnv(environment: Map[String, String]): Either[GiteaConfigError, Option[GiteaConfig]] =
    if nonBlank(environment, GiteaConfig.Env.url).isEmpty || !hasCredentials(environment) then Right(None)
    else GiteaConfig.fromEnv(environment).map(Some(_))

  def describeFailure(error: GiteaError | Throwable): String =
    error match
      case giteaError: GiteaError => s"${printable(giteaError.message)}${detail(giteaError)}"
      case throwable: Throwable => s"backend initialization failed: ${throwableMessage(throwable)}"

  /** Shared by the env-gated runners: prints `hint` when credentials or the `setting` are absent from the environment. */
  private def runConfiguredExample[A](failureLabel: String, hint: String, setting: Map[String, String] => Option[A])(
      use: (GiteaClient, A) => ZIO[Any, GiteaError, Seq[String]]
  ): ZIO[Any, ExampleFailure, Unit] =
    runWithEnvironment(failureLabel, hint) { (client, environment) =>
      setting(environment) match
        case None        => ZIO.succeed(Seq(hint))
        case Some(value) => use(client, value)
    }

  private def printLines(lines: Seq[String]): ZIO[Any, IOException, Unit] =
    ZIO.foreachDiscard(lines)(Console.printLine(_))

  /** Any one credential variable counts, looser than `GiteaConfigEnvReader`, the source of truth for the rule.
    *
    * The looser check lets a lone username or password reach `GiteaConfig.fromEnv`, which then reports the
    * incomplete pair instead of the example silently printing the credentials hint.
    */
  private def hasCredentials(env: Map[String, String]): Boolean =
    nonBlank(env, GiteaConfig.Env.token).nonEmpty ||
      nonBlank(env, GiteaConfig.Env.username).nonEmpty ||
      nonBlank(env, GiteaConfig.Env.password).nonEmpty

  private def nonBlank(env: Map[String, String], name: String): Option[String] =
    env.get(name).map(_.trim).filter(_.nonEmpty)

  /** Include a bounded body excerpt because server-error messages contain only the HTTP status. */
  private def detail(error: GiteaError): String =
    error match
      case GiteaError.ServerError(_, body) =>
        val text = body.trim
        if text.isEmpty then "" else s": ${printableExcerpt(text, bodyExcerptCodePoints)}"
      case _ => ""

  private val bodyExcerptCodePoints: Int = 200

  /** Falls back to the class name because `getMessage` may be null or empty. */
  private def throwableMessage(throwable: Throwable): String =
    Option(throwable.getMessage).filter(_.nonEmpty).getOrElse(throwable.getClass.getName)

  /** Server-supplied text with control characters and lone surrogates replaced, safe to print to a terminal. */
  private def printable(text: String): String =
    printableCodePoints(text.codePoints)

  /** Like `printable`, cut after `limit` code points so a surrogate pair is never split. */
  private def printableExcerpt(text: String, limit: Int): String =
    printableCodePoints(text.codePoints.limit(limit.toLong))

  private def printableCodePoints(codePoints: IntStream): String =
    val safe = codePoints.map(codePoint => if isUnprintable(codePoint) then '?'.toInt else codePoint).toArray
    String(safe, 0, safe.length)

  private def isUnprintable(codePoint: Int): Boolean =
    Character.isISOControl(codePoint) || Character.getType(codePoint) == Character.SURROGATE
