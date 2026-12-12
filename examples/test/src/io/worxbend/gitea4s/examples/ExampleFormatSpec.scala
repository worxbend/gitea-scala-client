package io.worxbend.gitea4s.examples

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
        val described = ExampleFormat.describeFailure(error)
        assertTrue(described == s"${error.message}: ${"x" * 200}")
      },
      test("a server error body excerpt replaces control characters and never splits a surrogate pair") {
        val emoji = "\uD83D\uDE00"
        val error = GiteaError.ServerError(502, "a\u001b[31mb\nc" + emoji * 300)
        val described = ExampleFormat.describeFailure(error)
        assertTrue(described == s"HTTP 502: a?[31mb?c${emoji * 191}")
      },
      test("a gitea error message with control characters is printed safely") {
        val error = GiteaError.NotFound("missing\u0007\uD800repo", "")
        assertTrue(ExampleFormat.describeFailure(error) == "missing??repo")
      },
      test("a throwable without a message is described by its class name") {
        val described = ExampleFormat.describeFailure(IllegalStateException())
        assertTrue(described == "backend initialization failed: java.lang.IllegalStateException")
      },
      test("a throwable with a blank message is described by its class name") {
        val described = ExampleFormat.describeFailure(IllegalStateException("  "))
        assertTrue(described == "backend initialization failed: java.lang.IllegalStateException")
      },
      test("a throwable message with control characters is printed safely") {
        val described = ExampleFormat.describeFailure(IllegalStateException("boom\u001b[2J"))
        assertTrue(described == "backend initialization failed: boom?[2J")
      },
      test("printable replaces the escape in a pull request title") {
        val summary = ExampleFormat.pullRequestSummary(PullRequest(number = Some(5L), title = Some("a\u001b[2Jb")))
        assertTrue(ExampleFormat.printable(summary) == "#5 [unknown] a?[2Jb")
      },
      test("an unusable response is described by its printable message") {
        assertTrue(ExampleFormat.describeFailure(UnusableResponse("no\u0007login")) == "no?login")
      },
      test("printable replaces Unicode bidi format and line/paragraph separator characters") {
        assertTrue(ExampleFormat.printable("a\u202Eb\u2028c\u2029d") == "a?b?c?d")
      }
    )
