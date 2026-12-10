package io.worxbend.gitea4s.examples

import io.worxbend.gitea4s.examples.ExampleSupport.{ExampleFailure, ownerEnv, repoEnv, sampleSize}
import zio.ZIO

object ListBranchesAndTags extends ExampleApp:
  def run: ZIO[Any, ExampleFailure, Unit] =
    ExampleSupport.runExample("Listing branches and tags", repositoryHint) { client =>
      ExampleSupport.repositoryFromEnv match
        case None => ZIO.succeed(Seq(repositoryHint))
        case Some(repository @ RepositoryRef(owner, repo)) =>
          for
            branches <- client.repos.branches(owner, repo).take(sampleSize).runCollect
            tags <- client.repos.tags(owner, repo).take(sampleSize).runCollect
          yield (s"Branches for ${repository.fullName}: ${branches.size}" +:
            branches.map(branch => s"- ${ExampleSupport.branchSummary(branch)}")) ++
            (s"Tags for ${repository.fullName}: ${tags.size}" +:
              tags.map(tag => s"- ${ExampleSupport.tagSummary(tag)}"))
    }

  private def repositoryHint: String =
    s"Set $ownerEnv and $repoEnv to list repository branches and tags."
