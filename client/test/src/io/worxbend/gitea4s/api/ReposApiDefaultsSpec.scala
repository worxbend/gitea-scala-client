package io.worxbend.gitea4s.api

import io.worxbend.gitea4s.ClientSpecFixtures.taskStub
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.{Auth, Branch}
import io.worxbend.gitea4s.{GiteaClient, GiteaConfig}
import sttp.client4.*
import sttp.client4.testing.ResponseStub
import zio.Chunk
import zio.stream.ZStream
import zio.test.*

/** Pins the defaults `ReposApi` gives implementations written before a method existed. */
object ReposApiDefaultsSpec extends ZIOSpecDefault:
  private val config = GiteaConfig.default(uri"https://gitea.example", Auth.Token("secret"))

  /** An implementation that predates the filtered `branches` overload and so inherits its default. */
  private final class UnfilteredReposApi(live: ReposApi) extends ReposApi:
    export live.{branches as _, *}

    def branches(owner: String, repo: String): ZStream[Any, GiteaError, Branch] =
      live.branches(owner, repo)

  def spec =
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
      }
    )
