package io.worxbend.gitea4s.examples

import io.worxbend.gitea4s.GiteaConfigError
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.{PullRequest, User}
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
          output.headOption.exists(_.startsWith("gitea4s targets Gitea API ")),
          output.drop(1).toList == List(credentialsHint, "Set GITEA_OWNER and GITEA_REPO to list things.\n")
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
          output.headOption.exists(_.startsWith("gitea4s targets Gitea API ")),
          output.drop(1).toList == List("Set GITEA_OWNER and GITEA_REPO to list things.\n")
        )
      },
      test("a lone GITEA_USERNAME fails with a config error instead of printing the credentials hint") {
        for
          _ <- TestSystem.putEnv("GITEA_URL", "https://gitea.example")
          _ <- TestSystem.putEnv("GITEA_USERNAME", "alice")
          result <- ExampleSupport.runExample("Listing")(_ => unusedOutput).either
          output <- TestConsole.output
        yield assertTrue(
          result.left.toOption
            .collect { case GiteaConfigError.InvalidCredentialEnv(reason) => reason }
            .exists(_.contains("GITEA_PASSWORD")),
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
      test("runEnvExample prints the variable hint when the required env var is absent") {
        for
          _ <- putLiveCredentials
          result <- ExampleSupport
            .runEnvExample("Searching", "GITEA_QUERY", "search users")((_, _) => unusedOutput)
            .either
          output <- TestConsole.output
          errors <- TestConsole.outputErr
        yield assertTrue(
          result.isRight,
          output.headOption.exists(_.startsWith("gitea4s targets Gitea API ")),
          output.drop(1).toList == List("Set GITEA_QUERY to search users.\n"),
          errors.isEmpty
        )
      },
      test("runRepositoryExample passes the trimmed repository reference when GITEA_OWNER and GITEA_REPO are set") {
        for
          _ <- putLiveCredentials
          _ <- TestSystem.putEnv("GITEA_OWNER", "  octo  ")
          _ <- TestSystem.putEnv("GITEA_REPO", "  tools  ")
          result <- ExampleSupport
            .runRepositoryExample("Listing", "list things")((_, repo) => ZIO.succeed(Seq(s"repo=${repo.fullName}")))
            .either
          output <- TestConsole.output
          errors <- TestConsole.outputErr
        yield assertTrue(
          result.isRight,
          output.headOption.exists(_.startsWith("gitea4s targets Gitea API ")),
          output.drop(1).toList == List("repo=octo/tools\n"),
          errors.isEmpty
        )
      },
      test("a ServerError with control characters and a long body propagates and prints sanitized stderr without credentials") {
        val body = "bad\u001b[31m\n" + "x" * 300
        val error = GiteaError.ServerError(502, body)
        for
          _ <- putLiveCredentials
          result <- ExampleSupport.runExample("Listing")(_ => ZIO.fail(error)).either
          errors <- TestConsole.outputErr
        yield assertTrue(
          result == Left(error),
          errors == Vector(s"Listing failed: HTTP 502: bad?[31m?${"x" * 191}\n"),
          !errors.exists(_.contains("secret"))
        )
      },
      test("an UnusableResponse failure propagates and prints sanitized stderr without credentials") {
        val error = UnusableResponse("missing\u001b[2Jlogin\n")
        for
          _ <- putLiveCredentials
          result <- ExampleSupport.runExample("Listing")(_ => ZIO.fail(error)).either
          errors <- TestConsole.outputErr
        yield assertTrue(
          result == Left(error),
          errors == Vector("Listing failed: missing?[2Jlogin?\n"),
          !errors.exists(_.contains("secret"))
        )
      },
      test("a listing line holding a control character is printed with '?' instead") {
        val pullRequest = PullRequest(number = Some(5L), title = Some("a\u001b[2Jb"))
        for
          _ <- putLiveCredentials
          result <- ExampleSupport.runExample("Listing")(_ =>
            ZIO.succeed(ExampleSupport.listing("Pull requests", Seq(pullRequest))(ExampleFormat.pullRequestSummary))
          ).either
          output <- TestConsole.output
        yield assertTrue(
          result.isRight,
          output.drop(1).toList == List("Pull requests: 1\n", "- #5 [unknown] a?[2Jb\n")
        )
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
