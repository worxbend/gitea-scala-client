package io.worxbend.gitea4s.examples

import io.worxbend.gitea4s.backend.zio.ZioGiteaBackend
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.ApiReference
import io.worxbend.gitea4s.{GiteaClient, GiteaConfig, GiteaConfigError}
import zio.{Console, System, ZIO}

import java.io.IOException

/** Owner and name of the repository an example reads, taken from the environment. */
private[examples] final case class RepositoryRef(owner: String, repo: String):
  def fullName: String = s"$owner/$repo"

/** A Gitea response an example cannot use, such as one missing a field the example needs. */
private[examples] final case class UnusableResponse(message: String)

private[examples] object ExampleSupport:
  /** Every way an example can fail: bad config, a Gitea call, an unusable response, or backend start-up. */
  type ExampleFailure = GiteaConfigError | GiteaError | UnusableResponse | Throwable

  /** Every way the live part of an example can fail. */
  type LiveCallFailure = GiteaError | UnusableResponse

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
      use: GiteaClient => ZIO[Any, LiveCallFailure, Seq[String]]
  ): ZIO[Any, ExampleFailure, Unit] =
    runWithEnvironment(failureLabel, hints*)((client, _) => use(client))

  /** Like `runExample`, but `use` also receives the environment read once at start-up through `zio.System`. */
  private def runWithEnvironment(failureLabel: String, hints: String*)(
      use: (GiteaClient, Map[String, String]) => ZIO[Any, LiveCallFailure, Seq[String]]
  ): ZIO[Any, ExampleFailure, Unit] =
    System.envs.flatMap(environment => runWithConfig(failureLabel, hints, environment)(use))

  private def runWithConfig(failureLabel: String, hints: Seq[String], environment: Map[String, String])(
      use: (GiteaClient, Map[String, String]) => ZIO[Any, LiveCallFailure, Seq[String]]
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
                Console.printLineError(s"$failureLabel failed: ${ExampleFormat.describeFailure(error)}") *> ZIO.fail(error),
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

  /** Shared by the env-gated runners: prints `hint` when credentials or the `setting` are absent from the environment. */
  private def runConfiguredExample[A](failureLabel: String, hint: String, setting: Map[String, String] => Option[A])(
      use: (GiteaClient, A) => ZIO[Any, GiteaError, Seq[String]]
  ): ZIO[Any, ExampleFailure, Unit] =
    ZIO.systemWith(_.envs).flatMap { environment =>
      liveConfigFromEnv(environment) match
        case Right(None) =>
          printLines(Seq(referenceLine, credentialsHint, hint))
        case Left(error) =>
          Console.printLine(referenceLine) *>
            Console.printLineError(s"Cannot read live Gitea config: ${ExampleFormat.printable(error.message)}") *>
            ZIO.fail(error)
        case Right(Some(config)) =>
          setting(environment) match
            case None =>
              printLines(Seq(referenceLine, hint))
            case Some(value) =>
              Console.printLine(referenceLine) *>
                ZIO
                  .serviceWithZIO[GiteaClient](client => use(client, value))
                  .provideLayer(ZioGiteaBackend.configured(config))
                  .foldZIO(
                    error =>
                      Console.printLineError(s"$failureLabel failed: ${ExampleFormat.describeFailure(error)}") *>
                        ZIO.fail(error),
                    printLines
                  )
    }

  /** The output edge: every line may hold server-controlled text, so each is made terminal-safe here. */
  private def printLines(lines: Seq[String]): ZIO[Any, IOException, Unit] =
    ZIO.foreachDiscard(lines)(line => Console.printLine(ExampleFormat.printable(line)))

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
