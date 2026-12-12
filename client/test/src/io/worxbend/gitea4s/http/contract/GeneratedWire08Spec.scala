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

object GeneratedWire08Spec extends ZIOSpecDefault:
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
      test("deleteUserRunner") {
        val built = GeneratedActionsRequests.deleteUserRunner(config, "space name")
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.DELETE,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/actions/runners/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("updateUserRunner") {
        val built = GeneratedActionsRequests.updateUserRunner(config, "space name", fixture[contract.EditActionRunnerOption]("{\"disabled\":false}"))
        val request = built.request
        val body = "{\"busy\":false,\"disabled\":false,\"ephemeral\":false,\"id\":3,\"labels\":[{\"id\":3,\"name\":\"example\",\"type\":\"example\"}],\"name\":\"example\",\"status\":\"example\"}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.PATCH,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/actions/runners/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[contract.ActionRunner](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"disabled\":false}".fromJson[zio.json.ast.Json]
        )
      },
      test("getUserWorkflowRuns") {
        val built = GeneratedActionsRequests.getUserWorkflowRuns(config, Some("example"), Some("example"), Some("example"), Some("example"), Some("example"), Some(11), Some(11))
        val request = built.request
        val body = "{\"total_count\":3,\"workflow_runs\":[{\"actor\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"completed_at\":\"2026-09-29T00:00:00Z\",\"conclusion\":\"example\",\"display_title\":\"example\",\"event\":\"example\",\"head_branch\":\"example\",\"head_repository\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"head_sha\":\"example\",\"html_url\":\"example\",\"id\":3,\"path\":\"example\",\"previous_attempt_url\":\"example\",\"pull_requests\":[{\"base\":{\"ref\":\"example\",\"repo\":{\"id\":3,\"name\":\"example\",\"url\":\"example\"},\"sha\":\"example\"},\"head\":{\"ref\":\"example\",\"repo\":{\"id\":3,\"name\":\"example\",\"url\":\"example\"},\"sha\":\"example\"},\"id\":3,\"number\":3,\"url\":\"example\"}],\"repository\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"repository_id\":3,\"run_attempt\":3,\"run_number\":3,\"started_at\":\"2026-09-29T00:00:00Z\",\"status\":\"example\",\"trigger_actor\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"url\":\"example\"}]}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/actions/runs",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[contract.ActionWorkflowRunsResponse](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          request.uri.paramsSeq == Seq(("event", "example"), ("branch", "example"), ("status", "example"), ("actor", "example"), ("head_sha", "example"), ("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("updateUserSecret") {
        val built = GeneratedActionsRequests.updateUserSecret(config, "space name", fixture[contract.CreateOrUpdateSecretOption]("{\"data\":\"example\",\"description\":\"example\"}"))
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(201))
        assertTrue(
          request.method == sttp.model.Method.PUT,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/actions/secrets/space%20name",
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
      test("deleteUserSecret") {
        val built = GeneratedActionsRequests.deleteUserSecret(config, "space name")
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.DELETE,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/actions/secrets/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("getUserVariablesList") {
        val built = GeneratedActionsRequests.getUserVariablesList(config, Some(11), Some(11))
        val request = built.request
        val body = "[{\"data\":\"example\",\"description\":\"example\",\"name\":\"example\",\"owner_id\":3,\"repo_id\":3}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/actions/variables",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.ActionVariable]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("getUserVariable") {
        val built = GeneratedActionsRequests.getUserVariable(config, "space name")
        val request = built.request
        val body = "{\"data\":\"example\",\"description\":\"example\",\"name\":\"example\",\"owner_id\":3,\"repo_id\":3}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/actions/variables/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[contract.ActionVariable](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("updateUserVariable") {
        val built = GeneratedActionsRequests.updateUserVariable(config, "space name", fixture[contract.UpdateVariableOption]("{\"description\":\"example\",\"name\":\"example\",\"value\":\"example\"}"))
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(201))
        assertTrue(
          request.method == sttp.model.Method.PUT,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/actions/variables/space%20name",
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
      test("createUserVariable") {
        val built = GeneratedActionsRequests.createUserVariable(config, "space name", fixture[contract.CreateVariableOption]("{\"description\":\"example\",\"value\":\"example\"}"))
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(201))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/actions/variables/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          decodedFailure(built, StatusCode(409)) == mappedFailure(built, StatusCode(409)),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"description\":\"example\",\"value\":\"example\"}".fromJson[zio.json.ast.Json]
        )
      },
      test("deleteUserVariable") {
        val built = GeneratedActionsRequests.deleteUserVariable(config, "space name")
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(201))
        assertTrue(
          request.method == sttp.model.Method.DELETE,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/actions/variables/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          decodeAt(built, "", StatusCode(204)) == Right(()),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userGetOauth2Application") {
        val built = GeneratedUsersRequests.userGetOauth2Application(config, Some(11), Some(11))
        val request = built.request
        val body = "[{\"client_id\":\"example\",\"client_secret\":\"example\",\"confidential_client\":false,\"created\":\"2026-09-29T00:00:00Z\",\"id\":3,\"name\":\"example\",\"redirect_uris\":[\"example\"],\"skip_secondary_authorization\":false}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/applications/oauth2",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.OAuth2Application]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("userCreateOAuth2Application") {
        val built = GeneratedUsersRequests.userCreateOAuth2Application(config, fixture[contract.CreateOAuth2ApplicationOptions]("{\"confidential_client\":false,\"name\":\"example\",\"redirect_uris\":[\"example\"],\"skip_secondary_authorization\":false}"))
        val request = built.request
        val body = "{\"client_id\":\"example\",\"client_secret\":\"example\",\"confidential_client\":false,\"created\":\"2026-09-29T00:00:00Z\",\"id\":3,\"name\":\"example\",\"redirect_uris\":[\"example\"],\"skip_secondary_authorization\":false}"
        val decoded = decodeAt(built, body, StatusCode(201))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/applications/oauth2",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[contract.OAuth2Application](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"confidential_client\":false,\"name\":\"example\",\"redirect_uris\":[\"example\"],\"skip_secondary_authorization\":false}".fromJson[zio.json.ast.Json]
        )
      },
      test("userGetOAuth2Application") {
        val built = GeneratedUsersRequests.userGetOAuth2Application(config, 11L)
        val request = built.request
        val body = "{\"client_id\":\"example\",\"client_secret\":\"example\",\"confidential_client\":false,\"created\":\"2026-09-29T00:00:00Z\",\"id\":3,\"name\":\"example\",\"redirect_uris\":[\"example\"],\"skip_secondary_authorization\":false}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/applications/oauth2/11",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[contract.OAuth2Application](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userDeleteOAuth2Application") {
        val built = GeneratedUsersRequests.userDeleteOAuth2Application(config, 11L)
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.DELETE,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/applications/oauth2/11",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userUpdateOAuth2Application") {
        val built = GeneratedUsersRequests.userUpdateOAuth2Application(config, 11L, fixture[contract.CreateOAuth2ApplicationOptions]("{\"confidential_client\":false,\"name\":\"example\",\"redirect_uris\":[\"example\"],\"skip_secondary_authorization\":false}"))
        val request = built.request
        val body = "{\"client_id\":\"example\",\"client_secret\":\"example\",\"confidential_client\":false,\"created\":\"2026-09-29T00:00:00Z\",\"id\":3,\"name\":\"example\",\"redirect_uris\":[\"example\"],\"skip_secondary_authorization\":false}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.PATCH,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/applications/oauth2/11",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[contract.OAuth2Application](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"confidential_client\":false,\"name\":\"example\",\"redirect_uris\":[\"example\"],\"skip_secondary_authorization\":false}".fromJson[zio.json.ast.Json]
        )
      },
      test("userUpdateAvatar") {
        val built = GeneratedUsersRequests.userUpdateAvatar(config, fixture[contract.UpdateUserAvatarOption]("{\"image\":\"example\"}"))
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/avatar",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"image\":\"example\"}".fromJson[zio.json.ast.Json]
        )
      },
      test("userDeleteAvatar") {
        val built = GeneratedUsersRequests.userDeleteAvatar(config)
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.DELETE,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/avatar",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userListBlocks") {
        val built = GeneratedUsersRequests.userListBlocks(config, Some(11), Some(11))
        val request = built.request
        val body = "[{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/blocks",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.User]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("userCheckUserBlock") {
        val built = GeneratedUsersRequests.userCheckUserBlock(config, "space name")
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/blocks/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userBlockUser") {
        val built = GeneratedUsersRequests.userBlockUser(config, "space name", Some("example"))
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.PUT,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/blocks/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          request.uri.paramsSeq == Seq(("note", "example")),
          request.body == NoBody
        )
      },
      test("userUnblockUser") {
        val built = GeneratedUsersRequests.userUnblockUser(config, "space name")
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.DELETE,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/blocks/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userListEmails") {
        val built = GeneratedUsersRequests.userListEmails(config)
        val request = built.request
        val body = "[{\"email\":\"example\",\"primary\":false,\"user_id\":3,\"username\":\"example\",\"verified\":false}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/emails",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.Email]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userAddEmail") {
        val built = GeneratedUsersRequests.userAddEmail(config, fixture[contract.CreateEmailOption]("{\"emails\":[\"example\"]}"))
        val request = built.request
        val body = "[{\"email\":\"example\",\"primary\":false,\"user_id\":3,\"username\":\"example\",\"verified\":false}]"
        val decoded = decodeAt(built, body, StatusCode(201))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/emails",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[Chunk[contract.Email]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"emails\":[\"example\"]}".fromJson[zio.json.ast.Json]
        )
      },
      test("userDeleteEmail") {
        val built = GeneratedUsersRequests.userDeleteEmail(config, fixture[contract.DeleteEmailOption]("{\"emails\":[\"example\"]}"))
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.DELETE,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/emails",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"emails\":[\"example\"]}".fromJson[zio.json.ast.Json]
        )
      },
      test("userCurrentListFollowers") {
        val built = GeneratedUsersRequests.userCurrentListFollowers(config, Some(11), Some(11))
        val request = built.request
        val body = "[{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/followers",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.User]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("userCurrentListFollowing") {
        val built = GeneratedUsersRequests.userCurrentListFollowing(config, Some(11), Some(11))
        val request = built.request
        val body = "[{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/following",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.User]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("userCurrentCheckFollowing") {
        val built = GeneratedUsersRequests.userCurrentCheckFollowing(config, "space name")
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/following/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userCurrentPutFollow") {
        val built = GeneratedUsersRequests.userCurrentPutFollow(config, "space name")
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.PUT,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/following/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userCurrentDeleteFollow") {
        val built = GeneratedUsersRequests.userCurrentDeleteFollow(config, "space name")
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.DELETE,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/following/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("getVerificationToken") {
        val built = GeneratedUsersRequests.getVerificationToken(config)
        val request = built.request
        val body = "example"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/gpg_key_token",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(body),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.header("Accept").contains("text/plain"),
          request.body == NoBody
        )
      }
    )
