package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.http.HttpSpecFixtures.*
import zio.Chunk
import zio.test.*

object GiteaDownloadRequestsSpec extends ZIOSpecDefault:
  def spec =
    suite("GiteaRequests download descriptors")(
      test("rawFileDownload encodes a slash filepath as one segment, sends ref, advertises octet-stream") {
        val req = GiteaRequests.rawFileDownload(config, "alice", "api", "docs/readme.md", ContentsParams(ref = Some("main")))
        assertTrue(
          req.endpoint == GiteaEndpoints.repoGetRawFile,
          req.uri.toString == "https://gitea.example/root/api/v1/repos/alice/api/raw/docs%2Freadme.md?ref=main",
          req.uri.params.get("ref").contains("main"),
          req.headers.get("Accept").contains("application/octet-stream"),
          req.headers.get("Authorization").contains("token secret")
        )
      },
      test("mediaFileDownload targets the media path") {
        val req = GiteaRequests.mediaFileDownload(config, "alice", "api", "logo.png")
        assertTrue(
          req.endpoint == GiteaEndpoints.repoGetRawFileOrLFS,
          req.uri.toString == "https://gitea.example/root/api/v1/repos/alice/api/media/logo.png",
          req.uri.params.get("ref").isEmpty,
          req.headers.get("Accept").contains("application/octet-stream")
        )
      },
      test("repository and Actions binary requests share the configured download policy") {
        val otpConfig = config.withOtp(Some("123456"))
        val requests = List(
          GiteaRequests.repoRawFile(otpConfig, "alice", "api", "logo.png"),
          GiteaRequests.downloadArtifact(otpConfig, "alice", "api", "42"),
          GeneratedActionsRequests.downloadActionsRunJobLogs(otpConfig, "alice", "api", 42)
        )

        assertTrue(
          requests.forall(_.retryable),
          requests.forall(_.request.method.method == "GET"),
          requests.forall(_.request.header("Accept").contains("application/octet-stream")),
          requests.forall(_.request.header("Authorization").contains("token secret")),
          requests.forall(_.request.header("X-Gitea-OTP").contains("123456")),
          requests.forall(_.request.options.readTimeout == otpConfig.timeout),
          requests.forall(request => !request.request.options.followRedirects),
          requests.forall(_.request.options.maxResponseBodyLength.isEmpty)
        )
      },
      test("archiveDownload sends repeated path query values") {
        val req = GiteaRequests.archiveDownload(
          config,
          "alice",
          "api",
          "main.zip",
          ArchiveParams(path = Chunk("src", "docs/readme.md"))
        )
        assertTrue(
          req.endpoint == GiteaEndpoints.repoGetArchive,
          req.uri.toString ==
            "https://gitea.example/root/api/v1/repos/alice/api/archive/main.zip?path=src&path=docs/readme.md",
          req.uri.params.getMulti("path").contains(Seq("src", "docs/readme.md"))
        )
      },
      test("each streaming download targets exactly what its buffered twin does") {
        // Each binary endpoint has a buffered and a streaming builder, and nothing else keeps their targets in step.
        val pairs = List(
          (
            GiteaRequests.repoRawFile(config, "alice", "api", "docs/read me.md"),
            GiteaRequests.rawFileDownload(config, "alice", "api", "docs/read me.md")
          ),
          (
            GiteaRequests.repoMediaFile(config, "alice", "api", "docs/read me.md"),
            GiteaRequests.mediaFileDownload(config, "alice", "api", "docs/read me.md")
          ),
          (
            GiteaRequests.repoGetArchive(config, "alice", "api", "main.zip"),
            GiteaRequests.archiveDownload(config, "alice", "api", "main.zip")
          )
        )

        assertTrue(
          pairs.forall((buffered, streamed) => buffered.endpoint == streamed.endpoint),
          pairs.forall((buffered, streamed) => buffered.request.uri == streamed.uri),
          // Same octet-stream envelope, so the server cannot answer them differently.
          pairs.forall((buffered, streamed) => buffered.request.header("Accept") == streamed.headers.get("Accept"))
        )
      },
      test("binaryGet disables redirects when descriptor carries X-Gitea-OTP and strips userinfo from uri") {
        val descriptor = GiteaDownloadRequest(
          endpoint = GiteaEndpoints.repoGetRawFile,
          uri = sttp.model.Uri.unsafeParse("https://alice:hunter2@gitea.example/api/v1/repos/alice/api/raw/README.md"),
          headers = Map("X-Gitea-OTP" -> "123456"),
          timeout = config.timeout
        )
        val built = GiteaRequests.binaryGet(config, descriptor)
        assertTrue(
          !built.options.followRedirects,
          built.uri.authority.flatMap(_.userInfo).isEmpty,
          !built.uri.toString.contains("hunter2")
        )
      },
      test("apiUri percent-encodes dot path segments so caller inputs cannot traverse paths") {
        val singleUri = GiteaRequests.repository(config, ".", "repo").request.uri.toString
        val doubleUri = GiteaRequests.repository(config, "..", "admin").request.uri.toString
        assertTrue(
          singleUri.endsWith("/api/v1/repos/%2E/repo"),
          doubleUri.endsWith("/api/v1/repos/%2E%2E/admin")
        )
      }
    )
