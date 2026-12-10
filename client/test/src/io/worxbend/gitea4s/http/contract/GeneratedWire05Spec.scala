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

object GeneratedWire05Spec extends ZIOSpecDefault:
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
      test("repoListHooks") {
        val built = GeneratedReposRequests.repoListHooks(config, "space name", "space name", Some(11), Some(11))
        val request = built.request
        val decoded = built.decode(request.send(respond("[{\"active\":false,\"authorization_header\":\"example\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"created_at\":\"2026-09-29T00:00:00Z\",\"events\":[\"example\"],\"id\":3,\"name\":\"example\",\"type\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}]", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/hooks", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")), request.body == NoBody)
      },
      test("repoCreateHook") {
        val built = GeneratedReposRequests.repoCreateHook(config, "space name", "space name", fixture[contract.CreateHookOption]("{\"active\":false,\"authorization_header\":\"example\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"events\":[\"example\"],\"name\":\"example\",\"type\":\"dingtalk\"}"))
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"active\":false,\"authorization_header\":\"example\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"created_at\":\"2026-09-29T00:00:00Z\",\"events\":[\"example\"],\"id\":3,\"name\":\"example\",\"type\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}", StatusCode(201))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.POST, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/hooks", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.header("Content-Type").exists(_.startsWith("application/json")), stringBody(request).fromJson[zio.json.ast.Json] == "{\"active\":false,\"authorization_header\":\"example\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"events\":[\"example\"],\"name\":\"example\",\"type\":\"dingtalk\"}".fromJson[zio.json.ast.Json])
      },
      test("repoGetHook") {
        val built = GeneratedReposRequests.repoGetHook(config, "space name", "space name", 11L)
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"active\":false,\"authorization_header\":\"example\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"created_at\":\"2026-09-29T00:00:00Z\",\"events\":[\"example\"],\"id\":3,\"name\":\"example\",\"type\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/hooks/11", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("repoDeleteHook") {
        val built = GeneratedReposRequests.repoDeleteHook(config, "space name", "space name", 11L)
        val request = built.request
        val decoded = built.decode(request.send(respond("", StatusCode(204))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.DELETE, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/hooks/11", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("repoEditHook") {
        val built = GeneratedReposRequests.repoEditHook(config, "space name", "space name", 11L, fixture[contract.EditHookOption]("{\"active\":false,\"authorization_header\":\"example\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"events\":[\"example\"],\"name\":\"example\"}"))
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"active\":false,\"authorization_header\":\"example\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"created_at\":\"2026-09-29T00:00:00Z\",\"events\":[\"example\"],\"id\":3,\"name\":\"example\",\"type\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.PATCH, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/hooks/11", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.header("Content-Type").exists(_.startsWith("application/json")), stringBody(request).fromJson[zio.json.ast.Json] == "{\"active\":false,\"authorization_header\":\"example\",\"branch_filter\":\"example\",\"config\":{\"example\":\"example\"},\"events\":[\"example\"],\"name\":\"example\"}".fromJson[zio.json.ast.Json])
      },
      test("repoTestHook") {
        val built = GeneratedReposRequests.repoTestHook(config, "space name", "space name", 11L, Some("example"))
        val request = built.request
        val decoded = built.decode(request.send(respond("", StatusCode(204))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.POST, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/hooks/11/tests", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(("ref", "example")), request.body == NoBody)
      },
      test("repoGetIssueConfig") {
        val built = GeneratedReposRequests.repoGetIssueConfig(config, "space name", "space name")
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"blank_issues_enabled\":false,\"contact_links\":[{\"about\":\"example\",\"name\":\"example\",\"url\":\"example\"}]}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/issue_config", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("repoValidateIssueConfig") {
        val built = GeneratedReposRequests.repoValidateIssueConfig(config, "space name", "space name")
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"message\":\"example\",\"valid\":false}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/issue_config/validate", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("repoGetIssueTemplates") {
        val built = GeneratedReposRequests.repoGetIssueTemplates(config, "space name", "space name")
        val request = built.request
        val decoded = built.decode(request.send(respond("[{\"about\":\"example\",\"assignees\":[\"example\"],\"body\":[{\"attributes\":{\"example\":null},\"id\":\"example\",\"type\":\"markdown\",\"validations\":{\"example\":null},\"visible\":[\"form\"]}],\"content\":\"example\",\"file_name\":\"example\",\"labels\":[\"example\"],\"name\":\"example\",\"ref\":\"example\",\"title\":\"example\"}]", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/issue_templates", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("issueListIssueCommentAttachments") {
        val built = GeneratedIssuesRequests.issueListIssueCommentAttachments(config, "space name", "space name", 11L)
        val request = built.request
        val decoded = built.decode(request.send(respond("[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}]", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/issues/comments/11/assets", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("issueGetIssueCommentAttachment") {
        val built = GeneratedIssuesRequests.issueGetIssueCommentAttachment(config, "space name", "space name", 11L, 11L)
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/issues/comments/11/assets/11", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("issueDeleteIssueCommentAttachment") {
        val built = GeneratedIssuesRequests.issueDeleteIssueCommentAttachment(config, "space name", "space name", 11L, 11L)
        val request = built.request
        val decoded = built.decode(request.send(respond("", StatusCode(204))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404, 423).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.DELETE, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/issues/comments/11/assets/11", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("issueEditIssueCommentAttachment") {
        val built = GeneratedIssuesRequests.issueEditIssueCommentAttachment(config, "space name", "space name", 11L, 11L, fixture[contract.EditAttachmentOptions]("{\"name\":\"example\"}"))
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}", StatusCode(201))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404, 422, 423).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.PATCH, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/issues/comments/11/assets/11", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.header("Content-Type").exists(_.startsWith("application/json")), stringBody(request).fromJson[zio.json.ast.Json] == "{\"name\":\"example\"}".fromJson[zio.json.ast.Json])
      },
      test("issueListIssueAttachments") {
        val built = GeneratedIssuesRequests.issueListIssueAttachments(config, "space name", "space name", 11L)
        val request = built.request
        val decoded = built.decode(request.send(respond("[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}]", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/issues/11/assets", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("issueGetIssueAttachment") {
        val built = GeneratedIssuesRequests.issueGetIssueAttachment(config, "space name", "space name", 11L, 11L)
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/issues/11/assets/11", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("issueDeleteIssueAttachment") {
        val built = GeneratedIssuesRequests.issueDeleteIssueAttachment(config, "space name", "space name", 11L, 11L)
        val request = built.request
        val decoded = built.decode(request.send(respond("", StatusCode(204))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404, 423).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.DELETE, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/issues/11/assets/11", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("issueEditIssueAttachment") {
        val built = GeneratedIssuesRequests.issueEditIssueAttachment(config, "space name", "space name", 11L, 11L, fixture[contract.EditAttachmentOptions]("{\"name\":\"example\"}"))
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}", StatusCode(201))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404, 422, 423).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.PATCH, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/issues/11/assets/11", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.header("Content-Type").exists(_.startsWith("application/json")), stringBody(request).fromJson[zio.json.ast.Json] == "{\"name\":\"example\"}".fromJson[zio.json.ast.Json])
      },
      test("issueDeleteCommentDeprecated") {
        val built = GeneratedIssuesRequests.issueDeleteCommentDeprecated(config, "space name", "space name", 11, 11L)
        val request = built.request
        val decoded = built.decode(request.send(respond("", StatusCode(204))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(403, 404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.DELETE, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/issues/11/comments/11", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("issueEditCommentDeprecated") {
        val built = GeneratedIssuesRequests.issueEditCommentDeprecated(config, "space name", "space name", 11, 11L, fixture[contract.EditIssueCommentOption]("{\"body\":\"example\"}"))
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"assets\":[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}],\"body\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":3,\"issue_url\":\"example\",\"original_author\":\"example\",\"original_author_id\":3,\"pull_request_url\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(403, 404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        val otherSuccesses = built.decode(request.send(respond("", StatusCode(204)))).isRight
        assertTrue(request.method == sttp.model.Method.PATCH, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/issues/11/comments/11", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, otherSuccesses, request.uri.paramsSeq == Seq(), request.header("Content-Type").exists(_.startsWith("application/json")), stringBody(request).fromJson[zio.json.ast.Json] == "{\"body\":\"example\"}".fromJson[zio.json.ast.Json])
      },
      test("issueGetCommentsAndTimeline") {
        val built = GeneratedIssuesRequests.issueGetCommentsAndTimeline(config, "space name", "space name", 11L, Some(java.time.Instant.parse("2026-09-29T00:00:00Z")), Some(11), Some(11), Some(java.time.Instant.parse("2026-09-29T00:00:00Z")))
        val request = built.request
        val decoded = built.decode(request.send(respond("[{\"assignee\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"assignee_team\":{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"},\"body\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"dependent_issue\":{\"assets\":[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}],\"assignee\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"assignees\":[{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}],\"body\":\"example\",\"closed_at\":\"2026-09-29T00:00:00Z\",\"comments\":3,\"content_version\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"due_date\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":3,\"is_locked\":false,\"labels\":[{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"id\":3,\"is_archived\":false,\"name\":\"example\",\"url\":\"example\"}],\"milestone\":{\"closed_at\":\"2026-09-29T00:00:00Z\",\"closed_issues\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"due_on\":\"2026-09-29T00:00:00Z\",\"id\":3,\"open_issues\":3,\"state\":\"open\",\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"},\"number\":3,\"original_author\":\"example\",\"original_author_id\":3,\"pin_order\":3,\"projects\":[{\"closed_at\":\"2026-09-29T00:00:00Z\",\"created_at\":\"2026-09-29T00:00:00Z\",\"creator_id\":3,\"description\":\"example\",\"id\":3,\"is_closed\":false,\"owner_id\":3,\"repo_id\":3,\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}],\"pull_request\":{\"draft\":false,\"html_url\":\"example\",\"merged\":false,\"merged_at\":\"2026-09-29T00:00:00Z\"},\"ref\":\"example\",\"repository\":{\"full_name\":\"example\",\"id\":3,\"name\":\"example\",\"owner\":\"example\"},\"state\":\"open\",\"time_estimate\":3,\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}},\"html_url\":\"example\",\"id\":3,\"issue_url\":\"example\",\"label\":{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"id\":3,\"is_archived\":false,\"name\":\"example\",\"url\":\"example\"},\"milestone\":{\"closed_at\":\"2026-09-29T00:00:00Z\",\"closed_issues\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"due_on\":\"2026-09-29T00:00:00Z\",\"id\":3,\"open_issues\":3,\"state\":\"open\",\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"},\"new_ref\":\"example\",\"new_title\":\"example\",\"old_milestone\":{\"closed_at\":\"2026-09-29T00:00:00Z\",\"closed_issues\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"due_on\":\"2026-09-29T00:00:00Z\",\"id\":3,\"open_issues\":3,\"state\":\"open\",\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"},\"old_project_id\":3,\"old_ref\":\"example\",\"old_title\":\"example\",\"project_id\":3,\"pull_request_url\":\"example\",\"ref_action\":\"example\",\"ref_comment\":{\"assets\":[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}],\"body\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":3,\"issue_url\":\"example\",\"original_author\":\"example\",\"original_author_id\":3,\"pull_request_url\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}},\"ref_commit_sha\":\"example\",\"ref_issue\":{\"assets\":[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}],\"assignee\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"assignees\":[{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}],\"body\":\"example\",\"closed_at\":\"2026-09-29T00:00:00Z\",\"comments\":3,\"content_version\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"due_date\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":3,\"is_locked\":false,\"labels\":[{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"id\":3,\"is_archived\":false,\"name\":\"example\",\"url\":\"example\"}],\"milestone\":{\"closed_at\":\"2026-09-29T00:00:00Z\",\"closed_issues\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"due_on\":\"2026-09-29T00:00:00Z\",\"id\":3,\"open_issues\":3,\"state\":\"open\",\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"},\"number\":3,\"original_author\":\"example\",\"original_author_id\":3,\"pin_order\":3,\"projects\":[{\"closed_at\":\"2026-09-29T00:00:00Z\",\"created_at\":\"2026-09-29T00:00:00Z\",\"creator_id\":3,\"description\":\"example\",\"id\":3,\"is_closed\":false,\"owner_id\":3,\"repo_id\":3,\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}],\"pull_request\":{\"draft\":false,\"html_url\":\"example\",\"merged\":false,\"merged_at\":\"2026-09-29T00:00:00Z\"},\"ref\":\"example\",\"repository\":{\"full_name\":\"example\",\"id\":3,\"name\":\"example\",\"owner\":\"example\"},\"state\":\"open\",\"time_estimate\":3,\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}},\"removed_assignee\":false,\"resolve_doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"review_id\":3,\"tracked_time\":{\"created\":\"2026-09-29T00:00:00Z\",\"id\":3,\"issue\":{\"assets\":[{\"browser_download_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"download_count\":3,\"id\":3,\"name\":\"example\",\"size\":3,\"uuid\":\"example\"}],\"assignee\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"assignees\":[{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}],\"body\":\"example\",\"closed_at\":\"2026-09-29T00:00:00Z\",\"comments\":3,\"content_version\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"due_date\":\"2026-09-29T00:00:00Z\",\"html_url\":\"example\",\"id\":3,\"is_locked\":false,\"labels\":[{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"id\":3,\"is_archived\":false,\"name\":\"example\",\"url\":\"example\"}],\"milestone\":{\"closed_at\":\"2026-09-29T00:00:00Z\",\"closed_issues\":3,\"created_at\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"due_on\":\"2026-09-29T00:00:00Z\",\"id\":3,\"open_issues\":3,\"state\":\"open\",\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"},\"number\":3,\"original_author\":\"example\",\"original_author_id\":3,\"pin_order\":3,\"projects\":[{\"closed_at\":\"2026-09-29T00:00:00Z\",\"created_at\":\"2026-09-29T00:00:00Z\",\"creator_id\":3,\"description\":\"example\",\"id\":3,\"is_closed\":false,\"owner_id\":3,\"repo_id\":3,\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\"}],\"pull_request\":{\"draft\":false,\"html_url\":\"example\",\"merged\":false,\"merged_at\":\"2026-09-29T00:00:00Z\"},\"ref\":\"example\",\"repository\":{\"full_name\":\"example\",\"id\":3,\"name\":\"example\",\"owner\":\"example\"},\"state\":\"open\",\"time_estimate\":3,\"title\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}},\"issue_id\":3,\"time\":3,\"user_id\":3,\"user_name\":\"example\"},\"type\":\"example\",\"updated_at\":\"2026-09-29T00:00:00Z\",\"user\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"}}]", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/issues/11/timeline", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(("since", "2026-09-29T00:00:00Z"), ("page", "11"), ("limit", "11"), ("before", "2026-09-29T00:00:00Z")), request.body == NoBody)
      },
      test("repoListKeys") {
        val built = GeneratedReposRequests.repoListKeys(config, "space name", "space name", Some(11), Some("example"), Some(11), Some(11))
        val request = built.request
        val decoded = built.decode(request.send(respond("[{\"created_at\":\"2026-09-29T00:00:00Z\",\"fingerprint\":\"example\",\"id\":3,\"key\":\"example\",\"key_id\":3,\"read_only\":false,\"repository\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"title\":\"example\",\"url\":\"example\"}]", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/keys", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(("key_id", "11"), ("fingerprint", "example"), ("page", "11"), ("limit", "11")), request.body == NoBody)
      },
      test("repoCreateKey") {
        val built = GeneratedReposRequests.repoCreateKey(config, "space name", "space name", fixture[contract.CreateKeyOption]("{\"key\":\"example\",\"read_only\":false,\"title\":\"example\"}"))
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"created_at\":\"2026-09-29T00:00:00Z\",\"fingerprint\":\"example\",\"id\":3,\"key\":\"example\",\"key_id\":3,\"read_only\":false,\"repository\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"title\":\"example\",\"url\":\"example\"}", StatusCode(201))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404, 422).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.POST, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/keys", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.header("Content-Type").exists(_.startsWith("application/json")), stringBody(request).fromJson[zio.json.ast.Json] == "{\"key\":\"example\",\"read_only\":false,\"title\":\"example\"}".fromJson[zio.json.ast.Json])
      },
      test("repoGetKey") {
        val built = GeneratedReposRequests.repoGetKey(config, "space name", "space name", 11L)
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"created_at\":\"2026-09-29T00:00:00Z\",\"fingerprint\":\"example\",\"id\":3,\"key\":\"example\",\"key_id\":3,\"read_only\":false,\"repository\":{\"allow_fast_forward_only_merge\":false,\"allow_manual_merge\":false,\"allow_merge_commits\":false,\"allow_merge_update\":false,\"allow_rebase\":false,\"allow_rebase_explicit\":false,\"allow_rebase_update\":false,\"allow_squash_merge\":false,\"archived\":false,\"archived_at\":\"2026-09-29T00:00:00Z\",\"autodetect_manual_merge\":false,\"avatar_url\":\"example\",\"branch_count\":3,\"clone_url\":\"example\",\"created_at\":\"2026-09-29T00:00:00Z\",\"default_allow_maintainer_edit\":false,\"default_branch\":\"example\",\"default_delete_branch_after_merge\":false,\"default_merge_style\":\"example\",\"default_target_branch\":\"example\",\"default_update_style\":\"example\",\"description\":\"example\",\"empty\":false,\"external_tracker\":{\"external_tracker_format\":\"example\",\"external_tracker_regexp_pattern\":\"example\",\"external_tracker_style\":\"example\",\"external_tracker_url\":\"example\"},\"external_wiki\":{\"external_wiki_url\":\"example\"},\"fork\":false,\"forks_count\":3,\"full_name\":\"example\",\"has_actions\":false,\"has_code\":false,\"has_issues\":false,\"has_packages\":false,\"has_projects\":false,\"has_pull_requests\":false,\"has_releases\":false,\"has_wiki\":false,\"html_url\":\"example\",\"id\":3,\"ignore_whitespace_conflicts\":false,\"internal\":false,\"internal_tracker\":{\"allow_only_contributors_to_track_time\":false,\"enable_issue_dependencies\":false,\"enable_time_tracker\":false},\"language\":\"example\",\"languages_url\":\"example\",\"licenses\":[\"example\"],\"link\":\"example\",\"mirror\":false,\"mirror_interval\":\"example\",\"mirror_last_sync_at\":\"2026-09-29T00:00:00Z\",\"mirror_updated\":\"2026-09-29T00:00:00Z\",\"name\":\"example\",\"object_format_name\":\"sha1\",\"open_issues_count\":3,\"open_pr_counter\":3,\"original_url\":\"example\",\"owner\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"parent\":{},\"permissions\":{\"admin\":false,\"pull\":false,\"push\":false},\"private\":false,\"projects_mode\":\"example\",\"release_counter\":3,\"repo_transfer\":{\"doer\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"recipient\":{\"active\":false,\"avatar_url\":\"example\",\"created\":\"2026-09-29T00:00:00Z\",\"description\":\"example\",\"email\":\"example\",\"followers_count\":3,\"following_count\":3,\"full_name\":\"example\",\"html_url\":\"example\",\"id\":3,\"is_admin\":false,\"language\":\"example\",\"last_login\":\"2026-09-29T00:00:00Z\",\"location\":\"example\",\"login\":\"example\",\"login_name\":\"example\",\"prohibit_login\":false,\"restricted\":false,\"source_id\":3,\"starred_repos_count\":3,\"visibility\":\"public\",\"website\":\"example\"},\"teams\":[{\"can_create_org_repo\":false,\"description\":\"example\",\"id\":3,\"includes_all_repositories\":false,\"name\":\"example\",\"organization\":{\"avatar_url\":\"example\",\"description\":\"example\",\"email\":\"example\",\"full_name\":\"example\",\"id\":3,\"location\":\"example\",\"name\":\"example\",\"repo_admin_change_team_access\":false,\"username\":\"example\",\"visibility\":\"public\",\"website\":\"example\"},\"permission\":\"none\",\"units\":[\"example\"],\"units_map\":{\"example\":\"example\"},\"visibility\":\"public\"}]},\"size\":3,\"ssh_url\":\"example\",\"stars_count\":3,\"template\":false,\"topics\":[\"example\"],\"updated_at\":\"2026-09-29T00:00:00Z\",\"url\":\"example\",\"watchers_count\":3,\"website\":\"example\"},\"title\":\"example\",\"url\":\"example\"}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/keys/11", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("repoDeleteKey") {
        val built = GeneratedReposRequests.repoDeleteKey(config, "space name", "space name", 11L)
        val request = built.request
        val decoded = built.decode(request.send(respond("", StatusCode(204))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(403, 404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.DELETE, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/keys/11", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("issueListLabels") {
        val built = GeneratedReposRequests.issueListLabels(config, "space name", "space name", Some(11), Some(11))
        val request = built.request
        val decoded = built.decode(request.send(respond("[{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"id\":3,\"is_archived\":false,\"name\":\"example\",\"url\":\"example\"}]", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/labels", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(("page", "11"), ("limit", "11")), request.body == NoBody)
      },
      test("issueCreateLabel") {
        val built = GeneratedReposRequests.issueCreateLabel(config, "space name", "space name", fixture[contract.CreateLabelOption]("{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"is_archived\":false,\"name\":\"example\"}"))
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"id\":3,\"is_archived\":false,\"name\":\"example\",\"url\":\"example\"}", StatusCode(201))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404, 422).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.POST, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/labels", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.header("Content-Type").exists(_.startsWith("application/json")), stringBody(request).fromJson[zio.json.ast.Json] == "{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"is_archived\":false,\"name\":\"example\"}".fromJson[zio.json.ast.Json])
      },
      test("issueGetLabel") {
        val built = GeneratedReposRequests.issueGetLabel(config, "space name", "space name", 11L)
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"id\":3,\"is_archived\":false,\"name\":\"example\",\"url\":\"example\"}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/labels/11", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("issueDeleteLabel") {
        val built = GeneratedReposRequests.issueDeleteLabel(config, "space name", "space name", 11L)
        val request = built.request
        val decoded = built.decode(request.send(respond("", StatusCode(204))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.DELETE, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/labels/11", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      },
      test("issueEditLabel") {
        val built = GeneratedReposRequests.issueEditLabel(config, "space name", "space name", 11L, fixture[contract.EditLabelOption]("{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"is_archived\":false,\"name\":\"example\"}"))
        val request = built.request
        val decoded = built.decode(request.send(respond("{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"id\":3,\"is_archived\":false,\"name\":\"example\",\"url\":\"example\"}", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404, 422).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.PATCH, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/labels/11", request.header("Authorization").contains("token secret"), built.retryable == false, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.header("Content-Type").exists(_.startsWith("application/json")), stringBody(request).fromJson[zio.json.ast.Json] == "{\"color\":\"example\",\"description\":\"example\",\"exclusive\":false,\"is_archived\":false,\"name\":\"example\"}".fromJson[zio.json.ast.Json])
      },
      test("repoGetLicenses") {
        val built = GeneratedReposRequests.repoGetLicenses(config, "space name", "space name")
        val request = built.request
        val decoded = built.decode(request.send(respond("[\"example\"]", StatusCode(200))))
        val missing = built.decode(request.send(respond("", StatusCode.NotFound)))
        val documentedFailures = List(404).forall { status =>
          val failure = request.send(respond("", StatusCode(status)))
          built.decode(failure) == Left(GiteaResponseMapper.toError(failure.copy(body = "")))
        }
        assertTrue(request.method == sttp.model.Method.GET, request.uri.copy(querySegments = Nil).toString == "https://gitea.example/root/api/v1/repos/space%20name/space%20name/licenses", request.header("Authorization").contains("token secret"), built.retryable == true, decoded.isRight, isNotFound(missing), documentedFailures, request.uri.paramsSeq == Seq(), request.body == NoBody)
      }
    )
