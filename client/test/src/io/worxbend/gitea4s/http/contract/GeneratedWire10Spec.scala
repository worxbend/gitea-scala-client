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

object GeneratedWire10Spec extends ZIOSpecDefault:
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
      test("orgListUserOrgs") {
        val built = GeneratedUsersRequests.orgListUserOrgs(config, "space name", Some(11), Some(11))
        val request = built.request
        val body = "[{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/users/space%20name/orgs",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.Organization]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("orgGetUserPermissions") {
        val built = GeneratedUsersRequests.orgGetUserPermissions(config, "space name", "space name")
        val request = built.request
        val body = "{\"can_create_repository\":false,\"can_read\":false,\"can_write\":false,\"is_admin\":false,\"is_owner\":false}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/users/space%20name/orgs/space%20name/permissions",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[contract.OrganizationPermissions](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userListStarred") {
        val built = GeneratedUsersRequests.userListStarred(config, "space name", Some(11), Some(11))
        val request = built.request
        val body = "[{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/users/space%20name/starred",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.Repository]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("userListSubscriptions") {
        val built = GeneratedUsersRequests.userListSubscriptions(config, "space name", Some(11), Some(11))
        val request = built.request
        val body = "[{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/users/space%20name/subscriptions",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.Repository]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("userGetTokens") {
        val built = GeneratedUsersRequests.userGetTokens(config, "space name", Some(11), Some(11))
        val request = built.request
        val body = "[{\"created_at\":\"2026-09-29T00:00:00Z\",\"id\":3,\"last_used_at\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"scopes\":[\"example\"],\"sha1\":\"example\",\"token_last_eight\":\"example\"}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/users/space%20name/tokens",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.AccessToken]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("userCreateToken") {
        val built = GeneratedUsersRequests.userCreateToken(config, "space name", fixture[contract.CreateAccessTokenOption]("{\"name\":\"example\",\"scopes\":[\"example\"]}"))
        val request = built.request
        val body = "{\"created_at\":\"2026-09-29T00:00:00Z\",\"id\":3,\"last_used_at\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"scopes\":[\"example\"],\"sha1\":\"example\",\"token_last_eight\":\"example\"}"
        val decoded = decodeAt(built, body, StatusCode(201))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/users/space%20name/tokens",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[contract.AccessToken](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(400)) == mappedFailure(built, StatusCode(400)),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"name\":\"example\",\"scopes\":[\"example\"]}".fromJson[zio.json.ast.Json]
        )
      },
      test("userDeleteAccessToken") {
        val built = GeneratedUsersRequests.userDeleteAccessToken(config, "space name", "space name")
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.DELETE,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/users/space%20name/tokens/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("getVersion") {
        val built = GeneratedCatalogRequests.getVersion(config)
        val request = built.request
        val body = "{\"version\":\"example\"}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/version",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[contract.ServerVersion](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("adminRunnerRegistrationToken") {
        val built = GeneratedActionsRequests.adminRunnerRegistrationToken(config)
        val request = built.request
        val body = "{\"token\":\"example\"}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/admin/actions/runners/registration-token",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[contract.RunnerRegistrationToken](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("orgRunnerRegistrationToken") {
        val built = GeneratedActionsRequests.orgRunnerRegistrationToken(config, "space name")
        val request = built.request
        val body = "{\"token\":\"example\"}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/orgs/space%20name/actions/runners/registration-token",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[contract.RunnerRegistrationToken](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("repoRunnerRegistrationToken") {
        val built = GeneratedActionsRequests.repoRunnerRegistrationToken(config, "space name", "space name")
        val request = built.request
        val body = "{\"token\":\"example\"}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/actions/runners/registration-token",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[contract.RunnerRegistrationToken](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userRunnerRegistrationToken") {
        val built = GeneratedActionsRequests.userRunnerRegistrationToken(config)
        val request = built.request
        val body = "{\"token\":\"example\"}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/actions/runners/registration-token",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[contract.RunnerRegistrationToken](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      }
    )
