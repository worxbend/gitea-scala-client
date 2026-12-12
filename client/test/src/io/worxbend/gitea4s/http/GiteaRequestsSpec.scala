package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.ClientSpecFixtures.taskStub
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.internal.GiteaRequestExecutor
import io.worxbend.gitea4s.internal.http.GiteaRequestQueries
import io.worxbend.gitea4s.model.{
  AddTimeOption,
  AttachmentUpload,
  BranchProtection,
  CommitDiffType,
  CreateIssue,
  CreateIssueComment,
  CreatePullReviewComment,
  CreatePullReviewOptions,
  CreateStatusOption,
  DismissPullReviewOptions,
  EditDeadlineOption,
  EditIssueComment,
  EditIssue,
  EditReactionOption,
  Issue,
  IssueDeadline,
  IssueLabelsOption,
  IssueMeta,
  IssueState,
  LanguageStatistics,
  LockIssueOption,
  MergePullRequestMethod,
  MergePullRequestOption,
  NewIssuePinsAllowed,
  NotificationSubjectType,
  CommitStatusState,
  PullReviewState,
  PullReviewRequestOptions,
  CreatePullRequestOption,
  EditPullRequestOption,
  RepoCollaboratorPermission,
  Release,
  ReleaseAsset,
  SubmitPullReviewOptions,
  GitBlobResponse,
  Tag,
  TagProtection,
  Team,
  TeamPermission,
  User
}
import sttp.client4.*
import sttp.client4.testing.{BackendStub, ResponseStub}
import sttp.model.{Header, Method, StatusCode, Uri}
import zio.Chunk
import zio.json.*
import zio.json.ast.Json
import zio.test.*

import java.nio.charset.StandardCharsets
import java.time.Instant

