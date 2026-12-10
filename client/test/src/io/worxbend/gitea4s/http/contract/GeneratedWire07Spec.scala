package io.worxbend.gitea4s.http.contract

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.*
import io.worxbend.gitea4s.model.Auth
import io.worxbend.gitea4s.model.contract
import sttp.client4.*
import sttp.client4.testing.{BackendStub, ResponseStub}
import sttp.model.StatusCode
import zio.json.*
import zio.test.*

object GeneratedWire07Spec extends ZIOSpecDefault:
  private val config = GiteaConfig.default(uri"https://gitea.example/root", Auth.Token("secret"))
  private def respond(body: String, status: StatusCode) =
    BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(body, status))

  private def stringBody(request: Request[?]): String =
    request.body match
      case StringBody(value, _, _) => value
      case other => other.toString

  private def isNotFound(result: Either[GiteaError, ?]): Boolean =
    result match
      case Left(_: GiteaError.NotFound) => true
      case _ => false

  private def fixture[A: JsonDecoder](json: String): A =
    json.fromJson[A].fold(message => throw AssertionError(s"fixture does not decode: $message"), identity)

  def spec =
    suite("generated contract wire requests")(
      test("repoUpdateTopics") {
        val built = GeneratedReposRequests.repoUpdateTopics(config, "space name", "space name", fixture[contract.RepoTopicOptions]("{\"topics\":[\"example\"]}"))
        val request = built.request
        val decoded = built.decode(request.send(respond("", StatusCode(204))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404, 422).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.PUT, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/topics", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.header("Content-Type").exists(_.startsWith("application/json")), stringBody(request).fromJson[zio.json.ast.Json] == "{\"topics\":[\"example\"]}".fromJson[zio.json.ast.Json])
      },
      test("repoAddTopic") {
        val built = GeneratedReposRequests.repoAddTopic(config, "space name", "space name", "space name")
        val request = built.request
        val decoded = built.decode(request.send(respond("", StatusCode(204))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404, 422).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.PUT, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/topics/space%20name", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("repoDeleteTopic") {
        val built = GeneratedReposRequests.repoDeleteTopic(config, "space name", "space name", "space name")
        val request = built.request
        val decoded = built.decode(request.send(respond("", StatusCode(204))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404, 422).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.DELETE, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/topics/space%20name", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("repoCreateWikiPage") {
        val built = GeneratedReposRequests.repoCreateWikiPage(config, "space name", "space name", fixture[contract.CreateWikiPageOptions]("{\"content_base64\":\"example\",\"message\":\"example\",\"title\":\"example\"}"))
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"commit_count\":3,\"content_base64\":\"example\",\"footer\":\"example\",\"html_url\":\"example\",\"last_commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"commiter\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"message\":\"example\",\"sha\":\"example\"},\"sidebar\":\"example\",\"sub_url\":\"example\",\"title\":\"example\"}", StatusCode(201))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(400, 403, 404, 423).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.POST, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/wiki/new", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.header("Content-Type").exists(_.startsWith("application/json")), stringBody(request).fromJson[zio.json.ast.Json] == "{\"content_base64\":\"example\",\"message\":\"example\",\"title\":\"example\"}".fromJson[zio.json.ast.Json])
      },
      test("repoGetWikiPage") {
        val built = GeneratedReposRequests.repoGetWikiPage(config, "space name", "space name", "space name")
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"commit_count\":3,\"content_base64\":\"example\",\"footer\":\"example\",\"html_url\":\"example\",\"last_commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"commiter\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"message\":\"example\",\"sha\":\"example\"},\"sidebar\":\"example\",\"sub_url\":\"example\",\"title\":\"example\"}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/wiki/page/space%20name", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("repoDeleteWikiPage") {
        val built = GeneratedReposRequests.repoDeleteWikiPage(config, "space name", "space name", "space name")
        val request = built.request
        val decoded = built.decode(request.send(respond("", StatusCode(204))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(403, 404, 423).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.DELETE, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/wiki/page/space%20name", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("repoEditWikiPage") {
        val built = GeneratedReposRequests.repoEditWikiPage(config, "space name", "space name", "space name", fixture[contract.CreateWikiPageOptions]("{\"content_base64\":\"example\",\"message\":\"example\",\"title\":\"example\"}"))
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"commit_count\":3,\"content_base64\":\"example\",\"footer\":\"example\",\"html_url\":\"example\",\"last_commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"commiter\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"message\":\"example\",\"sha\":\"example\"},\"sidebar\":\"example\",\"sub_url\":\"example\",\"title\":\"example\"}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(400, 403, 404, 423).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.PATCH, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/wiki/page/space%20name", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.header("Content-Type").exists(_.startsWith("application/json")), stringBody(request).fromJson[zio.json.ast.Json] == "{\"content_base64\":\"example\",\"message\":\"example\",\"title\":\"example\"}".fromJson[zio.json.ast.Json])
      },
      test("repoGetWikiPages") {
        val built = GeneratedReposRequests.repoGetWikiPages(config, "space name", "space name", Some(11), Some(11))
        val request = built.request
        val decoded = built.decode(request.send(respond("[{\"html_url\":\"example\",\"last_commit\":{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"commiter\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"message\":\"example\",\"sha\":\"example\"},\"sub_url\":\"example\",\"title\":\"example\"}]", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/wiki/pages", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")), request.body == NoBody)
      },
      test("repoGetWikiPageRevisions") {
        val built = GeneratedReposRequests.repoGetWikiPageRevisions(config, "space name", "space name", "space name", Some(11))
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"commits\":[{\"author\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"commiter\":{\"date\":\"example\",\"email\":\"example\",\"name\":\"example\"},\"message\":\"example\",\"sha\":\"example\"}],\"count\":3}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/wiki/revisions/space%20name", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(("page", "11")), request.body == NoBody)
      },
      test("generateRepo") {
        val built = GeneratedReposRequests.generateRepo(config, "space name", "space name", fixture[contract.GenerateRepoOption]("{\"avatar\":false,\"default_branch\":\"example\",\"description\":\"example\",\"git_content\":false,\"git_hooks\":false,\"labels\":false,\"name\":\"example\",\"owner\":\"example\",\"private\":false,\"protected_branch\":false,\"topics\":false,\"webhooks\":false}"))
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"}", StatusCode(201))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(403, 404, 409, 422).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.POST, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/generate", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.header("Content-Type").exists(_.startsWith("application/json")), stringBody(request).fromJson[zio.json.ast.Json] == "{\"avatar\":false,\"default_branch\":\"example\",\"description\":\"example\",\"git_content\":false,\"git_hooks\":false,\"labels\":false,\"name\":\"example\",\"owner\":\"example\",\"private\":false,\"protected_branch\":false,\"topics\":false,\"webhooks\":false}".fromJson[zio.json.ast.Json])
      },
      test("repoGetByID") {
        val built = GeneratedCatalogRequests.repoGetByID(config, 11L)
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repositories/11", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("getSigningKey") {
        val built = GeneratedCatalogRequests.getSigningKey(config)
        val request = built.request
        val decoded = built.decode(request.send(respond("example", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/signing-key.gpg", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), request.uri.paramsSeq == Seq(), request.header("Accept").contains("text/plain"), request.body == NoBody)
      },
      test("getSigningKeySSH") {
        val built = GeneratedCatalogRequests.getSigningKeySSH(config)
        val request = built.request
        val decoded = built.decode(request.send(respond("example", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/signing-key.pub", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), request.uri.paramsSeq == Seq(), request.header("Accept").contains("text/plain"), request.body == NoBody)
      },
      test("orgGetTeam") {
        val built = GeneratedTeamsRequests.orgGetTeam(config, 11L)
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/teams/11", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("orgDeleteTeam") {
        val built = GeneratedTeamsRequests.orgDeleteTeam(config, 11L)
        val request = built.request
        val decoded = built.decode(request.send(respond("", StatusCode(204))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.DELETE, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/teams/11", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("orgEditTeam") {
        val built = GeneratedTeamsRequests.orgEditTeam(config, 11, fixture[contract.EditTeamOption]("{\"can_create_org_repo\":false,\"description\":\"example\",\"includes_all_repositories\":false,\"name\":\"example\",\"permission\":\"read\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}"))
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.PATCH, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/teams/11", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.header("Content-Type").exists(_.startsWith("application/json")), stringBody(request).fromJson[zio.json.ast.Json] == "{\"can_create_org_repo\":false,\"description\":\"example\",\"includes_all_repositories\":false,\"name\":\"example\",\"permission\":\"read\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}".fromJson[zio.json.ast.Json])
      },
      test("orgListTeamActivityFeeds") {
        val built = GeneratedTeamsRequests.orgListTeamActivityFeeds(config, 11L, Some("example"), Some(11), Some(11))
        val request = built.request
        val decoded = built.decode(request.send(respond("[{\"act_user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"act_user_id\":3,\"comment\":{\"assets\":[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}],\"body\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":3,\"issue_url\":\"example\",\"original_author\":\"example\",\"original_author_id\":3,\"pull_request_url\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}},\"comment_id\":3,\"content\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"id\":3,\"is_private\":false,\"op_type\":\"create_repo\",\"ref_name\":\"example\",\"repo\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"repo_id\":3,\"user_id\":3}]", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/teams/11/activities/feeds", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(("date", "example"), ("page", "11"), ("limit", "11")), request.body == NoBody)
      },
      test("orgListTeamMembers") {
        val built = GeneratedTeamsRequests.orgListTeamMembers(config, 11L, Some(11), Some(11))
        val request = built.request
        val decoded = built.decode(request.send(respond("[{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}]", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/teams/11/members", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")), request.body == NoBody)
      },
      test("orgListTeamMember") {
        val built = GeneratedTeamsRequests.orgListTeamMember(config, 11L, "space name")
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/teams/11/members/space%20name", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("orgAddTeamMember") {
        val built = GeneratedTeamsRequests.orgAddTeamMember(config, 11L, "space name")
        val request = built.request
        val decoded = built.decode(request.send(respond("", StatusCode(204))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(403, 404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.PUT, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/teams/11/members/space%20name", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("orgRemoveTeamMember") {
        val built = GeneratedTeamsRequests.orgRemoveTeamMember(config, 11L, "space name")
        val request = built.request
        val decoded = built.decode(request.send(respond("", StatusCode(204))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.DELETE, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/teams/11/members/space%20name", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("orgListTeamRepos") {
        val built = GeneratedTeamsRequests.orgListTeamRepos(config, 11L, Some(11), Some(11))
        val request = built.request
        val decoded = built.decode(request.send(respond("[{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"}]", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/teams/11/repos", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")), request.body == NoBody)
      },
      test("orgListTeamRepo") {
        val built = GeneratedTeamsRequests.orgListTeamRepo(config, 11L, "space name", "space name")
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/teams/11/repos/space%20name/space%20name", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("orgAddTeamRepository") {
        val built = GeneratedTeamsRequests.orgAddTeamRepository(config, 11L, "space name", "space name")
        val request = built.request
        val decoded = built.decode(request.send(respond("", StatusCode(204))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(403, 404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.PUT, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/teams/11/repos/space%20name/space%20name", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("orgRemoveTeamRepository") {
        val built = GeneratedTeamsRequests.orgRemoveTeamRepository(config, 11L, "space name", "space name")
        val request = built.request
        val decoded = built.decode(request.send(respond("", StatusCode(204))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(403, 404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.DELETE, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/teams/11/repos/space%20name/space%20name", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("topicSearch") {
        val built = GeneratedCatalogRequests.topicSearch(config, "example", Some(11), Some(11))
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"topics\":[{\"created\":\"2026-09-29T00:00:00Z\",\"id\":3,\"repo_count\":3,\"topic_name\":\"example\",\"updated\":\"2026-09-29T00:00:00Z\"}]}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(403, 404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/topics/search", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(("q", "example"), ("page", "11"), ("limit", "11")), request.body == NoBody)
      },
      test("getUserWorkflowJobs") {
        val built = GeneratedActionsRequests.getUserWorkflowJobs(config, Some("example"), Some(11), Some(11), Some("example"), Some("example"))
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"jobs\":[{\"completed_at\":\"2026-09-29T00:00:00Z\",\"conclusion\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"head_branch\":\"example\",\"head_sha\":\"example\",\"html_url\":\"example\",\"id\":3,\"labels\":[\"example\"],\"name\":\"example\",\"run_attempt\":3,\"run_id\":3,\"run_url\":\"example\",\"runner_id\":3,\"runner_name\":\"example\",\"started_at\":\"2026-09-29T00:00:00Z\",\"status\":\"example\",\"steps\":[{\"completed_at\":\"2026-09-29T00:00:00Z\",\"conclusion\":\"example\",\"name\":\"example\",\"number\":3,\"started_at\":\"2026-09-29T00:00:00Z\",\"status\":\"example\"}],\"url\":\"example\"}],\"total_count\":3}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(400, 404, 422).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/actions/jobs", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(("status", "example"), ("page", "11"), ("limit", "11"), ("sort", "example"), ("order", "example")), request.body == NoBody)
      },
      test("getUserRunners") {
        val built = GeneratedActionsRequests.getUserRunners(config, Some(true))
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"runners\":[{\"busy\":false,\"disabled\":false,\"ephemeral\":false,\"id\":3,\"labels\":[{\"id\":3,\"name\":\"example\",\"type\":\"example\"}],\"name\":\"example\",\"status\":\"example\"}],\"total_count\":3}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(400, 404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/actions/runners", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(("disabled", "true")), request.body == NoBody)
      },
      test("userCreateRunnerRegistrationToken") {
        val built = GeneratedActionsRequests.userCreateRunnerRegistrationToken(config)
        val request = built.request
        val decoded = built.decode(request.send(respond("", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        assertTrue(request.method == sttp.model.Method.POST, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/actions/runners/registration-token", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("getUserRunner") {
        val built = GeneratedActionsRequests.getUserRunner(config, "space name")
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"busy\":false,\"disabled\":false,\"ephemeral\":false,\"id\":3,\"labels\":[{\"id\":3,\"name\":\"example\",\"type\":\"example\"}],\"name\":\"example\",\"status\":\"example\"}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(400, 404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/user/actions/runners/space%20name", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      }
    )
