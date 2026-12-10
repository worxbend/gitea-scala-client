package io.worxbend.gitea4s.examples

import io.worxbend.gitea4s.examples.ExampleSupport.{ExampleFailure, sampleSize}
import io.worxbend.gitea4s.http.RepoListParams
import zio.ZIO

object ListMyRepos extends ExampleApp:
  def run: ZIO[Any, ExampleFailure, Unit] =
    ExampleSupport.runExample("Listing repositories") { client =>
      client.users.me.flatMap { user =>
        user.login match
          case None => ZIO.succeed(Seq("GET /user returned no login"))
          case Some(login) =>
            client.repos
              .list(login, RepoListParams(limit = Some(sampleSize)))
              .take(sampleSize)
              .runCollect
              .map { repositories =>
                s"Repositories for $login: ${repositories.size}" +:
                  repositories.map(repository => s"- ${ExampleSupport.repositoryName(repository)}")
              }
      }
    }
