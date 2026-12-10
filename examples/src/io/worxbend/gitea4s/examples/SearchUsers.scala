package io.worxbend.gitea4s.examples

import io.worxbend.gitea4s.examples.ExampleSupport.{ExampleFailure, sampleSize}
import io.worxbend.gitea4s.http.UserSearchParams
import zio.ZIO

object SearchUsers extends ExampleApp:
  private val queryEnv = "GITEA_USER_QUERY"

  def run: ZIO[Any, ExampleFailure, Unit] =
    ExampleSupport.runExample("Searching users", queryHint) { client =>
      ExampleSupport.optionalEnv(queryEnv) match
        case None => ZIO.succeed(Seq(queryHint))
        case Some(query) =>
          client.users
            .search(UserSearchParams(q = Some(query), limit = Some(sampleSize)))
            .take(sampleSize)
            .runCollect
            .map { users =>
              s"Users matching '$query': ${users.size}" +:
                users.map(user => s"- ${ExampleSupport.userName(user)}")
            }
    }

  private def queryHint: String =
    s"Set $queryEnv to search users."
