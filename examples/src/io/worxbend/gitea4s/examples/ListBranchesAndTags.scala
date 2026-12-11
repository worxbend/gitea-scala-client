package io.worxbend.gitea4s.examples

import io.worxbend.gitea4s.examples.ExampleSupport.{ExampleFailure, listing, sampleSize}
import zio.ZIO

object ListBranchesAndTags extends ExampleApp:
  def run: ZIO[Any, ExampleFailure, Unit] =
    ExampleSupport.runRepositoryExample("Listing branches and tags", "list repository branches and tags") {
      (client, repository) =>
        for
          branches <- client.repos.branches(repository.owner, repository.repo).take(sampleSize).runCollect
          tags <- client.repos.tags(repository.owner, repository.repo).take(sampleSize).runCollect
        yield listing(s"Branches for ${repository.fullName}", branches)(ExampleFormat.branchSummary) ++
          listing(s"Tags for ${repository.fullName}", tags)(ExampleFormat.tagSummary)
    }
