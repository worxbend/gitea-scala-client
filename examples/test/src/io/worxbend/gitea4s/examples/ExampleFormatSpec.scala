package io.worxbend.gitea4s.examples

import io.worxbend.gitea4s.GiteaConfigError
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.{
  Branch,
  NotificationThread,
  PRBranchInfo,
  PayloadCommit,
  PullRequest,
  Release,
  Repository,
  Tag,
  User
}
import zio.ZIO
import zio.test.*

object ExampleFormatSpec extends ZIOSpecDefault:
  def spec: Spec[Any, Nothing] =
    suite("ExampleFormat and ExampleSupport rendering")(
      test("a repository with only an id renders as repository#id") {
        assertTrue(ExampleFormat.repositoryName(Repository(id = Some(7L))) == "repository#7")
      },
      test("a tag with only an id renders as its id") {
        assertTrue(ExampleFormat.tagSummary(Tag(id = Some("abc123"))) == "abc123")
      },
      test("an empty notification thread renders every fallback") {
        assertTrue(
          ExampleFormat.notificationSummary(NotificationThread()) ==
            "#? [read] <unknown repository> - <untitled notification>"
        )
      },
      test("a user with only a login name renders as that login name") {
        assertTrue(ExampleFormat.userName(User(loginName = Some("ldap-alice"))) == "ldap-alice")
      },
      test("a release named like its tag omits the tag") {
        val release = Release(name = Some("v1.0"), tagName = Some("v1.0"))
        assertTrue(ExampleFormat.releaseSummary(release) == "v1.0 [published]")
      },
      test("a draft release reports draft over prerelease") {
        val release = Release(name = Some("Beta"), tagName = Some("v2"), draft = Some(true), prerelease = Some(true))
        assertTrue(ExampleFormat.releaseSummary(release) == "Beta (v2) [draft]")
      },
      test("a pull request without a base shows no branch arrow") {
        val pullRequest = PullRequest(number = Some(3L), title = Some("Fix"), head = Some(PRBranchInfo(ref = Some("topic"))))
        val summary = ExampleFormat.pullRequestSummary(pullRequest)
        assertTrue(!summary.contains("->"), summary == "#3 [unknown] Fix")
      },
      test("a pull request with head and base shows the branch arrow") {
        val pullRequest = PullRequest(
          number = Some(4L),
          title = Some("Feature"),
          head = Some(PRBranchInfo(ref = Some("topic"))),
          base = Some(PRBranchInfo(label = Some("main")))
        )
        assertTrue(ExampleFormat.pullRequestSummary(pullRequest) == "#4 [unknown] topic -> main Feature")
      },
      test("a branch commit sha is shortened to 12 characters") {
        val branch = Branch(name = Some("main"), commit = Some(PayloadCommit(id = Some("0123456789abcdef0123"))))
        assertTrue(ExampleFormat.branchSummary(branch) == "main @ 0123456789ab")
      },
      test("listing prints a counted heading and one bullet per item") {
        assertTrue(ExampleSupport.listing("Items", Seq(1, 2))(_.toString) == Seq("Items: 2", "- 1", "- 2"))
      },
      test("a server error description carries at most 200 body characters") {
        val error = GiteaError.ServerError(500, "x" * 300)
        val described = ExampleSupport.describeFailure(error)
        assertTrue(described == s"${error.message}: ${"x" * 200}")
      },
      test("a server error body excerpt replaces control characters and never splits a surrogate pair") {
        val emoji = "\uD83D\uDE00"
        val error = GiteaError.ServerError(502, "a\u001b[31mb\nc" + emoji * 300)
        val described = ExampleSupport.describeFailure(error)
        assertTrue(described == s"HTTP 502: a?[31mb?c${emoji * 191}")
      },
      test("a gitea error message with control characters is printed safely") {
        val error = GiteaError.NotFound("missing\u0007\uD800repo", "")
        assertTrue(ExampleSupport.describeFailure(error) == "missing??repo")
      },
      test("without credentials in zio.System the example prints the reference line and hints") {
        for
          _ <- TestSystem.putEnv("GITEA_OWNER", "octo")
          result <- ExampleSupport.runRepositoryExample("Listing", "list things")((_, _) => ZIO.succeed(Seq("unused"))).either
          output <- TestConsole.output
        yield assertTrue(
          result.isRight,
          output.size == 3,
          output(0).startsWith("gitea4s targets Gitea API "),
          output(1) == "Set GITEA_URL with GITEA_TOKEN or GITEA_USERNAME/GITEA_PASSWORD to run the live example.\n",
          output(2) == "Set GITEA_OWNER and GITEA_REPO to list things.\n"
        )
      } @@ TestAspect.silent,
      test("a malformed GITEA_PAGE_SIZE fails the example with the config error") {
        for
          _ <- TestSystem.putEnv("GITEA_URL", "https://gitea.example")
          _ <- TestSystem.putEnv("GITEA_TOKEN", "secret")
          _ <- TestSystem.putEnv("GITEA_PAGE_SIZE", "many")
          result <- ExampleSupport.runExample("Listing")(_ => ZIO.succeed(Seq("unused"))).either
        yield assertTrue(result match
          case Left(GiteaConfigError.InvalidEnv(name, _)) => name == "GITEA_PAGE_SIZE"
          case _                                          => false
        )
      } @@ TestAspect.silent,
      test("a throwable without a message is described by its class name") {
        val described = ExampleSupport.describeFailure(IllegalStateException())
        assertTrue(described == "backend initialization failed: java.lang.IllegalStateException")
      }
    )
