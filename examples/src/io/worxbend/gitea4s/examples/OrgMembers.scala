package io.worxbend.gitea4s.examples

import io.worxbend.gitea4s.examples.ExampleSupport.{ExampleFailure, listing, sampleSize}
import zio.ZIO

object OrgMembers extends ExampleApp:
  private val orgEnv = "GITEA_ORG"

  def run: ZIO[Any, ExampleFailure, Unit] =
    ExampleSupport.runEnvExample("Listing organization members", orgEnv, "list organization members") { (client, org) =>
      client.orgs
        .members(org)
        .take(sampleSize)
        .runCollect
        .map(members => listing(s"Members of $org", members)(ExampleFormat.userName))
    }
