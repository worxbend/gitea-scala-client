package io.worxbend.gitea4s.examples

import io.worxbend.gitea4s.examples.ExampleSupport.{ExampleFailure, listing, sampleSize}
import zio.ZIO

object OrgMembers extends ExampleApp:
  private val orgEnv = "GITEA_ORG"

  def run: ZIO[Any, ExampleFailure, Unit] =
    ExampleSupport.runExample("Listing organization members", orgHint) { client =>
      ExampleSupport.optionalEnv(orgEnv) match
        case None => ZIO.succeed(Seq(orgHint))
        case Some(org) =>
          client.orgs
            .members(org)
            .take(sampleSize)
            .runCollect
            .map(members => listing(s"Members of $org", members)(ExampleFormat.userName))
    }

  private def orgHint: String =
    s"Set $orgEnv to list organization members."
