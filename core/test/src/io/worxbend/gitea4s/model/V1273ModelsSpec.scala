package io.worxbend.gitea4s.model

import zio.Chunk
import zio.json.*
import zio.test.*

import java.time.Instant

object V1273ModelsSpec extends ZIOSpecDefault:
  private val sampleInstant: Instant = Instant.parse("2026-09-29T00:00:00Z")
  private val sampleUser: User = User(id = Some(1L), login = Some("octo"))
  private val sampleRepo: Repository = Repository(id = Some(2L), name = Some("api"))
  private val sampleHeadRepo: PullRequestMinimalHeadRepo =
    PullRequestMinimalHeadRepo(id = Some(3L), name = Some("fork"), url = Some("https://gitea.example/u/fork"))
  private val sampleHead: PullRequestMinimalHead =
    PullRequestMinimalHead(ref = Some("feature"), repo = Some(sampleHeadRepo), sha = Some("abc123"))
  private val sampleMinimalPr: PullRequestMinimal =
    PullRequestMinimal(
      base = Some(sampleHead),
      head = Some(sampleHead),
      id = Some(4L),
      number = Some(12L),
      url = Some("https://gitea.example/api/v1/repos/u/api/pulls/12")
    )
  private val sampleStep: ActionWorkflowStep =
    ActionWorkflowStep(
      completedAt = Some(sampleInstant),
      conclusion = Some("success"),
      name = Some("test"),
      number = Some(1L),
      startedAt = Some(sampleInstant),
      status = Some("completed")
    )
  private val sampleRun: ActionWorkflowRun =
    ActionWorkflowRun(
      actor = Some(sampleUser),
      completedAt = Some(sampleInstant),
      conclusion = Some("success"),
      displayTitle = Some("CI"),
      event = Some("push"),
      headBranch = Some("main"),
      headRepository = Some(sampleRepo),
      headSha = Some("deadbeef"),
      htmlUrl = Some("https://gitea.example/u/api/actions/runs/5"),
      id = Some(5L),
      path = Some(".gitea/workflows/ci.yml"),
      previousAttemptUrl = Some("https://gitea.example/u/api/actions/runs/5/attempts/1"),
      pullRequests = Some(Chunk(sampleMinimalPr)),
      repository = Some(sampleRepo),
      repositoryId = Some(2L),
      runAttempt = Some(2L),
      runNumber = Some(9L),
      startedAt = Some(sampleInstant),
      status = Some("completed"),
      triggerActor = Some(sampleUser),
      url = Some("https://gitea.example/api/v1/repos/u/api/actions/runs/5")
    )
  private val sampleJob: ActionWorkflowJob =
    ActionWorkflowJob(
      completedAt = Some(sampleInstant),
      conclusion = Some("success"),
      createdAt = Some(sampleInstant),
      headBranch = Some("main"),
      headSha = Some("deadbeef"),
      htmlUrl = Some("https://gitea.example/u/api/actions/runs/5/jobs/6"),
      id = Some(6L),
      labels = Some(Chunk("ubuntu-latest")),
      name = Some("build"),
      runAttempt = Some(1L),
      runId = Some(5L),
      runUrl = Some("https://gitea.example/api/v1/repos/u/api/actions/runs/5"),
      runnerId = Some(7L),
      runnerName = Some("runner-1"),
      startedAt = Some(sampleInstant),
      status = Some("completed"),
      steps = Some(Chunk(sampleStep)),
      url = Some("https://gitea.example/api/v1/repos/u/api/actions/jobs/6")
    )

  private def roundTripCase[A: JsonCodec](name: String, value: A, expectedFields: Set[String]): Spec[Any, Nothing] =
    test(s"$name round-trips all fields with expected wire keys") {
      val json = value.toJson
      assertTrue(
        json.fromJson[A] == Right(value),
        JsonFieldNames.topLevelSet(json) == Right(expectedFields)
      )
    }

  def spec: Spec[Any, Any] =
    suite("hand-written v1.27.3 models")(
      roundTripCase(
        "ActionWorkflowRun",
        sampleRun,
        Set(
          "actor", "completed_at", "conclusion", "display_title", "event", "head_branch",
          "head_repository", "head_sha", "html_url", "id", "path", "previous_attempt_url",
          "pull_requests", "repository", "repository_id", "run_attempt", "run_number",
          "started_at", "status", "trigger_actor", "url"
        )
      ),
      roundTripCase(
        "ActionWorkflowStep",
        sampleStep,
        Set("completed_at", "conclusion", "name", "number", "started_at", "status")
      ),
      roundTripCase(
        "ActionWorkflowJob",
        sampleJob,
        Set(
          "completed_at", "conclusion", "created_at", "head_branch", "head_sha", "html_url", "id",
          "labels", "name", "run_attempt", "run_id", "run_url", "runner_id", "runner_name",
          "started_at", "status", "steps", "url"
        )
      ),
      roundTripCase(
        "ActionWorkflowRunsResponse",
        ActionWorkflowRunsResponse(totalCount = Some(1L), workflowRuns = Some(Chunk(sampleRun))),
        Set("total_count", "workflow_runs")
      ),
      roundTripCase(
        "ActionWorkflowJobsResponse",
        ActionWorkflowJobsResponse(jobs = Some(Chunk(sampleJob)), totalCount = Some(1L)),
        Set("jobs", "total_count")
      ),
      roundTripCase(
        "PullRequestMinimal",
        sampleMinimalPr,
        Set("base", "head", "id", "number", "url")
      ),
      roundTripCase(
        "PullRequestMinimalHead",
        sampleHead,
        Set("ref", "repo", "sha")
      ),
      roundTripCase(
        "PullRequestMinimalHeadRepo",
        sampleHeadRepo,
        Set("id", "name", "url")
      ),
      roundTripCase(
        "CreatePullReviewCommentReplyOptions",
        CreatePullReviewCommentReplyOptions(body = "Agreed"),
        Set("body")
      ),
      roundTripCase(
        "IssueAssigneesOption",
        IssueAssigneesOption(assignees = Chunk("alice", "bob")),
        Set("assignees")
      )
    )
