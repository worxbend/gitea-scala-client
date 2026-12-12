package io.worxbend.gitea4s

import com.typesafe.config.ConfigFactory
import io.worxbend.gitea4s.http.HttpSpecFixtures
import io.worxbend.gitea4s.model.Auth
import io.worxbend.gitea4s.observability.GiteaObserver
import sttp.model.Uri
import sttp.model.Uri.UriContext
import zio.ZIO
import zio.test.*

import java.util.Locale
import scala.concurrent.duration.*

object GiteaConfigSpec extends ZIOSpecDefault:
  private val baseEnv =
    Map(GiteaConfig.Env.url -> "https://gitea.example/root")

  def spec =
    suite("GiteaConfig")(
      test("loads token auth and optional settings from environment variables") {
        val result =
          GiteaConfig.fromEnv(
            baseEnv ++ Map(
              GiteaConfig.Env.token -> "token-secret",
              GiteaConfig.Env.pageSize -> "100",
              GiteaConfig.Env.timeout -> "45s",
              GiteaConfig.Env.maxRetries -> "2"
            )
          )

        assertTrue(
          result.map(config =>
            (config.baseUrl.toString, config.auth, config.pageSize, config.timeout, config.userAgent, config.maxRetries)
          ) == Right(("https://gitea.example/root", Auth.Token("token-secret"), 100, 45.seconds, Some("gitea4s"), 2))
        )
      },
      test("prefers token credentials over username and password") {
        val result =
          GiteaConfig.fromEnv(
            baseEnv ++ Map(
              GiteaConfig.Env.token -> "token-secret",
              GiteaConfig.Env.username -> "octo",
              GiteaConfig.Env.password -> "password-secret"
            )
          )

        assertTrue(result.toOption.exists(_.auth == Auth.Token("token-secret")))
      },
      test("loads basic credentials when token is absent") {
        val layer =
          GiteaConfig.layerFromEnv(
            baseEnv ++ Map(
              GiteaConfig.Env.username -> "octo",
              GiteaConfig.Env.password -> "password-secret"
            )
          )

        ZIO.serviceWith[GiteaConfig](_.auth).provideLayer(layer).map { auth =>
          assertTrue(auth == Auth.Basic("octo", "password-secret"))
        }
      },
      test("uses anonymous auth when no credentials are present") {
        val result = GiteaConfig.fromEnv(baseEnv)

        assertTrue(result.toOption.exists(_.auth == Auth.Anonymous))
      },
      test("requires GITEA_URL") {
        val result = GiteaConfig.fromEnv(Map.empty)

        assertTrue(result == Left(GiteaConfigError.MissingRequiredEnv(GiteaConfig.Env.url)))
      },
      test("requires username and password to be set together for basic auth") {
        val result =
          GiteaConfig.fromEnv(
            baseEnv ++ Map(GiteaConfig.Env.password -> "password-secret")
          )
        assertTrue(
          result == Left(
            GiteaConfigError.InvalidCredentialEnv(
              s"${GiteaConfig.Env.username} and ${GiteaConfig.Env.password} must be set together when ${GiteaConfig.Env.token} is absent"
            )
          ),
          !failureText(result).contains("password-secret")
        )
      },
      test("keeps secret values out of validation errors") {
        val result =
          GiteaConfig.fromEnv(
            baseEnv ++ Map(
              GiteaConfig.Env.token -> "token-secret",
              GiteaConfig.Env.pageSize -> "many"
            )
          )
        assertTrue(
          result == Left(GiteaConfigError.InvalidEnv(GiteaConfig.Env.pageSize, "must be a positive integer")),
          !failureText(result).contains("token-secret")
        )
      },
      test("rejects a non-integer environment retry count") {
        val decimal = GiteaConfig.fromEnv(baseEnv + (GiteaConfig.Env.maxRetries -> "1.5"))

        assertTrue(
          decimal == Left(GiteaConfigError.InvalidEnv(GiteaConfig.Env.maxRetries, "must be zero or a positive integer"))
        )
      },
      test("environment integer settings enforce their distinct lower bounds") {
        val zeroPageSize = GiteaConfig.fromEnv(baseEnv + (GiteaConfig.Env.pageSize -> "0"))
        val zeroRetries = GiteaConfig.fromEnv(baseEnv + (GiteaConfig.Env.maxRetries -> "0"))
        val negativeRetries = GiteaConfig.fromEnv(baseEnv + (GiteaConfig.Env.maxRetries -> "-1"))

        assertTrue(
          zeroPageSize == Left(GiteaConfigError.InvalidEnv(GiteaConfig.Env.pageSize, "must be a positive integer")),
          zeroRetries.map(_.maxRetries) == Right(0),
          negativeRetries == Left(
            GiteaConfigError.InvalidEnv(GiteaConfig.Env.maxRetries, "must be zero or a positive integer")
          )
        )
      },
      test("HOCON integer settings enforce their distinct lower bounds") {
        val base = "gitea4s.url = \"https://gitea.example\"\n"
        val zeroPageSize = GiteaConfig.fromTypesafeString(base + "gitea4s.page-size = 0")
        val zeroRetries = GiteaConfig.fromTypesafeString(base + "gitea4s.max-retries = 0")
        val negativeRetries = GiteaConfig.fromTypesafeString(base + "gitea4s.max-retries = -1")

        assertTrue(
          zeroPageSize == Left(GiteaConfigError.InvalidConfig("gitea4s.page-size", "must be a positive integer")),
          zeroRetries.map(_.maxRetries) == Right(0),
          negativeRetries == Left(
            GiteaConfigError.InvalidConfig("gitea4s.max-retries", "must be zero or a positive integer")
          )
        )
      },
      test("both readers reject a base URL that is relative, hostless or not HTTP(S)") {
        val rejected = List("gitea.local", "ssh://gitea.example", "https:///root", "file:///etc/passwd")
        val envError = GiteaConfigError.InvalidEnv(GiteaConfig.Env.url, "must be an absolute HTTP(S) URL")
        val hoconError = GiteaConfigError.InvalidConfig("gitea4s.url", "must be an absolute HTTP(S) URL")

        assertTrue(
          rejected.map(baseUrlFromEnv) == rejected.map(_ => Left(envError)),
          rejected.map(baseUrlFromHocon) == rejected.map(_ => Left(hoconError))
        )
      },
      test("both readers accept an uppercase HTTPS scheme") {
        val raw = "HTTPS://gitea.example"

        assertTrue(baseUrlFromEnv(raw) == Right(Uri.unsafeParse(raw)), baseUrlFromHocon(raw) == Right(Uri.unsafeParse(raw)))
      },
      test("reads the process environment through zio.System") {
        for
          _ <- TestSystem.putEnv(GiteaConfig.Env.url, "https://gitea.example/root")
          _ <- TestSystem.putEnv(GiteaConfig.Env.token, "token-secret")
          config <- GiteaConfig.fromEnvironment
        yield assertTrue(config.baseUrl == uri"https://gitea.example/root", config.auth == Auth.Token("token-secret"))
      },
      test("fails hermetically in fromEnvironment when GITEA_URL is absent or an env setting is invalid") {
        val secret = "ghp_env_failure_secret"
        for
          _ <- TestSystem.clearEnv(GiteaConfig.Env.url)
          missing <- GiteaConfig.fromEnvironment.either
          _ <- TestSystem.putEnv(GiteaConfig.Env.url, "https://gitea.example/root")
          _ <- TestSystem.putEnv(GiteaConfig.Env.token, secret)
          _ <- TestSystem.putEnv(GiteaConfig.Env.pageSize, "0")
          invalid <- GiteaConfig.fromEnvironment.either
        yield assertTrue(
          missing == Left(GiteaConfigError.MissingRequiredEnv(GiteaConfig.Env.url)),
          invalid == Left(GiteaConfigError.InvalidEnv(GiteaConfig.Env.pageSize, "must be a positive integer")),
          !failureText(invalid).contains(secret)
        )
      },
      test("loads and fails hermetically through environmentLayer") {
        for
          _ <- TestSystem.putEnv(GiteaConfig.Env.url, "https://gitea.example/root")
          _ <- TestSystem.putEnv(GiteaConfig.Env.token, "token-secret")
          loaded <- ZIO.service[GiteaConfig].provideLayer(GiteaConfig.environmentLayer)
          _ <- TestSystem.clearEnv(GiteaConfig.Env.url)
          _ <- TestSystem.clearEnv(GiteaConfig.Env.token)
          failed <- ZIO.service[GiteaConfig].provideLayer(GiteaConfig.environmentLayer).either
        yield assertTrue(
          loaded.baseUrl == uri"https://gitea.example/root",
          loaded.auth == Auth.Token("token-secret"),
          failed == Left(GiteaConfigError.MissingRequiredEnv(GiteaConfig.Env.url))
        )
      },
      test("loads token auth and non-secret settings from Typesafe config") {
        val result =
          GiteaConfig.fromTypesafeString(
            """
              |gitea4s {
              |  url = "https://gitea.example/root"
              |  token = "token-secret"
              |  page-size = 75
              |  timeout = 20s
              |  user-agent = "gitea4s-test"
              |  otp = "123456"
              |  max-retries = 3
              |}
              |""".stripMargin
          )

        assertTrue(
          result.map(config =>
            (
              config.baseUrl.toString,
              config.auth,
              config.pageSize,
              config.timeout,
              config.userAgent,
              config.otp,
              config.maxRetries
            )
          ) == Right(
            ("https://gitea.example/root", Auth.Token("token-secret"), 75, 20.seconds, Some("gitea4s-test"), Some("123456"), 3)
          )
        )
      },
      test("prefers Typesafe token credentials over username and password") {
        val result =
          GiteaConfig.fromTypesafeString(
            """
              |gitea4s {
              |  url = "https://gitea.example/root"
              |  token = "token-secret"
              |  username = "octo"
              |  password = "password-secret"
              |}
              |""".stripMargin
          )

        assertTrue(result.toOption.exists(_.auth == Auth.Token("token-secret")))
      },
      test("loads Typesafe basic auth through a hermetic layer") {
        val layer =
          GiteaConfig.layerFromTypesafeString(
            """
              |gitea4s {
              |  url = "https://gitea.example/root"
              |  username = "octo"
              |  password = "password-secret"
              |}
              |""".stripMargin
          )

        ZIO.serviceWith[GiteaConfig](_.auth).provideLayer(layer).map { auth =>
          assertTrue(auth == Auth.Basic("octo", "password-secret"))
        }
      },
      test("uses anonymous auth from Typesafe config when no credentials are present") {
        val result =
          GiteaConfig.fromTypesafeString(
            """
              |gitea4s {
              |  url = "https://gitea.example/root"
              |}
              |""".stripMargin
          )

        assertTrue(result.toOption.exists(_.auth == Auth.Anonymous))
      },
      test("keeps Typesafe credential values out of validation errors") {
        val result =
          GiteaConfig.fromTypesafeString(
            """
              |gitea4s {
              |  url = "https://gitea.example/root"
              |  password = "password-secret"
              |}
              |""".stripMargin
          )
        assertTrue(
          result == Left(
            GiteaConfigError.InvalidCredentialEnv(
              "gitea4s.username and gitea4s.password must be set together when gitea4s.token is absent"
            )
          ),
          !failureText(result).contains("password-secret")
        )
      },
      test("reads the same settings from the environment as from HOCON") {
        // `fromEnv` bound five settings while the HOCON reader bound seven, so
        // an env-configured deployment could not change its User-Agent at all
        // and could not send X-Gitea-OTP.
        val env = GiteaConfig.fromEnv(
          baseEnv ++ Map(
            GiteaConfig.Env.token -> "t",
            GiteaConfig.Env.userAgent -> "my-app/2.0",
            GiteaConfig.Env.otp -> "123456"
          )
        )
        val hocon = GiteaConfig.fromTypesafeString(
          """gitea4s {
            |  url = "https://gitea.example/root"
            |  token = "t"
            |  user-agent = "my-app/2.0"
            |  otp = "123456"
            |}""".stripMargin
        )

        assertTrue(
          env.map(_.userAgent) == Right(Some("my-app/2.0")),
          env.map(_.otp) == Right(Some("123456")),
          // The whole config, not just the two new fields.
          env == hocon
        )
      },
      test("defaults the User-Agent identically from either source") {
        val env = GiteaConfig.fromEnv(baseEnv + (GiteaConfig.Env.token -> "t"))
        val hocon = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example/root", token = "t" }"""
        )

        assertTrue(env.map(_.userAgent) == Right(Some("gitea4s")), env.map(_.userAgent) == hocon.map(_.userAgent))
      },
      test("rejects control characters in the new environment variables too") {
        val agent = GiteaConfig.fromEnv(baseEnv ++ Map(GiteaConfig.Env.userAgent -> "bad\ragent"))
        val otp = GiteaConfig.fromEnv(baseEnv ++ Map(GiteaConfig.Env.otp -> "12\n34"))

        assertTrue(
          agent == Left(GiteaConfigError.InvalidEnv(GiteaConfig.Env.userAgent, controlCharacterReason)),
          otp == Left(GiteaConfigError.InvalidEnv(GiteaConfig.Env.otp, controlCharacterReason)),
          !failureText(otp).contains("12\n34")
        )
      },
      test("rejects a user agent and a one-time password outside printable US-ASCII without echoing them") {
        val agentEnv = GiteaConfig.fromEnv(baseEnv ++ Map(GiteaConfig.Env.userAgent -> "agent-\u4e2d"))
        val otpEnv = GiteaConfig.fromEnv(baseEnv ++ Map(GiteaConfig.Env.otp -> "12\u4e2d34"))
        val otpHocon = GiteaConfig.fromTypesafeString(
          "gitea4s { url = \"https://gitea.example/root\", token = \"t\", otp = \"12\u4e2d34\" }"
        )

        assertTrue(
          agentEnv == Left(GiteaConfigError.InvalidEnv(GiteaConfig.Env.userAgent, asciiReason)),
          otpEnv == Left(GiteaConfigError.InvalidEnv(GiteaConfig.Env.otp, asciiReason)),
          otpHocon == Left(
            GiteaConfigError.InvalidConfig(s"${GiteaConfig.Typesafe.root}.${GiteaConfig.Typesafe.otp}", asciiReason)
          ),
          doesNotLeak(agentEnv, "agent-\u4e2d"),
          doesNotLeak(otpEnv, "12\u4e2d34"),
          doesNotLeak(otpHocon, "12\u4e2d34")
        )
      },
      test("builds the basic-auth header the way HTTP specifies") {
        // Pins the encoding hermetically: otherwise only the live integration
        // suite would catch a wrong one, and only as a 401.
        val expected =
          "Basic " + java.util.Base64.getEncoder.encodeToString("alice:hunter2".getBytes("UTF-8"))
        val config = GiteaConfig.withBasic(Uri.unsafeParse("https://gitea.example"), "alice", "hunter2")

        assertTrue(config.jsonHeaders.get("Authorization").contains(expected))
      },
      test("rejects a HOCON duration written without a unit") {
        // Typesafe Config reads a bare number in duration position as
        // milliseconds, so `timeout = 30` would give every request a
        // 30-millisecond budget. GITEA_TIMEOUT=30 is rejected, so HOCON must
        // reject it too: the same text must not mean two different things.
        val bare = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", token = "t", timeout = 30 }"""
        )
        val quoted = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", token = "t", timeout = "30" }"""
        )
        val trailingSpaceUnitless = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", token = "t", timeout = "30   " }"""
        )
        val trailingSpaceWithUnit = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", token = "t", timeout = "30s   " }"""
        )

        val invalid =
          Left(GiteaConfigError.InvalidConfig("gitea4s.timeout", timeoutReason))

        assertTrue(
          bare == invalid,
          quoted == invalid,
          trailingSpaceUnitless == invalid,
          trailingSpaceWithUnit.map(_.timeout) == Right(30.seconds)
        )
      },
      test("accepts the HOCON duration spellings Typesafe config allows") {
        // The check rejects only the unitless form. HOCON's own spellings must
        // keep working, including ones Scala's Duration parser would reject.
        val seconds = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", token = "t", timeout = 30s }"""
        )
        val spaced = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", token = "t", timeout = 2 minutes }"""
        )

        assertTrue(
          seconds.map(_.timeout) == Right(30.seconds),
          spaced.map(_.timeout) == Right(2.minutes)
        )
      },
      test("rejects a timeout that is not a positive finite duration") {
        val reason = timeoutReason
        val envZero = GiteaConfig.fromEnv(baseEnv + (GiteaConfig.Env.timeout -> "0s"))
        val envNegative = GiteaConfig.fromEnv(baseEnv + (GiteaConfig.Env.timeout -> "-1s"))
        val envInfinite = GiteaConfig.fromEnv(baseEnv + (GiteaConfig.Env.timeout -> "Inf"))
        val hoconZero = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", token = "t", timeout = 0s }"""
        )
        val hoconNegative = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", token = "t", timeout = -1s }"""
        )

        assertTrue(
          envZero == Left(GiteaConfigError.InvalidEnv(GiteaConfig.Env.timeout, reason)),
          envNegative == Left(GiteaConfigError.InvalidEnv(GiteaConfig.Env.timeout, reason)),
          envInfinite == Left(GiteaConfigError.InvalidEnv(GiteaConfig.Env.timeout, reason)),
          hoconZero == Left(GiteaConfigError.InvalidConfig("gitea4s.timeout", reason)),
          hoconNegative == Left(GiteaConfigError.InvalidConfig("gitea4s.timeout", reason))
        )
      },
      test("rejects a timeout outside the millisecond range both backends apply") {
        // Below 1ms the JDK client throws on every request; OkHttp reads 0 as
        // no timeout and throws above Int.MaxValue milliseconds.
        val envSubMillisecond = GiteaConfig.fromEnv(baseEnv + (GiteaConfig.Env.timeout -> "500us"))
        val envTooLong = GiteaConfig.fromEnv(baseEnv + (GiteaConfig.Env.timeout -> "30 days"))
        val hoconSubMillisecond = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", token = "t", timeout = 500us }"""
        )
        val hoconTooLong = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", token = "t", timeout = 30 days }"""
        )

        assertTrue(
          envSubMillisecond == Left(GiteaConfigError.InvalidEnv(GiteaConfig.Env.timeout, timeoutReason)),
          envTooLong == Left(GiteaConfigError.InvalidEnv(GiteaConfig.Env.timeout, timeoutReason)),
          hoconSubMillisecond == Left(GiteaConfigError.InvalidConfig("gitea4s.timeout", timeoutReason)),
          hoconTooLong == Left(GiteaConfigError.InvalidConfig("gitea4s.timeout", timeoutReason))
        )
      },
      test("rejects a setting spelled the way the environment spells it") {
        // `maxRetries` is a different key from `max-retries`, so accepting it
        // would load the config and silently ignore the setting.
        val result = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", token = "t", maxRetries = 9 }"""
        )
        assertTrue(
          result == Left(
            GiteaConfigError.InvalidConfig("gitea4s.maxRetries", "is not a known setting; did you mean 'max-retries'?")
          )
        )
      },
      test("catches a near-miss key containing I under a Turkish default locale") {
        // Default-locale lowercasing turns 'I' into a dotless 'ı' under tr-TR,
        // so `MAX_RETRIES` would no longer collapse onto `max-retries`.
        val effect =
          HttpSpecFixtures.withDefaultLocale(Locale.forLanguageTag("tr-TR"))(
            ZIO.succeed(
              GiteaConfig.fromTypesafeString(
                """gitea4s { url = "https://gitea.example", token = "t", MAX_RETRIES = 9 }"""
              )
            )
          )

        for result <- effect
        yield assertTrue(
          result == Left(
            GiteaConfigError.InvalidConfig("gitea4s.MAX_RETRIES", "is not a known setting; did you mean 'max-retries'?")
          )
        )
      },
      test("leaves a genuinely unrelated key alone") {
        // Applications legitimately keep their own settings beside these, so
        // only near misses are rejected.
        val result = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", token = "t", my-own-setting = 7 }"""
        )

        assertTrue(result.map(_.maxRetries) == Right(GiteaConfig.defaultMaxRetries))
      },
      test("rejects a token with a control character in the middle") {
        // Trimming only strips the ends, so an embedded CR/LF must be rejected
        // at parse time as a typed error that names the setting and never the
        // secret, before it can reach the `Authorization` header.
        val result = GiteaConfig.fromEnv(baseEnv + (GiteaConfig.Env.token -> "ghp_abc\r\ndef"))

        assertTrue(
          result == Left(GiteaConfigError.InvalidEnv(GiteaConfig.Env.token, controlCharacterReason)),
          !failureText(result).contains("ghp_abc")
        )
      },
      test("rejects basic credentials with a control character in the middle") {
        val result =
          GiteaConfig.fromEnv(
            baseEnv ++ Map(
              GiteaConfig.Env.username -> "alice",
              GiteaConfig.Env.password -> "hun\u0000ter"
            )
          )
        assertTrue(
          result == Left(GiteaConfigError.InvalidEnv(GiteaConfig.Env.password, controlCharacterReason)),
          !failureText(result).contains("hun")
        )
      },
      test("accepts a password containing spaces") {
        // The guard rejects control characters, not everything unusual. A space
        // is legal in a header value and ordinary in a passphrase, so this pins
        // the boundary that the rejection tests would otherwise let drift.
        val passphrase = "correct horse battery staple"
        val result =
          GiteaConfig.fromEnv(
            baseEnv ++ Map(
              GiteaConfig.Env.username -> "alice",
              GiteaConfig.Env.password -> passphrase
            )
          )

        assertTrue(result.map(_.auth) == Right(Auth.Basic("alice", passphrase)))
      },
      test("rejects a HOCON user-agent with a control character") {
        val result = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", token = "t", user-agent = "bad\nagent" }"""
        )
        assertTrue(result == Left(GiteaConfigError.InvalidConfig("gitea4s.user-agent", controlCharacterReason)))
      },
      test("rejects a HOCON otp with a control character") {
        val result = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", token = "t", otp = "12\r\n34" }"""
        )
        assertTrue(
          result == Left(GiteaConfigError.InvalidConfig("gitea4s.otp", controlCharacterReason)),
          !failureText(result).contains("12\r\n34")
        )
      },
      test("trims whitespace around a token read from the environment") {
        // A secret read out of a file keeps its trailing newline. Untrimmed,
        // the JDK rejects the resulting header value with an exception that
        // quotes the credential, and that failure is classified retryable.
        val result = GiteaConfig.fromEnv(baseEnv + (GiteaConfig.Env.token -> "  ghp_abc123\n"))

        assertTrue(result.map(_.auth) == Right(Auth.Token("ghp_abc123")))
      },
      test("trims whitespace around basic credentials read from the environment") {
        // The basic-auth variant is the quieter failure: a newline inside the
        // credential base64-encodes into a syntactically valid header, so
        // nothing throws and the server simply answers 401 forever.
        val result =
          GiteaConfig.fromEnv(
            baseEnv ++ Map(
              GiteaConfig.Env.username -> "alice\n",
              GiteaConfig.Env.password -> " hunter2 "
            )
          )

        assertTrue(result.map(_.auth) == Right(Auth.Basic("alice", "hunter2")))
      },
      test("strips userinfo credentials from the base URL") {
        val result = GiteaConfig.fromEnv(Map(GiteaConfig.Env.url -> "https://alice:hunter2@gitea.example/root"))

        assertTrue(result.map(_.baseUrl.toString) == Right("https://gitea.example/root"))
      },
      test("strips query parameters and fragment from the base URL in both readers") {
        val raw = "https://alice:hunter2@gitea.example/root?access_token=secret#frag_secret"
        val envResult = GiteaConfig.fromEnv(Map(GiteaConfig.Env.url -> raw))
        val hoconResult = GiteaConfig.fromTypesafeString(s"""gitea4s.url = "$raw"""")

        assertTrue(
          envResult.map(_.baseUrl.toString) == Right("https://gitea.example/root"),
          hoconResult.map(_.baseUrl.toString) == Right("https://gitea.example/root")
        )
      },
      test("does not echo HOCON source text when parsing fails") {
        // The offending text in a syntax error is frequently the credential
        // itself: a missing `=` after `token` puts the token into the message.
        val result =
          GiteaConfig.fromTypesafeString(
            """
              |gitea4s {
              |  url = "https://gitea.example/root"
              |  token ghp_SUPERSECRET123
              |}
              |""".stripMargin
          )

        assertTrue(
          result == Left(GiteaConfigError.ConfigUnavailable("could not parse HOCON at String: 5")),
          !failureText(result).contains("ghp_SUPERSECRET123")
        )
      },
      test("names a missing substitution instead of reporting a parse failure") {
        val result =
          GiteaConfig.fromTypesafeString(
            """
              |gitea4s {
              |  url = "https://gitea.example/root"
              |  token = ${GITEA4S_SPEC_UNSET_SUBSTITUTION}
              |}
              |""".stripMargin
          )

        assertTrue(
          failureText(result).contains("GITEA4S_SPEC_UNSET_SUBSTITUTION"),
          !failureText(result).contains("could not parse HOCON")
        )
      },
      test("retries idempotent requests by default") {
        val result = GiteaConfig.fromEnv(baseEnv)

        assertTrue(result.map(_.maxRetries) == Right(GiteaConfig.defaultMaxRetries), GiteaConfig.defaultMaxRetries > 0)
      },
      test("still honours an explicit request for no retries") {
        val result = GiteaConfig.fromEnv(baseEnv + (GiteaConfig.Env.maxRetries -> "0"))

        assertTrue(result.map(_.maxRetries) == Right(0))
      },
      test("redacts the one-time password from toString") {
        val config = GiteaConfig.withToken(uri, "ghp_realSecretValue").withOtp(Some("123456"))
        val rendered = config.toString

        assertTrue(
          !rendered.contains("ghp_realSecretValue"),
          !rendered.contains("123456"),
          rendered.contains("gitea.example")
        )
      },
      test("redacts basic credentials from toString") {
        val rendered = GiteaConfig.withBasic(uri, "alice", "hunter2").toString

        assertTrue(!rendered.contains("hunter2"), rendered.contains("alice"))
      },
      test("redacts userinfo in a programmatic base URL from toString") {
        val withUserInfo = uri"https://alice:hunter2@gitea.example/root"
        val config = GiteaConfig.anonymous(withUserInfo)
        val rendered = config.toString

        assertTrue(
          !rendered.contains("hunter2"),
          rendered.contains("gitea.example/root"),
          config.baseUrl == withUserInfo
        )
      },
      test("redacts query values in a programmatic base URL from toString") {
        val withQueryToken = uri"https://gitea.example/root?access_token=ghp_queryToken"
        val config = GiteaConfig.anonymous(withQueryToken)
        val rendered = config.toString

        assertTrue(
          !rendered.contains("ghp_queryToken"),
          rendered.contains("gitea.example/root?access_token=***"),
          config.baseUrl == withQueryToken
        )
      },
      test("prints a plain base URL unchanged in toString") {
        assertTrue(GiteaConfig.anonymous(uri"https://gitea.example/root").toString.contains("https://gitea.example/root,"))
      },
      test("each builder sets only its own field") {
        val config = GiteaConfig.withToken(uri, "t")
        val otherUrl = uri"https://other.example"
        val observer: GiteaObserver = _ => ZIO.unit

        assertTrue(
          config.withBaseUrl(otherUrl) == config.copy(baseUrl = otherUrl),
          config.withAuth(Auth.Anonymous) == config.copy(auth = Auth.Anonymous),
          config.withTimeout(2.seconds) == config.copy(timeout = 2.seconds),
          config.withPageSize(17) == config.copy(pageSize = 17),
          config.withUserAgent(None) == config.copy(userAgent = None),
          config.withOtp(Some("999")) == config.copy(otp = Some("999")),
          config.withMaxRetries(9) == config.copy(maxRetries = 9),
          config.withObserver(observer) == config.copy(observer = observer)
        )
      },
      test("derives request headers once per config") {
        val config = GiteaConfig.withBasic(uri, "alice", "hunter2")

        assertTrue(
          config.jsonHeaders eq config.jsonHeaders,
          config.headersAccepting(Accept.Json) eq config.jsonHeaders,
          config.headersAccepting(Accept.OctetStream) eq config.octetStreamHeaders,
          config.headersAccepting(Accept.TextPlain) eq config.textPlainHeaders,
          config.headersAccepting(Accept.Html) eq config.htmlHeaders
        )
      },
      test("withOAuth2 builds a default config with OAuth2 auth") {
        val config = GiteaConfig.withOAuth2(uri, "oauth-secret")
        assertTrue(
          config.auth == Auth.OAuth2("oauth-secret"),
          config.jsonHeaders.get("Authorization").contains("Bearer oauth-secret")
        )
      },
      test("redacts fragment in baseUrl toString") {
        val config = GiteaConfig.anonymous(Uri.unsafeParse("https://gitea.example/#access_token=topsecret"))
        assertTrue(!config.toString.contains("topsecret"), config.toString.contains("#***"))
      },
      test("rejects non-ASCII tokens and colon-containing basic usernames in env and HOCON") {
        val envToken = GiteaConfig.fromEnv(Map("GITEA_URL" -> "https://gitea.example", "GITEA_TOKEN" -> "tok-\u4e2d"))
        val envUser = GiteaConfig.fromEnv(
          Map("GITEA_URL" -> "https://gitea.example", "GITEA_USERNAME" -> "a:b", "GITEA_PASSWORD" -> "pw")
        )
        val hoconToken = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", token = "tok-\u4e2d" }"""
        )
        val hoconUser = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", username = "a:b", password = "pw" }"""
        )
        assertTrue(
          envToken == Left(GiteaConfigError.InvalidEnv(GiteaConfig.Env.token, asciiReason)),
          envUser == Left(GiteaConfigError.InvalidEnv(GiteaConfig.Env.username, "must not contain ':'")),
          hoconToken == Left(GiteaConfigError.InvalidConfig("gitea4s.token", asciiReason)),
          hoconUser == Left(GiteaConfigError.InvalidConfig("gitea4s.username", "must not contain ':'")),
          doesNotLeak(envToken, "tok-\u4e2d"),
          doesNotLeak(envUser, "a:b"),
          doesNotLeak(hoconToken, "tok-\u4e2d"),
          doesNotLeak(hoconUser, "a:b")
        )
      },
      test("rejects 0xA0..0xFF characters in token, otp, and userAgent across env and HOCON without echoing them") {
        val chars = List('\u00a0', '\u00e9', '\u00ff')
        val envCases = chars.flatMap { ch =>
          val secret = s"val-$ch-secret"
          List(
            (GiteaConfig.Env.token, secret, GiteaConfig.fromEnv(baseEnv + (GiteaConfig.Env.token -> secret))),
            (GiteaConfig.Env.otp, secret, GiteaConfig.fromEnv(baseEnv + (GiteaConfig.Env.otp -> secret))),
            (GiteaConfig.Env.userAgent, secret, GiteaConfig.fromEnv(baseEnv + (GiteaConfig.Env.userAgent -> secret)))
          )
        }
        val hoconCases = chars.flatMap { ch =>
          val secret = s"val-$ch-secret"
          List(
            (
              "gitea4s.token",
              secret,
              GiteaConfig.fromTypesafeString(s"""gitea4s { url = "https://gitea.example", token = "$secret" }""")
            ),
            (
              "gitea4s.otp",
              secret,
              GiteaConfig.fromTypesafeString(s"""gitea4s { url = "https://gitea.example", otp = "$secret" }""")
            ),
            (
              "gitea4s.user-agent",
              secret,
              GiteaConfig.fromTypesafeString(s"""gitea4s { url = "https://gitea.example", user-agent = "$secret" }""")
            )
          )
        }

        assertTrue(
          envCases.forall { case (envKey, secret, result) =>
            result == Left(GiteaConfigError.InvalidEnv(envKey, asciiReason)) &&
            doesNotLeak(result, secret)
          },
          hoconCases.forall { case (path, secret, result) =>
            result == Left(GiteaConfigError.InvalidConfig(path, asciiReason)) &&
            doesNotLeak(result, secret)
          }
        )
      },
      test("accepts in-range Long values from ConfigFactory.parseMap and rejects unresolved Config consistently") {
        val mapConfig = ConfigFactory.parseMap(
          java.util.Map.of(
            "gitea4s",
            java.util.Map.of("url", "https://gitea.example", "page-size", java.lang.Long.valueOf(25L))
          )
        )
        val unresolvedTimeout = ConfigFactory.parseString(
          """gitea4s { url = "https://gitea.example", timeout = ${UNSET_VAR_FOR_TEST} }"""
        )
        val unresolvedPageSize = ConfigFactory.parseString(
          """gitea4s { url = "https://gitea.example", page-size = ${UNSET_VAR_FOR_TEST} }"""
        )
        val unresolvedMaxRetries = ConfigFactory.parseString(
          """gitea4s { url = "https://gitea.example", max-retries = ${UNSET_VAR_FOR_TEST} }"""
        )
        assertTrue(
          GiteaConfig.fromTypesafeConfig(mapConfig).map(_.pageSize) == Right(25),
          GiteaConfig.fromTypesafeConfig(unresolvedTimeout) ==
            Left(GiteaConfigError.InvalidConfig("gitea4s.timeout", "must be resolved before reading")),
          GiteaConfig.fromTypesafeConfig(unresolvedPageSize) ==
            Left(GiteaConfigError.InvalidConfig("gitea4s.page-size", "must be resolved before reading")),
          GiteaConfig.fromTypesafeConfig(unresolvedMaxRetries) ==
            Left(GiteaConfigError.InvalidConfig("gitea4s.max-retries", "must be resolved before reading"))
        )
      },
      test("rejects overflowing HOCON durations and fractional ints while treating blank strings as absent") {
        val hugeDuration = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", timeout = "1000000 days" }"""
        )
        val fractionalPageSize = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", page-size = 1.5 }"""
        )
        val blankOptionalSettings = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", timeout = "", page-size = "  ", max-retries = "" }"""
        )
        assertTrue(
          hugeDuration == Left(GiteaConfigError.InvalidConfig("gitea4s.timeout", timeoutReason)),
          fractionalPageSize == Left(GiteaConfigError.InvalidConfig("gitea4s.page-size", "must be an integer")),
          blankOptionalSettings.map(c => (c.timeout, c.pageSize, c.maxRetries)) ==
            Right((GiteaConfig.defaultTimeout, GiteaConfig.defaultPageSize, GiteaConfig.defaultMaxRetries))
        )
      },
      test("sends the Accept value asked for, alongside the credentials") {
        // Every `Accept` case maps to its own header value, so a text/plain
        // request never receives the octet-stream header set. `Accept` is a
        // closed type: an unlisted content type does not compile.
        val config = GiteaConfig.withToken(uri, "t")

        assertTrue(
          Accept.values.forall(accept =>
            config.headersAccepting(accept).get("Accept").contains(accept.headerValue)
          ),
          config.headersAccepting(Accept.TextPlain).get("Authorization").contains("token t")
        )
      },
      test("rejects invalid Typesafe retry counts") {
        val result =
          GiteaConfig.fromTypesafeString(
            """
              |gitea4s {
              |  url = "https://gitea.example/root"
              |  max-retries = -1
              |}
              |""".stripMargin
          )

        assertTrue(result == Left(GiteaConfigError.InvalidConfig("gitea4s.max-retries", "must be zero or a positive integer")))
      },
      test("reports a missing HOCON section") {
        val result = GiteaConfig.fromTypesafeString("other.url = \"https://gitea.example\"")

        assertTrue(result == Left(GiteaConfigError.MissingRequiredConfig("gitea4s")))
      },
      test("reports a HOCON section without url") {
        val result = GiteaConfig.fromTypesafeString("gitea4s.token = \"t\"")

        assertTrue(result == Left(GiteaConfigError.MissingRequiredConfig("gitea4s.url")))
      },
      test("names a setting under a custom HOCON path in errors") {
        val result = GiteaConfig.fromTypesafeString(
          """app.gitea { url = "https://gitea.example", page-size = 0 }""",
          "app.gitea"
        )

        assertTrue(result == Left(GiteaConfigError.InvalidConfig("app.gitea.page-size", "must be a positive integer")))
      },
      test("rejects a HOCON integer setting of the wrong type") {
        val result = GiteaConfig.fromTypesafeString(
          """gitea4s { url = "https://gitea.example", page-size = "many" }"""
        )

        assertTrue(result == Left(GiteaConfigError.InvalidConfig("gitea4s.page-size", "must be an integer")))
      },
      test("rejects an unparsable environment duration") {
        val result = GiteaConfig.fromEnv(baseEnv + (GiteaConfig.Env.timeout -> "abc"))

        assertTrue(result == Left(GiteaConfigError.InvalidEnv(GiteaConfig.Env.timeout, timeoutReason)))
      },
      test("reads a parsed Config the same as the equivalent HOCON string") {
        val hocon = """gitea4s { url = "https://gitea.example", token = "t", page-size = 7 }"""
        val parsed = GiteaConfig.fromTypesafeConfig(ConfigFactory.parseString(hocon))

        assertTrue(parsed.isRight, parsed == GiteaConfig.fromTypesafeString(hocon))
      },
      test("loads and fails through layerFromTypesafeConfig") {
        val defaultPathConfig = ConfigFactory.parseString(
          """gitea4s {
            |  url = "https://gitea.example/root"
            |  token = "token-secret"
            |}""".stripMargin
        )
        val customPathConfig = ConfigFactory.parseString(
          """app.gitea {
            |  url = "https://gitea.example/root"
            |  token = "token-secret"
            |}""".stripMargin
        )
        val missingSection = ConfigFactory.parseString("""other.url = "https://gitea.example/root"""")

        for
          defaultLoaded <- ZIO.service[GiteaConfig].provideLayer(GiteaConfig.layerFromTypesafeConfig(defaultPathConfig))
          customLoaded <- ZIO
            .service[GiteaConfig]
            .provideLayer(GiteaConfig.layerFromTypesafeConfig(customPathConfig, "app.gitea"))
          failed <- ZIO.service[GiteaConfig].provideLayer(GiteaConfig.layerFromTypesafeConfig(missingSection)).either
        yield assertTrue(
          defaultLoaded.baseUrl == uri"https://gitea.example/root",
          defaultLoaded.auth == Auth.Token("token-secret"),
          customLoaded.baseUrl == uri"https://gitea.example/root",
          customLoaded.auth == Auth.Token("token-secret"),
          failed == Left(GiteaConfigError.MissingRequiredConfig(GiteaConfig.Typesafe.root))
        )
      },
      test("typesafeLayer fails with MissingRequiredConfig when default config lacks gitea4s") {
        ZIO.service[GiteaConfig].provideLayer(GiteaConfig.typesafeLayer).either.map { result =>
          assertTrue(result == Left(GiteaConfigError.MissingRequiredConfig(GiteaConfig.Typesafe.root)))
        }
      },
      test("does not leak literal secret pieces from unresolved ConfigConcatenation or ConfigDelayedMerge") {
        val concatToken = ConfigFactory.parseString(
          """gitea4s { url = "https://gitea.example", token = "ghp_secret"${UNSET} }"""
        )
        val delayedToken = ConfigFactory.parseString(
          """gitea4s {
            |  url = "https://gitea.example"
            |  token = "ghp_delayed_token_secret"
            |  token = ${UNSET_DELAYED_TOKEN}
            |}""".stripMargin
        )
        val delayedPassword = ConfigFactory.parseString(
          """gitea4s {
            |  url = "https://gitea.example"
            |  username = "octo"
            |  password = "pw_delayed_secret"
            |  password = ${UNSET_DELAYED_PASSWORD}
            |}""".stripMargin
        )
        val delayedSection = ConfigFactory.parseString(
          """gitea4s {
            |  url = "https://gitea.example"
            |  token = "ghp_delayed_section_secret"
            |}
            |gitea4s = ${UNSET_DELAYED_SECTION}""".stripMargin
        )

        val cases = List(
          ("gitea4s.token", "ghp_secret", GiteaConfig.fromTypesafeConfig(concatToken)),
          ("gitea4s.token", "ghp_delayed_token_secret", GiteaConfig.fromTypesafeConfig(delayedToken)),
          ("gitea4s.password", "pw_delayed_secret", GiteaConfig.fromTypesafeConfig(delayedPassword)),
          ("gitea4s", "ghp_delayed_section_secret", GiteaConfig.fromTypesafeConfig(delayedSection))
        )

        assertTrue(cases.forall { case (expectedPath, secret, result) =>
          result == Left(GiteaConfigError.InvalidConfig(expectedPath, "must be resolved before reading")) &&
          result.isLeft &&
          !result.left.toOption.exists(err => err.message.contains(secret) || err.toString.contains(secret))
        })
      },
      test("does not leak secret literals in HOCON WrongType concatenation errors") {
        val secret = "ghp_SUPERSECRET"
        val stringPlusObject = GiteaConfig.fromTypesafeString(
          s"""gitea4s { url = "https://gitea.example", token = "$secret" { a = 1 } }"""
        )
        val listPlusString = GiteaConfig.fromTypesafeString(
          s"""gitea4s { url = "https://gitea.example", token = ["$secret"] "x" }"""
        )
        val results = List(stringPlusObject, listPlusString)

        assertTrue(results.forall {
          case Left(err: GiteaConfigError.ConfigUnavailable) =>
            err.message.contains("has the wrong type") &&
            !err.message.contains(secret) &&
            !err.toString.contains(secret)
          case _ => false
        })
      },
      test("does not leak secret literals when optionalString hits WrongType on object or array values") {
        val cases = List(
          ("gitea4s.token", "ghp_OBJ_SECRET", """token = { value = "ghp_OBJ_SECRET" }"""),
          ("gitea4s.token", "ghp_ARR_SECRET", """token = ["ghp_ARR_SECRET"]"""),
          ("gitea4s.password", "pw_OBJ_SECRET", """username = "octo", password = { value = "pw_OBJ_SECRET" }"""),
          ("gitea4s.password", "pw_ARR_SECRET", """username = "octo", password = ["pw_ARR_SECRET"]"""),
          ("gitea4s.otp", "otp_OBJ_SECRET", """otp = { value = "otp_OBJ_SECRET" }"""),
          ("gitea4s.otp", "otp_ARR_SECRET", """otp = ["otp_ARR_SECRET"]""")
        )

        assertTrue(cases.forall { case (expectedPath, secret, fieldHocon) =>
          val result = GiteaConfig.fromTypesafeString(
            s"""gitea4s { url = "https://gitea.example", $fieldHocon }"""
          )
          result match
            case Left(err @ GiteaConfigError.InvalidConfig(path, reason)) =>
              path == expectedPath &&
              reason.contains("has the wrong type") &&
              !err.message.contains(secret) &&
              !err.toString.contains(secret)
            case _ => false
        })
      },
      test("safeMessage falls back to the exception class name when the message is blank") {
        assertTrue(
          GiteaConfigParsing.safeMessage(new RuntimeException()) == "java.lang.RuntimeException",
          GiteaConfigParsing.safeMessage(new RuntimeException("")) == "java.lang.RuntimeException",
          GiteaConfigParsing.safeMessage(new RuntimeException("   \t\n ")) == "java.lang.RuntimeException",
          GiteaConfigParsing.safeMessage(new RuntimeException("actual reason")) == "actual reason"
        )
      }
    ) @@ TestAspect.sequential

  private lazy val uri: Uri = uri"https://gitea.example/root"

  private val controlCharacterReason = "must not contain control characters"
  private val asciiReason = "must contain only printable US-ASCII characters"

  private val timeoutReason = "must be a finite duration between 1ms and 24 days such as 30s"

  private def baseUrlFromEnv(raw: String): Either[GiteaConfigError, Uri] =
    GiteaConfig.fromEnv(Map(GiteaConfig.Env.url -> raw)).map(_.baseUrl)

  private def baseUrlFromHocon(raw: String): Either[GiteaConfigError, Uri] =
    GiteaConfig.fromTypesafeString(s"""gitea4s.url = "$raw"""").map(_.baseUrl)

  private def doesNotLeak(result: Either[GiteaConfigError, GiteaConfig], secret: String): Boolean =
    result match
      case Left(error) => !error.message.contains(secret) && !error.toString.contains(secret)
      case Right(_) => false

  /** The rendered failure, so a test can assert that no secret value leaks into it. */
  private def failureText(result: Either[GiteaConfigError, GiteaConfig]): String =
    result.left.toOption.fold("")(_.message)
