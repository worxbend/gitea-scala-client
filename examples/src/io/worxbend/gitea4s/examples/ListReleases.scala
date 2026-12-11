package io.worxbend.gitea4s.examples

import io.worxbend.gitea4s.examples.ExampleSupport.{ExampleFailure, listing, sampleSize}
import zio.ZIO

object ListReleases extends ExampleApp:
  def run: ZIO[Any, ExampleFailure, Unit] =
    ExampleSupport.runRepositoryExample("Listing releases", "list repository releases") { (client, repository) =>
      client.releases
        .list(repository.owner, repository.repo)
        .take(sampleSize)
        .runCollect
        .map(releases => listing(s"Releases for ${repository.fullName}", releases)(ExampleFormat.releaseSummary))
    }
