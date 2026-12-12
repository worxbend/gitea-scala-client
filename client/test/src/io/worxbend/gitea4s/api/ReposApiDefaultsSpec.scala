package io.worxbend.gitea4s.api

import io.worxbend.gitea4s.ClientSpecFixtures.taskStub
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.ContentsParams
import io.worxbend.gitea4s.model.{Auth, Branch, ContentsResponse, EditIssue, Issue, IssueState}
import io.worxbend.gitea4s.{GiteaClient, GiteaConfig}
import sttp.client4.*
import sttp.client4.testing.ResponseStub
import sttp.model.Method
import zio.{Chunk, IO, Ref}
import zio.stream.ZStream
import zio.test.*

/** Pins the defaults `ReposApi` and `IssuesApi` give implementations written before a method existed. */
object ReposApiDefaultsSpec extends ZIOSpecDefault:
  private val config = GiteaConfig.default(uri"https://gitea.example", Auth.Token("secret"))

  /** An implementation that predates the filtered `branches` overload and so inherits its default. */
  private final class UnfilteredReposApi(live: ReposApi) extends ReposApi:
    export live.{branches as _, *}

    def branches(owner: String, repo: String): ZStream[Any, GiteaError, Branch] =
      live.branches(owner, repo)

  /** An implementation that predates the no-params `contents` overloads and so inherits their defaults. */
  private final class LegacyContentsReposApi(live: ReposApi) extends ReposApi:
    export live.{contents as _, *}

    def contents(owner: String, repo: String, params: ContentsParams): IO[GiteaError, Chunk[ContentsResponse]] =
      live.contents(owner, repo, params)

    def contents(
        owner: String,
        repo: String,
        filepath: String,
        params: ContentsParams
    ): IO[GiteaError, ContentsResponse] =
      live.contents(owner, repo, filepath, params)

  /** An implementation that inherits `IssuesApi.close` and records calls to `edit`. */
  private final class LegacyCloseIssuesApi(
      live: IssuesApi,
      recorded: Ref[Option[(String, String, Long, EditIssue)]]
  ) extends IssuesApi:
    export live.{close as _, edit as _, *}

    def edit(owner: String, repo: String, index: Long, body: EditIssue): IO[GiteaError, Issue] =
      recorded.set(Some((owner, repo, index, body))) *> live.edit(owner, repo, index, body)

  def spec =
    suite("Api defaults")(
      suite("ReposApi defaults")(
        test("filters the unfiltered branch listing by name when an implementation lacks the query overload") {
          val backend = taskStub.whenAnyRequest.thenRespond(
            ResponseStub.adjust("""[{"name":"main"},{"name":"release/1"},{"name":"feature/release-notes"}]""")
          )
          val repos = UnfilteredReposApi(GiteaClient.fromBackend(config, backend).repos)

          repos
            .branches("alice", "api", "release")
            .runCollect
            .map(branches => assertTrue(branches.map(_.name) == Chunk(Some("release/1"), Some("feature/release-notes"))))
        },
        test("forwards root contents with ContentsParams.default when an implementation omits the convenience overload") {
          val backend = taskStub.whenRequestMatches { request =>
            request.method == Method.GET &&
              request.uri.path.endsWith(List("repos", "alice", "api", "contents")) &&
              request.uri.paramsMap.isEmpty
          }.thenRespond(ResponseStub.adjust("""[{"name":"README.md","path":"README.md","type":"file"}]"""))
          val repos = LegacyContentsReposApi(GiteaClient.fromBackend(config, backend).repos)

          repos
            .contents("alice", "api")
            .map(entries => assertTrue(entries.map(_.path) == Chunk(Some("README.md"))))
        },
        test("forwards file contents with ContentsParams.default when an implementation omits the convenience overload") {
          val backend = taskStub.whenRequestMatches { request =>
            request.method == Method.GET &&
              request.uri.path.endsWith(List("repos", "alice", "api", "contents", "docs/readme.md")) &&
              request.uri.paramsMap.isEmpty
          }.thenRespond(ResponseStub.adjust("""{"name":"readme.md","path":"docs/readme.md","type":"file"}"""))
          val repos = LegacyContentsReposApi(GiteaClient.fromBackend(config, backend).repos)

          repos
            .contents("alice", "api", "docs/readme.md")
            .map(entry => assertTrue(entry.path.contains("docs/readme.md")))
        }
      ),
      suite("IssuesApi defaults")(
        test("delegates close to edit with IssueState.Closed") {
          val backend = taskStub.whenRequestMatches { request =>
            request.method == Method.PATCH &&
              request.uri.path.endsWith(List("repos", "alice", "api", "issues", "8"))
          }.thenRespond(ResponseStub.adjust("""{"id":18,"number":8,"state":"closed"}"""))

          for
            recorded <- Ref.make(Option.empty[(String, String, Long, EditIssue)])
            issues    = LegacyCloseIssuesApi(GiteaClient.fromBackend(config, backend).issues, recorded)
            closed   <- issues.close("alice", "api", 8L)
            call     <- recorded.get
          yield assertTrue(
            closed.state.contains(IssueState.Closed),
            call.contains(("alice", "api", 8L, EditIssue(state = Some(IssueState.Closed))))
          )
        }
      )
    )
