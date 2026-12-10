package io.worxbend.gitea4s.examples

import io.worxbend.gitea4s.examples.ExampleSupport.ExampleFailure
import zio.ZIO

object ShowApiReference extends ExampleApp:
  def run: ZIO[Any, ExampleFailure, Unit] =
    ExampleSupport.runExample("Reading the current user") { client =>
      client.users.me.map(user => Seq(s"Authenticated as ${ExampleSupport.userName(user)}"))
    }
