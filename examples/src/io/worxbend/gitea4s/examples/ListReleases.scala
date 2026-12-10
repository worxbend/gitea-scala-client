package io.worxbend.gitea4s.examples

import io.worxbend.gitea4s.examples.ExampleSupport.{ExampleFailure, ownerEnv, repoEnv, sampleSize}
import zio.ZIO

object ListReleases extends ExampleApp:
  def run: ZIO[Any, ExampleFailure, Unit] =
    ExampleSupport.runExample("Listing releases", repositoryHint) { client =>
      ExampleSupport.repositoryFromEnv match
        case None => ZIO.succeed(Seq(repositoryHint))
        case Some(repository @ RepositoryRef(owner, repo)) =>
          client.releases
            .list(owner, repo)
            .take(sampleSize)
            .runCollect
            .map { releases =>
              s"Releases for ${repository.fullName}: ${releases.size}" +:
                releases.map(release => s"- ${ExampleSupport.releaseSummary(release)}")
            }
    }

  private def repositoryHint: String =
    s"Set $ownerEnv and $repoEnv to list repository releases."
