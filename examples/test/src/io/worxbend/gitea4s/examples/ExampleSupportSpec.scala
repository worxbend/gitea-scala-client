package io.worxbend.gitea4s.examples

import io.worxbend.gitea4s.GiteaConfigError
import io.worxbend.gitea4s.model.User
import zio.{UIO, ZIO}
import zio.test.*

object ExampleSupportSpec extends ZIOSpecDefault:
  private val credentialsHint: String =
    "Set GITEA_URL with GITEA_TOKEN or GITEA_USERNAME/GITEA_PASSWORD to run the live example.\n"

  private val unusedOutput: ZIO[Any, Nothing, Seq[String]] = ZIO.succeed(Seq("unused"))

  private def putLiveCredentials: UIO[Unit] =
    TestSystem.putEnv("GITEA_URL", "https://gitea.example") *> TestSystem.putEnv("GITEA_TOKEN", "secret")

  def spec: Spec[Any, Nothing] =
    suite("ExampleSupport runners")(
      test("without credentials in zio.System the example prints the reference line and hints") {
        for
          _ <- TestSystem.putEnv("GITEA_OWNER", "octo")
          result <- ExampleSupport.runRepositoryExample("Listing", "list things")((_, _) => unusedOutput).either
          output <- TestConsole.output
        yield assertTrue(
          result.isRight,
          output.size == 3,
          output(0).startsWith("gitea4s targets Gitea API "),
          output(1) == credentialsHint,
          output(2) == "Set GITEA_OWNER and GITEA_REPO to list things.\n"
        )
      },
      test("a malformed GITEA_PAGE_SIZE fails the example with the config error and never prints the token") {
        for
          _ <- putLiveCredentials
          _ <- TestSystem.putEnv("GITEA_PAGE_SIZE", "many")
          result <- ExampleSupport.runExample("Listing")(_ => unusedOutput).either
          errors <- TestConsole.outputErr
        yield assertTrue(
          result.left.toOption.collect { case GiteaConfigError.InvalidEnv(name, _) => name } == Some("GITEA_PAGE_SIZE"),
          errors.exists(_.startsWith("Cannot read live Gitea config")),
          !errors.exists(_.contains("secret"))
        )
      },
      test("with credentials but without GITEA_OWNER the repository example prints the repository hint") {
        for
          _ <- putLiveCredentials
          _ <- TestSystem.putEnv("GITEA_REPO", "tools")
          result <- ExampleSupport.runRepositoryExample("Listing", "list things")((_, _) => unusedOutput).either
          output <- TestConsole.output
        yield assertTrue(
          result.isRight,
          output.size == 2,
          output(0).startsWith("gitea4s targets Gitea API "),
          output(1) == "Set GITEA_OWNER and GITEA_REPO to list things.\n"
        )
      },
      test("a lone GITEA_USERNAME fails with a config error instead of printing the credentials hint") {
        for
          _ <- TestSystem.putEnv("GITEA_URL", "https://gitea.example")
          _ <- TestSystem.putEnv("GITEA_USERNAME", "alice")
          result <- ExampleSupport.runExample("Listing")(_ => unusedOutput).either
          output <- TestConsole.output
        yield assertTrue(
          result.left.toOption.exists(_.isInstanceOf[GiteaConfigError]),
          !output.contains(credentialsHint)
        )
      },
      test("runEnvExample passes the trimmed variable value to the example") {
        for
          _ <- putLiveCredentials
          _ <- TestSystem.putEnv("GITEA_QUERY", "  alice  ")
          result <- ExampleSupport.runEnvExample("Searching", "GITEA_QUERY", "search")((_, query) =>
            ZIO.succeed(Seq(s"query=[$query]"))
          ).either
          output <- TestConsole.output
        yield assertTrue(result.isRight, output.lastOption.contains("query=[alice]\n"))
      },
      test("ListMyRepos fails with an unusable response when GET /user has no login") {
        for result <- ListMyRepos.requireLogin(User()).either
        yield assertTrue(result == Left(UnusableResponse("GET /user returned no login")))
      },
      test("ListMyRepos uses the login GET /user returned") {
        for result <- ListMyRepos.requireLogin(User(login = Some("alice"))).either
        yield assertTrue(result == Right("alice"))
      }
    ) @@ TestAspect.silent
