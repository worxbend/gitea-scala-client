package io.worxbend.gitea4s.it

import io.worxbend.gitea4s.backend.zio.ZioGiteaBackend
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.{ArchiveParams, ContentsParams, RepoListParams}
import io.worxbend.gitea4s.{GiteaClient, GiteaConfig, GiteaConfigError}
import zio.{Chunk, ZIO, durationInt}
import zio.test.*

object LiveGiteaIntegrationSpec extends ZIOSpecDefault:
  def spec =
    suite("LiveGiteaIntegrationSpec")(
      test("calls GET /user when live credentials are configured") {
        withLiveClient { client =>
          client.users.me.map { user =>
            assertTrue(user.login.exists(_.nonEmpty))
          }
        }
      },
      test("streams the authenticated user's repositories through the live backend") {
        withLiveClient { client =>
          for
            user <- client.users.me
            username <- ZIO.fromOption(user.login).orElseFail(LiveSettingError.MissingLogin)
            repos <- client.repos.list(username, RepoListParams(limit = Some(1))).take(1).runCollect
            _ <- ZIO.when(repos.isEmpty)(ZIO.fail(LiveSettingError.Missing(ownedRepositoryPrecondition)))
          yield assertTrue(repos.forall(_.owner.flatMap(_.login).contains(username)))
        }
      },
      test("loads a slash-containing Git ref through the live backend") {
        withLiveClient { client =>
          for
            repository <- liveRepository
            ref <- liveEnv(Env.ref)
            refs <- client.repos.gitRefs(repository.owner, repository.repo, ref)
          yield assertTrue(refs.exists(_.ref.exists(r => r == ref || r.endsWith(s"/$ref"))))
        }
      } @@ requiresRepositoryEnv(Env.ref),
      test("loads an annotated Git tag through the live backend") {
        withLiveClient { client =>
          for
            repository <- liveRepository
            sha <- liveEnv(Env.annotatedTagSha)
            tag <- client.repos.annotatedTag(repository.owner, repository.repo, sha)
          yield assertTrue(tag.sha.contains(sha))
        }
      } @@ requiresRepositoryEnv(Env.annotatedTagSha),
      test("loads repository contents for a configured filepath through the live backend") {
        withLiveClient { client =>
          for
            repository <- liveRepository
            filepath <- liveEnv(Env.contentsFilepath)
            params = contentsParams(Env.contentsRef)
            contents <- client.repos.contents(repository.owner, repository.repo, filepath, params)
          yield assertTrue(contents.path.contains(filepath.stripPrefix("/")))
        }
      } @@ requiresRepositoryEnv(Env.contentsFilepath),
      test("downloads a configured raw repository file through the live backend") {
        withLiveClient { client =>
          for
            repository <- liveRepository
            filepath <- liveEnv(Env.rawFilepath)
            bytes <- client.repos.rawFile(repository.owner, repository.repo, filepath, contentsParams(Env.rawRef))
          yield assertTrue(bytes.nonEmpty)
        }
      } @@ requiresRepositoryEnv(Env.rawFilepath),
      test("downloads a configured repository archive through the live backend") {
        withLiveClient { client =>
          val params = archiveParams

          for
            repository <- liveRepository
            archive <- liveEnv(Env.archive)
            bytes <- client.repos.archive(repository.owner, repository.repo, archive, params)
          yield assertTrue(bytes.nonEmpty)
        }
      } @@ requiresRepositoryEnv(Env.archive),
      test("loads configured release metadata through the live backend") {
        withLiveClient { client =>
          for
            repository <- liveRepository
            releaseId <- liveEnvLong(Env.releaseId)
            release <- client.releases.get(repository.owner, repository.repo, releaseId)
          yield assertTrue(release.id.contains(releaseId))
        }
      } @@ requiresRepositoryEnv(Env.releaseId),
      test("loads configured release metadata by tag through the live backend") {
        withLiveClient { client =>
          for
            repository <- liveRepository
            tag <- liveEnv(Env.releaseTag)
            release <- client.releases.byTag(repository.owner, repository.repo, tag)
          yield assertTrue(release.tagName.contains(tag))
        }
      } @@ requiresRepositoryEnv(Env.releaseTag),
      test("loads the configured latest release through the live backend") {
        withLiveClient { client =>
          for
            repository <- liveRepository
            expectedTag <- liveEnv(Env.latestReleaseTag)
            release <- client.releases.latest(repository.owner, repository.repo)
          yield assertTrue(release.tagName.contains(expectedTag))
        }
      } @@ requiresRepositoryEnv(Env.latestReleaseTag),
      test("loads configured release asset metadata list through the live backend") {
        withLiveClient { client =>
          for
            repository <- liveRepository
            releaseId <- liveEnvLong(Env.releaseId)
            expectedAssetId <- optionalLiveEnvLong(Env.releaseAssetId)
            assets <- client.releases.assets(repository.owner, repository.repo, releaseId)
            result <- expectedAssetId match
              case Some(assetId) => ZIO.succeed(assertTrue(assets.exists(_.id.contains(assetId))))
              case None =>
                ZIO
                  .when(assets.isEmpty)(ZIO.fail(LiveSettingError.Missing(releaseWithAssetPrecondition)))
                  .as(assertTrue(assets.forall(_.id.exists(_ > 0L))))
          yield result
        }
      } @@ requiresRepositoryEnv(Env.releaseId),
      test("loads configured release asset metadata through the live backend") {
        withLiveClient { client =>
          for
            repository <- liveRepository
            releaseId <- liveEnvLong(Env.releaseId)
            assetId <- liveEnvLong(Env.releaseAssetId)
            asset <- client.releases.asset(repository.owner, repository.repo, releaseId, assetId)
          yield assertTrue(asset.id.contains(assetId))
        }
      } @@ requiresRepositoryEnv(Env.releaseId, Env.releaseAssetId)
    ) @@ requiresEnv(Env.optIn, GiteaConfig.Env.url) @@
      ifLiveCredentials @@
      // Generous: a real server and network, but a hung call must not stall CI.
      TestAspect.timeout(10.minutes)

  private def withLiveClient(
      run: GiteaClient => ZIO[Any, LiveFailure, TestResult]
  ): ZIO[Any, LiveFailure, TestResult] =
    liveConfig match
      // Unreachable while the suite-level gating aspects stay in place: an
      // unconfigured run reports every test as *ignored* instead. Failing here
      // guards against those aspects being dropped, because a green "passed"
      // that ran no live call is the one outcome this suite must never produce.
      case Right(None)  => ZIO.fail(LiveSettingError.Unconfigured)
      case Left(error)  => ZIO.fail(error)
      case Right(Some(config)) =>
        ZIO.serviceWithZIO[GiteaClient](run).provideLayer(ZioGiteaBackend.configured(config))

  /** A missing or malformed live setting, invalid live config, a Gitea call failure, or an unexpected defect. */
  private type LiveFailure = LiveSettingError | GiteaConfigError | GiteaError | Throwable

  /** Why a live setting or the live account cannot be used; `toString` is the message a failed test prints. */
  private enum LiveSettingError(message: String):
    case Unconfigured
        extends LiveSettingError(s"${Env.optIn}, ${GiteaConfig.Env.url} and credentials must be set to run a live test")
    case Missing(name: String) extends LiveSettingError(s"$name must be configured for this live test")
    case NotWholeNumber(name: String) extends LiveSettingError(s"$name must be a whole number for this live test")
    case MissingLogin extends LiveSettingError("GET /user response did not include a login for the live account")

    override def toString: String = message

  private val ownedRepositoryPrecondition: String = "a repository owned by the live account"
  private val releaseWithAssetPrecondition: String = "a release with at least one asset"

  /** The process environment, read once; it does not change while the suite runs. */
  private val environment: Map[String, String] = sys.env.toMap

  private def liveConfig: Either[GiteaConfigError, Option[GiteaConfig]] =
    val configured =
      nonBlank(environment, Env.optIn).nonEmpty &&
        nonBlank(environment, GiteaConfig.Env.url).nonEmpty &&
        credentialsConfigured(environment)
    if !configured then Right(None)
    else GiteaConfig.fromEnv(environment).map(Some(_))

  /** Runs the suite only when some credential path is configured.
    *
    * Written by hand rather than with `TestAspect.ifEnv`, which reads a single
    * variable and so cannot express "a token, or a username *and* a password".
    */
  private val ifLiveCredentials: TestAspectPoly =
    if credentialsConfigured(environment) then TestAspect.identity else TestAspect.ignore

  /** Any one credential variable counts, looser than `GiteaConfigEnvReader`, the source of truth for the rule.
    *
    * The looser check lets a lone username or password reach `GiteaConfig.fromEnv`, which then reports the
    * incomplete pair instead of the suite silently ignoring itself.
    */
  private def credentialsConfigured(env: Map[String, String]): Boolean =
    nonBlank(env, GiteaConfig.Env.token).nonEmpty ||
      nonBlank(env, GiteaConfig.Env.username).nonEmpty ||
      nonBlank(env, GiteaConfig.Env.password).nonEmpty

  private def liveEnv(name: String): ZIO[Any, LiveSettingError, String] =
    ZIO.fromOption(nonBlank(environment, name)).orElseFail(LiveSettingError.Missing(name))

  private def liveEnvLong(name: String): ZIO[Any, LiveSettingError, Long] =
    liveEnv(name).flatMap(parseLong(name, _))

  private def optionalLiveEnvLong(name: String): ZIO[Any, LiveSettingError, Option[Long]] =
    ZIO.foreach(nonBlank(environment, name))(parseLong(name, _))

  private def parseLong(name: String, value: String): ZIO[Any, LiveSettingError, Long] =
    ZIO.fromOption(value.toLongOption).orElseFail(LiveSettingError.NotWholeNumber(name))

  private def nonBlank(env: Map[String, String], name: String): Option[String] =
    env.get(name).filter(isNonBlank).map(_.trim)

  private def isNonBlank(value: String): Boolean =
    value.trim.nonEmpty

  private def archiveParams: ArchiveParams =
    val paths = nonBlank(environment, Env.archivePaths)
      .map(_.split(Env.archivePathsDelimiter).toIndexedSeq.map(_.trim).filter(_.nonEmpty))
      .getOrElse(IndexedSeq.empty)

    if paths.isEmpty then ArchiveParams.default
    else ArchiveParams(path = Chunk.fromIterable(paths))

  private final case class LiveRepository(owner: String, repo: String)

  private def liveRepository: ZIO[Any, LiveSettingError, LiveRepository] =
    liveEnv(Env.owner).zipWith(liveEnv(Env.repo))(LiveRepository.apply)

  private def contentsParams(refEnv: String): ContentsParams =
    nonBlank(environment, refEnv) match
      case Some(ref) => ContentsParams(ref = Some(ref))
      case None      => ContentsParams.default

  /** Ignores a test unless every named variable holds a non-blank value. */
  private def requiresEnv(names: String*): TestAspectPoly =
    names.foldLeft[TestAspectPoly](TestAspect.identity)((aspect, name) =>
      aspect >>> TestAspect.ifEnv(name)(isNonBlank)
    )

  /** Ignores a repository test unless the repository and every `extra` variable are set. */
  private def requiresRepositoryEnv(extra: String*): TestAspectPoly =
    requiresEnv((Env.owner +: Env.repo +: extra)*)

  private object Env:
    /** Explicit opt-in for the whole suite.
      *
      * `it.test` is part of the `__.test` aggregate that CONTRIBUTING calls "hermetic unit tests". Credentials
      * alone are not enough: a maintainer's machine often exports GITEA_URL and GITEA_TOKEN, and the documented
      * pre-PR command must not make authenticated calls against a real server. A variable nobody exports by
      * accident keeps it hermetic.
      */
    val optIn = "GITEA_IT"

    val owner = "GITEA_OWNER"
    val repo = "GITEA_REPO"
    val ref = "GITEA_REF"
    val annotatedTagSha = "GITEA_ANNOTATED_TAG_SHA"
    val contentsFilepath = "GITEA_CONTENTS_FILEPATH"
    val contentsRef = "GITEA_CONTENTS_REF"
    val rawFilepath = "GITEA_RAW_FILEPATH"
    val rawRef = "GITEA_RAW_REF"
    val archive = "GITEA_ARCHIVE"
    val archivePaths = "GITEA_ARCHIVE_PATHS"
    val archivePathsDelimiter = ","
    val releaseId = "GITEA_RELEASE_ID"
    val releaseTag = "GITEA_RELEASE_TAG"
    val latestReleaseTag = "GITEA_LATEST_RELEASE_TAG"
    val releaseAssetId = "GITEA_RELEASE_ASSET_ID"
