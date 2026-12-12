package io.worxbend.gitea4s

import io.worxbend.gitea4s.model.Auth
import sttp.model.Uri.UriContext
import zio.test.*

import scala.concurrent.duration.*

object GiteaConfigValidatedSpec extends ZIOSpecDefault:
  private val valid: GiteaConfig = GiteaConfig.withToken(uri"https://gitea.example/root", "token-secret")

  private val controlCharacterReason = "must not contain control characters"
  private val latin1Reason = "must contain only ISO-8859-1 characters"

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
      test("rejects a user agent and a one-time password outside ISO-8859-1, without quoting them") {
        val agent = valid.withUserAgent(Some("agent-\u4e2d")).validated
        val otp = valid.withOtp(Some("12\u4e2d34")).validated

        assertTrue(
          agent == Left(invalid("userAgent", latin1Reason)),
          otp == Left(invalid("otp", latin1Reason)),
          !otp.left.toOption.exists(_.message.contains("12\u4e2d34"))
        )
      },
      test("accepts a basic password outside ISO-8859-1, because it is Base64-encoded") {
        val config = valid.withAuth(Auth.Basic("octo", "pass-\u4e2d"))

        assertTrue(config.validated == Right(config))
      },
      test("rejects Token and OAuth2 outside ISO-8859-1 and Basic username containing a colon") {
        val token = valid.withAuth(Auth.Token("tok-\u4e2d")).validated
        val oauth2 = valid.withAuth(Auth.OAuth2("tok-\u4e2d")).validated
        val basicColon = valid.withAuth(Auth.Basic("a:b", "pw")).validated

        assertTrue(
          token == Left(invalid("auth.token", latin1Reason)),
          oauth2 == Left(invalid("auth.token", latin1Reason)),
          basicColon == Left(invalid("auth.username", "must not contain ':'"))
        )
      },
      test("Typesafe.settingKeys holds every Typesafe key except root") {
        val declaredKeys =
          GiteaConfig.Typesafe.getClass.getDeclaredMethods.toList
            .filter(method => method.getParameterCount == 0 && method.getReturnType == classOf[String])
            .map(_.invoke(GiteaConfig.Typesafe))
            .collect { case key: String => key }
            .toSet

        assertTrue(
          declaredKeys.contains(GiteaConfig.Typesafe.url),
          GiteaConfig.Typesafe.settingKeys.toSet == declaredKeys - GiteaConfig.Typesafe.root,
          GiteaConfig.Typesafe.settingKeys.distinct == GiteaConfig.Typesafe.settingKeys
        )
      },
      test("rejects empty and whitespace-only tokens, basic usernames, user agents, and OTPs") {
        val blanks = List("", "   ", " \t ")
        val tokenResults = blanks.map(blank => valid.withAuth(Auth.Token(blank)).validated)
        val oauth2Results = blanks.map(blank => valid.withAuth(Auth.OAuth2(blank)).validated)
        val basicUserResults = blanks.map(blank => valid.withAuth(Auth.Basic(blank, "pw")).validated)
        val userAgentResults = blanks.map(blank => valid.withUserAgent(Some(blank)).validated)
        val otpResults = blanks.map(blank => valid.withOtp(Some(blank)).validated)
        val emptyPasswordConfig = valid.withAuth(Auth.Basic("octo", ""))

        assertTrue(
          tokenResults == blanks.map(_ => Left(invalid("auth.token", "must not be blank"))),
          oauth2Results == blanks.map(_ => Left(invalid("auth.token", "must not be blank"))),
          basicUserResults == blanks.map(_ => Left(invalid("auth.username", "must not be blank"))),
          userAgentResults == blanks.map(_ => Left(invalid("userAgent", "must not be blank"))),
          otpResults == blanks.map(_ => Left(invalid("otp", "must not be blank"))),
          emptyPasswordConfig.validated == Right(emptyPasswordConfig)
        )
      }
    )

  private def invalid(field: String, reason: String): GiteaConfigError =
    GiteaConfigError.InvalidConfig(field, reason)
