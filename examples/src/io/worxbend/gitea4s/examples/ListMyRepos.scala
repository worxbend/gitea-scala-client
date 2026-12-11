package io.worxbend.gitea4s.examples

import io.worxbend.gitea4s.examples.ExampleSupport.{ExampleFailure, listing, sampleSize}
import io.worxbend.gitea4s.http.RepoListParams
import io.worxbend.gitea4s.model.User
import zio.ZIO

object ListMyRepos extends ExampleApp:
  def run: ZIO[Any, ExampleFailure, Unit] =
    ExampleSupport.runExample("Listing repositories") { client =>
      for
        user <- client.users.me
        login <- requireLogin(user)
        repositories <- client.repos
          .list(login, RepoListParams(limit = Some(sampleSize)))
          .take(sampleSize)
          .runCollect
      yield listing(s"Repositories for $login", repositories)(ExampleFormat.repositoryName)
    }

  /** The login whose repositories are listed; without one the example cannot continue. */
  private[examples] def requireLogin(user: User): ZIO[Any, UnusableResponse, String] =
    ZIO.fromOption(user.login).orElseFail(UnusableResponse("GET /user returned no login"))
