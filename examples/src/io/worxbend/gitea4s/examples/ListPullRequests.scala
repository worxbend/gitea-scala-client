package io.worxbend.gitea4s.examples

import io.worxbend.gitea4s.examples.ExampleSupport.{ExampleFailure, listing, sampleSize}
import io.worxbend.gitea4s.http.{PullRequestListParams, PullRequestListState}
import zio.ZIO

object ListPullRequests extends ExampleApp:
  private val params =
    PullRequestListParams(
      state = Some(PullRequestListState.All),
      limit = Some(sampleSize)
    )

  def run: ZIO[Any, ExampleFailure, Unit] =
    ExampleSupport.runRepositoryExample("Listing pull requests", "list repository pull requests") {
      (client, repository) =>
        client.pulls
          .list(repository.owner, repository.repo, params)
          .take(sampleSize)
          .runCollect
          .map(pullRequests =>
            listing(s"Pull requests for ${repository.fullName}", pullRequests)(ExampleFormat.pullRequestSummary)
          )
    }
