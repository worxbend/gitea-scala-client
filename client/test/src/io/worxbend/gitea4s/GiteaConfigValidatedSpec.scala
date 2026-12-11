package io.worxbend.gitea4s

import io.worxbend.gitea4s.model.Auth
import sttp.model.Uri.UriContext
import zio.test.*

import scala.concurrent.duration.*

object GiteaConfigValidatedSpec extends ZIOSpecDefault:
  private val valid: GiteaConfig = GiteaConfig.withToken(uri"https://gitea.example/root", "token-secret")

  private val controlCharacterReason = "must not contain control characters"

  def spec =
    suite("GiteaConfig.validated")(
      test("accepts a default config unchanged") {
        assertTrue(valid.validated == Right(valid))
      },
      test("rejects a base URL without an HTTP(S) scheme") {
        val config = valid.withBaseUrl(uri"ftp://gitea.example")

        assertTrue(config.validated == Left(invalid("baseUrl", "must be an absolute HTTP(S) URL")))
      },
      test("rejects a relative base URL") {
        val config = valid.withBaseUrl(uri"/api")

        assertTrue(config.validated == Left(invalid("baseUrl", "must be an absolute HTTP(S) URL")))
      },
      test("rejects a sub-millisecond timeout") {
        val config = valid.withTimeout(500.micros)

        assertTrue(
          config.validated == Left(invalid("timeout", "must be a finite duration between 1ms and 24 days such as 30s"))
        )
      },
      test("rejects a non-positive page size") {
        assertTrue(valid.withPageSize(0).validated == Left(invalid("pageSize", "must be a positive integer")))
      },
      test("rejects a negative retry count") {
        assertTrue(
          valid.withMaxRetries(-1).validated == Left(invalid("maxRetries", "must be zero or a positive integer"))
        )
      },
      test("rejects a token with a control character, without quoting it") {
        val result = valid.withAuth(Auth.Token("secret\nX-Injected: 1")).validated

        assertTrue(
          result == Left(invalid("auth.token", controlCharacterReason)),
          !result.left.toOption.exists(_.message.contains("secret"))
        )
      },
      test("rejects an OAuth2 token with a control character") {
        val result = valid.withAuth(Auth.OAuth2("secret\r")).validated

        assertTrue(result == Left(invalid("auth.token", controlCharacterReason)))
      },
      test("rejects a basic username with a control character") {
        val result = valid.withAuth(Auth.Basic("octo\u0000", "password-secret")).validated

        assertTrue(result == Left(invalid("auth.username", controlCharacterReason)))
      },
      test("rejects a basic password with a control character") {
        val result = valid.withAuth(Auth.Basic("octo", "password\nsecret")).validated

        assertTrue(result == Left(invalid("auth.password", controlCharacterReason)))
      },
      test("rejects a user agent with a control character") {
        val result = valid.withUserAgent(Some("agent\n")).validated

        assertTrue(result == Left(invalid("userAgent", controlCharacterReason)))
      },
      test("rejects a one-time password with a control character") {
        val result = valid.withOtp(Some("123\n456")).validated

        assertTrue(result == Left(invalid("otp", controlCharacterReason)))
      },
      test("Typesafe.settingKeys holds every Typesafe key except root") {
        val declaredKeys =
          GiteaConfig.Typesafe.getClass.getDeclaredMethods.toList
            .filter(method => method.getParameterCount == 0 && method.getReturnType == classOf[String])
            .map(_.invoke(GiteaConfig.Typesafe).asInstanceOf[String])
            .toSet

        assertTrue(
          declaredKeys.contains(GiteaConfig.Typesafe.url),
          GiteaConfig.Typesafe.settingKeys.toSet == declaredKeys - GiteaConfig.Typesafe.root,
          GiteaConfig.Typesafe.settingKeys.distinct == GiteaConfig.Typesafe.settingKeys
        )
      }
    )

  private def invalid(field: String, reason: String): GiteaConfigError =
    GiteaConfigError.InvalidConfig(field, reason)