object GiteaRequestsSpec extends ZIOSpecDefault:
  private val otpConfig = HttpSpecFixtures.config.withOtp(Some("123456"))

  private val noOtpConfig = HttpSpecFixtures.config.withOtp(None)

  private val config = otpConfig.withPageSize(25).withUserAgent(Some("gitea4s-test"))

  def spec =
    suite("Gitea request layer")(
      test("every verb helper sends the method its endpoint declares") {
        val mismatches = verbHelperRequests.collect {
          case built if built.request.method.method != built.endpoint.method.toUpperCase(java.util.Locale.ROOT) =>
            s"${built.endpoint.operationId}: sent ${built.request.method} for ${built.endpoint.method}"
        }
        assertTrue(mismatches.isEmpty) ?? mismatches.mkString("\n")
      },
      test("every verb helper sends a path matching its endpoint template") {
        val mismatches = verbHelperRequests.collect {
          case built if !matchesTemplate(built) =>
            s"${built.endpoint.operationId}: sent ${built.request.uri.path} for ${built.endpoint.path}"
        }
        assertTrue(mismatches.isEmpty) ?? mismatches.mkString("\n")
      },
      test("builds /user request with auth and JSON accept headers") {
        val built = GiteaRequests.currentUser(config)
        val request = built.request

        assertTrue(
          built.endpoint == GiteaEndpoints.userGetCurrent,
          request.method == Method.GET,
          request.uri.toString == "https://gitea.example/root/api/v1/user",
          request.header("Authorization").contains("token secret"),
          request.header("Accept").contains("application/json"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456")
        )
      },
      test("encodes path segments for /users/{username}") {
        val request = GiteaRequests.user(config, "space user/slash").request

        assertTrue(
          request.uri.toString == "https://gitea.example/root/api/v1/users/space%20user%2Fslash",
          request.uri.path == List("root", "api", "v1", "users", "space user/slash")
        )
      },
      test("encodes repository owner and name path segments") {
        val request = GiteaRequests.repository(config, "worx bend", "gitea/scala").request

        assertTrue(
          request.uri.toString == "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala",
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret")
        )
      },
      test("builds schema-traceable get organization request") {
        val built = GiteaRequests.organization(config, "space org/slash")
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.orgGet,
          request.method == Method.GET,
          request.uri.toString == "https://gitea.example/root/api/v1/orgs/space%20org%2Fslash",
          request.header("Accept").contains("application/json")
        )
      },
      test("builds schema-traceable paginated organization members request") {
        val built = GiteaRequests.organizationMembers(config, "space org/slash", page = 2)
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.orgListMembers,
          request.method == Method.GET,
          request.uri.toString.contains("/api/v1/orgs/space%20org%2Fslash/members?"),
          request.uri.paramsMap == Map("page" -> "2", "limit" -> "25")
        )
      },
      test("builds schema-traceable paginated organization public members request") {
        val built = GiteaRequests.organizationPublicMembers(config, "space org/slash", page = 3)
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.orgListPublicMembers,
          request.method == Method.GET,
          request.uri.toString.contains("/api/v1/orgs/space%20org%2Fslash/public_members?"),
          request.uri.paramsMap == Map("page" -> "3", "limit" -> "25")
        )
      },
      test("builds schema-traceable paginated organization repository list request") {
        val built =
          GiteaRequests.organizationRepos(config, "space org/slash", RepoListParams(page = Some(4), limit = Some(15)))
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.orgListRepos,
          request.method == Method.GET,
          request.uri.toString.contains("/api/v1/orgs/space%20org%2Fslash/repos?"),
          request.uri.paramsMap == Map("page" -> "4", "limit" -> "15")
        )
      },
      test("builds schema-traceable paginated user repository list request") {
        val built =
          GiteaRequests.userRepos(config, "space user/slash", RepoListParams(page = Some(2), limit = Some(15)))
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.userListRepos,
          request.method == Method.GET,
          request.uri.toString.contains("/api/v1/users/space%20user%2Fslash/repos?"),
          request.uri.paramsMap == Map("page" -> "2", "limit" -> "15")
        )
      },
      test("builds schema-traceable paginated repository topics request") {
        val built = GiteaRequests.repoTopics(config, "worx bend", "gitea/scala", page = 3)
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.repoListTopics,
          request.method == Method.GET,
          request.uri.toString.contains("/api/v1/repos/worx%20bend/gitea%2Fscala/topics?"),
          request.uri.paramsMap == Map("page" -> "3", "limit" -> "25")
        )
      },
      test("builds schema-traceable repository new pin allowed request") {
        val built = GiteaRequests.repoNewPinAllowed(config, "worx bend", "gitea/scala")
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.repoNewPinAllowed,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/new_pin_allowed",
          built.retryable == true
        )
      },
      test("builds and decodes schema-traceable repository assignees request") {
        val built = GiteaRequests.repoAssignees(config, "worx bend", "gitea/scala")
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""[{"id":42,"login":"octo"},{"id":43,"login":"hub"}]""")
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoGetAssignees,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/assignees",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "assignees"),
          request.uri.paramsMap.isEmpty,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, backend) == Right(
            Chunk(
              User(id = Some(42L), login = Some("octo")),
              User(id = Some(43L), login = Some("hub"))
            )
          )
        )
      },
      test("builds and decodes schema-traceable repository reviewers request") {
        val built = GiteaRequests.repoReviewers(config, "worx bend", "gitea/scala")
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""[{"id":44,"login":"reviewer"},{"id":45,"login":"maintainer"}]""")
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoGetReviewers,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/reviewers",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "reviewers"),
          request.uri.paramsMap.isEmpty,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, backend) == Right(
            Chunk(
              User(id = Some(44L), login = Some("reviewer")),
              User(id = Some(45L), login = Some("maintainer"))
            )
          )
        )
      },
      test("builds and decodes schema-traceable paginated repository stargazers request") {
        val built = GiteaRequests.repoStargazers(config, "worx bend", "gitea/scala", page = 3)
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""[{"id":46,"login":"star"}]""", StatusCode.Ok, List(Header("x-total-count", "76")))
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoListStargazers,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString.contains("/api/v1/repos/worx%20bend/gitea%2Fscala/stargazers?"),
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "stargazers"),
          request.uri.paramsMap == Map("page" -> "3", "limit" -> "25"),
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, backend).map(_.data) == Right(Chunk(User(id = Some(46L), login = Some("star")))),
          decodeWith(built, backend).map(_.totalCount) == Right(Some(76L)),
          decodeWith(built, backend).map(_.page) == Right(3),
          decodeWith(built, backend).map(_.pageSize) == Right(25),
          decodeWith(built, backend).map(_.hasNext) == Right(true)
        )
      },
      test("sends the numeric user id the search endpoint declares") {
        val withUid = GiteaRequests.userSearch(config, UserSearchParams(q = Some("ali"), uid = Some(42L))).request
        val withoutUid = GiteaRequests.userSearch(config, UserSearchParams(q = Some("ali"))).request

        assertTrue(
          withUid.uri.paramsMap == Map("q" -> "ali", "uid" -> "42", "page" -> "1", "limit" -> "25"),
          withoutUid.uri.paramsMap == Map("q" -> "ali", "page" -> "1", "limit" -> "25")
        )
      },
      test("stops following redirects when a one-time password is configured") {
        // sttp strips Authorization on every redirect, so the token is never
        // forwarded, but X-Gitea-OTP is not in its sensitive-header set and
        // would be sent to whatever host a Location named.
        val withOtp = GiteaRequests.repository(otpConfig, "alice", "api").request
        val withoutOtp = GiteaRequests.repository(noOtpConfig, "alice", "api").request

        assertTrue(
          !withOtp.options.followRedirects,
          withoutOtp.options.followRedirects,
          withOtp.header("X-Gitea-OTP").contains("123456"),
          withOtp.options.maxResponseBodyLength.nonEmpty
        )
      },
      test("builds and decodes schema-traceable paginated repository subscribers request") {
        val built = GiteaRequests.repoSubscribers(config, "worx bend", "gitea/scala", page = 4)
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""[{"id":47,"login":"watcher"}]""", StatusCode.Ok, List(Header("x-total-count", "90")))
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoListSubscribers,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString.contains("/api/v1/repos/worx%20bend/gitea%2Fscala/subscribers?"),
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "subscribers"),
          request.uri.paramsMap == Map("page" -> "4", "limit" -> "25"),
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, backend).map(_.data) == Right(Chunk(User(id = Some(47L), login = Some("watcher")))),
          decodeWith(built, backend).map(_.totalCount) == Right(Some(90L)),
          decodeWith(built, backend).map(_.page) == Right(4),
          decodeWith(built, backend).map(_.pageSize) == Right(25),
          // 90 items are advertised and this response carried one, so the
          // client cannot conclude the collection is exhausted. hasNext is
          // deliberately optimistic: over-fetching one page that comes back
          // empty is recoverable, silently truncating a collection is not.
          decodeWith(built, backend).map(_.hasNext) == Right(true)
        )
      },
      test("maps documented repository social metadata failures") {
        val reviewers = GiteaRequests.repoReviewers(config, "owner", "repo")
        val stargazers = GiteaRequests.repoStargazers(config, "owner", "repo")
        val subscribers = GiteaRequests.repoSubscribers(config, "owner", "repo")
        val notFoundBody = """{"message":"missing repository"}"""
        val forbiddenBody = """{"message":"stargazers are private"}"""
        val notFoundBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(notFoundBody, StatusCode.NotFound))
        val forbiddenBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(forbiddenBody, StatusCode.Forbidden))

        assertTrue(
          decodeWith(reviewers, notFoundBackend) ==
            Left(GiteaError.NotFound("missing repository", notFoundBody)),
          decodeWith(stargazers, forbiddenBackend) ==
            Left(GiteaError.Forbidden("stargazers are private", forbiddenBody)),
          decodeWith(stargazers, notFoundBackend) ==
            Left(GiteaError.NotFound("missing repository", notFoundBody)),
          decodeWith(subscribers, notFoundBackend) ==
            Left(GiteaError.NotFound("missing repository", notFoundBody))
        )
      },
      test("builds schema-traceable paginated repository branches request") {
        val built = GiteaRequests.repoBranches(config, "worx bend", "gitea/scala", page = 3)
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.repoListBranches,
          request.method == Method.GET,
          request.uri.toString.contains("/api/v1/repos/worx%20bend/gitea%2Fscala/branches?"),
          request.uri.paramsMap == Map("page" -> "3", "limit" -> "25")
        )
      },
      test("sends the v1.27.3 branch-search query without changing the original builder") {
        val request = GiteaRequests.repoBranches(config, "owner", "repo", query = "release/next", page = 4).request

        assertTrue(
          request.method == Method.GET,
          request.uri.paramsMap == Map("q" -> "release/next", "page" -> "4", "limit" -> "25")
        )
      },
      test("builds schema-traceable paginated repository tags request") {
        val built = GiteaRequests.repoTags(config, "worx bend", "gitea/scala", page = 4)
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.repoListTags,
          request.method == Method.GET,
          request.uri.toString.contains("/api/v1/repos/worx%20bend/gitea%2Fscala/tags?"),
          request.uri.paramsMap == Map("page" -> "4", "limit" -> "25")
        )
      },
      test("builds and decodes schema-traceable repository languages request") {
        val built = GiteaRequests.repoLanguages(config, "worx bend", "gitea/scala")
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""{"Scala":1234,"Java":55}""")
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoGetLanguages,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/languages",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "languages"),
          request.uri.paramsMap.isEmpty,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, backend) == Right(LanguageStatistics(Map("Scala" -> 1234L, "Java" -> 55L)))
        )
      },
      test("decodes empty repository language statistics") {
        val built = GiteaRequests.repoLanguages(config, "owner", "repo")
        val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust("{}"))

        assertTrue(
          decodeWith(built, backend) == Right(LanguageStatistics(Map.empty))
        )
      },
      test("builds and decodes schema-traceable repository GPG signing-key request") {
        val built = GiteaRequests.repoSigningKey(config, "worx bend", "gitea/scala")
        val endpoint = built.endpoint
        val request = built.request
        val key =
          """-----BEGIN PGP PUBLIC KEY BLOCK-----
            |
            |xsBNBGitea4SBCADK...
            |-----END PGP PUBLIC KEY BLOCK-----
            |""".stripMargin
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(key))

        assertTrue(
          endpoint == GiteaEndpoints.repoSigningKey,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/signing-key.gpg",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "signing-key.gpg"),
          request.uri.paramsMap.isEmpty,
          request.header("Accept").contains("text/plain"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, backend) == Right(key)
        )
      },
      test("builds and decodes schema-traceable get repository tag request") {
        val built = GiteaRequests.repoTag(config, "worx bend", "gitea/scala", "release/candidate")
        val punctuationTag = GiteaRequests.repoTag(config, "worx bend", "gitea/scala", "v1.0.0")
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""{"id":"abc123","name":"release/candidate","message":"Candidate"}""")
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoGetTag,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/tags/release%2Fcandidate",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "tags", "release/candidate"),
          uriOf(punctuationTag).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/tags/v1.0.0",
          request.uri.paramsMap.isEmpty,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, backend) == Right(
            Tag(id = Some("abc123"), name = Some("release/candidate"), message = Some("Candidate"))
          )
        )
      },
      test("builds and decodes schema-traceable repository tag-protection list request") {
        val built = GiteaRequests.repoTagProtections(config, "worx bend", "gitea/scala")
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(
              """[{"id":7,"name_pattern":"v*","whitelist_teams":["Maintainers"],"whitelist_usernames":["octo"]}]"""
            )
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoListTagProtection,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/tag_protections",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "tag_protections"),
          request.uri.paramsMap.isEmpty,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, backend) == Right(
            Chunk(
              TagProtection(
                id = Some(7L),
                namePattern = Some("v*"),
                whitelistTeams = Some(List("Maintainers")),
                whitelistUsernames = Some(List("octo"))
              )
            )
          )
        )
      },
      test("builds and decodes schema-traceable repository tag-protection detail request") {
        val built = GiteaRequests.repoTagProtection(config, "worx bend", "gitea/scala", 7)
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(
              """{"id":7,"name_pattern":"v*","created_at":"2026-06-01T00:00:00Z","updated_at":"2026-06-02T00:00:00Z"}"""
            )
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoGetTagProtection,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/tag_protections/7",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "tag_protections", "7"),
          request.uri.paramsMap.isEmpty,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, backend) == Right(
            TagProtection(
              createdAt = Some(Instant.parse("2026-06-01T00:00:00Z")),
              id = Some(7L),
              namePattern = Some("v*"),
              updatedAt = Some(Instant.parse("2026-06-02T00:00:00Z"))
            )
          )
        )
      },
      test("builds and decodes non-paginated repository branch-protection list request") {
        val built = GiteaRequests.repoBranchProtections(config, "worx bend", "gitea/scala")
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(
              """[{"rule_name":"main","required_approvals":2,"status_check_contexts":["ci/test"]}]"""
            )
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoListBranchProtection,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/branch_protections",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "branch_protections"),
          request.uri.paramsMap.isEmpty,
          !request.uri.paramsMap.contains("page"),
          !request.uri.paramsMap.contains("limit"),
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, backend) == Right(
            Chunk(
              BranchProtection(
                ruleName = Some("main"),
                requiredApprovals = Some(2L),
                statusCheckContexts = Some(List("ci/test"))
              )
            )
          )
        )
      },
      test("builds and decodes repository branch-protection detail request with slash-containing name") {
        val built = GiteaRequests.repoBranchProtection(config, "worx bend", "gitea/scala", "release/2026")
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(
              """{"rule_name":"release/2026","enable_push":true,"created_at":"2026-06-01T00:00:00Z","updated_at":"2026-06-02T00:00:00Z"}"""
            )
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoGetBranchProtection,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/branch_protections/release%2F2026",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "branch_protections", "release/2026"),
          request.uri.paramsMap.isEmpty,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, backend) == Right(
            BranchProtection(
              ruleName = Some("release/2026"),
              enablePush = Some(true),
              createdAt = Some(Instant.parse("2026-06-01T00:00:00Z")),
              updatedAt = Some(Instant.parse("2026-06-02T00:00:00Z"))
            )
          )
        )
      },
      test("builds and decodes schema-traceable paginated repository collaborators request") {
        val built = GiteaRequests.repoCollaborators(config, "worx bend", "gitea/scala", page = 3)
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""[{"id":42,"login":"octo"}]""", StatusCode.Ok, List(Header("x-total-count", "2")))
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoListCollaborators,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString.contains("/api/v1/repos/worx%20bend/gitea%2Fscala/collaborators?"),
          request.uri.paramsMap == Map("page" -> "3", "limit" -> "25"),
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, backend).map(_.data) == Right(Chunk(User(id = Some(42L), login = Some("octo")))),
          decodeWith(built, backend).map(_.totalCount) == Right(Some(2L)),
          decodeWith(built, backend).map(_.page) == Right(3),
          decodeWith(built, backend).map(_.pageSize) == Right(25)
        )
      },
      test("builds and decodes schema-traceable repository collaborator check request") {
        val built = GiteaRequests.repoCheckCollaborator(config, "worx bend", "gitea/scala", "space user/slash")
        val endpoint = built.endpoint
        val request = built.request
        val memberBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust("", StatusCode.NoContent))
        val missingBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""{"message":"not a collaborator"}""", StatusCode.NotFound)
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoCheckCollaborator,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/collaborators/space%20user%2Fslash",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "collaborators", "space user/slash"),
          request.uri.paramsMap.isEmpty,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, memberBackend) == Right(true),
          decodeWith(built, missingBackend) == Right(false)
        )
      },
      test("builds and decodes schema-traceable repository collaborator permission request") {
        val built = GiteaRequests.repoCollaboratorPermission(config, "worx bend", "gitea/scala", "space user/slash")
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""{"permission":"write","role_name":"Developer","user":{"id":42,"login":"octo"}}""")
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoGetRepoPermissions,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/collaborators/space%20user%2Fslash/permission",
          request.uri.path == List(
            "root",
            "api",
            "v1",
            "repos",
            "worx bend",
            "gitea/scala",
            "collaborators",
            "space user/slash",
            "permission"
          ),
          request.uri.paramsMap.isEmpty,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, backend) == Right(
            RepoCollaboratorPermission(
              permission = Some("write"),
              roleName = Some("Developer"),
              user = Some(User(id = Some(42L), login = Some("octo")))
            )
          )
        )
      },
      test("builds and decodes schema-traceable paginated repository teams request") {
        val built = GiteaRequests.repoTeams(config, "worx bend", "gitea/scala", page = 4)
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(
              """[{"id":12,"name":"Platform","permission":"write","includes_all_repositories":false}]""",
              StatusCode.Ok,
              List(Header("x-total-count", "9"))
            )
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoListTeams,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString.contains("/api/v1/repos/worx%20bend/gitea%2Fscala/teams?"),
          request.uri.paramsMap == Map("page" -> "4", "limit" -> "25"),
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, backend).map(_.data) == Right(
            Chunk(
              Team(
                id = Some(12L),
                name = Some("Platform"),
                permission = Some(TeamPermission.Write),
                includesAllRepositories = Some(false)
              )
            )
          ),
          decodeWith(built, backend).map(_.totalCount) == Right(Some(9L)),
          decodeWith(built, backend).map(_.page) == Right(4),
          decodeWith(built, backend).map(_.pageSize) == Right(25)
        )
      },
      test("builds and decodes schema-traceable repository team lookup request") {
        val built = GiteaRequests.repoTeam(config, "worx bend", "gitea/scala", "space team/slash")
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""{"id":12,"name":"space team/slash","permission":"read"}""")
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoCheckTeam,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/teams/space%20team%2Fslash",
          request.uri.path == List(
            "root",
            "api",
            "v1",
            "repos",
            "worx bend",
            "gitea/scala",
            "teams",
            "space team/slash"
          ),
          request.uri.paramsMap.isEmpty,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, backend) == Right(
            Team(id = Some(12L), name = Some("space team/slash"), permission = Some(TeamPermission.Read))
          )
        )
      },
      test("builds schema-traceable paginated repository releases request") {
        val built = GiteaRequests.repoReleases(config, "worx bend", "gitea/scala", page = 5)
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.repoListReleases,
          request.method == Method.GET,
          request.uri.toString.contains("/api/v1/repos/worx%20bend/gitea%2Fscala/releases?"),
          request.uri.paramsMap == Map("page" -> "5", "limit" -> "25")
        )
      },
      test("forwards release-list filters and custom pagination query parameters") {
        val draftPreRelease =
          GiteaRequests.repoReleases(
            config,
            "worx bend",
            "gitea/scala",
            ReleaseListParams(draft = Some(true), preRelease = Some(true), page = Some(2), limit = Some(10))
          ).request
        val publishedStable =
          GiteaRequests.repoReleases(
            config,
            "worx bend",
            "gitea/scala",
            ReleaseListParams(draft = Some(false), preRelease = Some(false), page = Some(3), limit = Some(11))
          ).request

        assertTrue(
          draftPreRelease.uri.paramsMap == Map(
            "draft" -> "true",
            "pre-release" -> "true",
            "page" -> "2",
            "limit" -> "10"
          ),
          publishedStable.uri.paramsMap == Map(
            "draft" -> "false",
            "pre-release" -> "false",
            "page" -> "3",
            "limit" -> "11"
          )
        )
      },
      test("omits optional release-list filters by default") {
        val request =
          GiteaRequests.repoReleases(config, "worx bend", "gitea/scala", ReleaseListParams.default).request

        assertTrue(
          request.uri.paramsMap == Map("page" -> "1", "limit" -> "25")
        )
      },
      test("builds schema-traceable get repository release request") {
        val built = GiteaRequests.repoRelease(config, "worx bend", "gitea/scala", 77)
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.repoGetRelease,
          request.method == Method.GET,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/releases/77"
        )
      },
      test("builds and decodes schema-traceable get latest repository release request") {
        val built = GiteaRequests.repoLatestRelease(config, "worx bend", "gitea/scala")
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""{"id":89,"name":"Latest","tag_name":"v2.0.0"}""")
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoGetLatestRelease,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/releases/latest",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "releases", "latest"),
          request.uri.paramsMap.isEmpty,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, backend) == Right(
            Release(id = Some(89L), name = Some("Latest"), tagName = Some("v2.0.0"))
          )
        )
      },
      test("builds and decodes schema-traceable get repository release by tag request") {
        val built = GiteaRequests.repoReleaseByTag(config, "worx bend", "gitea/scala", "release/candidate")
        val punctuationTag = GiteaRequests.repoReleaseByTag(config, "worx bend", "gitea/scala", "v1.0.0")
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""{"id":88,"name":"Candidate","tag_name":"release/candidate"}""")
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoGetReleaseByTag,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/releases/tags/release%2Fcandidate",
          request.uri.path ==
            List(
              "root",
              "api",
              "v1",
              "repos",
              "worx bend",
              "gitea/scala",
              "releases",
              "tags",
              "release/candidate"
            ),
          uriOf(punctuationTag).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/releases/tags/v1.0.0",
          request.uri.paramsMap.isEmpty,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, backend) == Right(
            Release(id = Some(88L), name = Some("Candidate"), tagName = Some("release/candidate"))
          )
        )
      },
      test("builds and decodes schema-traceable release asset list request") {
        val built = GiteaRequests.repoReleaseAssets(config, "worx bend", "gitea/scala", 77)
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(
              """[{"id":901,"name":"gitea4s.jar","browser_download_url":"https://gitea.example/assets/901","download_count":3,"size":4096}]"""
            )
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoListReleaseAttachments,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/releases/77/assets",
          request.uri.paramsMap.isEmpty,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, backend) == Right(
            Chunk(
              ReleaseAsset(
                browserDownloadUrl = Some("https://gitea.example/assets/901"),
                downloadCount = Some(3L),
                id = Some(901L),
                name = Some("gitea4s.jar"),
                size = Some(4096L)
              )
            )
          )
        )
      },
      test("builds and decodes schema-traceable release asset detail request") {
        val built = GiteaRequests.repoReleaseAsset(config, "worx bend", "gitea/scala", releaseId = 77, attachmentId = 901)
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(
              """{"id":901,"name":"gitea4s.jar","browser_download_url":"https://gitea.example/assets/901","download_count":3,"size":4096}"""
            )
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoGetReleaseAttachment,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/releases/77/assets/901",
          request.uri.paramsMap.isEmpty,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          request.body == NoBody,
          built.retryable == true,
          decodeWith(built, backend) == Right(
            ReleaseAsset(
              browserDownloadUrl = Some("https://gitea.example/assets/901"),
              downloadCount = Some(3L),
              id = Some(901L),
              name = Some("gitea4s.jar"),
              size = Some(4096L)
            )
          )
        )
      },
      test("builds and decodes schema-traceable combined commit status request") {
        val built = GiteaRequests.repoCombinedStatusByRef(
          config,
          "worx bend",
          "gitea/scala",
          "feature/slash",
          CombinedStatusParams(page = Some(3), limit = Some(11))
        )
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""{"sha":"abc123","state":"warning","total_count":2}""")
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoGetCombinedStatusByRef,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString.contains(
            "/api/v1/repos/worx%20bend/gitea%2Fscala/commits/feature%2Fslash/status?"
          ),
          request.uri.paramsMap == Map("page" -> "3", "limit" -> "11"),
          request.header("Accept").contains("application/json"),
          request.header("Content-Type").isEmpty,
          built.retryable == true,
          decodeWith(built, backend).map(_.state) == Right(Some(CommitStatusState.Warning)),
          decodeWith(built, backend).map(_.totalCount) == Right(Some(2L))
        )
      },
      test("defaults combined commit status pagination to first configured page") {
        val request = GiteaRequests
          .repoCombinedStatusByRef(config, "worx bend", "gitea/scala", "feature/slash")
          .request

        assertTrue(
          request.uri.paramsMap == Map("page" -> "1", "limit" -> "25")
        )
      },
      test("builds and decodes schema-traceable commit status list requests") {
        val params = CommitStatusListParams(
          sort = Some(CommitStatusSort.HighestIndex),
          state = Some(CommitStatusListState.Success),
          page = Some(4),
          limit = Some(9)
        )
        val byRef = GiteaRequests.repoStatusesByRef(config, "worx bend", "gitea/scala", "main branch", params)
        val bySha = GiteaRequests.repoStatuses(config, "worx bend", "gitea/scala", "abc/123", params)
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(
              """[{"id":700,"context":"ci/mill","status":"success","target_url":"https://ci.example/builds/700"}]""",
              StatusCode.Ok,
              List(Header("x-total-count", "1"))
            )
          )

        assertTrue(
          byRef.endpoint == GiteaEndpoints.repoListStatusesByRef,
          byRef.endpoint.method == "GET",
          byRef.endpoint.operationId == "repoListStatusesByRef",
          byRef.endpoint.path == "/repos/{owner}/{repo}/commits/{ref}/statuses",
          byRef.endpoint.parameters.map(_.name) == List("owner", "repo", "ref", "sort", "state", "page", "limit"),
          byRef.endpoint.response == "#/responses/CommitStatusList",
          methodOf(byRef) == Method.GET,
          uriOf(byRef).toString.contains(
            "/api/v1/repos/worx%20bend/gitea%2Fscala/commits/main%20branch/statuses?"
          ),
          uriOf(byRef).paramsMap == Map("sort" -> "highestindex", "state" -> "success", "page" -> "4", "limit" -> "9"),
          headerOf(byRef, "Content-Type").isEmpty,
          byRef.retryable == true,
          bySha.endpoint == GiteaEndpoints.repoListStatuses,
          bySha.endpoint.method == "GET",
          bySha.endpoint.operationId == "repoListStatuses",
          bySha.endpoint.path == "/repos/{owner}/{repo}/statuses/{sha}",
          bySha.endpoint.parameters.map(_.name) == List("owner", "repo", "sha", "sort", "state", "page", "limit"),
          bySha.endpoint.response == "#/responses/CommitStatusList",
          methodOf(bySha) == Method.GET,
          uriOf(bySha).toString.contains("/api/v1/repos/worx%20bend/gitea%2Fscala/statuses/abc%2F123?"),
          uriOf(bySha).paramsMap == Map("sort" -> "highestindex", "state" -> "success", "page" -> "4", "limit" -> "9"),
          headerOf(bySha, "Content-Type").isEmpty,
          bySha.retryable == true,
          decodeWith(byRef, backend).map(_.data.headOption.flatMap(_.state)) ==
            Right(Some(CommitStatusState.Success)),
          decodeWith(byRef, backend).map(_.totalCount) == Right(Some(1L)),
          decodeWith(bySha, backend).map(_.data.headOption.flatMap(_.targetUrl)) ==
            Right(Some("https://ci.example/builds/700"))
        )
      },
      test("builds and decodes schema-traceable create commit status request") {
        val body = CreateStatusOption(
          context = Some("ci/mill"),
          description = Some("Mill tests passed"),
          state = Some(CommitStatusState.Success),
          targetUrl = Some("https://ci.example/builds/700")
        )
        val built = GiteaRequests.createStatus(config, "worx bend", "gitea/scala", "abc/123", body)
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""{"id":700,"context":"ci/mill","status":"success"}""", StatusCode.Created)
          )
        val requestBody =
          HttpSpecFixtures.stringBody(request)

        assertTrue(
          endpoint == GiteaEndpoints.repoCreateStatus,
          endpoint.method == "POST",
          request.method == Method.POST,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/statuses/abc%2F123",
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          requestBody ==
            """{"context":"ci/mill","description":"Mill tests passed","state":"success","target_url":"https://ci.example/builds/700"}""",
          built.retryable == false,
          decodeWith(built, backend).map(_.id) == Right(Some(700L)),
          decodeWith(built, backend).map(_.state) == Right(Some(CommitStatusState.Success))
        )
      },
      test("builds and decodes schema-traceable commit pull request lookup") {
        val built =
          GiteaRequests.repoCommitPullRequest(config, "worx bend", "gitea/scala", "feature/commit abc")
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""{"id":91,"number":44,"state":"open","title":"Commit pull"}""")
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoGetCommitPullRequest,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/commits/feature%2Fcommit%20abc/pull",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "commits", "feature/commit abc", "pull"),
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          built.retryable == true,
          decodeWith(built, backend).map(_.number) == Right(Some(44L)),
          decodeWith(built, backend).map(_.state) == Right(Some(IssueState.Open)),
          decodeWith(built, backend).map(_.title) == Right(Some("Commit pull"))
        )
      },
      test("builds and decodes schema-traceable single commit lookup") {
        val built =
          GiteaRequests.repoSingleCommit(config, "worx bend", "gitea/scala", "feature/commit abc")
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(
              """{"sha":"abc123","commit":{"message":"Implement single commit"},"stats":{"total":7},"files":[{"filename":"src/Main.scala","status":"modified"}]}"""
            )
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoGetSingleCommit,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/git/commits/feature%2Fcommit%20abc",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "git", "commits", "feature/commit abc"),
          request.uri.paramsMap.isEmpty,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          built.retryable == true,
          decodeWith(built, backend).map(_.sha) == Right(Some("abc123")),
          decodeWith(built, backend).map(_.commit.flatMap(_.message)) == Right(Some("Implement single commit")),
          decodeWith(built, backend).map(_.stats.flatMap(_.total)) == Right(Some(7L)),
          decodeWith(built, backend).map(_.files.flatMap(_.headOption.flatMap(_.filename))) ==
            Right(Some("src/Main.scala"))
        )
      },
      test("encodes explicit single commit boolean query parameters") {
        val allTrue =
          GiteaRequests.repoSingleCommit(
            config,
            "owner",
            "repo",
            "abc123",
            SingleCommitParams(stat = Some(true), verification = Some(true), files = Some(true))
          )
        val allFalse =
          GiteaRequests.repoSingleCommit(
            config,
            "owner",
            "repo",
            "abc123",
            SingleCommitParams(stat = Some(false), verification = Some(false), files = Some(false))
          )

        assertTrue(
          uriOf(allTrue).toString.contains("/api/v1/repos/owner/repo/git/commits/abc123?"),
          uriOf(allTrue).paramsMap == Map("stat" -> "true", "verification" -> "true", "files" -> "true"),
          uriOf(allFalse).paramsMap == Map("stat" -> "false", "verification" -> "false", "files" -> "false")
        )
      },
      test("builds and decodes schema-traceable commit diff or patch request") {
        val built =
          GiteaRequests.repoCommitDiffOrPatch(
            config,
            "worx bend",
            "gitea/scala",
            "feature/commit abc",
            CommitDiffType.patch
          )
        val endpoint = built.endpoint
        val request = built.request
        val body =
          """diff --git a/src/Main.scala b/src/Main.scala
            |+println("hello")
            |""".stripMargin
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(body))

        assertTrue(
          endpoint == GiteaEndpoints.repoDownloadCommitDiffOrPatch,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/git/commits/feature%2Fcommit%20abc.patch",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "git", "commits", "feature/commit abc.patch"),
          request.uri.paramsMap.isEmpty,
          request.header("Accept").contains("text/plain"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          built.retryable == true,
          decodeWith(built, backend) == Right(body)
        )
      },
      test("builds and decodes schema-traceable commit note lookup") {
        val built =
          GiteaRequests.repoCommitNote(
            config,
            "worx bend",
            "gitea/scala",
            "feature/commit abc",
            CommitNoteParams(verification = Some(false), files = Some(true))
          )
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(
              """{"message":"Reviewed-by: Octo","commit":{"sha":"abc123","commit":{"message":"Implement note"},"files":[{"filename":"src/Main.scala","status":"modified"}]}}"""
            )
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoGetNote,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/git/notes/feature%2Fcommit%20abc?verification=false&files=true",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "git", "notes", "feature/commit abc"),
          request.uri.paramsMap == Map("verification" -> "false", "files" -> "true"),
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          built.retryable == true,
          decodeWith(built, backend).map(_.message) == Right(Some("Reviewed-by: Octo")),
          decodeWith(built, backend).map(_.commit.flatMap(_.sha)) == Right(Some("abc123")),
          decodeWith(built, backend).map(_.commit.flatMap(_.commit.flatMap(_.message))) ==
            Right(Some("Implement note")),
          decodeWith(built, backend).map(_.commit.flatMap(_.files.flatMap(_.headOption.flatMap(_.filename)))) ==
            Right(Some("src/Main.scala"))
        )
      },
      test("omits absent commit note query parameters and encodes explicit boolean toggles") {
        val default =
          GiteaRequests.repoCommitNote(config, "owner", "repo", "abc123")
        val allTrue =
          GiteaRequests.repoCommitNote(
            config,
            "owner",
            "repo",
            "abc123",
            CommitNoteParams(verification = Some(true), files = Some(true))
          )
        val allFalse =
          GiteaRequests.repoCommitNote(
            config,
            "owner",
            "repo",
            "abc123",
            CommitNoteParams(verification = Some(false), files = Some(false))
          )

        assertTrue(
          uriOf(default).toString == "https://gitea.example/root/api/v1/repos/owner/repo/git/notes/abc123",
          uriOf(default).paramsMap.isEmpty,
          uriOf(allTrue).toString.contains("/api/v1/repos/owner/repo/git/notes/abc123?"),
          uriOf(allTrue).paramsMap == Map("verification" -> "true", "files" -> "true"),
          uriOf(allFalse).paramsMap == Map("verification" -> "false", "files" -> "false")
        )
      },
      test("builds and decodes schema-traceable Git tree lookup") {
        val built =
          GiteaRequests.gitTree(
            config,
            "worx bend",
            "gitea/scala",
            "feature/tree abc",
            GitTreeParams(recursive = Some(true), page = Some(2), perPage = Some(50))
          )
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(
              """{"page":2,"sha":"tree123","total_count":1,"tree":[{"mode":"100644","path":"src/Main.scala","sha":"blob123","size":42,"type":"blob","url":"https://gitea.example/api/v1/repos/o/r/git/blobs/blob123"}],"truncated":false,"url":"https://gitea.example/api/v1/repos/o/r/git/trees/tree123"}"""
            )
          )

        assertTrue(
          endpoint == GiteaEndpoints.getTree,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/git/trees/feature%2Ftree%20abc?recursive=true&page=2&per_page=50",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "git", "trees", "feature/tree abc"),
          request.uri.paramsMap == Map("recursive" -> "true", "page" -> "2", "per_page" -> "50"),
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          built.retryable == true,
          decodeWith(built, backend).map(_.page) == Right(Some(2L)),
          decodeWith(built, backend).map(_.sha) == Right(Some("tree123")),
          decodeWith(built, backend).map(_.totalCount) == Right(Some(1L)),
          decodeWith(built, backend).map(_.tree.flatMap(_.headOption.flatMap(_.path))) ==
            Right(Some("src/Main.scala")),
          decodeWith(built, backend).map(_.tree.flatMap(_.headOption.flatMap(_.`type`))) ==
            Right(Some("blob")),
          decodeWith(built, backend).map(_.truncated) == Right(Some(false))
        )
      },
      test("omits absent Git tree query parameters and encodes explicit values") {
        val default =
          GiteaRequests.gitTree(config, "owner", "repo", "abc123")
        val explicit =
          GiteaRequests.gitTree(
            config,
            "owner",
            "repo",
            "abc123",
            GitTreeParams(recursive = Some(false), page = Some(3), perPage = Some(20))
          )

        assertTrue(
          uriOf(default).toString == "https://gitea.example/root/api/v1/repos/owner/repo/git/trees/abc123",
          uriOf(default).paramsMap.isEmpty,
          uriOf(explicit).toString.contains("/api/v1/repos/owner/repo/git/trees/abc123?"),
          uriOf(explicit).paramsMap == Map("recursive" -> "false", "page" -> "3", "per_page" -> "20")
        )
      },
      test("builds and decodes schema-traceable Git blob lookup") {
        val built = GiteaRequests.gitBlob(config, "worx bend", "gitea/scala", "blob/abc 123")
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(
              """{"content":"SGVsbG8K","encoding":"base64","lfs_oid":"oid123","lfs_size":1024,"sha":"blob123","size":6,"url":"https://gitea.example/api/v1/repos/o/r/git/blobs/blob123"}"""
            )
          )

        assertTrue(
          endpoint == GiteaEndpoints.getBlob,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/git/blobs/blob%2Fabc%20123",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "git", "blobs", "blob/abc 123"),
          request.uri.paramsMap.isEmpty,
          request.body == NoBody,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          built.retryable == true,
          decodeWith(built, backend) ==
            Right(
              GitBlobResponse(
                content = Some("SGVsbG8K"),
                encoding = Some("base64"),
                lfsOid = Some("oid123"),
                lfsSize = Some(1024L),
                sha = Some("blob123"),
                size = Some(6L),
                url = Some("https://gitea.example/api/v1/repos/o/r/git/blobs/blob123")
              )
            )
        )
      },
      test("builds and decodes schema-traceable annotated Git tag lookup") {
        val built = GiteaRequests.annotatedTag(config, "worx bend", "gitea/scala", "tag/abc 123")
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(
              """{"message":"Release 1.0\n","object":{"sha":"commit123","type":"commit","url":"https://gitea.example/api/v1/repos/o/r/git/commits/commit123"},"sha":"tag123","tag":"v1.0.0","tagger":{"date":"2026-06-01T12:34:56Z","email":"tagger@example.com","name":"Tagger"},"url":"https://gitea.example/api/v1/repos/o/r/git/tags/tag123","verification":{"verified":true,"reason":"gpg","signature":"sig","payload":"payload","signer":{"name":"Tagger","email":"tagger@example.com","username":"tagger"}}}"""
            )
          )

        assertTrue(
          endpoint == GiteaEndpoints.getAnnotatedTag,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/git/tags/tag%2Fabc%20123",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "git", "tags", "tag/abc 123"),
          request.uri.paramsMap.isEmpty,
          request.body == NoBody,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          built.retryable == true,
          decodeWith(built, backend).map(_.message) == Right(Some("Release 1.0\n")),
          decodeWith(built, backend).map(_.gitObject.flatMap(_.sha)) == Right(Some("commit123")),
          decodeWith(built, backend).map(_.gitObject.flatMap(_.`type`)) == Right(Some("commit")),
          decodeWith(built, backend).map(_.tag) == Right(Some("v1.0.0")),
          decodeWith(built, backend).map(_.tagger.flatMap(_.name)) == Right(Some("Tagger")),
          decodeWith(built, backend).map(_.verification.flatMap(_.verified)) == Right(Some(true)),
          decodeWith(built, backend).map(_.verification.flatMap(_.signer.flatMap(_.username))) ==
            Right(Some("tagger"))
        )
      },
      test("builds and decodes schema-traceable Git refs list request") {
        val built = GiteaRequests.repoListAllGitRefs(config, "worx bend", "gitea/scala")
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(
              """[{"ref":"refs/heads/main","url":"https://gitea.example/api/v1/repos/o/r/git/refs/heads/main","object":{"sha":"abc123","type":"commit","url":"https://gitea.example/api/v1/repos/o/r/git/commits/abc123"}}]"""
            )
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoListAllGitRefs,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/git/refs",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "git", "refs"),
          request.uri.paramsMap.isEmpty,
          request.body == NoBody,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          built.retryable == true,
          decodeWith(built, backend).map(_.map(_.ref)) == Right(Chunk(Some("refs/heads/main"))),
          decodeWith(built, backend).map(_.headOption.flatMap(_.gitObject.flatMap(_.sha))) ==
            Right(Some("abc123")),
          decodeWith(built, backend).map(_.headOption.flatMap(_.gitObject.flatMap(_.`type`))) ==
            Right(Some("commit"))
        )
      },
      test("builds and decodes schema-traceable filtered Git refs request with encoded slash ref") {
        val built = GiteaRequests.repoListGitRefs(config, "worx bend", "gitea/scala", "heads/main")
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(
              """[{"ref":"refs/heads/main","object":{"sha":"abc123","type":"commit","url":"https://gitea.example/api/v1/repos/o/r/git/commits/abc123"}}]"""
            )
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoListGitRefs,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/git/refs/heads%2Fmain",
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "git", "refs", "heads/main"),
          request.uri.paramsMap.isEmpty,
          request.body == NoBody,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          built.retryable == true,
          decodeWith(built, backend).map(_.map(_.ref)) == Right(Chunk(Some("refs/heads/main"))),
          decodeWith(built, backend).map(_.headOption.flatMap(_.gitObject.flatMap(_.sha))) ==
            Right(Some("abc123"))
        )
      },
      test("builds and decodes schema-traceable repository contents root request") {
        val built = GiteaRequests.repoContentsList(config, "worx bend", "gitea/scala")
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(
              """[{"name":"README.md","path":"README.md","sha":"abc123","size":42,"type":"file","encoding":"base64","content":"IyBSZWFkbWU=","_links":{"self":"https://gitea.example/api/v1/repos/o/r/contents/README.md","git":"https://gitea.example/api/v1/repos/o/r/git/blobs/abc123","html":"https://gitea.example/o/r/src/branch/main/README.md"}}]"""
            )
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoGetContentsList,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/contents",
          request.uri.path == List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "contents"),
          request.uri.paramsMap.isEmpty,
          request.body == NoBody,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          built.retryable == true,
          decodeWith(built, backend).map(_.map(_.name)) == Right(Chunk(Some("README.md"))),
          decodeWith(built, backend).map(_.map(_.content)) == Right(Chunk(Some("IyBSZWFkbWU="))),
          decodeWith(built, backend).map(_.headOption.flatMap(_.links.flatMap(_.self))) ==
            Right(Some("https://gitea.example/api/v1/repos/o/r/contents/README.md"))
        )
      },
      test("builds and decodes schema-traceable repository contents file request with encoded slash filepath") {
        val built = GiteaRequests.repoContents(
          config,
          "worx bend",
          "gitea/scala",
          "docs/readme.md",
          ContentsParams(ref = Some("release/1.0"))
        )
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(
              """{"name":"readme.md","path":"docs/readme.md","sha":"def456","size":128,"type":"file","encoding":"base64","content":"SGVsbG8=","download_url":"https://gitea.example/o/r/raw/branch/main/docs/readme.md","_links":{"self":"https://gitea.example/api/v1/repos/o/r/contents/docs/readme.md","git":"https://gitea.example/api/v1/repos/o/r/git/blobs/def456","html":"https://gitea.example/o/r/src/branch/main/docs/readme.md"}}"""
            )
          )

        assertTrue(
          endpoint == GiteaEndpoints.repoGetContents,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString.contains(
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/contents/docs%2Freadme.md?"
          ),
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "contents", "docs/readme.md"),
          request.uri.paramsMap == Map("ref" -> "release/1.0"),
          request.body == NoBody,
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          built.retryable == true,
          decodeWith(built, backend).map(_.path) == Right(Some("docs/readme.md")),
          decodeWith(built, backend).map(_.content) == Right(Some("SGVsbG8=")),
          decodeWith(built, backend).map(_.links.flatMap(_.git)) ==
            Right(Some("https://gitea.example/api/v1/repos/o/r/git/blobs/def456"))
        )
      },
      test("keeps ordinary JSON request execution string-backed at the low-level boundary") {
        val built = GiteaRequests.currentUser(config)
        val response = """{"id":42,"login":"octo"}"""
        val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(response))

        assertTrue(
          headerOf(built, "Accept").contains("application/json"),
          headerOf(built, "Content-Type").isEmpty,
          decodeWith(built, backend).map(_.login) == Right(Some("octo")),
          decodeWith(built, backend).map(_.id) == Right(Some(42L))
        )
      },
      test("builds and decodes schema-traceable raw repository file request as bytes") {
        val bytes = Array[Byte](0, 1, 2, -1, 65, 10)
        val built = GiteaRequests.repoRawFile(
          config,
          "worx bend",
          "gitea/scala",
          "docs/readme.md",
          ContentsParams(ref = Some("release/1.0"))
        )
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(bytes))
        val decoded = decodeWith(built, backend)

        assertTrue(
          endpoint == GiteaEndpoints.repoGetRawFile,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString.contains(
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/raw/docs%2Freadme.md?"
          ),
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "raw", "docs/readme.md"),
          request.uri.paramsMap == Map("ref" -> "release/1.0"),
          request.body == NoBody,
          request.header("Accept").contains("application/octet-stream"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          built.retryable == true,
          decoded == Right(Chunk.fromArray(bytes))
        )
      },
      test("builds and decodes schema-traceable media repository file request as bytes") {
        val bytes = Array[Byte](10, 20, 30, -1)
        val built = GiteaRequests.repoMediaFile(
          config,
          "worx bend",
          "gitea/scala",
          "docs/readme.md",
          ContentsParams(ref = Some("release/1.0"))
        )
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(bytes))
        val decoded = decodeWith(built, backend)

        assertTrue(
          endpoint == GiteaEndpoints.repoGetRawFileOrLFS,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString.contains(
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/media/docs%2Freadme.md?"
          ),
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "media", "docs/readme.md"),
          request.uri.paramsMap == Map("ref" -> "release/1.0"),
          request.body == NoBody,
          request.header("Accept").contains("application/octet-stream"),
          request.header("Content-Type").isEmpty,
          built.retryable == true,
          decoded == Right(Chunk.fromArray(bytes))
        )
      },
      test("executes raw and media byte requests through GiteaRequestExecutor without string response decoding") {
        val rawBytes = Array[Byte](0, 1, 2, -1, 65, 10)
        val mediaBytes = Array[Byte](10, 20, 30, -1)
        val rawFile = GiteaRequests.repoRawFile(
          config,
          "worx bend",
          "gitea/scala",
          "docs/readme.md",
          ContentsParams(ref = Some("release/1.0"))
        )
        val mediaFile = GiteaRequests.repoMediaFile(
          config,
          "worx bend",
          "gitea/scala",
          "docs/readme.md",
          ContentsParams(ref = Some("release/1.0"))
        )
        val rawBackend =
          taskStub
            .whenRequestMatches { request =>
              request.method == Method.GET &&
              request.uri.path == List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "raw", "docs/readme.md") &&
              request.uri.paramsMap.get("ref").contains("release/1.0") &&
              request.header("Accept").contains("application/octet-stream")
            }
            .thenRespond(ResponseStub.adjust(rawBytes))
        val mediaBackend =
          taskStub
            .whenRequestMatches { request =>
              request.method == Method.GET &&
              request.uri.path == List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "media", "docs/readme.md") &&
              request.uri.paramsMap.get("ref").contains("release/1.0") &&
              request.header("Accept").contains("application/octet-stream")
            }
            .thenRespond(ResponseStub.adjust(mediaBytes))

        for
          rawResult <- new GiteaRequestExecutor(rawBackend, maxRetries = 0).send(rawFile)
          mediaResult <- new GiteaRequestExecutor(mediaBackend, maxRetries = 0).send(mediaFile)
        yield assertTrue(
          rawResult == Chunk.fromArray(rawBytes),
          mediaResult == Chunk.fromArray(mediaBytes)
        )
      },
      test("executes archive byte request through GiteaRequestExecutor without string response decoding") {
        val bytes = Array[Byte](31, -117, 8, 0, 0, 0)
        val archive = GiteaRequests.repoGetArchive(
          config,
          "worx bend",
          "gitea/scala",
          "refs/heads/main.tar.gz"
        )
        val backend =
          taskStub
            .whenRequestMatches { request =>
              request.method == Method.GET &&
              request.uri.path ==
                List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "archive", "refs/heads/main.tar.gz") &&
              request.uri.paramsMap.isEmpty &&
              request.header("Accept").contains("application/octet-stream")
            }
            .thenRespond(ResponseStub.adjust(bytes))

        for result <- new GiteaRequestExecutor(backend, maxRetries = 0).send(archive)
        yield assertTrue(result == Chunk.fromArray(bytes))
      },
      test("builds and decodes schema-traceable archive download request as bytes") {
        val bytes = Array[Byte](80, 75, 3, 4, 20, 0)
        val built = GiteaRequests.repoGetArchive(
          config,
          "worx bend",
          "gitea/scala",
          "main.zip"
        )
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(bytes))
        val decoded = decodeWith(built, backend)

        assertTrue(
          endpoint == GiteaEndpoints.repoGetArchive,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString.contains(
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/archive/main.zip"
          ),
          request.uri.path ==
            List("root", "api", "v1", "repos", "worx bend", "gitea/scala", "archive", "main.zip"),
          request.uri.paramsMap.isEmpty,
          request.body == NoBody,
          request.header("Accept").contains("application/octet-stream"),
          request.header("Authorization").contains("token secret"),
          request.header("User-Agent").contains("gitea4s-test"),
          request.header("X-Gitea-OTP").contains("123456"),
          request.header("Content-Type").isEmpty,
          built.retryable == true,
          decoded == Right(Chunk.fromArray(bytes))
        )
      },
      test("encodes repeated archive path query values") {
        val built = GiteaRequests.repoGetArchive(
          config,
          "owner",
          "repo",
          "main.zip",
          ArchiveParams(path = Chunk("src", "docs/readme.md"))
        )
        val request = built.request

        assertTrue(
          request.method == Method.GET,
          request.uri.path == List("root", "api", "v1", "repos", "owner", "repo", "archive", "main.zip"),
          request.uri.paramsSeq == Seq("path" -> "src", "path" -> "docs/readme.md"),
          request.body == NoBody,
          request.header("Accept").contains("application/octet-stream"),
          request.header("Content-Type").isEmpty,
          built.retryable == true
        )
      },
      test("encodes slash-containing archive values as one path segment") {
        val built = GiteaRequests.repoGetArchive(
          config,
          "owner",
          "repo",
          "refs/heads/main.tar.gz"
        )
        val request = built.request

        assertTrue(
          request.method == Method.GET,
          request.uri.toString.contains(
            "https://gitea.example/root/api/v1/repos/owner/repo/archive/refs%2Fheads%2Fmain.tar.gz"
          ),
          request.uri.path ==
            List("root", "api", "v1", "repos", "owner", "repo", "archive", "refs/heads/main.tar.gz"),
          request.uri.paramsMap.isEmpty,
          request.body == NoBody,
          request.header("Accept").contains("application/octet-stream"),
          request.header("Content-Type").isEmpty,
          built.retryable == true
        )
      },
      test("builds schema-traceable paginated repository pull request list request") {
        val params = PullRequestListParams(
          baseBranch = Some("main"),
          state = Some(PullRequestListState.All),
          sort = Some(PullRequestSort.RecentUpdate),
          milestone = Some(12),
          labels = Chunk(4, 5),
          poster = Some("alice"),
          page = Some(6),
          limit = Some(11)
        )
        val built = GiteaRequests.repoPullRequests(config, "worx bend", "gitea/scala", params)
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.repoListPullRequests,
          request.method == Method.GET,
          request.uri.toString.contains("/api/v1/repos/worx%20bend/gitea%2Fscala/pulls?"),
          request.uri.paramsSeq == Seq(
            "base_branch" -> "main",
            "state" -> "all",
            "sort" -> "recentupdate",
            "milestone" -> "12",
            "poster" -> "alice",
            "page" -> "6",
            "limit" -> "11",
            "labels" -> "4",
            "labels" -> "5"
          )
        )
      },
      test("builds and decodes schema-traceable pull request create and edit requests") {
        val dueDate = Instant.parse("2026-07-04T00:00:00Z")
        val createBody = CreatePullRequestOption(
          allowMaintainerEdit = Some(true),
          base = Some("main"),
          body = Some("Ready for review"),
          dueDate = Some(dueDate),
          head = Some("alice:feature/pr-create"),
          labels = Some(List(10L, 11L)),
          milestone = Some(12L),
          reviewers = Some(List("reviewer")),
          teamReviewers = Some(List("maintainers")),
          title = Some("Add pull request create API")
        )
        val editBody = EditPullRequestOption(
          allowMaintainerEdit = Some(false),
          base = Some("release/1.0"),
          body = Some("Updated description"),
          contentVersion = Some(9L),
          dueDate = Some(Instant.parse("2026-07-05T00:00:00Z")),
          labels = Some(List(20L, 21L)),
          milestone = Some(22L),
          state = Some(IssueState.Closed),
          title = Some("Retitle pull request"),
          unsetDueDate = Some(false)
        )
        val create = GiteaRequests.createPullRequest(config, "worx bend", "gitea/scala", createBody)
        val edit = GiteaRequests.editPullRequest(config, "worx bend", "gitea/scala", 88, editBody)
        val createBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""{"id":91,"number":88,"state":"open","title":"Add pull request create API"}""", StatusCode.Created)
          )
        val editBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""{"id":91,"number":88,"state":"closed","title":"Retitle pull request"}""", StatusCode.Created)
          )
        val createRequestBody =
          HttpSpecFixtures.stringBody(create.request)
        val editRequestBody =
          HttpSpecFixtures.stringBody(edit.request)

        assertTrue(
          create.endpoint == GiteaEndpoints.repoCreatePullRequest,
          create.endpoint.method == "POST",
          create.endpoint.operationId == "repoCreatePullRequest",
          create.endpoint.path == "/repos/{owner}/{repo}/pulls",
          create.endpoint.parameters.map(_.name) == List("owner", "repo", "body"),
          create.endpoint.response == "#/responses/PullRequest",
          methodOf(create) == Method.POST,
          uriOf(create).toString == "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls",
          headerOf(create, "Accept").contains("application/json"),
          headerOf(create, "Authorization").contains("token secret"),
          headerOf(create, "User-Agent").contains("gitea4s-test"),
          headerOf(create, "X-Gitea-OTP").contains("123456"),
          headerOf(create, "Content-Type").exists(_.startsWith("application/json")),
          createRequestBody ==
            """{"allow_maintainer_edit":true,"base":"main","body":"Ready for review","due_date":"2026-07-04T00:00:00Z","head":"alice:feature/pr-create","labels":[10,11],"milestone":12,"reviewers":["reviewer"],"team_reviewers":["maintainers"],"title":"Add pull request create API"}""",
          create.retryable == false,
          decodeWith(create, createBackend).map(_.number) == Right(Some(88L)),
          decodeWith(create, createBackend).map(_.state) == Right(Some(IssueState.Open)),
          edit.endpoint == GiteaEndpoints.repoEditPullRequest,
          edit.endpoint.method == "PATCH",
          edit.endpoint.operationId == "repoEditPullRequest",
          edit.endpoint.path == "/repos/{owner}/{repo}/pulls/{index}",
          edit.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "body"),
          edit.endpoint.response == "#/responses/PullRequest",
          methodOf(edit) == Method.PATCH,
          uriOf(edit).toString == "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/88",
          headerOf(edit, "Accept").contains("application/json"),
          headerOf(edit, "Authorization").contains("token secret"),
          headerOf(edit, "User-Agent").contains("gitea4s-test"),
          headerOf(edit, "X-Gitea-OTP").contains("123456"),
          headerOf(edit, "Content-Type").exists(_.startsWith("application/json")),
          editRequestBody ==
            """{"allow_maintainer_edit":false,"base":"release/1.0","body":"Updated description","content_version":9,"due_date":"2026-07-05T00:00:00Z","labels":[20,21],"milestone":22,"state":"closed","title":"Retitle pull request","unset_due_date":false}""",
          edit.retryable == false,
          decodeWith(edit, editBackend).map(_.title) == Right(Some("Retitle pull request")),
          decodeWith(edit, editBackend).map(_.state) == Right(Some(IssueState.Closed))
        )
      },
      test("builds schema-traceable repository pinned pull request list request") {
        val built = GiteaRequests.pinnedPullRequests(config, "worx bend", "gitea/scala")
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.repoListPinnedPullRequests,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/pinned",
          built.retryable == true
        )
      },
      test("maps documented pull request create and edit failures") {
        val forbiddenBody = """{"message":"forbidden"}"""
        val notFoundBody = """{"message":"missing pull request"}"""
        val conflictBody = """{"message":"pull request already exists"}"""
        val validationBody = """{"message":"invalid pull request"}"""
        val lockedBody = """{"message":"repository is archived"}"""
        val staleBody = "stale content version"
        val forbiddenBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(forbiddenBody, StatusCode.Forbidden))
        val notFoundBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(notFoundBody, StatusCode.NotFound))
        val conflictBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(conflictBody, StatusCode.Conflict))
        val validationBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(validationBody, StatusCode.UnprocessableEntity)
          )
        val lockedBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(lockedBody, StatusCode(423)))
        val preconditionBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(staleBody, StatusCode(412)))
        val create =
          GiteaRequests.createPullRequest(
            config,
            "owner",
            "repo",
            CreatePullRequestOption(base = Some("main"), head = Some("feature"), title = Some("Open PR"))
          )
        val edit =
          GiteaRequests.editPullRequest(
            config,
            "owner",
            "repo",
            77,
            EditPullRequestOption(contentVersion = Some(9L), title = Some("Retitle PR"))
          )

        assertTrue(
          decodeWith(create, forbiddenBackend) ==
            Left(GiteaError.Forbidden("forbidden", forbiddenBody)),
          decodeWith(create, notFoundBackend) ==
            Left(GiteaError.NotFound("missing pull request", notFoundBody)),
          decodeWith(create, conflictBackend) ==
            Left(GiteaError.Conflict("pull request already exists", conflictBody)),
          decodeWith(create, validationBackend) ==
            Left(GiteaError.UnprocessableEntity("invalid pull request", validationBody)),
          decodeWith(create, lockedBackend) ==
            Left(GiteaError.Locked("repository is archived", lockedBody)),
          decodeWith(edit, forbiddenBackend) ==
            Left(GiteaError.Forbidden("forbidden", forbiddenBody)),
          decodeWith(edit, notFoundBackend) ==
            Left(GiteaError.NotFound("missing pull request", notFoundBody)),
          decodeWith(edit, conflictBackend) ==
            Left(GiteaError.Conflict("pull request already exists", conflictBody)),
          decodeWith(edit, validationBackend) ==
            Left(GiteaError.UnprocessableEntity("invalid pull request", validationBody)),
          decodeWith(edit, preconditionBackend) ==
            Left(GiteaError.PreconditionFailed("Precondition Failed", staleBody))
        )
      },
      test("builds schema-traceable get repository pull request by base and head request") {
        val built =
          GiteaRequests.repoPullRequestByBaseHead(config, "worx bend", "gitea/scala", "main branch", "feature/slash")
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.repoGetPullRequestByBaseHead,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/main%20branch/feature%2Fslash",
          built.retryable == true
        )
      },
      test("builds schema-traceable get repository pull request request") {
        val built = GiteaRequests.repoPullRequest(config, "worx bend", "gitea/scala", 88)
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.repoGetPullRequest,
          request.method == Method.GET,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/88"
        )
      },
      test("builds and decodes schema-traceable pull request merge status request") {
        val built = GiteaRequests.repoPullRequestIsMerged(config, "worx bend", "gitea/scala", 88)
        val endpoint = built.endpoint
        val request = built.request
        val mergedBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust("", StatusCode.NoContent))
        val unmergedBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust("", StatusCode.NotFound))

        assertTrue(
          endpoint == GiteaEndpoints.repoPullRequestIsMerged,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/88/merge",
          request.header("Accept").contains("application/json"),
          built.retryable == true,
          decodeWith(built, mergedBackend) == Right(true),
          decodeWith(built, unmergedBackend) == Right(false)
        )
      },
      test("builds and decodes schema-traceable pull request merge request") {
        val body = MergePullRequestOption(
          mergeMethod = MergePullRequestMethod.Squash,
          mergeCommitId = Some("abc123"),
          mergeMessageField = Some("Squash commits"),
          mergeTitleField = Some("Add feature"),
          deleteBranchAfterMerge = Some(true),
          forceMerge = Some(false),
          headCommitId = Some("def456"),
          mergeWhenChecksSucceed = Some(true)
        )
        val built = GiteaRequests.mergePullRequest(config, "worx bend", "gitea/scala", 88, body)
        val endpoint = built.endpoint
        val request = built.request
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust("", StatusCode.Ok))
        val requestBody =
          HttpSpecFixtures.stringBody(request)

        assertTrue(
          endpoint == GiteaEndpoints.repoMergePullRequest,
          endpoint.method == "POST",
          request.method == Method.POST,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/88/merge",
          request.header("Accept").contains("application/json"),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          requestBody ==
            """{"do":"squash","merge_commit_id":"abc123","merge_message_field":"Squash commits","merge_title_field":"Add feature","delete_branch_after_merge":true,"force_merge":false,"head_commit_id":"def456","merge_when_checks_succeed":true}""",
          built.retryable == false,
          decodeWith(built, backend) == Right(())
        )
      },
      test("builds and decodes schema-traceable pull request merge/update lifecycle requests") {
        val cancel = GiteaRequests.cancelScheduledAutoMerge(config, "worx bend", "gitea/scala", 88)
        val update = GiteaRequests.updatePullRequest(config, "worx bend", "gitea/scala", 88, PullRequestUpdateStyle.Rebase)
        val cancelBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust("", StatusCode.NoContent))
        val updateBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust("", StatusCode.Ok))

        assertTrue(
          cancel.endpoint == GiteaEndpoints.repoCancelScheduledAutoMerge,
          cancel.endpoint.method == "DELETE",
          cancel.endpoint.operationId == "repoCancelScheduledAutoMerge",
          cancel.endpoint.path == "/repos/{owner}/{repo}/pulls/{index}/merge",
          cancel.endpoint.parameters.map(_.name) == List("owner", "repo", "index"),
          cancel.endpoint.response == "#/responses/empty",
          methodOf(cancel) == Method.DELETE,
          uriOf(cancel).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/88/merge",
          headerOf(cancel, "Accept").contains("application/json"),
          headerOf(cancel, "Content-Type").isEmpty,
          bodyOf(cancel) == NoBody,
          cancel.retryable == false,
          decodeWith(cancel, cancelBackend) == Right(()),
          update.endpoint == GiteaEndpoints.repoUpdatePullRequest,
          update.endpoint.method == "POST",
          update.endpoint.operationId == "repoUpdatePullRequest",
          update.endpoint.path == "/repos/{owner}/{repo}/pulls/{index}/update",
          update.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "style"),
          update.endpoint.response == "#/responses/empty",
          methodOf(update) == Method.POST,
          uriOf(update).toString.contains(
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/88/update?"
          ),
          uriOf(update).paramsMap == Map("style" -> "rebase"),
          headerOf(update, "Accept").contains("application/json"),
          headerOf(update, "Content-Type").isEmpty,
          bodyOf(update) == NoBody,
          update.retryable == false,
          decodeWith(update, updateBackend) == Right(()),
          PullRequestUpdateStyle.values.map(_.queryValue).toList == List("merge", "rebase")
        )
      },
      test("builds and decodes schema-traceable pull-review comment resolution requests") {
        val resolve = GiteaRequests.resolvePullReviewComment(config, "worx bend", "gitea/scala", 91)
        val unresolve = GiteaRequests.unresolvePullReviewComment(config, "worx bend", "gitea/scala", 91)
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust("", StatusCode.NoContent))

        assertTrue(
          resolve.endpoint == GiteaEndpoints.repoResolvePullReviewComment,
          resolve.endpoint.method == "POST",
          resolve.endpoint.operationId == "repoResolvePullReviewComment",
          resolve.endpoint.path == "/repos/{owner}/{repo}/pulls/comments/{id}/resolve",
          resolve.endpoint.parameters.map(_.name) == List("owner", "repo", "id"),
          resolve.endpoint.response == "#/responses/empty",
          methodOf(resolve) == Method.POST,
          uriOf(resolve).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/comments/91/resolve",
          headerOf(resolve, "Accept").contains("application/json"),
          headerOf(resolve, "Authorization").contains("token secret"),
          headerOf(resolve, "User-Agent").contains("gitea4s-test"),
          headerOf(resolve, "X-Gitea-OTP").contains("123456"),
          headerOf(resolve, "Content-Type").isEmpty,
          bodyOf(resolve) == NoBody,
          resolve.retryable == false,
          decodeWith(resolve, backend) == Right(()),
          unresolve.endpoint == GiteaEndpoints.repoUnresolvePullReviewComment,
          unresolve.endpoint.method == "POST",
          unresolve.endpoint.operationId == "repoUnresolvePullReviewComment",
          unresolve.endpoint.path == "/repos/{owner}/{repo}/pulls/comments/{id}/unresolve",
          unresolve.endpoint.parameters.map(_.name) == List("owner", "repo", "id"),
          unresolve.endpoint.response == "#/responses/empty",
          methodOf(unresolve) == Method.POST,
          uriOf(unresolve).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/comments/91/unresolve",
          headerOf(unresolve, "Accept").contains("application/json"),
          headerOf(unresolve, "Authorization").contains("token secret"),
          headerOf(unresolve, "User-Agent").contains("gitea4s-test"),
          headerOf(unresolve, "X-Gitea-OTP").contains("123456"),
          headerOf(unresolve, "Content-Type").isEmpty,
          bodyOf(unresolve) == NoBody,
          unresolve.retryable == false,
          decodeWith(unresolve, backend) == Right(())
        )
      },
      test("maps documented pull-review comment resolution failures") {
        val badRequestBody = """{"message":"invalid review comment"}"""
        val forbiddenBody = """{"message":"forbidden"}"""
        val notFoundBody = """{"message":"missing review comment"}"""
        val badRequestBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(badRequestBody, StatusCode.BadRequest))
        val forbiddenBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(forbiddenBody, StatusCode.Forbidden))
        val notFoundBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(notFoundBody, StatusCode.NotFound))
        val resolve = GiteaRequests.resolvePullReviewComment(config, "owner", "repo", 91)
        val unresolve = GiteaRequests.unresolvePullReviewComment(config, "owner", "repo", 91)

        assertTrue(
          decodeWith(resolve, badRequestBackend) ==
            Left(GiteaError.BadRequest("invalid review comment", badRequestBody)),
          decodeWith(resolve, forbiddenBackend) ==
            Left(GiteaError.Forbidden("forbidden", forbiddenBody)),
          decodeWith(unresolve, notFoundBackend) ==
            Left(GiteaError.NotFound("missing review comment", notFoundBody))
        )
      },
      test("maps documented pull request merge/update failures") {
        val forbiddenBody = """{"message":"forbidden"}"""
        val notFoundBody = """{"message":"missing pull request"}"""
        val methodNotAllowedBody = """{"message":"merge method is not allowed"}"""
        val conflictBody = """{"message":"merge conflict"}"""
        val validationBody = """{"message":"invalid update"}"""
        val lockedBody = """{"message":"repository is archived"}"""
        val forbiddenBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(forbiddenBody, StatusCode.Forbidden))
        val notFoundBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(notFoundBody, StatusCode.NotFound))
        val methodNotAllowedBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(methodNotAllowedBody, StatusCode(405)))
        val conflictBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(conflictBody, StatusCode.Conflict))
        val validationBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(validationBody, StatusCode.UnprocessableEntity)
          )
        val lockedBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(lockedBody, StatusCode(423)))
        val merge = GiteaRequests.mergePullRequest(
          config,
          "owner",
          "repo",
          77,
          MergePullRequestOption(MergePullRequestMethod.Merge)
        )
        val cancel = GiteaRequests.cancelScheduledAutoMerge(config, "owner", "repo", 77)
        val update = GiteaRequests.updatePullRequest(config, "owner", "repo", 77, PullRequestUpdateStyle.Merge)

        assertTrue(
          decodeWith(merge, forbiddenBackend) ==
            Left(GiteaError.Forbidden("forbidden", forbiddenBody)),
          decodeWith(cancel, notFoundBackend) ==
            Left(GiteaError.NotFound("missing pull request", notFoundBody)),
          decodeWith(merge, methodNotAllowedBackend) ==
            Left(GiteaError.MethodNotAllowed("merge method is not allowed", methodNotAllowedBody)),
          decodeWith(merge, conflictBackend) ==
            Left(GiteaError.Conflict("merge conflict", conflictBody)),
          decodeWith(update, validationBackend) ==
            Left(GiteaError.UnprocessableEntity("invalid update", validationBody)),
          decodeWith(update, lockedBackend) ==
            Left(GiteaError.Locked("repository is archived", lockedBody))
        )
      },
      test("builds and decodes schema-traceable pull review request creation and cancellation") {
        val body = PullReviewRequestOptions(
          reviewers = Some(List("alice", "bob")),
          teamReviewers = Some(List("maintainers"))
        )
        val create = GiteaRequests.createPullReviewRequests(config, "worx bend", "gitea/scala", 88, body)
        val delete = GiteaRequests.deletePullReviewRequests(config, "worx bend", "gitea/scala", 88, body)
        val createBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""[{"id":12,"state":"REQUEST_REVIEW","body":"review requested"}]""", StatusCode.Created)
          )
        val deleteBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust("", StatusCode.NoContent))

        val createBody =
          HttpSpecFixtures.stringBody(create.request)
        val deleteBody =
          HttpSpecFixtures.stringBody(delete.request)

        assertTrue(
          create.endpoint == GiteaEndpoints.repoCreatePullReviewRequests,
          create.endpoint.method == "POST",
          create.endpoint.operationId == "repoCreatePullReviewRequests",
          create.endpoint.path == "/repos/{owner}/{repo}/pulls/{index}/requested_reviewers",
          create.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "body"),
          create.endpoint.response == "#/responses/PullReviewList",
          methodOf(create) == Method.POST,
          uriOf(create).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/88/requested_reviewers",
          headerOf(create, "Content-Type").exists(_.startsWith("application/json")),
          createBody == """{"reviewers":["alice","bob"],"team_reviewers":["maintainers"]}""",
          create.retryable == false,
          decodeWith(create, createBackend).map(_.map(_.state)) ==
            Right(Chunk(Some(PullReviewState.RequestReview))),
          delete.endpoint == GiteaEndpoints.repoDeletePullReviewRequests,
          delete.endpoint.method == "DELETE",
          delete.endpoint.operationId == "repoDeletePullReviewRequests",
          delete.endpoint.path == "/repos/{owner}/{repo}/pulls/{index}/requested_reviewers",
          delete.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "body"),
          delete.endpoint.response == "#/responses/empty",
          methodOf(delete) == Method.DELETE,
          uriOf(delete).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/88/requested_reviewers",
          headerOf(delete, "Content-Type").exists(_.startsWith("application/json")),
          deleteBody == """{"reviewers":["alice","bob"],"team_reviewers":["maintainers"]}""",
          delete.retryable == false,
          decodeWith(delete, deleteBackend) == Right(())
        )
      },
      test("builds schema-traceable paginated pull request reviews request") {
        val built = GiteaRequests.repoPullReviews(config, "worx bend", "gitea/scala", 88, page = 3)
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.repoListPullReviews,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString.contains("/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/88/reviews?"),
          request.uri.paramsMap == Map("page" -> "3", "limit" -> "25"),
          built.retryable == true
        )
      },
      test("builds and decodes schema-traceable pull request review creation request") {
        val body = CreatePullReviewOptions(
          body = Some("Review summary"),
          comments = Some(
            List(
              CreatePullReviewComment(
                body = Some("Use the shared helper here"),
                newPosition = Some(14L),
                oldPosition = Some(0L),
                path = Some("src/Main.scala")
              )
            )
          ),
          commitId = Some("abc123"),
          event = Some(PullReviewState.Comment)
        )
        val built = GiteaRequests.createPullReview(config, "worx bend", "gitea/scala", 88, body)
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""{"id":12,"state":"COMMENT","body":"Review summary"}""")
          )
        val requestBody =
          HttpSpecFixtures.stringBody(built.request)

        assertTrue(
          built.endpoint == GiteaEndpoints.repoCreatePullReview,
          built.endpoint.method == "POST",
          methodOf(built) == Method.POST,
          uriOf(built).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/88/reviews",
          headerOf(built, "Content-Type").exists(_.startsWith("application/json")),
          requestBody ==
            """{"body":"Review summary","comments":[{"body":"Use the shared helper here","new_position":14,"old_position":0,"path":"src/Main.scala"}],"commit_id":"abc123","event":"COMMENT"}""",
          built.retryable == false,
          decodeWith(built, backend).map(_.state) == Right(Some(PullReviewState.Comment))
        )
      },
      test("builds schema-traceable pull request review detail and comments requests") {
        val review = GiteaRequests.repoPullReview(config, "worx bend", "gitea/scala", 88, 12)
        val comments = GiteaRequests.repoPullReviewComments(config, "worx bend", "gitea/scala", 88, 12)

        assertTrue(
          review.endpoint == GiteaEndpoints.repoGetPullReview,
          review.endpoint.method == "GET",
          review.endpoint.operationId == "repoGetPullReview",
          review.endpoint.path == "/repos/{owner}/{repo}/pulls/{index}/reviews/{id}",
          review.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "id"),
          review.endpoint.response == "#/responses/PullReview",
          methodOf(review) == Method.GET,
          uriOf(review).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/88/reviews/12",
          review.retryable == true,
          comments.endpoint == GiteaEndpoints.repoGetPullReviewComments,
          comments.endpoint.method == "GET",
          comments.endpoint.operationId == "repoGetPullReviewComments",
          comments.endpoint.path == "/repos/{owner}/{repo}/pulls/{index}/reviews/{id}/comments",
          comments.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "id"),
          comments.endpoint.response == "#/responses/PullReviewCommentList",
          methodOf(comments) == Method.GET,
          uriOf(comments).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/88/reviews/12/comments",
          comments.retryable == true
        )
      },
      test("builds and decodes schema-traceable pull request review submit and dismissal requests") {
        val submitBody = SubmitPullReviewOptions(body = Some("Looks good"), event = Some(PullReviewState.Approved))
        val dismissBody = DismissPullReviewOptions(message = Some("Superseded"), priors = Some(true))
        val submit = GiteaRequests.submitPullReview(config, "worx bend", "gitea/scala", 88, 12, submitBody)
        val dismiss = GiteaRequests.dismissPullReview(config, "worx bend", "gitea/scala", 88, 12, dismissBody)
        val undismiss = GiteaRequests.undismissPullReview(config, "worx bend", "gitea/scala", 88, 12)
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""{"id":12,"state":"APPROVED","dismissed":false}""")
          )
        val submitRequestBody =
          HttpSpecFixtures.stringBody(submit.request)
        val dismissRequestBody =
          HttpSpecFixtures.stringBody(dismiss.request)

        assertTrue(
          submit.endpoint == GiteaEndpoints.repoSubmitPullReview,
          submit.endpoint.method == "POST",
          submit.endpoint.operationId == "repoSubmitPullReview",
          submit.endpoint.path == "/repos/{owner}/{repo}/pulls/{index}/reviews/{id}",
          submit.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "id", "body"),
          submit.endpoint.response == "#/responses/PullReview",
          methodOf(submit) == Method.POST,
          uriOf(submit).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/88/reviews/12",
          headerOf(submit, "Content-Type").exists(_.startsWith("application/json")),
          submitRequestBody == """{"body":"Looks good","event":"APPROVED"}""",
          submit.retryable == false,
          decodeWith(submit, backend).map(_.state) == Right(Some(PullReviewState.Approved)),
          dismiss.endpoint == GiteaEndpoints.repoDismissPullReview,
          dismiss.endpoint.method == "POST",
          dismiss.endpoint.operationId == "repoDismissPullReview",
          dismiss.endpoint.path == "/repos/{owner}/{repo}/pulls/{index}/reviews/{id}/dismissals",
          dismiss.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "id", "body"),
          dismiss.endpoint.response == "#/responses/PullReview",
          methodOf(dismiss) == Method.POST,
          uriOf(dismiss).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/88/reviews/12/dismissals",
          headerOf(dismiss, "Content-Type").exists(_.startsWith("application/json")),
          dismissRequestBody == """{"message":"Superseded","priors":true}""",
          dismiss.retryable == false,
          decodeWith(dismiss, backend).map(_.state) == Right(Some(PullReviewState.Approved)),
          undismiss.endpoint == GiteaEndpoints.repoUnDismissPullReview,
          undismiss.endpoint.method == "POST",
          undismiss.endpoint.operationId == "repoUnDismissPullReview",
          undismiss.endpoint.path == "/repos/{owner}/{repo}/pulls/{index}/reviews/{id}/undismissals",
          undismiss.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "id"),
          undismiss.endpoint.response == "#/responses/PullReview",
          methodOf(undismiss) == Method.POST,
          uriOf(undismiss).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/88/reviews/12/undismissals",
          bodyOf(undismiss) == NoBody,
          undismiss.retryable == false,
          decodeWith(undismiss, backend).map(_.dismissed) == Right(Some(false))
        )
      },
      test("builds and decodes schema-traceable pull request review deletion request") {
        val built = GiteaRequests.deletePullReview(config, "worx bend", "gitea/scala", 88, 12)
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust("", StatusCode.NoContent))

        assertTrue(
          built.endpoint == GiteaEndpoints.repoDeletePullReview,
          built.endpoint.method == "DELETE",
          methodOf(built) == Method.DELETE,
          uriOf(built).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/88/reviews/12",
          built.retryable == false,
          decodeWith(built, backend) == Right(())
        )
      },
      test("builds schema-traceable pull request diff or patch request") {
        val built =
          GiteaRequests.repoPullRequestDiffOrPatch(
            config,
            "worx bend",
            "gitea/scala",
            88,
            PullRequestDiffType.Patch,
            binary = Some(true)
          )
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.repoDownloadPullDiffOrPatch,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString.contains("/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/88.patch?"),
          request.uri.paramsMap == Map("binary" -> "true"),
          request.header("Accept").contains("text/plain"),
          built.retryable == true
        )
      },
      test("builds schema-traceable paginated pull request files request") {
        val params = PullRequestFilesParams(
          skipTo = Some("src/Main.scala"),
          whitespace = Some(PullRequestFileWhitespace.IgnoreEol),
          page = Some(3),
          limit = Some(9)
        )
        val built = GiteaRequests.repoPullRequestFiles(config, "worx bend", "gitea/scala", 88, params)
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.repoGetPullRequestFiles,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString.contains("/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/88/files?"),
          request.uri.paramsMap == Map(
            "skip-to" -> "src/Main.scala",
            "whitespace" -> "ignore-eol",
            "page" -> "3",
            "limit" -> "9"
          ),
          built.retryable == true
        )
      },
      test("builds schema-traceable paginated pull request commits request") {
        val params = PullRequestCommitsParams(
          verification = Some(false),
          files = Some(true),
          page = Some(4),
          limit = Some(8)
        )
        val built = GiteaRequests.repoPullRequestCommits(config, "worx bend", "gitea/scala", 88, params)
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.repoGetPullRequestCommits,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString.contains("/api/v1/repos/worx%20bend/gitea%2Fscala/pulls/88/commits?"),
          request.uri.paramsMap == Map("page" -> "4", "limit" -> "8", "verification" -> "false", "files" -> "true"),
          built.retryable == true
        )
      },
      test("encodes issue list query parameters from typed params") {
        val params = IssueListParams(
          state = Some(IssueState.Open),
          labels = Chunk("bug", "api"),
          q = Some("json codec"),
          issueType = Some(IssueListType.Issues),
          milestones = Chunk("v1", "2"),
          createdBy = Some("alice"),
          page = Some(3),
          limit = Some(10)
        )

        val request = GiteaRequests.issues(config, "owner", "repo", params).request

        assertTrue(
          request.uri.toString.contains("/api/v1/repos/owner/repo/issues?"),
          request.uri.paramsMap == Map(
            "state" -> "open",
            "labels" -> "bug,api",
            "q" -> "json codec",
            "type" -> "issues",
            "milestones" -> "v1,2",
            "created_by" -> "alice",
            "page" -> "3",
            "limit" -> "10"
          )
        )
      },
      test("encodes IssueListState.All and lets listState override state") {
        val allOnly = GiteaRequests.issues(
          config,
          "owner",
          "repo",
          IssueListParams(listState = Some(IssueListState.All))
        ).request
        val overridden = GiteaRequests.issues(
          config,
          "owner",
          "repo",
          IssueListParams(state = Some(IssueState.Closed), listState = Some(IssueListState.All))
        ).request

        assertTrue(
          allOnly.uri.paramsMap.get("state").contains("all"),
          overridden.uri.paramsMap.get("state").contains("all")
        )
      },
      test("IssueListParams retains its twelve-argument JVM constructor, apply and copy") {
        val parameters = Array[Class[?]](
          classOf[Option[?]],
          classOf[Chunk[?]],
          classOf[Option[?]],
          classOf[Option[?]],
          classOf[Chunk[?]],
          classOf[Option[?]],
          classOf[Option[?]],
          classOf[Option[?]],
          classOf[Option[?]],
          classOf[Option[?]],
          classOf[Option[?]],
          classOf[Option[?]]
        )
        val constructor = classOf[IssueListParams].getConstructor(parameters*)
        val apply = IssueListParams.getClass.getMethod("apply", parameters*)
        val staticApply = classOf[IssueListParams].getMethod("apply", parameters*)
        val copy = classOf[IssueListParams].getMethod("copy", parameters*)
        val arguments = Array[AnyRef](
          Some(IssueState.Open),
          Chunk("bug"),
          Some("query"),
          Some(IssueListType.Issues),
          Chunk("v1"),
          None,
          None,
          Some("alice"),
          None,
          None,
          Some(Integer.valueOf(2)),
          Some(Integer.valueOf(25))
        )

        val constructed = constructor.newInstance(arguments*)
        val applied = apply.invoke(IssueListParams, arguments*).asInstanceOf[IssueListParams]
        val staticallyApplied = staticApply.invoke(null, arguments*).asInstanceOf[IssueListParams]
        val copied = copy.invoke(applied.copy(listState = Some(IssueListState.All)), arguments*).asInstanceOf[IssueListParams]

        assertTrue(
          constructed == applied,
          staticallyApplied == applied,
          applied.listState.isEmpty,
          copied.listState.contains(IssueListState.All)
        )
      },
      test("builds schema-traceable get issue request") {
        val built = GiteaRequests.issue(config, "worx bend", "gitea/scala", 99)
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.issueGetIssue,
          request.method == Method.GET,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99"
        )
      },
      test("builds schema-traceable repository pinned issues request") {
        val built = GiteaRequests.pinnedIssues(config, "worx bend", "gitea/scala")
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.repoListPinnedIssues,
          endpoint.method == "GET",
          request.method == Method.GET,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/pinned",
          built.retryable == true
        )
      },
      test("builds schema-traceable delete issue request") {
        val built = GiteaRequests.deleteIssue(config, "worx bend", "gitea/scala", 99)
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.issueDelete,
          endpoint.method == "DELETE",
          request.method == Method.DELETE,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99",
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("Content-Type").isEmpty,
          built.retryable == false
        )
      },
      test("builds schema-traceable issue pin management requests") {
        val pin = GiteaRequests.pinIssue(config, "worx bend", "gitea/scala", 99)
        val unpin = GiteaRequests.unpinIssue(config, "worx bend", "gitea/scala", 99)
        val move = GiteaRequests.moveIssuePin(config, "worx bend", "gitea/scala", 99, 2)

        assertTrue(
          pin.endpoint == GiteaEndpoints.pinIssue,
          pin.endpoint.method == "POST",
          pin.endpoint.operationId == "pinIssue",
          pin.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/pin",
          pin.endpoint.parameters.map(_.name) == List("owner", "repo", "index"),
          pin.endpoint.response == "#/responses/empty",
          methodOf(pin) == Method.POST,
          uriOf(pin).toString == "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/pin",
          headerOf(pin, "Content-Type").isEmpty,
          pin.retryable == false,
          unpin.endpoint == GiteaEndpoints.unpinIssue,
          unpin.endpoint.method == "DELETE",
          unpin.endpoint.operationId == "unpinIssue",
          unpin.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/pin",
          unpin.endpoint.parameters.map(_.name) == List("owner", "repo", "index"),
          unpin.endpoint.response == "#/responses/empty",
          methodOf(unpin) == Method.DELETE,
          uriOf(unpin).toString == "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/pin",
          headerOf(unpin, "Content-Type").isEmpty,
          unpin.retryable == false,
          move.endpoint == GiteaEndpoints.moveIssuePin,
          move.endpoint.method == "PATCH",
          move.endpoint.operationId == "moveIssuePin",
          move.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/pin/{position}",
          move.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "position"),
          move.endpoint.response == "#/responses/empty",
          methodOf(move) == Method.PATCH,
          uriOf(move).toString == "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/pin/2",
          headerOf(move, "Content-Type").isEmpty,
          move.retryable == false
        )
      },
      test("builds schema-traceable create issue request with JSON body") {
        val body = CreateIssue(
          title = "Implement POST",
          body = Some("Create typed issue"),
          dueDate = Some(Instant.parse("2026-07-01T00:00:00Z")),
          labels = Some(List(1L, 2L)),
          milestone = Some(3L)
        )
        val built = GiteaRequests.createIssue(config, "worx bend", "gitea/scala", body)
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.issueCreateIssue,
          endpoint.method == "POST",
          request.method == Method.POST,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues",
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          built.retryable == false,
          HttpSpecFixtures.jsonBody(request) == json(
            """{"body":"Create typed issue","due_date":"2026-07-01T00:00:00Z","labels":[1,2],"milestone":3,"title":"Implement POST"}"""
          )
        )
      },
      test("builds schema-traceable create issue comment request with JSON body") {
        val built =
          GiteaRequests.createIssueComment(
            config,
            "worx bend",
            "gitea/scala",
            99,
            CreateIssueComment("Looks good")
          )
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.issueCreateComment,
          endpoint.method == "POST",
          request.method == Method.POST,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/comments",
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          built.retryable == false,
          HttpSpecFixtures.jsonBody(request) == json("""{"body":"Looks good"}""")
        )
      },
      test("builds schema-traceable issue comment management requests") {
        val since = Instant.parse("2026-06-01T00:00:00Z")
        val before = Instant.parse("2026-06-18T00:00:00Z")
        val issueComments =
          GiteaRequests.issueComments(
            config,
            "worx bend",
            "gitea/scala",
            99,
            IssueCommentListParams(since = Some(since), before = Some(before))
          )
        val repoComments =
          GiteaRequests.repoIssueComments(
            config,
            "worx bend",
            "gitea/scala",
            RepositoryCommentListParams(since = Some(since), before = Some(before), page = Some(2), limit = Some(9))
          )
        val getComment = GiteaRequests.issueComment(config, "worx bend", "gitea/scala", 30)
        val editComment =
          GiteaRequests.editIssueComment(
            config,
            "worx bend",
            "gitea/scala",
            30,
            EditIssueComment("Updated")
          )
        val deleteComment = GiteaRequests.deleteIssueComment(config, "worx bend", "gitea/scala", 30)

        assertTrue(
          issueComments.endpoint == GiteaEndpoints.issueGetComments,
          issueComments.endpoint.method == "GET",
          issueComments.endpoint.operationId == "issueGetComments",
          issueComments.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/comments",
          issueComments.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "since", "before"),
          issueComments.endpoint.response == "#/responses/CommentList",
          methodOf(issueComments) == Method.GET,
          uriOf(issueComments).toString.contains(
            "/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/comments?"
          ),
          uriOf(issueComments).paramsMap == Map("since" -> "2026-06-01T00:00:00Z", "before" -> "2026-06-18T00:00:00Z"),
          issueComments.retryable == true,
          repoComments.endpoint == GiteaEndpoints.issueGetRepoComments,
          repoComments.endpoint.method == "GET",
          repoComments.endpoint.operationId == "issueGetRepoComments",
          repoComments.endpoint.path == "/repos/{owner}/{repo}/issues/comments",
          repoComments.endpoint.parameters.map(_.name) == List("owner", "repo", "since", "before", "page", "limit"),
          repoComments.endpoint.response == "#/responses/CommentList",
          methodOf(repoComments) == Method.GET,
          uriOf(repoComments).toString.contains("/api/v1/repos/worx%20bend/gitea%2Fscala/issues/comments?"),
          uriOf(repoComments).paramsMap == Map(
            "since" -> "2026-06-01T00:00:00Z",
            "before" -> "2026-06-18T00:00:00Z",
            "page" -> "2",
            "limit" -> "9"
          ),
          repoComments.retryable == true,
          getComment.endpoint == GiteaEndpoints.issueGetComment,
          getComment.endpoint.method == "GET",
          getComment.endpoint.operationId == "issueGetComment",
          getComment.endpoint.path == "/repos/{owner}/{repo}/issues/comments/{id}",
          getComment.endpoint.response == "#/responses/Comment",
          methodOf(getComment) == Method.GET,
          uriOf(getComment).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/comments/30",
          getComment.retryable == true,
          editComment.endpoint == GiteaEndpoints.issueEditComment,
          editComment.endpoint.method == "PATCH",
          editComment.endpoint.operationId == "issueEditComment",
          editComment.endpoint.path == "/repos/{owner}/{repo}/issues/comments/{id}",
          editComment.endpoint.parameters.map(_.name) == List("owner", "repo", "id", "body"),
          editComment.endpoint.response == "#/responses/Comment",
          methodOf(editComment) == Method.PATCH,
          headerOf(editComment, "Content-Type").exists(_.startsWith("application/json")),
          editComment.retryable == false,
          HttpSpecFixtures.jsonBody(editComment.request) == json("""{"body":"Updated"}"""),
          deleteComment.endpoint == GiteaEndpoints.issueDeleteComment,
          deleteComment.endpoint.method == "DELETE",
          deleteComment.endpoint.operationId == "issueDeleteComment",
          deleteComment.endpoint.path == "/repos/{owner}/{repo}/issues/comments/{id}",
          deleteComment.endpoint.parameters.map(_.name) == List("owner", "repo", "id"),
          deleteComment.endpoint.response == "#/responses/empty",
          methodOf(deleteComment) == Method.DELETE,
          uriOf(deleteComment).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/comments/30",
          deleteComment.retryable == false
        )
      },
      test("builds schema-traceable issue comment reaction requests") {
        val body = EditReactionOption(content = "+1")
        val list = GiteaRequests.issueCommentReactions(config, "worx bend", "gitea/scala", 30)
        val add = GiteaRequests.postIssueCommentReaction(config, "worx bend", "gitea/scala", 30, body)
        val remove = GiteaRequests.deleteIssueCommentReaction(config, "worx bend", "gitea/scala", 30, body)

        assertTrue(
          list.endpoint == GiteaEndpoints.issueGetCommentReactions,
          list.endpoint.method == "GET",
          list.endpoint.operationId == "issueGetCommentReactions",
          list.endpoint.path == "/repos/{owner}/{repo}/issues/comments/{id}/reactions",
          list.endpoint.parameters.map(_.name) == List("owner", "repo", "id"),
          list.endpoint.response == "#/responses/ReactionList",
          methodOf(list) == Method.GET,
          uriOf(list).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/comments/30/reactions",
          list.retryable == true,
          add.endpoint == GiteaEndpoints.issuePostCommentReaction,
          add.endpoint.method == "POST",
          add.endpoint.operationId == "issuePostCommentReaction",
          add.endpoint.parameters.map(_.name) == List("owner", "repo", "id", "content"),
          add.endpoint.response == "#/responses/Reaction",
          methodOf(add) == Method.POST,
          headerOf(add, "Content-Type").exists(_.startsWith("application/json")),
          add.retryable == false,
          HttpSpecFixtures.jsonBody(add.request) == json("""{"content":"+1"}"""),
          remove.endpoint == GiteaEndpoints.issueDeleteCommentReaction,
          remove.endpoint.method == "DELETE",
          remove.endpoint.operationId == "issueDeleteCommentReaction",
          remove.endpoint.path == "/repos/{owner}/{repo}/issues/comments/{id}/reactions",
          methodOf(remove) == Method.DELETE,
          headerOf(remove, "Content-Type").exists(_.startsWith("application/json")),
          remove.retryable == false,
          HttpSpecFixtures.jsonBody(remove.request) == json("""{"content":"+1"}""")
        )
      },
      test("builds schema-traceable issue label requests") {
        val get = GiteaRequests.issueLabels(config, "worx bend", "gitea/scala", 99)
        val replace =
          GiteaRequests.replaceIssueLabels(
            config,
            "worx bend",
            "gitea/scala",
            99,
            IssueLabelsOption(List(1L, 2L))
          )
        val add =
          GiteaRequests.addIssueLabels(
            config,
            "worx bend",
            "gitea/scala",
            99,
            IssueLabelsOption(List(3L))
          )
        val clear = GiteaRequests.clearIssueLabels(config, "worx bend", "gitea/scala", 99)
        val remove = GiteaRequests.removeIssueLabel(config, "worx bend", "gitea/scala", 99, 3)

        assertTrue(
          get.endpoint == GiteaEndpoints.issueGetLabels,
          get.endpoint.operationId == "issueGetLabels",
          get.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/labels",
          get.endpoint.parameters.map(_.name) == List("owner", "repo", "index"),
          get.endpoint.response == "#/responses/LabelList",
          methodOf(get) == Method.GET,
          uriOf(get).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/labels",
          get.retryable == true,
          replace.endpoint == GiteaEndpoints.issueReplaceLabels,
          methodOf(replace) == Method.PUT,
          headerOf(replace, "Content-Type").exists(_.startsWith("application/json")),
          replace.retryable == false,
          HttpSpecFixtures.jsonBody(replace.request) == json("""{"labels":[1,2]}"""),
          add.endpoint == GiteaEndpoints.issueAddLabel,
          methodOf(add) == Method.POST,
          headerOf(add, "Content-Type").exists(_.startsWith("application/json")),
          add.retryable == false,
          HttpSpecFixtures.jsonBody(add.request) == json("""{"labels":[3]}"""),
          clear.endpoint == GiteaEndpoints.issueClearLabels,
          methodOf(clear) == Method.DELETE,
          uriOf(clear).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/labels",
          clear.retryable == false,
          remove.endpoint == GiteaEndpoints.issueRemoveLabel,
          methodOf(remove) == Method.DELETE,
          uriOf(remove).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/labels/3",
          remove.retryable == false
        )
      },
      test("builds schema-traceable issue lock and unlock requests") {
        val lock =
          GiteaRequests.lockIssue(
            config,
            "worx bend",
            "gitea/scala",
            99,
            LockIssueOption(lockReason = Some("resolved"))
          )
        val unlock = GiteaRequests.unlockIssue(config, "worx bend", "gitea/scala", 99)

        assertTrue(
          lock.endpoint == GiteaEndpoints.issueLockIssue,
          lock.endpoint.method == "PUT",
          lock.endpoint.operationId == "issueLockIssue",
          lock.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/lock",
          lock.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "body"),
          lock.endpoint.response == "#/responses/empty",
          methodOf(lock) == Method.PUT,
          uriOf(lock).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/lock",
          headerOf(lock, "Content-Type").exists(_.startsWith("application/json")),
          lock.retryable == false,
          HttpSpecFixtures.jsonBody(lock.request) == json("""{"lock_reason":"resolved"}"""),
          unlock.endpoint == GiteaEndpoints.issueUnlockIssue,
          unlock.endpoint.method == "DELETE",
          unlock.endpoint.operationId == "issueUnlockIssue",
          unlock.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/lock",
          unlock.endpoint.parameters.map(_.name) == List("owner", "repo", "index"),
          unlock.endpoint.response == "#/responses/empty",
          methodOf(unlock) == Method.DELETE,
          uriOf(unlock).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/lock",
          unlock.retryable == false
        )
      },
      test("builds schema-traceable issue deadline request with JSON body") {
        val built =
          GiteaRequests.editIssueDeadline(
            config,
            "worx bend",
            "gitea/scala",
            99,
            EditDeadlineOption(dueDate = Some(Instant.parse("2026-07-03T00:00:00Z")))
          )
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.issueEditIssueDeadline,
          endpoint.method == "POST",
          request.method == Method.POST,
          request.uri.toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/deadline",
          request.header("Content-Type").exists(_.startsWith("application/json")),
          built.retryable == false,
          HttpSpecFixtures.jsonBody(request) == json("""{"due_date":"2026-07-03T00:00:00Z"}""")
        )
      },
      test("builds schema-traceable issue blocking and dependency requests") {
        val body = IssueMeta(index = 13L, owner = Some("other"), repo = Some("project"))
        val blocks = GiteaRequests.issueBlocks(config, "worx bend", "gitea/scala", 99, page = 2)
        val block = GiteaRequests.createIssueBlocking(config, "worx bend", "gitea/scala", 99, body)
        val unblock = GiteaRequests.removeIssueBlocking(config, "worx bend", "gitea/scala", 99, IssueMeta(13L))
        val dependencies = GiteaRequests.issueDependencies(config, "worx bend", "gitea/scala", 99, page = 3)
        val addDependency = GiteaRequests.createIssueDependency(config, "worx bend", "gitea/scala", 99, body)
        val removeDependency =
          GiteaRequests.removeIssueDependency(config, "worx bend", "gitea/scala", 99, IssueMeta(13L))

        assertTrue(
          blocks.endpoint == GiteaEndpoints.issueListBlocks,
          blocks.endpoint.operationId == "issueListBlocks",
          blocks.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/blocks",
          blocks.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "page", "limit"),
          blocks.endpoint.response == "#/responses/IssueList",
          methodOf(blocks) == Method.GET,
          uriOf(blocks).toString.contains(
            "/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/blocks?"
          ),
          uriOf(blocks).paramsMap == Map("page" -> "2", "limit" -> "25"),
          blocks.retryable == true,
          block.endpoint == GiteaEndpoints.issueCreateIssueBlocking,
          block.endpoint.method == "POST",
          block.endpoint.operationId == "issueCreateIssueBlocking",
          block.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "body"),
          block.endpoint.response == "#/responses/Issue",
          methodOf(block) == Method.POST,
          uriOf(block).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/blocks",
          headerOf(block, "Content-Type").exists(_.startsWith("application/json")),
          block.retryable == false,
          HttpSpecFixtures.jsonBody(block.request) == json("""{"index":13,"owner":"other","repo":"project"}"""),
          unblock.endpoint == GiteaEndpoints.issueRemoveIssueBlocking,
          unblock.endpoint.method == "DELETE",
          unblock.endpoint.operationId == "issueRemoveIssueBlocking",
          unblock.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/blocks",
          methodOf(unblock) == Method.DELETE,
          headerOf(unblock, "Content-Type").exists(_.startsWith("application/json")),
          unblock.retryable == false,
          HttpSpecFixtures.jsonBody(unblock.request) == json("""{"index":13}"""),
          dependencies.endpoint == GiteaEndpoints.issueListIssueDependencies,
          dependencies.endpoint.operationId == "issueListIssueDependencies",
          dependencies.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/dependencies",
          dependencies.endpoint.response == "#/responses/IssueList",
          methodOf(dependencies) == Method.GET,
          uriOf(dependencies).toString.contains(
            "/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/dependencies?"
          ),
          uriOf(dependencies).paramsMap == Map("page" -> "3", "limit" -> "25"),
          dependencies.retryable == true,
          addDependency.endpoint == GiteaEndpoints.issueCreateIssueDependencies,
          addDependency.endpoint.operationId == "issueCreateIssueDependencies",
          methodOf(addDependency) == Method.POST,
          uriOf(addDependency).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/dependencies",
          headerOf(addDependency, "Content-Type").exists(_.startsWith("application/json")),
          addDependency.retryable == false,
          removeDependency.endpoint == GiteaEndpoints.issueRemoveIssueDependencies,
          removeDependency.endpoint.operationId == "issueRemoveIssueDependencies",
          methodOf(removeDependency) == Method.DELETE,
          headerOf(removeDependency, "Content-Type").exists(_.startsWith("application/json")),
          removeDependency.retryable == false
        )
      },
      test("builds schema-traceable issue reaction requests") {
        val body = EditReactionOption(content = "heart")
        val list = GiteaRequests.issueReactions(config, "worx bend", "gitea/scala", 99, page = 4)
        val add = GiteaRequests.postIssueReaction(config, "worx bend", "gitea/scala", 99, body)
        val remove = GiteaRequests.deleteIssueReaction(config, "worx bend", "gitea/scala", 99, body)

        assertTrue(
          list.endpoint == GiteaEndpoints.issueGetIssueReactions,
          list.endpoint.method == "GET",
          list.endpoint.operationId == "issueGetIssueReactions",
          list.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/reactions",
          list.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "page", "limit"),
          list.endpoint.response == "#/responses/ReactionList",
          methodOf(list) == Method.GET,
          uriOf(list).toString.contains(
            "/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/reactions?"
          ),
          uriOf(list).paramsMap == Map("page" -> "4", "limit" -> "25"),
          list.retryable == true,
          add.endpoint == GiteaEndpoints.issuePostIssueReaction,
          add.endpoint.method == "POST",
          add.endpoint.operationId == "issuePostIssueReaction",
          add.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "content"),
          add.endpoint.response == "#/responses/Reaction",
          methodOf(add) == Method.POST,
          headerOf(add, "Content-Type").exists(_.startsWith("application/json")),
          add.retryable == false,
          HttpSpecFixtures.jsonBody(add.request) == json("""{"content":"heart"}"""),
          remove.endpoint == GiteaEndpoints.issueDeleteIssueReaction,
          remove.endpoint.method == "DELETE",
          remove.endpoint.operationId == "issueDeleteIssueReaction",
          remove.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/reactions",
          methodOf(remove) == Method.DELETE,
          headerOf(remove, "Content-Type").exists(_.startsWith("application/json")),
          remove.retryable == false,
          HttpSpecFixtures.jsonBody(remove.request) == json("""{"content":"heart"}""")
        )
      },
      test("builds schema-traceable issue subscription requests") {
        val list = GiteaRequests.issueSubscriptions(config, "worx bend", "gitea/scala", 99, page = 5)
        val check = GiteaRequests.issueSubscription(config, "worx bend", "gitea/scala", 99)
        val add = GiteaRequests.addIssueSubscription(config, "worx bend", "gitea/scala", 99, "space user/slash")
        val remove = GiteaRequests.deleteIssueSubscription(config, "worx bend", "gitea/scala", 99, "space user/slash")

        assertTrue(
          list.endpoint == GiteaEndpoints.issueSubscriptions,
          list.endpoint.method == "GET",
          list.endpoint.operationId == "issueSubscriptions",
          list.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/subscriptions",
          list.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "page", "limit"),
          list.endpoint.response == "#/responses/UserList",
          methodOf(list) == Method.GET,
          uriOf(list).toString.contains(
            "/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/subscriptions?"
          ),
          uriOf(list).paramsMap == Map("page" -> "5", "limit" -> "25"),
          list.retryable == true,
          check.endpoint == GiteaEndpoints.issueCheckSubscription,
          check.endpoint.method == "GET",
          check.endpoint.operationId == "issueCheckSubscription",
          check.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/subscriptions/check",
          check.endpoint.parameters.map(_.name) == List("owner", "repo", "index"),
          check.endpoint.response == "#/responses/WatchInfo",
          methodOf(check) == Method.GET,
          uriOf(check).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/subscriptions/check",
          check.retryable == true,
          add.endpoint == GiteaEndpoints.issueAddSubscription,
          add.endpoint.method == "PUT",
          add.endpoint.operationId == "issueAddSubscription",
          add.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/subscriptions/{user}",
          add.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "user"),
          add.endpoint.response == "#/responses/empty",
          methodOf(add) == Method.PUT,
          uriOf(add).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/subscriptions/space%20user%2Fslash",
          add.retryable == false,
          remove.endpoint == GiteaEndpoints.issueDeleteSubscription,
          remove.endpoint.method == "DELETE",
          remove.endpoint.operationId == "issueDeleteSubscription",
          remove.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/subscriptions/{user}",
          methodOf(remove) == Method.DELETE,
          uriOf(remove).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/subscriptions/space%20user%2Fslash",
          remove.retryable == false
        )
      },
      test("builds schema-traceable issue tracked-time requests") {
        val since = Instant.parse("2026-06-01T00:00:00Z")
        val before = Instant.parse("2026-06-18T00:00:00Z")
        val list =
          GiteaRequests.issueTrackedTimes(
            config,
            "worx bend",
            "gitea/scala",
            99,
            IssueTrackedTimeListParams(
              user = Some("octo"),
              since = Some(since),
              before = Some(before),
              page = Some(6),
              limit = Some(7)
            )
          )
        val add =
          GiteaRequests.addIssueTrackedTime(
            config,
            "worx bend",
            "gitea/scala",
            99,
            AddTimeOption(time = 3600L, created = Some(since), userName = Some("octo"))
          )
        val reset = GiteaRequests.resetIssueTrackedTime(config, "worx bend", "gitea/scala", 99)
        val remove = GiteaRequests.deleteIssueTrackedTime(config, "worx bend", "gitea/scala", 99, 44)

        assertTrue(
          list.endpoint == GiteaEndpoints.issueTrackedTimes,
          list.endpoint.method == "GET",
          list.endpoint.operationId == "issueTrackedTimes",
          list.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/times",
          list.endpoint.parameters.map(_.name) ==
            List("owner", "repo", "index", "user", "since", "before", "page", "limit"),
          list.endpoint.response == "#/responses/TrackedTimeList",
          methodOf(list) == Method.GET,
          uriOf(list).toString.contains(
            "/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/times?"
          ),
          uriOf(list).paramsMap == Map(
            "user" -> "octo",
            "since" -> "2026-06-01T00:00:00Z",
            "before" -> "2026-06-18T00:00:00Z",
            "page" -> "6",
            "limit" -> "7"
          ),
          list.retryable == true,
          add.endpoint == GiteaEndpoints.issueAddTime,
          add.endpoint.method == "POST",
          add.endpoint.operationId == "issueAddTime",
          add.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "body"),
          add.endpoint.response == "#/responses/TrackedTime",
          methodOf(add) == Method.POST,
          uriOf(add).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/times",
          headerOf(add, "Content-Type").exists(_.startsWith("application/json")),
          add.retryable == false,
          HttpSpecFixtures.jsonBody(add.request) == json("""{"created":"2026-06-01T00:00:00Z","time":3600,"user_name":"octo"}"""),
          reset.endpoint == GiteaEndpoints.issueResetTime,
          reset.endpoint.method == "DELETE",
          reset.endpoint.operationId == "issueResetTime",
          reset.endpoint.response == "#/responses/empty",
          methodOf(reset) == Method.DELETE,
          uriOf(reset).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/times",
          reset.retryable == false,
          remove.endpoint == GiteaEndpoints.issueDeleteTime,
          remove.endpoint.method == "DELETE",
          remove.endpoint.operationId == "issueDeleteTime",
          remove.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/times/{id}",
          remove.endpoint.parameters.map(_.name) == List("owner", "repo", "index", "id"),
          remove.endpoint.response == "#/responses/empty",
          methodOf(remove) == Method.DELETE,
          uriOf(remove).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/times/44",
          remove.retryable == false
        )
      },
      test("builds schema-traceable issue stopwatch requests") {
        val start = GiteaRequests.startIssueStopwatch(config, "worx bend", "gitea/scala", 99)
        val stop = GiteaRequests.stopIssueStopwatch(config, "worx bend", "gitea/scala", 99)
        val remove = GiteaRequests.deleteIssueStopwatch(config, "worx bend", "gitea/scala", 99)

        assertTrue(
          start.endpoint == GiteaEndpoints.issueStartStopWatch,
          start.endpoint.method == "POST",
          start.endpoint.operationId == "issueStartStopWatch",
          start.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/stopwatch/start",
          start.endpoint.parameters.map(_.name) == List("owner", "repo", "index"),
          start.endpoint.response == "#/responses/empty",
          methodOf(start) == Method.POST,
          uriOf(start).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/stopwatch/start",
          headerOf(start, "Content-Type").isEmpty,
          start.retryable == false,
          stop.endpoint == GiteaEndpoints.issueStopStopWatch,
          stop.endpoint.method == "POST",
          stop.endpoint.operationId == "issueStopStopWatch",
          stop.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/stopwatch/stop",
          methodOf(stop) == Method.POST,
          uriOf(stop).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/stopwatch/stop",
          stop.retryable == false,
          remove.endpoint == GiteaEndpoints.issueDeleteStopWatch,
          remove.endpoint.method == "DELETE",
          remove.endpoint.operationId == "issueDeleteStopWatch",
          remove.endpoint.path == "/repos/{owner}/{repo}/issues/{index}/stopwatch/delete",
          methodOf(remove) == Method.DELETE,
          uriOf(remove).toString ==
            "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99/stopwatch/delete",
          remove.retryable == false
        )
      },
      test("builds schema-traceable paginated current-user stopwatch request") {
        val built = GiteaRequests.userStopwatches(config, page = 4)

        assertTrue(
          built.endpoint == GiteaEndpoints.userGetStopWatches,
          built.endpoint.method == "GET",
          methodOf(built) == Method.GET,
          uriOf(built).toString.contains("/api/v1/user/stopwatches?"),
          uriOf(built).paramsMap == Map("page" -> "4", "limit" -> "25"),
          built.retryable == true
        )
      },
      test("builds paginated follower and following list requests") {
        val followers = GiteaRequests.userFollowers(config, "space user/slash", page = 2)
        val following = GiteaRequests.userFollowing(config, "space user/slash", page = 3)

        assertTrue(
          followers.endpoint == GiteaEndpoints.userListFollowers,
          followers.endpoint.operationId == "userListFollowers",
          uriOf(followers).toString.contains("/api/v1/users/space%20user%2Fslash/followers?"),
          uriOf(followers).paramsMap == Map("page" -> "2", "limit" -> "25"),
          following.endpoint == GiteaEndpoints.userListFollowing,
          following.endpoint.operationId == "userListFollowing",
          uriOf(following).toString.contains("/api/v1/users/space%20user%2Fslash/following?"),
          uriOf(following).paramsMap == Map("page" -> "3", "limit" -> "25")
        )
      },
      test("builds schema-traceable user search request") {
        val built =
          GiteaRequests.userSearch(config, UserSearchParams(q = Some("space user"), page = Some(2), limit = Some(5)))
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.userSearch,
          request.method == Method.GET,
          request.uri.toString.contains("/api/v1/users/search?"),
          request.uri.paramsMap == Map("q" -> "space user", "page" -> "2", "limit" -> "5")
        )
      },
      test("escapes query delimiters in a user search term on the wire") {
        val request = GiteaRequests.userSearch(config, UserSearchParams(q = Some("a&b=c+d#e"))).request

        assertTrue(
          request.uri.toString == "https://gitea.example/root/api/v1/users/search?q=a%26b%3Dc%2Bd%23e&page=1&limit=25",
          request.uri.paramsMap == Map("q" -> "a&b=c+d#e", "page" -> "1", "limit" -> "25")
        )
      },
      test("builds schema-traceable notification list request with filters") {
        val params = NotificationListParams(
          all = Some(true),
          statusTypes = Chunk(NotificationStatusType.Unread, NotificationStatusType.Pinned),
          subjectTypes = Chunk(NotificationSubjectType.Issue, NotificationSubjectType.Repository),
          since = Some(Instant.parse("2026-06-01T00:00:00Z")),
          before = Some(Instant.parse("2026-06-18T00:00:00Z")),
          page = Some(3),
          limit = Some(9)
        )
        val built = GiteaRequests.notifications(config, params)
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.notifyGetList,
          request.method == Method.GET,
          request.uri.toString.contains("/api/v1/notifications?"),
          request.uri.paramsSeq == Seq(
            "all" -> "true",
            "since" -> "2026-06-01T00:00:00Z",
            "before" -> "2026-06-18T00:00:00Z",
            "page" -> "3",
            "limit" -> "9",
            "status-types" -> "unread",
            "status-types" -> "pinned",
            "subject-type" -> "issue",
            "subject-type" -> "repository"
          )
        )
      },
      test("builds schema-traceable notification count and thread requests") {
        val count = GiteaRequests.notificationCount(config)
        val thread = GiteaRequests.notificationThread(config, "thread id/slash")

        assertTrue(
          count.endpoint == GiteaEndpoints.notifyNewAvailable,
          count.endpoint.operationId == "notifyNewAvailable",
          count.endpoint.path == "/notifications/new",
          count.endpoint.response == "#/responses/NotificationCount",
          methodOf(count) == Method.GET,
          uriOf(count).toString == "https://gitea.example/root/api/v1/notifications/new",
          thread.endpoint == GiteaEndpoints.notifyGetThread,
          thread.endpoint.operationId == "notifyGetThread",
          thread.endpoint.path == "/notifications/threads/{id}",
          thread.endpoint.parameters.map(_.name) == List("id"),
          thread.endpoint.response == "#/responses/NotificationThread",
          methodOf(thread) == Method.GET,
          uriOf(thread).toString ==
            "https://gitea.example/root/api/v1/notifications/threads/thread%20id%2Fslash"
        )
      },
      test("adds JSON content type only when a JSON body is attached") {
        val base = basicRequest.get(uri"https://gitea.example/root/api/v1/user").response(asStringAlways)
        val withBody = GiteaRequests.withJsonBody(config, base, """{"name":"repo"}""")

        assertTrue(
          base.header("Content-Type").isEmpty,
          withBody.header("Content-Type").exists(_.startsWith("application/json")),
          HttpSpecFixtures.stringBody(withBody) == """{"name":"repo"}"""
        )
      },
      test("withJsonBody stops following redirects when a one-time password is configured") {
        val base = basicRequest.get(uri"https://gitea.example/root/api/v1/user").response(asStringAlways)
        val withOtp = GiteaRequests.withJsonBody(otpConfig, base, "{}")

        assertTrue(
          !withOtp.options.followRedirects,
          withOtp.header("X-Gitea-OTP").contains("123456")
        )
      },
      test("withJsonBody keeps the incoming redirect setting without a one-time password") {
        val base = basicRequest.get(uri"https://gitea.example/root/api/v1/user").response(asStringAlways)
        val following = GiteaRequests.withJsonBody(noOtpConfig, base, "{}")
        val notFollowing = GiteaRequests.withJsonBody(noOtpConfig, base.followRedirects(false), "{}")

        assertTrue(following.options.followRedirects, !notFollowing.options.followRedirects)
      },
      test("withJsonBody stops following redirects when the request carries an X-Gitea-OTP header") {
        val base = basicRequest
          .post(uri"https://gitea.example/root/api/v1/user/repos")
          .header("X-Gitea-OTP", "123456")
          .response(asStringAlways)
        val lowercaseBase = basicRequest
          .post(uri"https://gitea.example/root/api/v1/user/repos")
          .header("x-gitea-otp", "654321")
          .response(asStringAlways)

        val built = GiteaRequests.withJsonBody(noOtpConfig, base, "{}")
        val lowercaseBuilt = GiteaRequests.withJsonBody(noOtpConfig, lowercaseBase, "{}")

        assertTrue(
          !built.options.followRedirects,
          built.header("X-Gitea-OTP").contains("123456"),
          !lowercaseBuilt.options.followRedirects,
          lowercaseBuilt.header("x-gitea-otp").contains("654321")
        )
      },
      test("withJsonBody strips URI userinfo before attaching body and headers") {
        val base = basicRequest
          .post(uri"https://alice:hunter2@gitea.example/root/api/v1/user/repos")
          .response(asStringAlways)
        val built = GiteaRequests.withJsonBody(noOtpConfig, base, """{"name":"repo"}""")

        assertTrue(
          built.uri.authority.flatMap(_.userInfo).isEmpty,
          !built.uri.toString.contains("hunter2"),
          built.uri.toString == "https://gitea.example/root/api/v1/user/repos",
          built.header("Content-Type").exists(_.startsWith("application/json")),
          HttpSpecFixtures.stringBody(built) == """{"name":"repo"}"""
        )
      },
      test("withJsonBody strips URI userinfo and fragment while preserving query parameters") {
        val userInfoAndFragment = basicRequest
          .post(uri"https://alice:hunter2@gitea.example/root/api/v1/user/repos?dry_run=true#access_token=secret")
          .response(asStringAlways)
        val fragmentOnly = basicRequest
          .post(uri"https://gitea.example/root/api/v1/user/repos?dry_run=true#access_token=secret")
          .response(asStringAlways)

        val builtUserInfoAndFragment = GiteaRequests.withJsonBody(noOtpConfig, userInfoAndFragment, """{"name":"repo"}""")
        val builtFragmentOnly = GiteaRequests.withJsonBody(noOtpConfig, fragmentOnly, """{"name":"repo"}""")

        assertTrue(
          builtUserInfoAndFragment.uri.authority.flatMap(_.userInfo).isEmpty,
          builtUserInfoAndFragment.uri.fragmentSegment.isEmpty,
          !builtUserInfoAndFragment.uri.toString.contains("hunter2"),
          !builtUserInfoAndFragment.uri.toString.contains("access_token"),
          builtUserInfoAndFragment.uri.toString == "https://gitea.example/root/api/v1/user/repos?dry_run=true",
          builtUserInfoAndFragment.uri.paramsMap == Map("dry_run" -> "true"),
          builtUserInfoAndFragment.header("Content-Type").exists(_.startsWith("application/json")),
          HttpSpecFixtures.stringBody(builtUserInfoAndFragment) == """{"name":"repo"}""",
          builtFragmentOnly.uri.fragmentSegment.isEmpty,
          !builtFragmentOnly.uri.toString.contains("access_token"),
          builtFragmentOnly.uri.toString == "https://gitea.example/root/api/v1/user/repos?dry_run=true",
          builtFragmentOnly.uri.paramsMap == Map("dry_run" -> "true")
        )
      },
      test("builds schema-traceable edit issue request with JSON body") {
        val body = EditIssue(
          title = Some("Retitle"),
          body = Some("Updated body"),
          contentVersion = Some(2L),
          state = Some(IssueState.Closed),
          unsetDueDate = Some(true)
        )
        val built = GiteaRequests.editIssue(config, "worx bend", "gitea/scala", 99, body)
        val endpoint = built.endpoint
        val request = built.request

        assertTrue(
          endpoint == GiteaEndpoints.issueEditIssue,
          endpoint.method == "PATCH",
          request.method == Method.PATCH,
          request.uri.toString == "https://gitea.example/root/api/v1/repos/worx%20bend/gitea%2Fscala/issues/99",
          request.header("Accept").contains("application/json"),
          request.header("Authorization").contains("token secret"),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          built.retryable == false,
          HttpSpecFixtures.jsonBody(request) == json(
            """{"body":"Updated body","content_version":2,"state":"closed","title":"Retitle","unset_due_date":true}"""
          )
        )
      },
      test("decodes a successful user response through BackendStub") {
        val response = """{"id":42,"login":"octo"}"""
        val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(response))
        val built = GiteaRequests.currentUser(config)

        assertTrue(
          decodeWith(built, backend).map(_.login) == Right(Some("octo")),
          decodeWith(built, backend).map(_.id) == Right(Some(42L))
        )
      },
      test("decodes a successful organization response through BackendStub") {
        val response = """{"id":9,"name":"platform","full_name":"Platform Team"}"""
        val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(response))
        val built = GiteaRequests.organization(config, "platform")

        assertTrue(
          decodeWith(built, backend).map(_.id) == Right(Some(9L)),
          decodeWith(built, backend).map(_.name) == Right(Some("platform")),
          decodeWith(built, backend).map(_.fullName) == Right(Some("Platform Team"))
        )
      },
      test("decodes paginated issue list response and pagination headers") {
        val response = """[{"id":1,"number":7,"state":"open","title":"First"}]"""
        val headers = List(Header("x-total-count", "31"))
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(response, StatusCode.Ok, headers))
        val built = GiteaRequests.issues(config, "owner", "repo")

        assertTrue(
          decodeWith(built, backend).map(_.data.headOption.flatMap(_.number)) == Right(Some(7L)),
          decodeWith(built, backend).map(_.totalCount) == Right(Some(31L)),
          decodeWith(built, backend).map(_.page) == Right(1),
          decodeWith(built, backend).map(_.pageSize) == Right(25),
          decodeWith(built, backend).map(_.hasNext) == Right(true)
        )
      },
      test("decodes pinned issues and new pin allowed responses") {
        val pinnedBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""[{"id":1,"number":10,"title":"pinned"}]""")
          )
        val allowedBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""{"issues":true,"pull_requests":false}""")
          )
        val pinnedRequest = GiteaRequests.pinnedIssues(config, "owner", "repo")
        val allowedRequest = GiteaRequests.repoNewPinAllowed(config, "owner", "repo")
        val pinned = decodeWith(pinnedRequest, pinnedBackend)
        val allowed = decodeWith(allowedRequest, allowedBackend)

        assertTrue(
          pinned.map(_.headOption.flatMap(_.title)) == Right(Some("pinned")),
          allowed == Right(NewIssuePinsAllowed(issues = Some(true), pullRequests = Some(false)))
        )
      },
      test("decodes a created issue response") {
        val response = """{"id":77,"number":12,"state":"open","title":"Created"}"""
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(response, StatusCode.Created))
        val built = GiteaRequests.createIssue(config, "owner", "repo", CreateIssue(title = "Created"))

        assertTrue(
          decodeWith(built, backend).map(_.id) == Right(Some(77L)),
          decodeWith(built, backend).map(_.number) == Right(Some(12L)),
          decodeWith(built, backend).map(_.title) == Right(Some("Created"))
        )
      },
      test("decodes an edited issue response") {
        val response = """{"id":77,"number":12,"state":"closed","title":"Retitle"}"""
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(response, StatusCode.Created))
        val built =
          GiteaRequests.editIssue(config, "owner", "repo", 12, EditIssue(title = Some("Retitle")))

        assertTrue(
          decodeWith(built, backend).map(_.id) == Right(Some(77L)),
          decodeWith(built, backend).map(_.number) == Right(Some(12L)),
          decodeWith(built, backend).map(_.state) == Right(Some(IssueState.Closed)),
          decodeWith(built, backend).map(_.title) == Right(Some("Retitle"))
        )
      },
      test("decodes issue label list and empty label mutation responses") {
        val labelResponse = """[{"id":1,"name":"kind/api"},{"id":2,"name":"status/ready"}]"""
        val emptyResponse = ""
        val backend =
          BackendStub.synchronous
            .whenRequestMatches(_.method == Method.GET)
            .thenRespond(ResponseStub.adjust(labelResponse))
            .whenRequestMatches(_.method == Method.DELETE)
            .thenRespond(ResponseStub.adjust(emptyResponse, StatusCode.NoContent))
        val labels = GiteaRequests.issueLabels(config, "owner", "repo", 12)
        val clear = GiteaRequests.clearIssueLabels(config, "owner", "repo", 12)

        assertTrue(
          decodeWith(labels, backend).map(_.map(_.name)) ==
            Right(Chunk(Some("kind/api"), Some("status/ready"))),
          decodeWith(clear, backend) == Right(())
        )
      },
      test("decodes empty issue lock and unlock responses") {
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust("", StatusCode.NoContent))
        val lock = GiteaRequests.lockIssue(config, "owner", "repo", 12, LockIssueOption(Some("resolved")))
        val unlock = GiteaRequests.unlockIssue(config, "owner", "repo", 12)

        assertTrue(
          decodeWith(lock, backend) == Right(()),
          decodeWith(unlock, backend) == Right(())
        )
      },
      test("decodes edited issue deadline responses") {
        val due = Instant.parse("2026-07-03T00:00:00Z")
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""{"due_date":"2026-07-03T00:00:00Z"}""", StatusCode.Created)
          )
        val built =
          GiteaRequests.editIssueDeadline(config, "owner", "repo", 12, EditDeadlineOption(Some(due)))

        assertTrue(
          decodeWith(built, backend) == Right(IssueDeadline(Some(due)))
        )
      },
      test("decodes issue blocking and dependency responses") {
        val listResponse = """[{"id":1,"number":13,"title":"Blocked"}]"""
        val issueResponse = """{"id":2,"number":99,"title":"Root"}"""
        val headers = List(Header("x-total-count", "1"))
        val backend =
          BackendStub.synchronous
            .whenRequestMatches(_.method == Method.GET)
            .thenRespond(ResponseStub.adjust(listResponse, StatusCode.Ok, headers))
            .whenRequestMatches(_.method == Method.POST)
            .thenRespond(ResponseStub.adjust(issueResponse, StatusCode.Created))
            .whenRequestMatches(_.method == Method.DELETE)
            .thenRespond(ResponseStub.adjust(issueResponse, StatusCode.Ok))
        val blocks = GiteaRequests.issueBlocks(config, "owner", "repo", 99)
        val dependencies = GiteaRequests.issueDependencies(config, "owner", "repo", 99)
        val block = GiteaRequests.createIssueBlocking(config, "owner", "repo", 99, IssueMeta(13L))
        val removeDependency = GiteaRequests.removeIssueDependency(config, "owner", "repo", 99, IssueMeta(13L))

        assertTrue(
          decodeWith(blocks, backend).map(_.data.headOption.flatMap(_.number)) == Right(Some(13L)),
          decodeWith(dependencies, backend).map(_.totalCount) == Right(Some(1L)),
          decodeWith(block, backend).map(_.number) == Right(Some(99L)),
          decodeWith(removeDependency, backend).map(_.title) == Right(Some("Root"))
        )
      },
      test("decodes issue and comment reaction responses") {
        val listResponse = """[{"content":"+1","user":{"id":42,"login":"octo"}}]"""
        val reactionResponse = """{"content":"heart","created_at":"2026-06-18T09:00:00Z"}"""
        val headers = List(Header("x-total-count", "1"))
        val backend =
          BackendStub.synchronous
            .whenRequestMatches(request => request.method == Method.GET && request.uri.paramsMap.contains("page"))
            .thenRespond(ResponseStub.adjust(listResponse, StatusCode.Ok, headers))
            .whenRequestMatches(_.method == Method.GET)
            .thenRespond(ResponseStub.adjust(listResponse))
            .whenRequestMatches(_.method == Method.POST)
            .thenRespond(ResponseStub.adjust(reactionResponse, StatusCode.Created))
            .whenRequestMatches(_.method == Method.DELETE)
            .thenRespond(ResponseStub.adjust("", StatusCode.NoContent))
        val issueReactions = GiteaRequests.issueReactions(config, "owner", "repo", 99)
        val commentReactions = GiteaRequests.issueCommentReactions(config, "owner", "repo", 30)
        val add = GiteaRequests.postIssueReaction(config, "owner", "repo", 99, EditReactionOption("heart"))
        val remove = GiteaRequests.deleteIssueCommentReaction(config, "owner", "repo", 30, EditReactionOption("+1"))

        assertTrue(
          decodeWith(issueReactions, backend).map(_.data.headOption.flatMap(_.content)) ==
            Right(Some("+1")),
          decodeWith(issueReactions, backend).map(_.totalCount) == Right(Some(1L)),
          decodeWith(commentReactions, backend).map(_.headOption.flatMap(_.content)) ==
            Right(Some("+1")),
          decodeWith(add, backend).map(_.content) == Right(Some("heart")),
          decodeWith(remove, backend) == Right(())
        )
      },
      test("decodes issue subscription responses") {
        val userListResponse = """[{"id":42,"login":"octo"}]"""
        val watchResponse =
          """{
            |  "created_at": "2026-06-18T10:00:00Z",
            |  "ignored": false,
            |  "repository_url": "https://gitea.example/api/v1/repos/owner/repo",
            |  "subscribed": true,
            |  "url": "https://gitea.example/api/v1/repos/owner/repo/subscription"
            |}""".stripMargin
        val headers = List(Header("x-total-count", "1"))
        val backend =
          BackendStub.synchronous
            .whenRequestMatches(_.uri.path.endsWith(List("subscriptions", "check")))
            .thenRespond(ResponseStub.adjust(watchResponse))
            .whenRequestMatches(_.method == Method.GET)
            .thenRespond(ResponseStub.adjust(userListResponse, StatusCode.Ok, headers))
            .whenRequestMatches(_.method == Method.PUT)
            .thenRespond(ResponseStub.adjust("", StatusCode.Created))
            .whenRequestMatches(_.method == Method.DELETE)
            .thenRespond(ResponseStub.adjust("", StatusCode.Ok))
        val list = GiteaRequests.issueSubscriptions(config, "owner", "repo", 99)
        val check = GiteaRequests.issueSubscription(config, "owner", "repo", 99)
        val add = GiteaRequests.addIssueSubscription(config, "owner", "repo", 99, "octo")
        val remove = GiteaRequests.deleteIssueSubscription(config, "owner", "repo", 99, "octo")

        assertTrue(
          decodeWith(list, backend).map(_.data.headOption.flatMap(_.login)) == Right(Some("octo")),
          decodeWith(list, backend).map(_.totalCount) == Right(Some(1L)),
          decodeWith(check, backend).map(_.subscribed) == Right(Some(true)),
          decodeWith(check, backend).map(_.createdAt) ==
            Right(Some(Instant.parse("2026-06-18T10:00:00Z"))),
          decodeWith(add, backend) == Right(()),
          decodeWith(remove, backend) == Right(())
        )
      },
      test("decodes issue tracked-time responses") {
        val listResponse = """[{"id":44,"time":3600,"user_name":"octo","issue":{"number":12}}]"""
        val trackedTimeResponse = """{"id":45,"time":1800,"user_name":"octo"}"""
        val headers = List(Header("x-total-count", "1"))
        val backend =
          BackendStub.synchronous
            .whenRequestMatches(_.method == Method.GET)
            .thenRespond(ResponseStub.adjust(listResponse, StatusCode.Ok, headers))
            .whenRequestMatches(_.method == Method.POST)
            .thenRespond(ResponseStub.adjust(trackedTimeResponse, StatusCode.Ok))
            .whenRequestMatches(_.method == Method.DELETE)
            .thenRespond(ResponseStub.adjust("", StatusCode.NoContent))
        val list = GiteaRequests.issueTrackedTimes(config, "owner", "repo", 99)
        val add = GiteaRequests.addIssueTrackedTime(config, "owner", "repo", 99, AddTimeOption(1800L))
        val reset = GiteaRequests.resetIssueTrackedTime(config, "owner", "repo", 99)
        val remove = GiteaRequests.deleteIssueTrackedTime(config, "owner", "repo", 99, 44)

        assertTrue(
          decodeWith(list, backend).map(_.data.headOption.flatMap(_.id)) == Right(Some(44L)),
          decodeWith(list, backend).map(_.data.headOption.flatMap(_.issue.flatMap(_.number))) ==
            Right(Some(12L)),
          decodeWith(list, backend).map(_.totalCount) == Right(Some(1L)),
          decodeWith(add, backend).map(_.time) == Right(Some(1800L)),
          decodeWith(reset, backend) == Right(()),
          decodeWith(remove, backend) == Right(())
        )
      },
      test("decodes stopwatch responses") {
        val stopwatchListResponse =
          """[{"created":"2026-06-18T10:30:00Z","issue_index":12,"repo_name":"gitea4s","seconds":3723}]"""
        val headers = List(Header("x-total-count", "1"))
        val backend =
          BackendStub.synchronous
            .whenRequestMatches(_.method == Method.GET)
            .thenRespond(ResponseStub.adjust(stopwatchListResponse, StatusCode.Ok, headers))
            .whenRequestMatches(_.method == Method.POST)
            .thenRespond(ResponseStub.adjust("", StatusCode.Created))
            .whenRequestMatches(_.method == Method.DELETE)
            .thenRespond(ResponseStub.adjust("", StatusCode.NoContent))
        val list = GiteaRequests.userStopwatches(config)
        val start = GiteaRequests.startIssueStopwatch(config, "owner", "repo", 99)
        val stop = GiteaRequests.stopIssueStopwatch(config, "owner", "repo", 99)
        val remove = GiteaRequests.deleteIssueStopwatch(config, "owner", "repo", 99)

        assertTrue(
          decodeWith(list, backend).map(_.data.headOption.flatMap(_.issueIndex)) == Right(Some(12L)),
          decodeWith(list, backend).map(_.data.headOption.flatMap(_.seconds)) == Right(Some(3723L)),
          decodeWith(list, backend).map(_.totalCount) == Right(Some(1L)),
          decodeWith(start, backend) == Right(()),
          decodeWith(stop, backend) == Right(()),
          decodeWith(remove, backend) == Right(())
        )
      },
      test("decodes single issue and paginated user list responses") {
        val issueResponse = """{"id":1,"number":7,"state":"open","title":"First"}"""
        val userListResponse = """[{"id":2,"login":"alice"}]"""
        val orgMembersResponse = """[{"id":4,"login":"member"}]"""
        val orgPublicMembersResponse = """[{"id":5,"login":"public-member"}]"""
        val userSearchResponse = """{"ok":true,"data":[{"id":3,"login":"search-hit"}]}"""
        val backend =
          BackendStub.synchronous
            .whenRequestMatches(_.uri.path.endsWith(List("issues", "7")))
            .thenRespond(ResponseStub.adjust(issueResponse))
            .whenRequestMatches(_.uri.path.endsWith(List("followers")))
            .thenRespond(ResponseStub.adjust(userListResponse, StatusCode.Ok, List(Header("x-total-count", "1"))))
            .whenRequestMatches(_.uri.path.endsWith(List("orgs", "platform", "members")))
            .thenRespond(ResponseStub.adjust(orgMembersResponse, StatusCode.Ok, List(Header("x-total-count", "1"))))
            .whenRequestMatches(_.uri.path.endsWith(List("orgs", "platform", "public_members")))
            .thenRespond(
              ResponseStub.adjust(orgPublicMembersResponse, StatusCode.Ok, List(Header("x-total-count", "1")))
            )
            .whenRequestMatches(_.uri.path.endsWith(List("users", "search")))
            .thenRespond(ResponseStub.adjust(userSearchResponse, StatusCode.Ok, List(Header("x-total-count", "1"))))
        val issue = GiteaRequests.issue(config, "owner", "repo", 7)
        val followers = GiteaRequests.userFollowers(config, "octo")
        val orgMembers = GiteaRequests.organizationMembers(config, "platform")
        val orgPublicMembers = GiteaRequests.organizationPublicMembers(config, "platform")
        val search = GiteaRequests.userSearch(config, UserSearchParams(q = Some("search")))

        assertTrue(
          decodeWith(issue, backend).map(_.number) == Right(Some(7L)),
          decodeWith(followers, backend).map(_.data.headOption.flatMap(_.login)) ==
            Right(Some("alice")),
          decodeWith(followers, backend).map(_.hasNext) == Right(false),
          decodeWith(orgMembers, backend).map(_.data.headOption.flatMap(_.login)) ==
            Right(Some("member")),
          decodeWith(orgMembers, backend).map(_.hasNext) == Right(false),
          decodeWith(orgPublicMembers, backend).map(_.data.headOption.flatMap(_.login)) ==
            Right(Some("public-member")),
          decodeWith(orgPublicMembers, backend).map(_.hasNext) == Right(false),
          decodeWith(search, backend).map(_.data.headOption.flatMap(_.login)) ==
            Right(Some("search-hit")),
          decodeWith(search, backend).map(_.hasNext) == Right(false)
        )
      },
      test("decodes paginated repository list, topic names, branch, and tag responses") {
        val repoListResponse = """[{"id":10,"name":"api"},{"id":11,"name":"client"}]"""
        val orgRepoListResponse = """[{"id":12,"name":"org-api"},{"id":13,"name":"org-client"}]"""
        val topicsResponse = """{"topics":["scala","zio"]}"""
        val branchListResponse = """[{"name":"main","protected":true},{"name":"release"}]"""
        val tagListResponse = """[{"name":"v1.0.0"},{"name":"v1.1.0"}]"""
        val releaseListResponse =
          """[{"id":20,"tag_name":"v1.0.0","name":"First"},{"id":21,"tag_name":"v1.1.0","name":"Second"}]"""
        val releaseResponse = """{"id":20,"tag_name":"v1.0.0","name":"First"}"""
        val pullRequestListResponse =
          """[{"id":30,"number":1,"state":"open","title":"First"},{"id":31,"number":2,"state":"closed","title":"Second"}]"""
        val pullRequestResponse = """{"id":31,"number":2,"state":"closed","title":"Second"}"""
        val pullReviewListResponse =
          """[{"id":50,"state":"APPROVED","body":"Looks good","comments_count":2,"user":{"login":"reviewer"}}]"""
        val backend =
          BackendStub.synchronous
            .whenRequestMatches(_.uri.path.endsWith(List("users", "octo", "repos")))
            .thenRespond(ResponseStub.adjust(repoListResponse, StatusCode.Ok, List(Header("x-total-count", "2"))))
            .whenRequestMatches(_.uri.path.endsWith(List("orgs", "platform", "repos")))
            .thenRespond(ResponseStub.adjust(orgRepoListResponse, StatusCode.Ok, List(Header("x-total-count", "2"))))
            .whenRequestMatches(_.uri.path.endsWith(List("repos", "octo", "api", "topics")))
            .thenRespond(ResponseStub.adjust(topicsResponse, StatusCode.Ok, List(Header("x-total-count", "2"))))
            .whenRequestMatches(_.uri.path.endsWith(List("repos", "octo", "api", "branches")))
            .thenRespond(ResponseStub.adjust(branchListResponse, StatusCode.Ok, List(Header("x-total-count", "2"))))
            .whenRequestMatches(_.uri.path.endsWith(List("repos", "octo", "api", "tags")))
            .thenRespond(ResponseStub.adjust(tagListResponse, StatusCode.Ok, List(Header("x-total-count", "2"))))
            .whenRequestMatches(_.uri.path.endsWith(List("repos", "octo", "api", "releases")))
            .thenRespond(ResponseStub.adjust(releaseListResponse, StatusCode.Ok, List(Header("x-total-count", "2"))))
            .whenRequestMatches(_.uri.path.endsWith(List("repos", "octo", "api", "releases", "20")))
            .thenRespond(ResponseStub.adjust(releaseResponse))
            .whenRequestMatches { request =>
              request.method == Method.GET &&
                request.uri.path.endsWith(List("repos", "octo", "api", "pulls"))
            }
            .thenRespond(
              ResponseStub.adjust(pullRequestListResponse, StatusCode.Ok, List(Header("x-total-count", "2")))
            )
            .whenRequestMatches { request =>
              request.method == Method.POST &&
                request.uri.path.endsWith(List("repos", "octo", "api", "pulls"))
            }
            .thenRespond(ResponseStub.adjust("""{"id":32,"number":3,"state":"open","title":"Created"}""", StatusCode.Created))
            .whenRequestMatches { request =>
              request.method == Method.PATCH &&
                request.uri.path.endsWith(List("repos", "octo", "api", "pulls", "2"))
            }
            .thenRespond(ResponseStub.adjust("""{"id":31,"number":2,"state":"closed","title":"Retitled"}""", StatusCode.Created))
            .whenRequestMatches { request =>
              request.method == Method.GET &&
                request.uri.path.endsWith(List("repos", "octo", "api", "pulls", "2"))
            }
            .thenRespond(ResponseStub.adjust(pullRequestResponse))
            .whenRequestMatches { request =>
              request.method == Method.POST &&
                request.uri.path.endsWith(List("repos", "octo", "api", "pulls", "2", "requested_reviewers"))
            }
            .thenRespond(ResponseStub.adjust("""[{"id":12,"state":"REQUEST_REVIEW"}]""", StatusCode.Created))
            .whenRequestMatches { request =>
              request.method == Method.DELETE &&
                request.uri.path.endsWith(List("repos", "octo", "api", "pulls", "2", "requested_reviewers"))
            }
            .thenRespond(ResponseStub.adjust("", StatusCode.NoContent))
            .whenRequestMatches { request =>
              request.method == Method.POST &&
                request.uri.path.endsWith(List("repos", "octo", "api", "pulls", "2", "reviews"))
            }
            .thenRespond(ResponseStub.adjust("""{"id":13,"state":"COMMENT","body":"Pending notes"}"""))
            .whenRequestMatches { request =>
              request.method == Method.GET &&
                request.uri.path.endsWith(List("repos", "octo", "api", "pulls", "2", "reviews"))
            }
            .thenRespond(
              ResponseStub.adjust(pullReviewListResponse, StatusCode.Ok, List(Header("x-total-count", "1")))
            )
            .whenRequestMatches { request =>
              request.method == Method.POST &&
                request.uri.path.endsWith(List("repos", "octo", "api", "pulls", "2", "reviews", "10"))
            }
            .thenRespond(ResponseStub.adjust("""{"id":10,"state":"APPROVED","body":"Looks good"}"""))
            .whenRequestMatches { request =>
              request.method == Method.GET &&
                request.uri.path.endsWith(List("repos", "octo", "api", "pulls", "2", "reviews", "10"))
            }
            .thenRespond(ResponseStub.adjust("""{"id":10,"state":"APPROVED","body":"Looks good"}"""))
            .whenRequestMatches(
              _.uri.path.endsWith(List("repos", "octo", "api", "pulls", "2", "reviews", "10", "dismissals"))
            )
            .thenRespond(ResponseStub.adjust("""{"id":10,"state":"APPROVED","dismissed":true}"""))
            .whenRequestMatches(
              _.uri.path.endsWith(List("repos", "octo", "api", "pulls", "2", "reviews", "10", "undismissals"))
            )
            .thenRespond(ResponseStub.adjust("""{"id":10,"state":"APPROVED","dismissed":false}"""))
            .whenRequestMatches(
              _.uri.path.endsWith(List("repos", "octo", "api", "pulls", "2", "reviews", "10", "comments"))
            )
            .thenRespond(
              ResponseStub.adjust("""[{"id":11,"body":"Please update docs","path":"README.md","position":7}]""")
            )
            .whenRequestMatches(_.uri.path.endsWith(List("repos", "octo", "api", "pulls", "2.diff")))
            .thenRespond(ResponseStub.adjust("diff --git a/README.md b/README.md"))
            .whenRequestMatches(_.uri.path.endsWith(List("repos", "octo", "api", "pulls", "2", "files")))
            .thenRespond(
              ResponseStub.adjust(
                """[{"filename":"src/Main.scala","status":"modified","additions":4,"deletions":1}]""",
                StatusCode.Ok,
                List(Header("x-total-count", "1"))
              )
            )
            .whenRequestMatches(_.uri.path.endsWith(List("repos", "octo", "api", "pulls", "2", "commits")))
            .thenRespond(
              ResponseStub.adjust(
                """[{"sha":"abc123","commit":{"message":"Implement commits"},"stats":{"total":7}}]""",
                StatusCode.Ok,
                List(Header("x-total-count", "1"))
              )
            )
            .whenRequestMatches(_.uri.path.endsWith(List("repos", "octo", "api", "pulls", "pinned")))
            .thenRespond(ResponseStub.adjust("""[{"id":3,"number":3,"title":"Pinned"}]"""))
        val repos = GiteaRequests.userRepos(config, "octo")
        val orgRepos = GiteaRequests.organizationRepos(config, "platform")
        val topics = GiteaRequests.repoTopics(config, "octo", "api")
        val branches = GiteaRequests.repoBranches(config, "octo", "api")
        val tags = GiteaRequests.repoTags(config, "octo", "api")
        val releases = GiteaRequests.repoReleases(config, "octo", "api")
        val release = GiteaRequests.repoRelease(config, "octo", "api", 20)
        val pullRequests = GiteaRequests.repoPullRequests(config, "octo", "api")
        val pinnedPullRequests = GiteaRequests.pinnedPullRequests(config, "octo", "api")
        val pullRequest = GiteaRequests.repoPullRequest(config, "octo", "api", 2)
        val createPullRequest =
          GiteaRequests.createPullRequest(
            config,
            "octo",
            "api",
            CreatePullRequestOption(base = Some("main"), head = Some("feature"), title = Some("Created"))
          )
        val editPullRequest =
          GiteaRequests.editPullRequest(
            config,
            "octo",
            "api",
            2,
            EditPullRequestOption(contentVersion = Some(4L), title = Some("Retitled"))
          )
        val pullReviewRequestOptions = PullReviewRequestOptions(reviewers = Some(List("alice")))
        val createPullReviewRequests =
          GiteaRequests.createPullReviewRequests(config, "octo", "api", 2, pullReviewRequestOptions)
        val deletePullReviewRequests =
          GiteaRequests.deletePullReviewRequests(config, "octo", "api", 2, pullReviewRequestOptions)
        val pullReviews = GiteaRequests.repoPullReviews(config, "octo", "api", 2)
        val createPullReview = GiteaRequests.createPullReview(
          config,
          "octo",
          "api",
          2,
          CreatePullReviewOptions(body = Some("Pending notes"), event = Some(PullReviewState.Comment))
        )
        val pullReview = GiteaRequests.repoPullReview(config, "octo", "api", 2, 10)
        val submitPullReview = GiteaRequests.submitPullReview(
          config,
          "octo",
          "api",
          2,
          10,
          SubmitPullReviewOptions(body = Some("Looks good"), event = Some(PullReviewState.Approved))
        )
        val dismissPullReview =
          GiteaRequests.dismissPullReview(config, "octo", "api", 2, 10, DismissPullReviewOptions(Some("outdated")))
        val undismissPullReview = GiteaRequests.undismissPullReview(config, "octo", "api", 2, 10)
        val pullReviewComments = GiteaRequests.repoPullReviewComments(config, "octo", "api", 2, 10)
        val pullRequestDiff =
          GiteaRequests.repoPullRequestDiffOrPatch(config, "octo", "api", 2, PullRequestDiffType.Diff)
        val pullRequestFiles = GiteaRequests.repoPullRequestFiles(config, "octo", "api", 2)
        val pullRequestCommits = GiteaRequests.repoPullRequestCommits(config, "octo", "api", 2)

        assertTrue(
          decodeWith(repos, backend).map(_.data.map(_.name)) ==
            Right(Chunk(Some("api"), Some("client"))),
          decodeWith(orgRepos, backend).map(_.data.map(_.name)) ==
            Right(Chunk(Some("org-api"), Some("org-client"))),
          decodeWith(orgRepos, backend).map(_.hasNext) == Right(false),
          decodeWith(topics, backend).map(_.data) == Right(Chunk("scala", "zio")),
          decodeWith(branches, backend).map(_.data.map(_.name)) ==
            Right(Chunk(Some("main"), Some("release"))),
          decodeWith(branches, backend).map(_.totalCount) == Right(Some(2L)),
          decodeWith(tags, backend).map(_.data.map(_.name)) ==
            Right(Chunk(Some("v1.0.0"), Some("v1.1.0"))),
          decodeWith(releases, backend).map(_.data.map(_.tagName)) ==
            Right(Chunk(Some("v1.0.0"), Some("v1.1.0"))),
          decodeWith(releases, backend).map(_.totalCount) == Right(Some(2L)),
          decodeWith(release, backend).map(_.tagName) == Right(Some("v1.0.0")),
          decodeWith(pullRequests, backend).map(_.data.map(_.number)) ==
            Right(Chunk(Some(1L), Some(2L))),
          decodeWith(pullRequests, backend).map(_.totalCount) == Right(Some(2L)),
          decodeWith(pinnedPullRequests, backend).map(_.map(_.title)) ==
            Right(Chunk(Some("Pinned"))),
          decodeWith(pullRequest, backend).map(_.title) == Right(Some("Second")),
          decodeWith(createPullRequest, backend).map(_.number) == Right(Some(3L)),
          decodeWith(createPullRequest, backend).map(_.title) == Right(Some("Created")),
          decodeWith(editPullRequest, backend).map(_.number) == Right(Some(2L)),
          decodeWith(editPullRequest, backend).map(_.title) == Right(Some("Retitled")),
          decodeWith(createPullReviewRequests, backend).map(_.map(_.state)) ==
            Right(Chunk(Some(PullReviewState.RequestReview))),
          decodeWith(deletePullReviewRequests, backend) == Right(()),
          decodeWith(pullReviews, backend).map(_.data.map(_.state)) ==
            Right(Chunk(Some(PullReviewState.Approved))),
          decodeWith(pullReviews, backend).map(_.data.headOption.flatMap(_.commentsCount)) ==
            Right(Some(2L)),
          decodeWith(createPullReview, backend).map(_.state) ==
            Right(Some(PullReviewState.Comment)),
          decodeWith(pullReview, backend).map(_.body) == Right(Some("Looks good")),
          decodeWith(submitPullReview, backend).map(_.state) ==
            Right(Some(PullReviewState.Approved)),
          decodeWith(dismissPullReview, backend).map(_.dismissed) == Right(Some(true)),
          decodeWith(undismissPullReview, backend).map(_.dismissed) == Right(Some(false)),
          decodeWith(pullReviewComments, backend).map(_.map(_.path)) ==
            Right(Chunk(Some("README.md"))),
          decodeWith(pullReviewComments, backend).map(_.map(_.position)) ==
            Right(Chunk(Some(7L))),
          decodeWith(pullRequestDiff, backend) ==
            Right("diff --git a/README.md b/README.md"),
          decodeWith(pullRequestFiles, backend).map(_.data.map(_.filename)) ==
            Right(Chunk(Some("src/Main.scala"))),
          decodeWith(pullRequestFiles, backend).map(_.totalCount) == Right(Some(1L)),
          decodeWith(pullRequestCommits, backend).map(_.data.map(_.sha)) ==
            Right(Chunk(Some("abc123"))),
          decodeWith(pullRequestCommits, backend).map(_.data.map(_.commit.flatMap(_.message))) ==
            Right(Chunk(Some("Implement commits")))
        )
      },
      test("decodes notification count, list, and thread responses") {
        val countResponse = """{"new":2}"""
        val listResponse =
          """[{"id":40,"unread":true,"subject":{"title":"First","state":"open","type":"Issue"}}]"""
        val threadResponse =
          """{"id":41,"unread":false,"subject":{"title":"Second","state":"closed","type":"Pull"}}"""
        val backend =
          BackendStub.synchronous
            .whenRequestMatches(_.uri.path.endsWith(List("notifications", "new")))
            .thenRespond(ResponseStub.adjust(countResponse))
            .whenRequestMatches(_.uri.path.endsWith(List("notifications")))
            .thenRespond(ResponseStub.adjust(listResponse, StatusCode.Ok, List(Header("x-total-count", "1"))))
            .whenRequestMatches(_.uri.path.endsWith(List("notifications", "threads", "41")))
            .thenRespond(ResponseStub.adjust(threadResponse))
        val count = GiteaRequests.notificationCount(config)
        val notifications = GiteaRequests.notifications(config)
        val thread = GiteaRequests.notificationThread(config, "41")

        assertTrue(
          decodeWith(count, backend).map(_.unread) == Right(Some(2L)),
          decodeWith(notifications, backend).map(_.data.headOption.flatMap(_.id)) ==
            Right(Some(40L)),
          decodeWith(notifications, backend).map(_.data.headOption.flatMap(_.subject.flatMap(_.subjectType))) ==
            Right(Some(NotificationSubjectType.Issue)),
          decodeWith(thread, backend).map(_.subject.flatMap(_.title)) == Right(Some("Second"))
        )
      },
      test("maps Gitea error responses while preserving raw body") {
        val body = """{"message":"missing repo","url":"https://docs.gitea.com/api"}"""
        val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(body, StatusCode.NotFound))
        val built = GiteaRequests.issue(config, "owner", "missing", 404)

        assertTrue(
          decodeWith(built, backend) == Left(GiteaError.NotFound("missing repo", body))
        )
      },
      test("maps organization not-found responses") {
        val body = """{"message":"missing org"}"""
        val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(body, StatusCode.NotFound))
        val built = GiteaRequests.organization(config, "missing")

        assertTrue(
          decodeWith(built, backend) == Left(GiteaError.NotFound("missing org", body))
        )
      },
      test("maps organization member-list not-found responses") {
        val body = """{"message":"missing org"}"""
        val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(body, StatusCode.NotFound))
        val built = GiteaRequests.organizationMembers(config, "missing")

        assertTrue(
          decodeWith(built, backend) == Left(GiteaError.NotFound("missing org", body))
        )
      },
      test("maps organization public member-list not-found responses") {
        val body = """{"message":"missing org"}"""
        val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(body, StatusCode.NotFound))
        val built = GiteaRequests.organizationPublicMembers(config, "missing")

        assertTrue(
          decodeWith(built, backend) == Left(GiteaError.NotFound("missing org", body))
        )
      },
      test("maps organization repository-list not-found responses") {
        val body = """{"message":"missing org"}"""
        val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(body, StatusCode.NotFound))
        val built = GiteaRequests.organizationRepos(config, "missing")

        assertTrue(
          decodeWith(built, backend) == Left(GiteaError.NotFound("missing org", body))
        )
      },
      test("maps repository branch, tag, assignee, and language not-found responses") {
        val body = """{"message":"missing repo"}"""
        val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(body, StatusCode.NotFound))
        val assignees = GiteaRequests.repoAssignees(config, "owner", "missing")
        val branches = GiteaRequests.repoBranches(config, "owner", "missing")
        val tags = GiteaRequests.repoTags(config, "owner", "missing")
        val languages = GiteaRequests.repoLanguages(config, "owner", "missing")
        val tag = GiteaRequests.repoTag(config, "owner", "missing", "release/candidate")

        assertTrue(
          decodeWith(assignees, backend) == Left(GiteaError.NotFound("missing repo", body)),
          decodeWith(branches, backend) == Left(GiteaError.NotFound("missing repo", body)),
          decodeWith(tags, backend) == Left(GiteaError.NotFound("missing repo", body)),
          decodeWith(languages, backend) == Left(GiteaError.NotFound("missing repo", body)),
          decodeWith(tag, backend) == Left(GiteaError.NotFound("missing repo", body))
        )
      },
      test("maps repository tag-protection documented not-found responses") {
        val body = """{"message":"missing tag protection"}"""
        val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(body, StatusCode.NotFound))
        val protection = GiteaRequests.repoTagProtection(config, "owner", "repo", 7)

        assertTrue(
          decodeWith(protection, backend) == Left(GiteaError.NotFound("missing tag protection", body))
        )
      },
      test("maps repository branch-protection documented not-found responses") {
        val body = """{"message":"missing branch protection"}"""
        val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(body, StatusCode.NotFound))
        val protection = GiteaRequests.repoBranchProtection(config, "owner", "repo", "release/2026")

        assertTrue(
          decodeWith(protection, backend) == Left(GiteaError.NotFound("missing branch protection", body))
        )
      },
      test("maps repository release not-found responses") {
        val body = """{"message":"missing release"}"""
        val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(body, StatusCode.NotFound))
        val releases = GiteaRequests.repoReleases(config, "owner", "missing")
        val release = GiteaRequests.repoRelease(config, "owner", "missing", 77)
        val latestRelease = GiteaRequests.repoLatestRelease(config, "owner", "missing")
        val releaseByTag = GiteaRequests.repoReleaseByTag(config, "owner", "missing", "release/candidate")
        val assets = GiteaRequests.repoReleaseAssets(config, "owner", "missing", 77)
        val asset = GiteaRequests.repoReleaseAsset(config, "owner", "missing", releaseId = 77, attachmentId = 901)

        assertTrue(
          decodeWith(releases, backend) == Left(GiteaError.NotFound("missing release", body)),
          decodeWith(release, backend) == Left(GiteaError.NotFound("missing release", body)),
          decodeWith(latestRelease, backend) == Left(GiteaError.NotFound("missing release", body)),
          decodeWith(releaseByTag, backend) == Left(GiteaError.NotFound("missing release", body)),
          decodeWith(assets, backend) == Left(GiteaError.NotFound("missing release", body)),
          decodeWith(asset, backend) == Left(GiteaError.NotFound("missing release", body))
        )
      },
      test("maps repository collaborator documented error responses") {
        val notFoundBody = """{"message":"missing repository"}"""
        val validationBody = """{"message":"invalid collaborator"}"""
        val forbiddenBody = """{"message":"forbidden"}"""
        val notFoundBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(notFoundBody, StatusCode.NotFound))
        val validationBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(validationBody, StatusCode.UnprocessableEntity)
          )
        val forbiddenBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(forbiddenBody, StatusCode.Forbidden))
        val collaborators = GiteaRequests.repoCollaborators(config, "owner", "missing")
        val check = GiteaRequests.repoCheckCollaborator(config, "owner", "repo", "bad-user")
        val permission = GiteaRequests.repoCollaboratorPermission(config, "owner", "repo", "octo")

        assertTrue(
          decodeWith(collaborators, notFoundBackend) == Left(GiteaError.NotFound("missing repository", notFoundBody)),
          decodeWith(check, validationBackend) ==
            Left(GiteaError.UnprocessableEntity("invalid collaborator", validationBody)),
          decodeWith(permission, forbiddenBackend) == Left(GiteaError.Forbidden("forbidden", forbiddenBody)),
          decodeWith(permission, notFoundBackend) == Left(GiteaError.NotFound("missing repository", notFoundBody))
        )
      },
      test("maps repository team documented error responses") {
        val notFoundBody = """{"message":"missing repository"}"""
        val methodNotAllowedBody = """{"message":"team assignment unavailable"}"""
        val notFoundBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(notFoundBody, StatusCode.NotFound))
        val methodNotAllowedBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(methodNotAllowedBody, StatusCode.MethodNotAllowed)
          )
        val teams = GiteaRequests.repoTeams(config, "owner", "missing")
        val team = GiteaRequests.repoTeam(config, "owner", "repo", "missing-team")

        assertTrue(
          decodeWith(teams, notFoundBackend) == Left(GiteaError.NotFound("missing repository", notFoundBody)),
          decodeWith(team, notFoundBackend) == Left(GiteaError.NotFound("missing repository", notFoundBody)),
          decodeWith(team, methodNotAllowedBackend) ==
            Left(GiteaError.MethodNotAllowed("team assignment unavailable", methodNotAllowedBody))
        )
      },
      test("maps documented commit status failures") {
        val badRequestBody = """{"message":"invalid ref"}"""
        val notFoundBody = """{"message":"missing commit"}"""
        val badRequestBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(badRequestBody, StatusCode.BadRequest))
        val notFoundBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(notFoundBody, StatusCode.NotFound))
        val combined = GiteaRequests.repoCombinedStatusByRef(config, "owner", "repo", "bad ref")
        val byRef = GiteaRequests.repoStatusesByRef(config, "owner", "repo", "missing")
        val bySha = GiteaRequests.repoStatuses(config, "owner", "repo", "missing")
        val create =
          GiteaRequests.createStatus(
            config,
            "owner",
            "repo",
            "missing",
            CreateStatusOption(state = Some(CommitStatusState.Error))
          )

        assertTrue(
          decodeWith(combined, badRequestBackend) ==
            Left(GiteaError.BadRequest("invalid ref", badRequestBody)),
          decodeWith(byRef, notFoundBackend) ==
            Left(GiteaError.NotFound("missing commit", notFoundBody)),
          decodeWith(bySha, notFoundBackend) ==
            Left(GiteaError.NotFound("missing commit", notFoundBody)),
          decodeWith(create, notFoundBackend) ==
            Left(GiteaError.NotFound("missing commit", notFoundBody))
        )
      },
      test("maps documented commit pull request not-found responses") {
        val body = """{"message":"missing commit pull request"}"""
        val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(body, StatusCode.NotFound))
        val built = GiteaRequests.repoCommitPullRequest(config, "owner", "repo", "missing-sha")

        assertTrue(
          decodeWith(built, backend) ==
            Left(GiteaError.NotFound("missing commit pull request", body))
        )
      },
      test("maps documented single commit 404 and 422 responses") {
        val notFoundBody = """{"message":"missing commit"}"""
        val validationBody = """{"message":"invalid commit ref"}"""
        val notFoundBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(notFoundBody, StatusCode.NotFound))
        val validationBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(validationBody, StatusCode.UnprocessableEntity)
          )
        val missing = GiteaRequests.repoSingleCommit(config, "owner", "repo", "missing-sha")
        val invalid = GiteaRequests.repoSingleCommit(config, "owner", "repo", "bad ref")

        assertTrue(
          decodeWith(missing, notFoundBackend) ==
            Left(GiteaError.NotFound("missing commit", notFoundBody)),
          decodeWith(invalid, validationBackend) ==
            Left(GiteaError.UnprocessableEntity("invalid commit ref", validationBody))
        )
      },
      test("maps documented commit diff or patch 404 responses") {
        val body = """{"message":"missing commit diff"}"""
        val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(body, StatusCode.NotFound))
        val built = GiteaRequests.repoCommitDiffOrPatch(config, "owner", "repo", "missing-sha", CommitDiffType.diff)

        assertTrue(
          decodeWith(built, backend) ==
            Left(GiteaError.NotFound("missing commit diff", body))
        )
      },
      test("maps documented commit note 404 and 422 responses") {
        val notFoundBody = """{"message":"missing commit note"}"""
        val validationBody = """{"message":"invalid commit note ref"}"""
        val notFoundBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(notFoundBody, StatusCode.NotFound))
        val validationBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(validationBody, StatusCode.UnprocessableEntity)
          )
        val missing = GiteaRequests.repoCommitNote(config, "owner", "repo", "missing-sha")
        val invalid = GiteaRequests.repoCommitNote(config, "owner", "repo", "bad ref")

        assertTrue(
          decodeWith(missing, notFoundBackend) ==
            Left(GiteaError.NotFound("missing commit note", notFoundBody)),
          decodeWith(invalid, validationBackend) ==
            Left(GiteaError.UnprocessableEntity("invalid commit note ref", validationBody))
        )
      },
      test("maps documented Git tree 400 and 404 responses") {
        val badRequestBody = """{"message":"invalid tree ref"}"""
        val notFoundBody = """{"message":"missing tree"}"""
        val badRequestBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(badRequestBody, StatusCode.BadRequest))
        val notFoundBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(notFoundBody, StatusCode.NotFound))
        val invalid = GiteaRequests.gitTree(config, "owner", "repo", "bad ref")
        val missing = GiteaRequests.gitTree(config, "owner", "repo", "missing-sha")

        assertTrue(
          decodeWith(invalid, badRequestBackend) ==
            Left(GiteaError.BadRequest("invalid tree ref", badRequestBody)),
          decodeWith(missing, notFoundBackend) ==
            Left(GiteaError.NotFound("missing tree", notFoundBody))
        )
      },
      test("maps documented Git blob 400 and 404 responses") {
        val badRequestBody = """{"message":"invalid blob ref"}"""
        val notFoundBody = """{"message":"missing blob"}"""
        val badRequestBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(badRequestBody, StatusCode.BadRequest))
        val notFoundBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(notFoundBody, StatusCode.NotFound))
        val invalid = GiteaRequests.gitBlob(config, "owner", "repo", "bad ref")
        val missing = GiteaRequests.gitBlob(config, "owner", "repo", "missing-sha")

        assertTrue(
          decodeWith(invalid, badRequestBackend) ==
            Left(GiteaError.BadRequest("invalid blob ref", badRequestBody)),
          decodeWith(missing, notFoundBackend) ==
            Left(GiteaError.NotFound("missing blob", notFoundBody))
        )
      },
      test("maps documented annotated Git tag 400 and 404 responses") {
        val badRequestBody = """{"message":"invalid tag ref"}"""
        val notFoundBody = """{"message":"missing tag"}"""
        val badRequestBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(badRequestBody, StatusCode.BadRequest))
        val notFoundBackend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(notFoundBody, StatusCode.NotFound))
        val invalid = GiteaRequests.annotatedTag(config, "owner", "repo", "bad ref")
        val missing = GiteaRequests.annotatedTag(config, "owner", "repo", "missing-sha")

        assertTrue(
          decodeWith(invalid, badRequestBackend) ==
            Left(GiteaError.BadRequest("invalid tag ref", badRequestBody)),
          decodeWith(missing, notFoundBackend) ==
            Left(GiteaError.NotFound("missing tag", notFoundBody))
        )
      },
      test("maps documented Git refs 404 responses") {
        val body = """{"message":"missing ref"}"""
        val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(body, StatusCode.NotFound))
        val allRefs = GiteaRequests.repoListAllGitRefs(config, "owner", "missing")
        val filteredRefs = GiteaRequests.repoListGitRefs(config, "owner", "repo", "heads/main")

        assertTrue(
          decodeWith(allRefs, backend) == Left(GiteaError.NotFound("missing ref", body)),
          decodeWith(filteredRefs, backend) == Left(GiteaError.NotFound("missing ref", body))
        )
      },
      test("maps documented repository contents 404 responses") {
        val body = """{"message":"missing contents"}"""
        val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(body, StatusCode.NotFound))
        val rootContents = GiteaRequests.repoContentsList(config, "owner", "missing")
        val fileContents = GiteaRequests.repoContents(config, "owner", "repo", "docs/readme.md")

        assertTrue(
          decodeWith(rootContents, backend) ==
            Left(GiteaError.NotFound("missing contents", body)),
          decodeWith(fileContents, backend) ==
            Left(GiteaError.NotFound("missing contents", body))
        )
      },
      test("maps documented raw and media repository file 404 responses") {
        val body = """{"message":"missing raw file"}"""
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(body.getBytes(java.nio.charset.StandardCharsets.UTF_8), StatusCode.NotFound)
          )
        val rawFile = GiteaRequests.repoRawFile(config, "owner", "repo", "docs/readme.md")
        val mediaFile = GiteaRequests.repoMediaFile(config, "owner", "repo", "docs/readme.md")
        val rawResult = decodeWith(rawFile, backend)
        val mediaResult = decodeWith(mediaFile, backend)

        assertTrue(
          rawResult == Left(GiteaError.NotFound("missing raw file", body)),
          mediaResult == Left(GiteaError.NotFound("missing raw file", body))
        )
      },
      test("maps documented archive download 404 responses") {
        val body = """{"message":"missing archive"}"""
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust(body.getBytes(java.nio.charset.StandardCharsets.UTF_8), StatusCode.NotFound)
          )
        val archive = GiteaRequests.repoGetArchive(config, "owner", "repo", "missing.zip")

        assertTrue(
          decodeWith(archive, backend) ==
            Left(GiteaError.NotFound("missing archive", body))
        )
      },
      test("maps repository pull request not-found responses") {
        val body = """{"message":"missing pull request"}"""
        val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(body, StatusCode.NotFound))
        val pullRequests = GiteaRequests.repoPullRequests(config, "owner", "missing")
        val pinnedPullRequests = GiteaRequests.pinnedPullRequests(config, "owner", "missing")
        val pullRequest = GiteaRequests.repoPullRequest(config, "owner", "missing", 77)
        val pullRequestDiff =
          GiteaRequests.repoPullRequestDiffOrPatch(config, "owner", "missing", 77, PullRequestDiffType.Diff)
        val pullRequestIsMerged = GiteaRequests.repoPullRequestIsMerged(config, "owner", "missing", 77)
        val pullReviewRequestOptions = PullReviewRequestOptions(reviewers = Some(List("alice")))
        val createPullReviewRequests =
          GiteaRequests.createPullReviewRequests(config, "owner", "missing", 77, pullReviewRequestOptions)
        val deletePullReviewRequests =
          GiteaRequests.deletePullReviewRequests(config, "owner", "missing", 77, pullReviewRequestOptions)
        val pullReviews = GiteaRequests.repoPullReviews(config, "owner", "missing", 77)
        val createPullReview = GiteaRequests.createPullReview(
          config,
          "owner",
          "missing",
          77,
          CreatePullReviewOptions(body = Some("notes"), event = Some(PullReviewState.Comment))
        )
        val pullReview = GiteaRequests.repoPullReview(config, "owner", "missing", 77, 10)
        val submitPullReview = GiteaRequests.submitPullReview(
          config,
          "owner",
          "missing",
          77,
          10,
          SubmitPullReviewOptions(body = Some("approve"), event = Some(PullReviewState.Approved))
        )
        val deletePullReview = GiteaRequests.deletePullReview(config, "owner", "missing", 77, 10)
        val dismissPullReview =
          GiteaRequests.dismissPullReview(config, "owner", "missing", 77, 10, DismissPullReviewOptions(Some("old")))
        val undismissPullReview = GiteaRequests.undismissPullReview(config, "owner", "missing", 77, 10)
        val pullReviewComments = GiteaRequests.repoPullReviewComments(config, "owner", "missing", 77, 10)
        val pullRequestFiles = GiteaRequests.repoPullRequestFiles(config, "owner", "missing", 77)
        val pullRequestCommits = GiteaRequests.repoPullRequestCommits(config, "owner", "missing", 77)

        assertTrue(
          decodeWith(pullRequests, backend) ==
            Left(GiteaError.NotFound("missing pull request", body)),
          decodeWith(pinnedPullRequests, backend) ==
            Left(GiteaError.NotFound("missing pull request", body)),
          decodeWith(pullRequest, backend) ==
            Left(GiteaError.NotFound("missing pull request", body)),
          decodeWith(pullRequestDiff, backend) ==
            Left(GiteaError.NotFound("missing pull request", body)),
          decodeWith(pullRequestIsMerged, backend) == Right(false),
          decodeWith(createPullReviewRequests, backend) ==
            Left(GiteaError.NotFound("missing pull request", body)),
          decodeWith(deletePullReviewRequests, backend) ==
            Left(GiteaError.NotFound("missing pull request", body)),
          decodeWith(pullReviews, backend) ==
            Left(GiteaError.NotFound("missing pull request", body)),
          decodeWith(createPullReview, backend) ==
            Left(GiteaError.NotFound("missing pull request", body)),
          decodeWith(pullReview, backend) ==
            Left(GiteaError.NotFound("missing pull request", body)),
          decodeWith(submitPullReview, backend) ==
            Left(GiteaError.NotFound("missing pull request", body)),
          decodeWith(deletePullReview, backend) ==
            Left(GiteaError.NotFound("missing pull request", body)),
          decodeWith(dismissPullReview, backend) ==
            Left(GiteaError.NotFound("missing pull request", body)),
          decodeWith(undismissPullReview, backend) ==
            Left(GiteaError.NotFound("missing pull request", body)),
          decodeWith(pullReviewComments, backend) ==
            Left(GiteaError.NotFound("missing pull request", body)),
          decodeWith(pullRequestFiles, backend) ==
            Left(GiteaError.NotFound("missing pull request", body)),
          decodeWith(pullRequestCommits, backend) ==
            Left(GiteaError.NotFound("missing pull request", body))
        )
      },
      test("maps notification thread not-found responses") {
        val body = """{"message":"missing notification thread"}"""
        val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(body, StatusCode.NotFound))
        val thread = GiteaRequests.notificationThread(config, "missing")

        assertTrue(
          decodeWith(thread, backend) ==
            Left(GiteaError.NotFound("missing notification thread", body))
        )
      },
      test("maps rate limit reset headers") {
        val headers = List(Header("x-ratelimit-reset", "1781740800"))
        val backend =
          BackendStub.synchronous.whenAnyRequest.thenRespond(
            ResponseStub.adjust("rate limited", StatusCode.TooManyRequests, headers)
          )
        val built = GiteaRequests.currentUser(config)

        assertTrue(
          decodeWith(built, backend) ==
            Left(GiteaError.RateLimited(Some(Instant.parse("2026-06-18T00:00:00Z")), "rate limited"))
        )
      },
      test("copy(retryable = true) opts a write into retries without changing its wire or decoding") {
        val original = GiteaRequests.editIssue(config, "owner", "repo", 99, EditIssue(title = Some("Retitle")))
        val optedIn = original.copy(retryable = true)
        val backend = HttpSpecFixtures.respond("""{"id":7,"number":99,"title":"Retitle"}""", StatusCode.Created)
        val originalBody = HttpSpecFixtures.stringBody(original.request)
        val optedInBody = HttpSpecFixtures.stringBody(optedIn.request)

        assertTrue(
          original.retryable == false,
          optedIn.retryable == true,
          optedIn.endpoint == original.endpoint,
          uriOf(optedIn) == uriOf(original),
          methodOf(optedIn) == methodOf(original),
          optedInBody == originalBody,
          decodeWith(optedIn, backend) == Right(Issue(id = Some(7L), number = Some(99L), title = Some("Retitle"))),
          decodeWith(optedIn, backend) == decodeWith(original, backend)
        )
      },
      test("every verb carries the configured read timeout") {
        // Every verb helper must honour GiteaConfig's read timeout, not sttp's
        // default. One request per helper, so none can lose it unnoticed.
        val requests: List[GiteaRequest[?]] = List(
          GiteaRequests.currentUser(config),
          GiteaRequests.stopIssueStopwatch(config, "owner", "repo", 1),
          GiteaRequests.addIssueTrackedTime(config, "owner", "repo", 1, AddTimeOption(time = 60)),
          GiteaRequests.addIssueSubscription(config, "owner", "repo", 1, "alice"),
          GiteaRequests.lockIssue(config, "owner", "repo", 1, LockIssueOption(lockReason = Some("spam"))),
          GiteaRequests.moveIssuePin(config, "owner", "repo", 1, 2),
          GiteaRequests.editIssueComment(config, "owner", "repo", 1, EditIssueComment(body = "b")),
          GiteaRequests.deleteIssueReaction(config, "owner", "repo", 1, EditReactionOption(content = "+1"))
        )

        assertTrue(requests.forall(_.request.options.readTimeout == config.timeout))
      },
      suite("GiteaRequestExecutor is the sole supported execution path for byte responses")(
        test("executes a string-typed GiteaRequest through GiteaRequestExecutor and decodes the response") {
          val userJson = """{"id":1,"login":"alice"}"""
          val request  = GiteaRequests.currentUser(config)
          val backend =
            taskStub
              .whenRequestMatches { req =>
                req.method == Method.GET &&
                req.uri.path == List("root", "api", "v1", "user") &&
                req.header("Accept").contains("application/json")
              }
              .thenRespond(ResponseStub.adjust(userJson))

          for result <- new GiteaRequestExecutor(backend, maxRetries = 0).send(request)
          yield assertTrue(
            result.login == Some("alice"),
            result.id == Some(1L)
          )
        },
        test("executes a byte-typed GiteaRequest[Chunk[Byte]] through GiteaRequestExecutor and decodes the response") {
          val rawBytes = Array[Byte](72, 101, 108, 108, 111)
          val request  = GiteaRequests.repoRawFile(
            config,
            "owner",
            "repo",
            "README.md",
            ContentsParams(ref = None)
          )
          val backend =
            taskStub
              .whenRequestMatches { req =>
                req.method == Method.GET &&
                req.uri.path == List("root", "api", "v1", "repos", "owner", "repo", "raw", "README.md") &&
                req.header("Accept").contains("application/octet-stream")
              }
              .thenRespond(ResponseStub.adjust(rawBytes))

          for result <- new GiteaRequestExecutor(backend, maxRetries = 0).send(request)
          yield assertTrue(
            result == Chunk.fromArray(rawBytes)
          )
        }
      ),
      test("percent-encodes semicolons in query parameter values while keeping archive slashes unencoded") {
        val searchRequest = GiteaRequests.userSearch(config, UserSearchParams(q = Some("alice;bob=1&c"))).request
        val archiveRequest = GiteaRequests
          .repoGetArchive(
            config,
            "owner",
            "repo",
            "main.zip",
            ArchiveParams(path = Chunk("src", "docs/readme.md", "docs/v1;v2.md"))
          )
          .request

        assertTrue(
          searchRequest.uri.toString ==
            "https://gitea.example/root/api/v1/users/search?q=alice%3Bbob%3D1%26c&page=1&limit=25",
          !searchRequest.uri.toString.contains(";"),
          searchRequest.uri.paramsMap == Map("q" -> "alice;bob=1&c", "page" -> "1", "limit" -> "25"),
          archiveRequest.uri.toString ==
            "https://gitea.example/root/api/v1/repos/owner/repo/archive/main.zip?path=src&path=docs/readme.md&path=docs/v1%3Bv2.md",
          archiveRequest.uri.paramsSeq ==
            Seq("path" -> "src", "path" -> "docs/readme.md", "path" -> "docs/v1;v2.md")
        )
      },
      test("querySegmentEncoding percent-encodes semicolons in both query keys and values and preserves existing segments") {
        val base = Uri.unsafeParse("https://gitea.example/root/api/v1/test?keep=1")
        val updated = base.addQuerySegments(
          List(
            Uri.QuerySegment.KeyValue(
              "k;1;2",
              "a/b;c%20d",
              GiteaRequestQueries.querySegmentEncoding,
              GiteaRequestQueries.querySegmentEncoding
            )
          )
        )

        assertTrue(
          updated.toString == "https://gitea.example/root/api/v1/test?keep=1&k%3B1%3B2=a/b%3Bc%2520d",
          !updated.toString.contains(";"),
          Uri.unsafeParse(updated.toString).paramsMap == Map("keep" -> "1", "k;1;2" -> "a/b;c%20d")
        )
      },
      test("querySegmentEncoding percent-encodes literal '+' as %2B in query keys and values while keeping spaces as '+'") {
        val base = Uri.unsafeParse("https://gitea.example/root/api/v1/test")
        val updated = base.addQuerySegments(
          List(
            Uri.QuerySegment.KeyValue(
              "k+1++2",
              "a + b",
              GiteaRequestQueries.querySegmentEncoding,
              GiteaRequestQueries.querySegmentEncoding
            ),
            Uri.QuerySegment.KeyValue(
              "+lead+trail+",
              "v1.0+build1;path/file",
              GiteaRequestQueries.querySegmentEncoding,
              GiteaRequestQueries.querySegmentEncoding
            )
          )
        )
        val searchCpp = GiteaRequests.userSearch(config, UserSearchParams(q = Some("c++"))).request
        val searchTag = GiteaRequests.userSearch(config, UserSearchParams(q = Some("v1.0+build1"))).request
        val searchEmail = GiteaRequests.userSearch(config, UserSearchParams(q = Some("user+tag@example.com"))).request
        val searchPlusSpace = GiteaRequests.userSearch(config, UserSearchParams(q = Some("a + b"))).request
        val branchPlusSlash =
          GiteaRequests.repoBranches(config, "owner", "repo", query = "feat/c++;v1+2", page = 1).request

        assertTrue(
          GiteaRequestQueries.querySegmentEncoding("c++") == "c%2B%2B",
          GiteaRequestQueries.querySegmentEncoding("v1.0+build1") == "v1.0%2Bbuild1",
          GiteaRequestQueries.querySegmentEncoding("user+tag@example.com") == "user%2Btag@example.com",
          GiteaRequestQueries.querySegmentEncoding("a + b") == "a+%2B+b",
          GiteaRequestQueries.querySegmentEncoding("+a++b+") == "%2Ba%2B%2Bb%2B",
          GiteaRequestQueries.querySegmentEncoding("a/b;c+d") == "a/b%3Bc%2Bd",
          updated.toString ==
            "https://gitea.example/root/api/v1/test?k%2B1%2B%2B2=a+%2B+b&%2Blead%2Btrail%2B=v1.0%2Bbuild1%3Bpath/file",
          Uri.unsafeParse(updated.toString).paramsMap == Map(
            "k+1++2" -> "a + b",
            "+lead+trail+" -> "v1.0+build1;path/file"
          ),
          searchCpp.uri.toString == "https://gitea.example/root/api/v1/users/search?q=c%2B%2B&page=1&limit=25",
          Uri.unsafeParse(searchCpp.uri.toString).paramsMap == Map("q" -> "c++", "page" -> "1", "limit" -> "25"),
          Uri.unsafeParse(searchTag.uri.toString).paramsMap == Map("q" -> "v1.0+build1", "page" -> "1", "limit" -> "25"),
          Uri.unsafeParse(searchEmail.uri.toString).paramsMap ==
            Map("q" -> "user+tag@example.com", "page" -> "1", "limit" -> "25"),
          searchPlusSpace.uri.toString ==
            "https://gitea.example/root/api/v1/users/search?q=a+%2B+b&page=1&limit=25",
          Uri.unsafeParse(searchPlusSpace.uri.toString).paramsMap == Map("q" -> "a + b", "page" -> "1", "limit" -> "25"),
          branchPlusSlash.uri.toString ==
            "https://gitea.example/root/api/v1/repos/owner/repo/branches?page=1&limit=25&q=feat/c%2B%2B%3Bv1%2B2",
          Uri.unsafeParse(branchPlusSlash.uri.toString).paramsMap ==
            Map("q" -> "feat/c++;v1+2", "page" -> "1", "limit" -> "25")
        )
      }
    )

  /** One hand-written builder per private verb helper shape, so each helper is held to its endpoint. */
  private val verbHelperRequests: List[GiteaRequest[?]] = List(
    GiteaRequests.currentUser(config),
    GiteaRequests.repoTopics(config, "owner", "repo"),
    GiteaRequests.issueReactions(config, "owner", "repo", 99),
    GiteaRequests.repoPullRequestIsMerged(config, "owner", "repo", 88),
    GiteaRequests.startIssueStopwatch(config, "owner", "repo", 99),
    GiteaRequests.postIssueReaction(config, "owner", "repo", 99, EditReactionOption(content = "heart")),
    GiteaRequests.addIssueSubscription(config, "owner", "repo", 99, "user"),
    GiteaRequests.replaceIssueLabels(config, "owner", "repo", 99, IssueLabelsOption(List(1L))),
    GiteaRequests.moveIssuePin(config, "owner", "repo", 99, 2),
    GiteaRequests.editIssue(config, "owner", "repo", 99, EditIssue(title = Some("Retitle"))),
    GiteaRequests.updatePullRequest(config, "owner", "repo", 88, PullRequestUpdateStyle.Rebase),
    GiteaRequests.lockIssue(config, "owner", "repo", 99, LockIssueOption(lockReason = Some("resolved"))),
    GiteaRequests.unlockIssue(config, "owner", "repo", 99),
    GiteaRequests.deleteIssueReaction(config, "owner", "repo", 99, EditReactionOption(content = "heart")),
    GiteaRequests.actionsListWorkflowRuns(config, "owner", "repo", "ci.yml"),
    GiteaRequests.listWorkflowRunAttemptJobs(config, "owner", "repo", 1, 2),
    GiteaRequests.issueCreateIssueAttachment(
      config,
      "owner",
      "repo",
      99,
      AttachmentUpload("notes.txt", Chunk.fromArray("notes".getBytes(StandardCharsets.UTF_8)))
    ),
    GiteaRequests.repoRawFile(config, "owner", "repo", "README.md", ContentsParams(ref = None))
  )

  /** Segment-wise so an encoded `/` inside a value cannot split a segment; `{name}` matches any one segment. */
  private def matchesTemplate(built: GiteaRequest[?]): Boolean =
    val expected = config.baseUrl.path ++ List("api", "v1") ++ built.endpoint.path.split("/").filter(_.nonEmpty)
    val actual = built.request.uri.path
    actual.size == expected.size && expected.zip(actual).forall { (template, segment) =>
      template.startsWith("{") || template == segment
    }

  private def decodeWith[A](request: GiteaRequest[A], backend: SyncBackend): Either[GiteaError, A] =
    val response = request.request.send(backend)
    request.decode(response)

  private def methodOf(request: GiteaRequest[?]): Method =
    request.request.method

  private def uriOf(request: GiteaRequest[?]): Uri =
    request.request.uri

  private def headerOf(request: GiteaRequest[?], name: String): Option[String] =
    request.request.header(name)

  private def bodyOf(request: GiteaRequest[?]): GenericRequestBody[?] =
    request.request.body

  private def json(text: String): Either[String, Json] =
    text.fromJson[Json]
