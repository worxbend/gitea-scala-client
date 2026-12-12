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

object GeneratedWire09Spec extends ZIOSpecDefault:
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
      test("userVerifyGPGKey") {
        val built = GeneratedUsersRequests.userVerifyGPGKey(config)
        val request = built.request
        val body = "{\"can_certify\":false,\"can_encrypt_comms\":false,\"can_encrypt_storage\":false,\"can_sign\":false,\"created_at\":\"2026-09-29T00:00:00Z\",\"emails\":[{\"email\":\"example\",\"verified\":false}],\"expires_at\":\"2026-09-29T00:00:00Z\",\"id\":3,\"key_id\":\"example\",\"primary_key_id\":\"example\",\"public_key\":\"example\",\"subkeys\":[],\"verified\":false}"
        val decoded = decodeAt(built, body, StatusCode(201))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/gpg_key_verify",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[contract.GPGKey](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userCurrentListGPGKeys") {
        val built = GeneratedUsersRequests.userCurrentListGPGKeys(config, Some(11), Some(11))
        val request = built.request
        val body = "[{\"can_certify\":false,\"can_encrypt_comms\":false,\"can_encrypt_storage\":false,\"can_sign\":false,\"created_at\":\"2026-09-29T00:00:00Z\",\"emails\":[{\"email\":\"example\",\"verified\":false}],\"expires_at\":\"2026-09-29T00:00:00Z\",\"id\":3,\"key_id\":\"example\",\"primary_key_id\":\"example\",\"public_key\":\"example\",\"subkeys\":[],\"verified\":false}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/gpg_keys",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.GPGKey]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("userCurrentPostGPGKey") {
        val built = GeneratedUsersRequests.userCurrentPostGPGKey(config, fixture[contract.CreateGPGKeyOption]("{\"armored_public_key\":\"example\",\"armored_signature\":\"example\"}"))
        val request = built.request
        val body = "{\"can_certify\":false,\"can_encrypt_comms\":false,\"can_encrypt_storage\":false,\"can_sign\":false,\"created_at\":\"2026-09-29T00:00:00Z\",\"emails\":[{\"email\":\"example\",\"verified\":false}],\"expires_at\":\"2026-09-29T00:00:00Z\",\"id\":3,\"key_id\":\"example\",\"primary_key_id\":\"example\",\"public_key\":\"example\",\"subkeys\":[],\"verified\":false}"
        val decoded = decodeAt(built, body, StatusCode(201))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/gpg_keys",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[contract.GPGKey](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"armored_public_key\":\"example\",\"armored_signature\":\"example\"}".fromJson[zio.json.ast.Json]
        )
      },
      test("userCurrentGetGPGKey") {
        val built = GeneratedUsersRequests.userCurrentGetGPGKey(config, 11L)
        val request = built.request
        val body = "{\"can_certify\":false,\"can_encrypt_comms\":false,\"can_encrypt_storage\":false,\"can_sign\":false,\"created_at\":\"2026-09-29T00:00:00Z\",\"emails\":[{\"email\":\"example\",\"verified\":false}],\"expires_at\":\"2026-09-29T00:00:00Z\",\"id\":3,\"key_id\":\"example\",\"primary_key_id\":\"example\",\"public_key\":\"example\",\"subkeys\":[],\"verified\":false}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/gpg_keys/11",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[contract.GPGKey](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userCurrentDeleteGPGKey") {
        val built = GeneratedUsersRequests.userCurrentDeleteGPGKey(config, 11L)
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.DELETE,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/gpg_keys/11",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userListHooks") {
        val built = GeneratedUsersRequests.userListHooks(config, Some(11), Some(11))
        val request = built.request
        val body = "[{\"active\":false,\"authorization_header\":\"example\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"created_at\":\"2026-09-29T00:00:00Z\",\"events\":[\"example\"],\"id\":3,\"name\":\"example\",\"type\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/hooks",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.Hook]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("userCreateHook") {
        val built = GeneratedUsersRequests.userCreateHook(config, fixture[contract.CreateHookOption]("{\"active\":false,\"authorization_header\":\"example\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"events\":[\"example\"],\"name\":\"example\",\"type\":\"dingtalk\"}"))
        val request = built.request
        val body = "{\"active\":false,\"authorization_header\":\"example\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"created_at\":\"2026-09-29T00:00:00Z\",\"events\":[\"example\"],\"id\":3,\"name\":\"example\",\"type\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}"
        val decoded = decodeAt(built, body, StatusCode(201))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/hooks",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[contract.Hook](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"active\":false,\"authorization_header\":\"example\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"events\":[\"example\"],\"name\":\"example\",\"type\":\"dingtalk\"}".fromJson[zio.json.ast.Json]
        )
      },
      test("userGetHook") {
        val built = GeneratedUsersRequests.userGetHook(config, 11L)
        val request = built.request
        val body = "{\"active\":false,\"authorization_header\":\"example\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"created_at\":\"2026-09-29T00:00:00Z\",\"events\":[\"example\"],\"id\":3,\"name\":\"example\",\"type\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/hooks/11",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[contract.Hook](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userDeleteHook") {
        val built = GeneratedUsersRequests.userDeleteHook(config, 11L)
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.DELETE,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/hooks/11",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userEditHook") {
        val built = GeneratedUsersRequests.userEditHook(config, 11L, fixture[contract.EditHookOption]("{\"active\":false,\"authorization_header\":\"example\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"events\":[\"example\"],\"name\":\"example\"}"))
        val request = built.request
        val body = "{\"active\":false,\"authorization_header\":\"example\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"created_at\":\"2026-09-29T00:00:00Z\",\"events\":[\"example\"],\"id\":3,\"name\":\"example\",\"type\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.PATCH,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/hooks/11",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[contract.Hook](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"active\":false,\"authorization_header\":\"example\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"events\":[\"example\"],\"name\":\"example\"}".fromJson[zio.json.ast.Json]
        )
      },
      test("userCurrentListKeys") {
        val built = GeneratedUsersRequests.userCurrentListKeys(config, Some("example"), Some(11), Some(11))
        val request = built.request
        val body = "[{\"created_at\":\"2026-09-29T00:00:00Z\",\"fingerprint\":\"example\",\"id\":3,\"key\":\"example\",\"key_type\":\"example\",\"last_used_at\":\"2026-09-29T00:00:00Z\",\"read_only\":false,\"title\":\"example\",\"url\":\"example\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/keys",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.PublicKey]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("fingerprint", "example"), ("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("userCurrentPostKey") {
        val built = GeneratedUsersRequests.userCurrentPostKey(config, fixture[contract.CreateKeyOption]("{\"key\":\"example\",\"read_only\":false,\"title\":\"example\"}"))
        val request = built.request
        val body = "{\"created_at\":\"2026-09-29T00:00:00Z\",\"fingerprint\":\"example\",\"id\":3,\"key\":\"example\",\"key_type\":\"example\",\"last_used_at\":\"2026-09-29T00:00:00Z\",\"read_only\":false,\"title\":\"example\",\"url\":\"example\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}}"
        val decoded = decodeAt(built, body, StatusCode(201))
        assertTrue(
          request.method == sttp.model.Method.POST,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/keys",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[contract.PublicKey](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(422)) == mappedFailure(built, StatusCode(422)),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"key\":\"example\",\"read_only\":false,\"title\":\"example\"}".fromJson[zio.json.ast.Json]
        )
      },
      test("userCurrentGetKey") {
        val built = GeneratedUsersRequests.userCurrentGetKey(config, 11L)
        val request = built.request
        val body = "{\"created_at\":\"2026-09-29T00:00:00Z\",\"fingerprint\":\"example\",\"id\":3,\"key\":\"example\",\"key_type\":\"example\",\"last_used_at\":\"2026-09-29T00:00:00Z\",\"read_only\":false,\"title\":\"example\",\"url\":\"example\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/keys/11",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[contract.PublicKey](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userCurrentDeleteKey") {
        val built = GeneratedUsersRequests.userCurrentDeleteKey(config, 11L)
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.DELETE,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/keys/11",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("orgListCurrentUserOrgs") {
        val built = GeneratedUsersRequests.orgListCurrentUserOrgs(config, Some(11), Some(11))
        val request = built.request
        val body = "[{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/orgs",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.Organization]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("userCurrentListRepos") {
        val built = GeneratedUsersRequests.userCurrentListRepos(config, Some(11), Some(11))
        val request = built.request
        val body = "[{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/repos",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.Repository]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("getUserSettings") {
        val built = GeneratedUsersRequests.getUserSettings(config)
        val request = built.request
        val body = "{\"description\":\"example\",\"diff_view_style\":\"example\",\"full_name\":\"example\",\"hide_activity\":false,\"hide_email\":false,\"language\":\"example\",\"location\":\"example\",\"theme\":\"example\",\"website\":\"example\"}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/settings",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[contract.UserSettings](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("updateUserSettings") {
        val built = GeneratedUsersRequests.updateUserSettings(config, fixture[contract.UserSettingsOptions]("{\"description\":\"example\",\"diff_view_style\":\"example\",\"full_name\":\"example\",\"hide_activity\":false,\"hide_email\":false,\"language\":\"example\",\"location\":\"example\",\"theme\":\"example\",\"website\":\"example\"}"))
        val request = built.request
        val body = "{\"description\":\"example\",\"diff_view_style\":\"example\",\"full_name\":\"example\",\"hide_activity\":false,\"hide_email\":false,\"language\":\"example\",\"location\":\"example\",\"theme\":\"example\",\"website\":\"example\"}"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.PATCH,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/settings",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(fixture[contract.UserSettings](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.header("Content-Type").exists(_.startsWith("application/json")),
          stringBody(request).fromJson[zio.json.ast.Json] == "{\"description\":\"example\",\"diff_view_style\":\"example\",\"full_name\":\"example\",\"hide_activity\":false,\"hide_email\":false,\"language\":\"example\",\"location\":\"example\",\"theme\":\"example\",\"website\":\"example\"}".fromJson[zio.json.ast.Json]
        )
      },
      test("userCurrentListStarred") {
        val built = GeneratedUsersRequests.userCurrentListStarred(config, Some(11), Some(11))
        val request = built.request
        val body = "[{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/starred",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.Repository]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("userCurrentCheckStarring") {
        val built = GeneratedUsersRequests.userCurrentCheckStarring(config, "space name", "space name")
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/starred/space%20name/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userCurrentPutStar") {
        val built = GeneratedUsersRequests.userCurrentPutStar(config, "space name", "space name")
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.PUT,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/starred/space%20name/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userCurrentDeleteStar") {
        val built = GeneratedUsersRequests.userCurrentDeleteStar(config, "space name", "space name")
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.DELETE,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/starred/space%20name/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == false,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          decodedFailure(built, StatusCode(403)) == mappedFailure(built, StatusCode(403)),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userCurrentListSubscriptions") {
        val built = GeneratedUsersRequests.userCurrentListSubscriptions(config, Some(11), Some(11))
        val request = built.request
        val body = "[{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/subscriptions",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.Repository]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("userListTeams") {
        val built = GeneratedUsersRequests.userListTeams(config, Some(11), Some(11))
        val request = built.request
        val body = "[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/teams",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.Team]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("userCurrentTrackedTimes") {
        val built = GeneratedUsersRequests.userCurrentTrackedTimes(config, Some(11), Some(11), Some(java.time.Instant.parse("2026-09-29T00:00:00Z")), Some(java.time.Instant.parse("2026-09-29T00:00:00Z")))
        val request = built.request
        val body = "[{\"created\":\"2026-09-29T00:00:00Z\",\"id\":3,\"issue\":{\"assets\":[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}],\"assignee\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"assignees\":[{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}],\"body\":\"example\",\"closed_at\":\"2026-09-29T00:00:00Z\",\"comments\":3,\"content_version\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"due_date\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":3,\"is_locked\":false,\"labels\":[{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"id\":3,\"is_archived\":false,\"name\":\"example\",\"url\":\"example\"}],\"milestone\":{\"closed_at\":\"2026-09-29T00:00:00Z\",\"closed_issues\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"due_on\":\"2026-09-29T00:00:00Z\",\"id\":3,\"open_issues\":3,\"state\":\"open\",\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"},\"number\":3,\"original_author\":\"example\",\"original_author_id\":3,\"pin_order\":3,\"projects\":[{\"closed_at\":\"2026-09-29T00:00:00Z\",\"created_at\":\"2026-09-29T00:00:00Z\",\"creator_id\":3,\"description\":\"example\",\"id\":3,\"is_closed\":false,\"owner_id\":3,\"repo_id\":3,\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}],\"pull_request\":{\"draft\":false,\"html_url\":\"example\",\"merged\":false,\"merged_at\":\"2026-09-29T00:00:00Z\"},\"ref\":\"example\",\"repository\":{\"full_name\":\"example\",\"id\":3,\"name\":\"example\",\"owner\":\"example\"},\"state\":\"open\",\"time_estimate\":3,\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}},\"issue_id\":3,\"time\":3,\"user_id\":3,\"user_name\":\"example\"}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/times",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.TrackedTime]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11"), ("since", "2026-09-29T00:00:00Z"), ("before", "2026-09-29T00:00:00Z")),
          request.body == NoBody
        )
      },
      test("userListActivityFeeds") {
        val built = GeneratedUsersRequests.userListActivityFeeds(config, "space name", Some(true), Some("example"), Some(11), Some(11))
        val request = built.request
        val body = "[{\"act_user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"act_user_id\":3,\"comment\":{\"assets\":[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}],\"body\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":3,\"issue_url\":\"example\",\"original_author\":\"example\",\"original_author_id\":3,\"pull_request_url\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}},\"comment_id\":3,\"content\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"id\":3,\"is_private\":false,\"op_type\":\"create_repo\",\"ref_name\":\"example\",\"repo\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"repo_id\":3,\"user_id\":3}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/users/space%20name/activities/feeds",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.Activity]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("only-performed-by", "true"), ("date", "example"), ("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("userCheckFollowing") {
        val built = GeneratedUsersRequests.userCheckFollowing(config, "space name", "space name")
        val request = built.request
        val body = ""
        val decoded = decodeAt(built, body, StatusCode(204))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/users/space%20name/following/space%20name",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(()),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userListGPGKeys") {
        val built = GeneratedUsersRequests.userListGPGKeys(config, "space name", Some(11), Some(11))
        val request = built.request
        val body = "[{\"can_certify\":false,\"can_encrypt_comms\":false,\"can_encrypt_storage\":false,\"can_sign\":false,\"created_at\":\"2026-09-29T00:00:00Z\",\"emails\":[{\"email\":\"example\",\"verified\":false}],\"expires_at\":\"2026-09-29T00:00:00Z\",\"id\":3,\"key_id\":\"example\",\"primary_key_id\":\"example\",\"public_key\":\"example\",\"subkeys\":[],\"verified\":false}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/users/space%20name/gpg_keys",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.GPGKey]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      },
      test("userGetHeatmapData") {
        val built = GeneratedUsersRequests.userGetHeatmapData(config, "space name")
        val request = built.request
        val body = "[{\"contributions\":3,\"timestamp\":3}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/users/space%20name/heatmap",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.UserHeatmapData]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(),
          request.body == NoBody
        )
      },
      test("userListKeys") {
        val built = GeneratedUsersRequests.userListKeys(config, "space name", Some("example"), Some(11), Some(11))
        val request = built.request
        val body = "[{\"created_at\":\"2026-09-29T00:00:00Z\",\"fingerprint\":\"example\",\"id\":3,\"key\":\"example\",\"key_type\":\"example\",\"last_used_at\":\"2026-09-29T00:00:00Z\",\"read_only\":false,\"title\":\"example\",\"url\":\"example\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}}]"
        val decoded = decodeAt(built, body, StatusCode(200))
        assertTrue(
          request.method == sttp.model.Method.GET,
          request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/users/space%20name/keys",
          request.header("Authorization").contains("token secret"),
          built.retryable == true,
          decoded == Right(fixture[Chunk[contract.PublicKey]](body)),
          decodedFailure(built, StatusCode.NotFound) == mappedFailure(built, StatusCode.NotFound),
          request.uri.paramsSeq == Seq(("fingerprint", "example"), ("page", "11"), ("limit", "11")),
          request.body == NoBody
        )
      }
    )
