package io.worxbend.gitea4s.http.contract

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.*
import io.worxbend.gitea4s.http.HttpSpecFixtures.*
import io.worxbend.gitea4s.model.contract
import sttp.client4.*
import sttp.model.StatusCode
import zio.Chunk
import zio.json.*
import zio.test.*

object GeneratedWire04Spec extends ZIOSpecDefault:
  /** A non-empty error payload, so a decoder that dropped the body on an error status would fail. */
  private val errorBody = """{"message":"wire failure"}"""

  private def decodeAt[A](built: GiteaRequest[A], body: String, status: StatusCode): Either[GiteaError, A] =
    built.decode(built.request.send(respond(body, status)))

  /** What `built` decodes from an `errorBody` response with `status`. */
  private def decodedFailure(built: GiteaRequest[?], status: StatusCode): Either[GiteaError, Any] =
    decodeAt(built, errorBody, status)

  /** What `GiteaResponseMapper.toError` makes of that same response. */
  private def mappedFailure(built: GiteaRequest[?], status: StatusCode): Either[GiteaError, Any] =
    val response = built.request.send(respond(errorBody, status))
    // The body type is abstract here; restating the body gives toError its Response[String].
    Left(GiteaResponseMapper.toError(response.copy(body = errorBody)))

  private def fixture[A: JsonDecoder](json: String): A =
    json.fromJson[A].fold(message => throw AssertionError(s"fixture does not decode: $message"), identity)

  def spec: Spec[Any, Any] =
    suite("generated contract wire requests")(
      test("updateRepoSecret") {
        val built = GeneratedActionsRequests.updateRepoSecret(config, "space name", "space name", "space name", fixture[contract.CreateOrUpdateSecretOption]("{\"data\":\"example\",\"description\":\"example\"}"))
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(201))
        assertTrue(
          request.method == sttp.model.Method.PUT,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/actions/secrets/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          decodeAt(built, "", StatusCode(204)) == Right(()),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"data\":\"example\",\"description\":\"example\"}".fromJson[zio.json.ast.Json]
        )
      },
      test("deleteRepoSecret") {
        val built = GeneratedActionsRequests.deleteRepoSecret(config, "space name", "space name", "space name")
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.DELETE,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/actions/secrets/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("ListActionTasks") {
        val built = GeneratedActionsRequests.ListActionTasks(config, "space name", "space name", Some(11), Some(11))
        val request = built.request
        val body = "{\"total_count\":3,\"workflow_runs\":[{\"created_at\":\"2026-09-29T00:00:00Z\",\"display_title\":\"example\",\"event\":\"example\",\"head_branch\":\"example\",\"head_sha\":\"example\",\"id\":3,\"name\":\"example\",\"run_number\":3,\"run_started_at\":\"2026-09-29T00:00:00Z\",\"status\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"workflow_id\":\"example\"}]}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/actions/tasks",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[contract.ActionTaskResponse](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          decodedFailure(built, StatusCode(409)) == mappedFailure(built, StatusCode(409)),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("getRepoVariablesList") {
        val built = GeneratedActionsRequests.getRepoVariablesList(config, "space name", "space name", Some(11), Some(11))
        val request = built.request
        val body = "[{\"data\":\"example\",\"description\":\"example\",\"name\":\"example\",\"owner_id\":3,\"repo_id\":3}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/actions/variables",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.ActionVariable]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("getRepoVariable") {
        val built = GeneratedActionsRequests.getRepoVariable(config, "space name", "space name", "space name")
        val request = built.request
        val body = "{\"data\":\"example\",\"description\":\"example\",\"name\":\"example\",\"owner_id\":3,\"repo_id\":3}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/actions/variables/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[contract.ActionVariable](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("updateRepoVariable") {
        val built = GeneratedActionsRequests.updateRepoVariable(config, "space name", "space name", "space name", fixture[contract.UpdateVariableOption]("{\"description\":\"example\",\"name\":\"example\",\"value\":\"example\"}"))
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(201))
        assertTrue(
          request.method == sttp.model.Method.PUT,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/actions/variables/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          decodeAt(built, "", StatusCode(204)) == Right(()),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"description\":\"example\",\"name\":\"example\",\"value\":\"example\"}".fromJson[zio.json.ast.Json]
        )
      },
      test("createRepoVariable") {
        val built = GeneratedActionsRequests.createRepoVariable(config, "space name", "space name", "space name", fixture[contract.CreateVariableOption]("{\"description\":\"example\",\"value\":\"example\"}"))
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(201))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/actions/variables/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          decodedFailure(built, StatusCode(409)) == mappedFailure(built, StatusCode(409)),
          decodedFailure(built, StatusCode(500)) == mappedFailure(built, StatusCode(500)),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"description\":\"example\",\"value\":\"example\"}".fromJson[zio.json.ast.Json]
        )
      },
      test("deleteRepoVariable") {
        val built = GeneratedActionsRequests.deleteRepoVariable(config, "space name", "space name", "space name")
        val request = built.request
        val body = "{\"data\":\"example\",\"description\":\"example\",\"name\":\"example\",\"owner_id\":3,\"repo_id\":3}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.DELETE,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/actions/variables/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(Some(fixture[contract.ActionVariable](body))),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          decodeAt(built, "", StatusCode(201)) == Right(None),
          decodeAt(built, "", StatusCode(204)) == Right(None),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("ActionsListRepositoryWorkflows") {
        val built = GeneratedActionsRequests.ActionsListRepositoryWorkflows(config, "space name", "space name")
        val request = built.request
        val body = "{\"total_count\":3,\"workflows\":[{\"badge_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"deleted_at\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":\"example\",\"name\":\"example\",\"path\":\"example\",\"state\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\"}]}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/actions/workflows",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[contract.ActionWorkflowResponse](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          decodedFailure(built, StatusCode(500)) == mappedFailure(built, StatusCode(500)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("ActionsGetWorkflow") {
        val built = GeneratedActionsRequests.ActionsGetWorkflow(config, "space name", "space name", "space name")
        val request = built.request
        val body = "{\"badge_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"deleted_at\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":\"example\",\"name\":\"example\",\"path\":\"example\",\"state\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\"}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/actions/workflows/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[contract.ActionWorkflow](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          decodedFailure(built, StatusCode(500)) == mappedFailure(built, StatusCode(500)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("ActionsDisableWorkflow") {
        val built = GeneratedActionsRequests.ActionsDisableWorkflow(config, "space name", "space name", "space name")
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.PUT,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/actions/workflows/space%20name/disable",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("ActionsDispatchWorkflow") {
        val built = GeneratedActionsRequests.ActionsDispatchWorkflow(config, "space name", "space name", "space name", fixture[contract.CreateActionWorkflowDispatch]("{\"inputs\":{\"example\":\"example\"},\"ref\":\"example\"}"), Some(true), Some(11L))
        val request = built.request
        val body = "{\"html_url\":\"example\",\"run_url\":\"example\",\"workflow_run_id\":3}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/actions/workflows/space%20name/dispatches",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(Some(fixture[contract.RunDetails](body))),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          decodeAt(built, "", StatusCode(204)) == Right(None),
          request.uri.paramsSeq == Seq(("return_run_details", "true"), ("scoped_workflow_source_repo_id", "11")),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"inputs\":{\"example\":\"example\"},\"ref\":\"example\"}".fromJson[zio.json.ast.Json]
        )
      },
      test("ActionsEnableWorkflow") {
        val built = GeneratedActionsRequests.ActionsEnableWorkflow(config, "space name", "space name", "space name")
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.PUT,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/actions/workflows/space%20name/enable",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          decodedFailure(built, StatusCode(409)) == mappedFailure(built, StatusCode(409)),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("repoListActivityFeeds") {
        val built = GeneratedReposRequests.repoListActivityFeeds(config, "space name", "space name", Some("example"), Some(11), Some(11))
        val request = built.request
        val body = "[{\"act_user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"act_user_id\":3,\"comment\":{\"assets\":[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}],\"body\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":3,\"issue_url\":\"example\",\"original_author\":\"example\",\"original_author_id\":3,\"pull_request_url\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}},\"comment_id\":3,\"content\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"id\":3,\"is_private\":false,\"op_type\":\"create_repo\",\"ref_name\":\"example\",\"repo\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"repo_id\":3,\"user_id\":3}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/activities/feeds",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.Activity]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("date", "example"), ("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("repoUpdateAvatar") {
        val built = GeneratedReposRequests.repoUpdateAvatar(config, "space name", "space name", fixture[contract.UpdateRepoAvatarOption]("{\"image\":\"example\"}"))
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/avatar",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"image\":\"example\"}".fromJson[zio.json.ast.Json]
        )
      },
      test("repoDeleteAvatar") {
        val built = GeneratedReposRequests.repoDeleteAvatar(config, "space name", "space name")
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.DELETE,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/avatar",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("repoAddCollaborator") {
        val built = GeneratedReposRequests.repoAddCollaborator(config, "space name", "space name", "space name", fixture[contract.AddCollaboratorOption]("{\"permission\":\"read\"}"))
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.PUT,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/collaborators/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"permission\":\"read\"}".fromJson[zio.json.ast.Json]
        )
      },
      test("repoDeleteCollaborator") {
        val built = GeneratedReposRequests.repoDeleteCollaborator(config, "space name", "space name", "space name")
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.DELETE,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/collaborators/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("repoGetAllCommits") {
        val built = GeneratedReposRequests.repoGetAllCommits(config, "space name", "space name", Some("example"), Some("example"), Some(java.time.Instant.parse("2026-09-29T00:00:00Z")), Some(java.time.Instant.parse("2026-09-29T00:00:00Z")), Some(true), Some(true), Some(true), Some(11), Some(11), Some("example"))
        val request = built.request
        val body = "[{\"author\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"committer\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"message\":\"example\",\"tree\":{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"},\"url\":\"example\",\"verification\":{\"payload\":\"example\",\"reason\":\"example\",\"signature\":\"example\",\"signer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"verified\":false}},\"committer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"created\":\"2026-09-29T00:00:00Z\",\"files\":[{\"filename\":\"example\",\"status\":\"example\"}],\"html_url\":\"example\",\"parents\":[{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"}],\"sha\":\"example\",\"stats\":{\"additions\":3,\"deletions\":3,\"total\":3},\"url\":\"example\"}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/commits",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.Commit]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(409)) == mappedFailure(built, StatusCode(409)),
          request.uri.paramsSeq == Seq(("sha", "example"), ("path", "example"), ("since", "2026-09-29T00:00:00Z"), ("until", "2026-09-29T00:00:00Z"), ("stat", "true"), ("verification", "true"), ("files", "true"), ("page", "11"), ("limit", "11"), ("not", "example")),
          request.body == NoBody
        )
      },
      test("repoCompareDiff") {
        val built = GeneratedReposRequests.repoCompareDiff(config, "space name", "space name", "space name", Some(contract.CompareOutput.Diff))
        val request = built.request
        val body = "diff --git a/file b/file\n"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/compare/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(Right("diff --git a/file b/file\n")),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          request.uri.paramsSeq == Seq(("output", "diff")),
          request.header("Accept").contains("text/plain"),
          request.body == NoBody
        )
      },
      test("repoChangeFiles") {
        val built = GeneratedReposRequests.repoChangeFiles(config, "space name", "space name", fixture[contract.ChangeFilesOptions]("{\"author\":{\"email\":\"example\",\"name\":\"example\"},\"branch\":\"example\",\"committer\":{\"email\":\"example\",\"name\":\"example\"},\"dates\":{\"author\":\"2026-09-29T00:00:00Z\",\"committer\":\"2026-09-29T00:00:00Z\"},\"files\":[{\"content\":\"example\",\"from_path\":\"example\",\"operation\":\"create\",\"path\":\"example\",\"sha\":\"example\"}],\"force_push\":false,\"message\":\"example\",\"new_branch\":\"example\",\"signoff\":false}"))
        val request = built.request
        val body = "{\"commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"committer\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"created\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"message\":\"example\",\"parents\":[{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"}],\"sha\":\"example\",\"tree\":{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"},\"url\":\"example\"},\"files\":[{\"_links\":{\"git\":\"example\",\"html\":\"example\",\"self\":\"example\"},\"content\":\"example\",\"download_url\":\"example\",\"encoding\":\"example\",\"git_url\":\"example\",\"html_url\":\"example\",\"last_author_date\":\"2026-09-29T00:00:00Z\",\"last_commit_message\":\"example\",\"last_commit_sha\":\"example\",\"last_committer_date\":\"2026-09-29T00:00:00Z\",\"lfs_oid\":\"example\",\"lfs_size\":3,\"name\":\"example\",\"path\":\"example\",\"sha\":\"example\",\"size\":3,\"submodule_git_url\":\"example\",\"target\":\"example\",\"type\":\"example\",\"url\":\"example\"}],\"verification\":{\"payload\":\"example\",\"reason\":\"example\",\"signature\":\"example\",\"signer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"verified\":false}}"
        val decoded = decodeAt(built, body, StatusCode(201))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/contents",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[contract.FilesResponse](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          decodedFailure(built, StatusCode(423)) == mappedFailure(built, StatusCode(423)),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"author\":{\"email\":\"example\",\"name\":\"example\"},\"branch\":\"example\",\"committer\":{\"email\":\"example\",\"name\":\"example\"},\"dates\":{\"author\":\"2026-09-29T00:00:00Z\",\"committer\":\"2026-09-29T00:00:00Z\"},\"files\":[{\"content\":\"example\",\"from_path\":\"example\",\"operation\":\"create\",\"path\":\"example\",\"sha\":\"example\"}],\"force_push\":false,\"message\":\"example\",\"new_branch\":\"example\",\"signoff\":false}".fromJson[zio.json.ast.Json]
        )
      },
      test("repoGetContentsExt") {
        val built = GeneratedReposRequests.repoGetContentsExt(config, "space name", "space name", "space name", Some("example"), Some("example"))
        val request = built.request
        val body = "{\"dir_contents\":[{\"_links\":{\"git\":\"example\",\"html\":\"example\",\"self\":\"example\"},\"content\":\"example\",\"download_url\":\"example\",\"encoding\":\"example\",\"git_url\":\"example\",\"html_url\":\"example\",\"last_author_date\":\"2026-09-29T00:00:00Z\",\"last_commit_message\":\"example\",\"last_commit_sha\":\"example\",\"last_committer_date\":\"2026-09-29T00:00:00Z\",\"lfs_oid\":\"example\",\"lfs_size\":3,\"name\":\"example\",\"path\":\"example\",\"sha\":\"example\",\"size\":3,\"submodule_git_url\":\"example\",\"target\":\"example\",\"type\":\"example\",\"url\":\"example\"}],\"file_contents\":{\"_links\":{\"git\":\"example\",\"html\":\"example\",\"self\":\"example\"},\"content\":\"example\",\"download_url\":\"example\",\"encoding\":\"example\",\"git_url\":\"example\",\"html_url\":\"example\",\"last_author_date\":\"2026-09-29T00:00:00Z\",\"last_commit_message\":\"example\",\"last_commit_sha\":\"example\",\"last_committer_date\":\"2026-09-29T00:00:00Z\",\"lfs_oid\":\"example\",\"lfs_size\":3,\"name\":\"example\",\"path\":\"example\",\"sha\":\"example\",\"size\":3,\"submodule_git_url\":\"example\",\"target\":\"example\",\"type\":\"example\",\"url\":\"example\"}}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/contents-ext/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[contract.ContentsExtResponse](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("ref", "example"), ("includes", "example")),
          request.body == NoBody
        )
      },
      test("repoUpdateFile") {
        val built = GeneratedReposRequests.repoUpdateFile(config, "space name", "space name", "space name", fixture[contract.UpdateFileOptions]("{\"author\":{\"email\":\"example\",\"name\":\"example\"},\"branch\":\"example\",\"committer\":{\"email\":\"example\",\"name\":\"example\"},\"content\":\"example\",\"dates\":{\"author\":\"2026-09-29T00:00:00Z\",\"committer\":\"2026-09-29T00:00:00Z\"},\"force_push\":false,\"from_path\":\"example\",\"message\":\"example\",\"new_branch\":\"example\",\"sha\":\"example\",\"signoff\":false}"))
        val request = built.request
        val body = "{\"commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"committer\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"created\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"message\":\"example\",\"parents\":[{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"}],\"sha\":\"example\",\"tree\":{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"},\"url\":\"example\"},\"content\":{\"_links\":{\"git\":\"example\",\"html\":\"example\",\"self\":\"example\"},\"content\":\"example\",\"download_url\":\"example\",\"encoding\":\"example\",\"git_url\":\"example\",\"html_url\":\"example\",\"last_author_date\":\"2026-09-29T00:00:00Z\",\"last_commit_message\":\"example\",\"last_commit_sha\":\"example\",\"last_committer_date\":\"2026-09-29T00:00:00Z\",\"lfs_oid\":\"example\",\"lfs_size\":3,\"name\":\"example\",\"path\":\"example\",\"sha\":\"example\",\"size\":3,\"submodule_git_url\":\"example\",\"target\":\"example\",\"type\":\"example\",\"url\":\"example\"},\"verification\":{\"payload\":\"example\",\"reason\":\"example\",\"signature\":\"example\",\"signer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"verified\":false}}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.PUT,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/contents/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[contract.FileResponse](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          decodedFailure(built, StatusCode(423)) == mappedFailure(built, StatusCode(423)),
          decodeAt(built, "{\"commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"committer\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"created\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"message\":\"example\",\"parents\":[{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"}],\"sha\":\"example\",\"tree\":{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"},\"url\":\"example\"},\"content\":{\"_links\":{\"git\":\"example\",\"html\":\"example\",\"self\":\"example\"},\"content\":\"example\",\"download_url\":\"example\",\"encoding\":\"example\",\"git_url\":\"example\",\"html_url\":\"example\",\"last_author_date\":\"2026-09-29T00:00:00Z\",\"last_commit_message\":\"example\",\"last_commit_sha\":\"example\",\"last_committer_date\":\"2026-09-29T00:00:00Z\",\"lfs_oid\":\"example\",\"lfs_size\":3,\"name\":\"example\",\"path\":\"example\",\"sha\":\"example\",\"size\":3,\"submodule_git_url\":\"example\",\"target\":\"example\",\"type\":\"example\",\"url\":\"example\"},\"verification\":{\"payload\":\"example\",\"reason\":\"example\",\"signature\":\"example\",\"signer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"verified\":false}}", StatusCode(201)) == Right(fixture[contract.FileResponse]("{\"commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"committer\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"created\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"message\":\"example\",\"parents\":[{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"}],\"sha\":\"example\",\"tree\":{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"},\"url\":\"example\"},\"content\":{\"_links\":{\"git\":\"example\",\"html\":\"example\",\"self\":\"example\"},\"content\":\"example\",\"download_url\":\"example\",\"encoding\":\"example\",\"git_url\":\"example\",\"html_url\":\"example\",\"last_author_date\":\"2026-09-29T00:00:00Z\",\"last_commit_message\":\"example\",\"last_commit_sha\":\"example\",\"last_committer_date\":\"2026-09-29T00:00:00Z\",\"lfs_oid\":\"example\",\"lfs_size\":3,\"name\":\"example\",\"path\":\"example\",\"sha\":\"example\",\"size\":3,\"submodule_git_url\":\"example\",\"target\":\"example\",\"type\":\"example\",\"url\":\"example\"},\"verification\":{\"payload\":\"example\",\"reason\":\"example\",\"signature\":\"example\",\"signer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"verified\":false}}")),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"author\":{\"email\":\"example\",\"name\":\"example\"},\"branch\":\"example\",\"committer\":{\"email\":\"example\",\"name\":\"example\"},\"content\":\"example\",\"dates\":{\"author\":\"2026-09-29T00:00:00Z\",\"committer\":\"2026-09-29T00:00:00Z\"},\"force_push\":false,\"from_path\":\"example\",\"message\":\"example\",\"new_branch\":\"example\",\"sha\":\"example\",\"signoff\":false}".fromJson[zio.json.ast.Json]
        )
      },
      test("repoCreateFile") {
        val built = GeneratedReposRequests.repoCreateFile(config, "space name", "space name", "space name", fixture[contract.CreateFileOptions]("{\"author\":{\"email\":\"example\",\"name\":\"example\"},\"branch\":\"example\",\"committer\":{\"email\":\"example\",\"name\":\"example\"},\"content\":\"example\",\"dates\":{\"author\":\"2026-09-29T00:00:00Z\",\"committer\":\"2026-09-29T00:00:00Z\"},\"force_push\":false,\"message\":\"example\",\"new_branch\":\"example\",\"signoff\":false}"))
        val request = built.request
        val body = "{\"commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"committer\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"created\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"message\":\"example\",\"parents\":[{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"}],\"sha\":\"example\",\"tree\":{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"},\"url\":\"example\"},\"content\":{\"_links\":{\"git\":\"example\",\"html\":\"example\",\"self\":\"example\"},\"content\":\"example\",\"download_url\":\"example\",\"encoding\":\"example\",\"git_url\":\"example\",\"html_url\":\"example\",\"last_author_date\":\"2026-09-29T00:00:00Z\",\"last_commit_message\":\"example\",\"last_commit_sha\":\"example\",\"last_committer_date\":\"2026-09-29T00:00:00Z\",\"lfs_oid\":\"example\",\"lfs_size\":3,\"name\":\"example\",\"path\":\"example\",\"sha\":\"example\",\"size\":3,\"submodule_git_url\":\"example\",\"target\":\"example\",\"type\":\"example\",\"url\":\"example\"},\"verification\":{\"payload\":\"example\",\"reason\":\"example\",\"signature\":\"example\",\"signer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"verified\":false}}"
        val decoded = decodeAt(built, body, StatusCode(201))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/contents/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[contract.FileResponse](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          decodedFailure(built, StatusCode(423)) == mappedFailure(built, StatusCode(423)),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"author\":{\"email\":\"example\",\"name\":\"example\"},\"branch\":\"example\",\"committer\":{\"email\":\"example\",\"name\":\"example\"},\"content\":\"example\",\"dates\":{\"author\":\"2026-09-29T00:00:00Z\",\"committer\":\"2026-09-29T00:00:00Z\"},\"force_push\":false,\"message\":\"example\",\"new_branch\":\"example\",\"signoff\":false}".fromJson[zio.json.ast.Json]
        )
      },
      test("repoDeleteFile") {
        val built = GeneratedReposRequests.repoDeleteFile(config, "space name", "space name", "space name", fixture[contract.DeleteFileOptions]("{\"author\":{\"email\":\"example\",\"name\":\"example\"},\"branch\":\"example\",\"committer\":{\"email\":\"example\",\"name\":\"example\"},\"dates\":{\"author\":\"2026-09-29T00:00:00Z\",\"committer\":\"2026-09-29T00:00:00Z\"},\"force_push\":false,\"message\":\"example\",\"new_branch\":\"example\",\"sha\":\"example\",\"signoff\":false}"))
        val request = built.request
        val body = "{\"commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"committer\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"created\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"message\":\"example\",\"parents\":[{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"}],\"sha\":\"example\",\"tree\":{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"},\"url\":\"example\"},\"content\":null,\"verification\":{\"payload\":\"example\",\"reason\":\"example\",\"signature\":\"example\",\"signer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"verified\":false}}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.DELETE,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/contents/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[contract.FileDeleteResponse](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          decodedFailure(built, StatusCode(423)) == mappedFailure(built, StatusCode(423)),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"author\":{\"email\":\"example\",\"name\":\"example\"},\"branch\":\"example\",\"committer\":{\"email\":\"example\",\"name\":\"example\"},\"dates\":{\"author\":\"2026-09-29T00:00:00Z\",\"committer\":\"2026-09-29T00:00:00Z\"},\"force_push\":false,\"message\":\"example\",\"new_branch\":\"example\",\"sha\":\"example\",\"signoff\":false}".fromJson[zio.json.ast.Json]
        )
      },
      test("repoApplyDiffPatch") {
        val built = GeneratedReposRequests.repoApplyDiffPatch(config, "space name", "space name", fixture[contract.ApplyDiffPatchFileOptions]("{\"author\":{\"email\":\"example\",\"name\":\"example\"},\"branch\":\"example\",\"committer\":{\"email\":\"example\",\"name\":\"example\"},\"content\":\"example\",\"dates\":{\"author\":\"2026-09-29T00:00:00Z\",\"committer\":\"2026-09-29T00:00:00Z\"},\"force_push\":false,\"message\":\"example\",\"new_branch\":\"example\",\"signoff\":false}"))
        val request = built.request
        val body = "{\"commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"committer\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"created\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"message\":\"example\",\"parents\":[{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"}],\"sha\":\"example\",\"tree\":{\"created\":\"2026-09-29T00:00:00Z\",\"sha\":\"example\",\"url\":\"example\"},\"url\":\"example\"},\"content\":{\"_links\":{\"git\":\"example\",\"html\":\"example\",\"self\":\"example\"},\"content\":\"example\",\"download_url\":\"example\",\"encoding\":\"example\",\"git_url\":\"example\",\"html_url\":\"example\",\"last_author_date\":\"2026-09-29T00:00:00Z\",\"last_commit_message\":\"example\",\"last_commit_sha\":\"example\",\"last_committer_date\":\"2026-09-29T00:00:00Z\",\"lfs_oid\":\"example\",\"lfs_size\":3,\"name\":\"example\",\"path\":\"example\",\"sha\":\"example\",\"size\":3,\"submodule_git_url\":\"example\",\"target\":\"example\",\"type\":\"example\",\"url\":\"example\"},\"verification\":{\"payload\":\"example\",\"reason\":\"example\",\"signature\":\"example\",\"signer\":{\"email\":\"example\",\"name\":\"example\",\"username\":\"example\"},\"verified\":false}}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/diffpatch",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[contract.FileResponse](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(423)) == mappedFailure(built, StatusCode(423)),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"author\":{\"email\":\"example\",\"name\":\"example\"},\"branch\":\"example\",\"committer\":{\"email\":\"example\",\"name\":\"example\"},\"content\":\"example\",\"dates\":{\"author\":\"2026-09-29T00:00:00Z\",\"committer\":\"2026-09-29T00:00:00Z\"},\"force_push\":false,\"message\":\"example\",\"new_branch\":\"example\",\"signoff\":false}".fromJson[zio.json.ast.Json]
        )
      },
      test("repoGetEditorConfig") {
        val built = GeneratedReposRequests.repoGetEditorConfig(config, "space name", "space name", "space name", Some("example"))
        val request = built.request
        val body = "root = true\n"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/editorconfig/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(body),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("ref", "example")),
          request.body == NoBody
        )
      },
      test("repoGetFileContents") {
        val built = GeneratedReposRequests.repoGetFileContents(config, "space name", "space name", Some("example"), "example")
        val request = built.request
        val body = "[{\"_links\":{\"git\":\"example\",\"html\":\"example\",\"self\":\"example\"},\"content\":\"example\",\"download_url\":\"example\",\"encoding\":\"example\",\"git_url\":\"example\",\"html_url\":\"example\",\"last_author_date\":\"2026-09-29T00:00:00Z\",\"last_commit_message\":\"example\",\"last_commit_sha\":\"example\",\"last_committer_date\":\"2026-09-29T00:00:00Z\",\"lfs_oid\":\"example\",\"lfs_size\":3,\"name\":\"example\",\"path\":\"example\",\"sha\":\"example\",\"size\":3,\"submodule_git_url\":\"example\",\"target\":\"example\",\"type\":\"example\",\"url\":\"example\"}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/file-contents",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.ContentsResponse]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("ref", "example"), ("body", "example")),
          request.body == NoBody
        )
      },
      test("repoGetFileContentsPost") {
        val built = GeneratedReposRequests.repoGetFileContentsPost(config, "space name", "space name", fixture[contract.GetFilesOptions]("{\"files\":[\"example\"]}"), Some("example"))
        val request = built.request
        val body = "[{\"_links\":{\"git\":\"example\",\"html\":\"example\",\"self\":\"example\"},\"content\":\"example\",\"download_url\":\"example\",\"encoding\":\"example\",\"git_url\":\"example\",\"html_url\":\"example\",\"last_author_date\":\"2026-09-29T00:00:00Z\",\"last_commit_message\":\"example\",\"last_commit_sha\":\"example\",\"last_committer_date\":\"2026-09-29T00:00:00Z\",\"lfs_oid\":\"example\",\"lfs_size\":3,\"name\":\"example\",\"path\":\"example\",\"sha\":\"example\",\"size\":3,\"submodule_git_url\":\"example\",\"target\":\"example\",\"type\":\"example\",\"url\":\"example\"}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/file-contents",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[Chunk[contract.ContentsResponse]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("ref", "example")),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"files\":[\"example\"]}".fromJson[zio.json.ast.Json]
        )
      },
      test("listForks") {
        val built = GeneratedReposRequests.listForks(config, "space name", "space name", Some(11), Some(11))
        val request = built.request
        val body = "[{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/forks",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.Repository]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      }
    )
