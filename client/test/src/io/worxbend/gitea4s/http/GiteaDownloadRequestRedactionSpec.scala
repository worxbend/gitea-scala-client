package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.model.Auth
import sttp.client4.*
import zio.*
import zio.test.*

import java.util.Locale
import scala.concurrent.duration.*

object GiteaDownloadRequestRedactionSpec extends ZIOSpecDefault:
  private val baseUrl = uri"https://gitea.example"
  private val nonCredentialHeaders = Set("Accept", "User-Agent")

  private def downloadOf(headers: Map[String, String]): GiteaDownloadRequest =
    GiteaDownloadRequest(
      GiteaEndpoints.repoGetRawFile,
      uri"https://gitea.example/api/v1/repos/alice/api/raw/README.md",
      headers,
      30.seconds
    )

  def spec =
    suite("download request redaction")(
      test("redacts uppercase credential headers independently of the default locale") {
        val request = downloadOf(
          Map("AUTHORIZATION" -> "token secret", "X-GITEA-OTP" -> "123456", "Accept" -> "application/octet-stream")
        )
        for rendered <- HttpSpecFixtures.withDefaultLocale(Locale.forLanguageTag("tr-TR"))(ZIO.succeed(request.toString))
        yield assertTrue(
          rendered.contains("AUTHORIZATION -> ***"),
          rendered.contains("X-GITEA-OTP -> ***"),
          rendered.contains("Accept -> application/octet-stream"),
          !rendered.contains("secret"),
          !rendered.contains("123456")
        )
      },
      test("redacts userinfo in the request URI from toString") {
        val uriWithUserInfo = uri"https://alice:hunter2@gitea.example/api/v1/repos/alice/api/raw/README.md"
        val request = downloadOf(Map.empty).copy(uri = uriWithUserInfo)
        val rendered = request.toString

        assertTrue(
          !rendered.contains("hunter2"),
          rendered.contains("gitea.example/api/v1/repos/alice/api/raw/README.md"),
          request.uri == uriWithUserInfo
        )
      },
      test("redacts query values in the request URI from toString") {
        val uriWithQueryToken = uri"https://gitea.example/api/v1/repos/alice/api/raw/README.md?token=ghp_queryToken"
        val request = downloadOf(Map.empty).copy(uri = uriWithQueryToken)
        val rendered = request.toString

        assertTrue(
          !rendered.contains("ghp_queryToken"),
          rendered.contains("README.md?token=***"),
          request.uri == uriWithQueryToken
        )
      },
      test("prints a plain request URI unchanged in toString") {
        val rendered = downloadOf(Map.empty).toString

        assertTrue(rendered.contains("https://gitea.example/api/v1/repos/alice/api/raw/README.md,"))
      },
      test("redacts every credential header a config can emit") {
        val configs = List(
          GiteaConfig.withToken(baseUrl, "token-secret"),
          GiteaConfig.default(baseUrl, Auth.OAuth2("oauth-secret")),
          GiteaConfig.withBasic(baseUrl, "alice", "basic-secret")
        ).map(_.withOtp(Some("otp-secret")))

        val unredacted = for
          config <- configs
          headers = config.octetStreamHeaders
          rendered = downloadOf(headers).toString
          (name, value) <- headers
          if !nonCredentialHeaders.contains(name)
          if !rendered.contains(s"$name -> ***") || rendered.contains(value)
        yield name

        assertTrue(unredacted.isEmpty)
      }
    ) @@ TestAspect.sequential
