package io.worxbend.gitea4s.examples

import io.worxbend.gitea4s.examples.ExampleSupport.{ExampleFailure, ownerEnv, repoEnv, sampleSize}
import io.worxbend.gitea4s.http.{PullRequestListParams, PullRequestListState}
import zio.ZIO

object ListPullRequests extends ExampleApp:
  private val params =
    PullRequestListParams(
      state = Some(PullRequestListState.All),
      limit = Some(sampleSize)
    )

  def run: ZIO[Any, ExampleFailure, Unit] =
    ExampleSupport.runExample("Listing pull requests", repositoryHint) { client =>
      ExampleSupport.repositoryFromEnv match
        case None => ZIO.succeed(Seq(repositoryHint))
        case Some(repository @ RepositoryRef(owner, repo)) =>
          client.pulls
            .list(owner, repo, params)
            .take(sampleSize)
            .runCollect
            .map { pullRequests =>
              s"Pull requests for ${repository.fullName}: ${pullRequests.size}" +:
                pullRequests.map(pullRequest => s"- ${ExampleSupport.pullRequestSummary(pullRequest)}")
            }
    }

  private def repositoryHint: String =
    s"Set $ownerEnv and $repoEnv to list repository pull requests."
