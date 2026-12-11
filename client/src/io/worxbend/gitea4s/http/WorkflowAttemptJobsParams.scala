package io.worxbend.gitea4s.http

final case class WorkflowAttemptJobsParams(
    status: Option[String] = None,
    page: Option[Int] = None,
    limit: Option[Int] = None
)
