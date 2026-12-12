package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.ClientSpecFixtures.taskStub
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.internal.GiteaRequestExecutor
import sttp.client4.*
import sttp.client4.testing.ResponseStub
import sttp.model.StatusCode
import zio.Chunk
import zio.test.*

import java.nio.charset.StandardCharsets

object GiteaResponseMapperSpec extends ZIOSpecDefault:
  def spec =
    suite("Gitea response mapper")(
      suite("binary bodies")(
        test("decodes successful byte bodies as chunks without string conversion") {
          val bytes = Array[Byte](0, 1, 2, -1, 65, 10)
          val response = rawBytes(bytes, StatusCode.Ok)

          assertTrue(
            GiteaResponseMapper.decodeBytes(response) == Right(Chunk.fromArray(bytes))
          )
        },
        test("maps non-2xx byte bodies through the normal GiteaError taxonomy") {
          val body = """{"message":"file missing"}"""
          val response = rawBytes(body.getBytes(StandardCharsets.UTF_8), StatusCode.NotFound)

          assertTrue(
            GiteaResponseMapper.decodeBytes(response) ==
              Left(GiteaError.NotFound("file missing", body))
          )
        },
        test("maps 429 byte responses carrying Retry-After or x-ratelimit-reset headers to RateLimited") {
          val retryDate = "Tue, 01 Jan 2030 00:02:00 GMT"
          val expectedDate = java.time.Instant.parse("2030-01-01T00:02:00Z")
          val reset = java.time.Instant.parse("2030-01-01T00:05:00Z")
          val bodyText = """{"message":"slow down"}"""
          val body = bodyText.getBytes(StandardCharsets.UTF_8)

          val dateResult = GiteaResponseMapper.decodeBytes(
            rawBytesWithHeaders(body, StatusCode.TooManyRequests, "retry-after" -> retryDate)
          )
          val resetResult = GiteaResponseMapper.decodeBytes(
            rawBytesWithHeaders(body, StatusCode.TooManyRequests, "x-ratelimit-reset" -> reset.getEpochSecond.toString)
          )

          val before = java.time.Instant.now()
          val delayResult = GiteaResponseMapper.decodeBytes(
            rawBytesWithHeaders(body, StatusCode.TooManyRequests, "retry-after" -> "60")
          )
          val after = java.time.Instant.now()
          val delayRetryAt = delayResult match
            case Left(GiteaError.RateLimited(at, `bodyText`)) => at
            case _                                            => None

          assertTrue(
            dateResult == Left(GiteaError.RateLimited(Some(expectedDate), bodyText)),
            resetResult == Left(GiteaError.RateLimited(Some(reset), bodyText)),
            delayRetryAt.exists(at => !at.isBefore(before.plusSeconds(60)) && !at.isAfter(after.plusSeconds(60)))
          )
        },
        test("sends byte response requests through the shared request executor") {
          val bytes = Array[Byte](0, 1, 2, -1, 65, 10)
          val backend =
            taskStub
              .whenAnyRequest
              .thenRespond(ResponseStub.adjust(bytes))
          val request =
            GiteaRequest.withBody[Chunk[Byte], Array[Byte]](
              endpoint = GiteaEndpoints.userGetCurrent,
              request = basicRequest
                .get(uri"https://gitea.example/api/v1/raw")
                .response(asByteArrayAlways),
              decode = GiteaResponseMapper.decodeBytes,
              retryable = true
            )

          new GiteaRequestExecutor(backend, maxRetries = 0).send(request).map { result =>
            assertTrue(result == Chunk.fromArray(bytes))
          }
        }
      ),
      suite("statusCode")(
        test("reports the HTTP status of every status-mapped error") {
          val statuses = messageBearingStatuses.map(_._1) ++ List(429, 418, 500, 503)

          val actual = statuses.map { status =>
            status -> GiteaResponseMapper.toError(raw("{}", StatusCode(status)), fixedNow).statusCode
          }

          assertTrue(actual == statuses.map(status => status -> Some(status)))
        }
      ),
      suite("status-set decoders")(
        test("decodeUnit accepts any 2xx status and maps non-2xx through toError") {
          val twoXx = List(StatusCode.Ok, StatusCode.Created, StatusCode.Accepted, StatusCode.NoContent)
          val nonTwoXx = List(StatusCode.MultipleChoices, StatusCode.NotFound, StatusCode.InternalServerError)

          assertTrue(
            twoXx.forall(status => GiteaResponseMapper.decodeUnit(raw("ignored", status)) == Right(())),
            nonTwoXx.forall { status =>
              val response = raw("""{"message":"boom"}""", status)
              GiteaResponseMapper.decodeUnit(response) == Left(GiteaResponseMapper.toError(response))
            }
          )
        },
        test("decodeString preserves the raw body on any 2xx status and maps non-2xx through toError") {
          val ok = raw("raw diff\n+line\n", StatusCode.Ok)
          val created = raw("", StatusCode.Created)
          val notFound = raw("""{"message":"missing"}""", StatusCode.NotFound)
          val serverError = raw("gateway error", StatusCode.BadGateway)

          assertTrue(
            GiteaResponseMapper.decodeString(ok) == Right("raw diff\n+line\n"),
            GiteaResponseMapper.decodeString(created) == Right(""),
            GiteaResponseMapper.decodeString(notFound) == Left(GiteaResponseMapper.toError(notFound)),
            GiteaResponseMapper.decodeString(serverError) == Left(GiteaResponseMapper.toError(serverError))
          )
        },
        test("decodeJsonAt decodes only the exact single status when it is 2xx") {
          assertTrue(
            GiteaResponseMapper.decodeJsonAt[Int](raw("7", StatusCode.Created), StatusCode.Created) == Right(7),
            GiteaResponseMapper.decodeJsonAt[Int](raw("7", StatusCode.Ok), StatusCode.Created) ==
              Left(GiteaResponseMapper.toError(raw("7", StatusCode.Ok))),
            GiteaResponseMapper.decodeJsonAt[Int](raw("7", StatusCode.NotFound), StatusCode.NotFound) ==
              Left(GiteaResponseMapper.toError(raw("7", StatusCode.NotFound)))
          )
        },
        test("decodeNoContent accepts only 204") {
          assertTrue(
            GiteaResponseMapper.decodeNoContent(raw("", StatusCode.NoContent)) == Right(()),
            GiteaResponseMapper.decodeNoContent(raw("", StatusCode.Ok)) ==
              Left(GiteaResponseMapper.toError(raw("", StatusCode.Ok))),
            GiteaResponseMapper.decodeNoContent(raw("", StatusCode.Accepted)) ==
              Left(GiteaResponseMapper.toError(raw("", StatusCode.Accepted))),
            GiteaResponseMapper.decodeNoContent(raw("", StatusCode.NotFound)) ==
              Left(GiteaResponseMapper.toError(raw("", StatusCode.NotFound)))
          )
        },
        test("decodeAcceptedOrNoContent accepts only 202 and 204") {
          assertTrue(
            GiteaResponseMapper.decodeAcceptedOrNoContent(raw("", StatusCode.Accepted)) == Right(()),
            GiteaResponseMapper.decodeAcceptedOrNoContent(raw("", StatusCode.NoContent)) == Right(()),
            GiteaResponseMapper.decodeAcceptedOrNoContent(raw("", StatusCode.Ok)) ==
              Left(GiteaResponseMapper.toError(raw("", StatusCode.Ok))),
            GiteaResponseMapper.decodeAcceptedOrNoContent(raw("", StatusCode.NotFound)) ==
              Left(GiteaResponseMapper.toError(raw("", StatusCode.NotFound)))
          )
        },
        test("decodeUnitAt decodes only the exact single 2xx status") {
          assertTrue(
            GiteaResponseMapper.decodeUnitAt(raw("", StatusCode.Created), StatusCode.Created) == Right(()),
            GiteaResponseMapper.decodeUnitAt(raw("", StatusCode.Ok), StatusCode.Created) ==
              Left(GiteaResponseMapper.toError(raw("", StatusCode.Ok))),
            GiteaResponseMapper.decodeUnitAt(raw("7", StatusCode.NotFound), StatusCode.NotFound) ==
              Left(GiteaResponseMapper.toError(raw("7", StatusCode.NotFound)))
          )
        },
        test("decodeStringAt decodes only the exact single 2xx status") {
          assertTrue(
            GiteaResponseMapper.decodeStringAt(raw("ok", StatusCode.Ok), StatusCode.Ok) == Right("ok"),
            GiteaResponseMapper.decodeStringAt(raw("ok", StatusCode.Created), StatusCode.Ok) ==
              Left(GiteaResponseMapper.toError(raw("ok", StatusCode.Created)))
          )
        },
        test("decodeJsonAt decodes only the accepted statuses") {
          val accepted = Set(StatusCode.Ok, StatusCode.Created)

          assertTrue(
            GiteaResponseMapper.decodeJsonAt[Int](raw("7", StatusCode.Created), accepted) == Right(7),
            GiteaResponseMapper.decodeJsonAt[Int](raw("7", StatusCode.Accepted), accepted) ==
              Left(GiteaResponseMapper.toError(raw("7", StatusCode.Accepted))),
            GiteaResponseMapper.decodeJsonAt[Int](raw("7", StatusCode.NotFound), accepted) ==
              Left(GiteaResponseMapper.toError(raw("7", StatusCode.NotFound)))
          )
        },
        test("decodeJsonAt rejects a non-2xx status even when it is in the accepted set") {
          assertTrue(
            GiteaResponseMapper.decodeJsonAt[Int](raw("7", StatusCode.NotFound), Set(StatusCode.NotFound)) ==
              Left(GiteaResponseMapper.toError(raw("7", StatusCode.NotFound)))
          )
        },
        test("decodeUnitAt and decodeStringAt reject a non-2xx status even when it is accepted") {
          val notFound = raw("7", StatusCode.NotFound)
          val expected = GiteaResponseMapper.toError(notFound)

          assertTrue(
            GiteaResponseMapper.decodeUnitAt(notFound, Set(StatusCode.NotFound)) == Left(expected),
            GiteaResponseMapper.decodeUnitAt(notFound, StatusCode.NotFound) == Left(expected),
            GiteaResponseMapper.decodeStringAt(notFound, StatusCode.NotFound) == Left(expected)
          )
        },
        test("decodeOptionalJsonAt reads absent statuses as None and present ones as the body") {
          def decode(status: StatusCode) =
            GiteaResponseMapper.decodeOptionalJsonAt[Int](raw("7", status), Set(StatusCode.Ok), Set(StatusCode.NoContent))

          assertTrue(
            decode(StatusCode.Ok) == Right(Some(7)),
            decode(StatusCode.NoContent) == Right(None),
            decode(StatusCode.Created) == Left(GiteaResponseMapper.toError(raw("7", StatusCode.Created)))
          )
        }
      ),
      suite("pagination signals")(
        test("reads a next relation from a Link header split across two fields") {
          val response = withHeaders(
            "[1]", StatusCode.Ok,
            "Link" -> """<https://gitea.example/x?page=1>; rel=prev""",
            "link" -> """<https://gitea.example/x?page=3>; rel=next"""
          )

          assertTrue(GiteaResponseMapper.decodePage[Int](response, 1, 50).map(_.hasNext) == Right(true))
        },
        test("keeps paging when the server returned fewer items than were requested") {
          // Gitea clamps `limit` to MAX_RESPONSE_ITEMS (50 by default), so hasNext must follow the returned count.
          val page = decodeIntPage("[" + (1 to 50).mkString(",") + "]", Some(200), page = 2, pageSize = 100)

          assertTrue(page.map(_.hasNext) == Right(true))
        },
        test("stops at the end of a collection when the counts line up") {
          val page = decodeIntPage("[" + (1 to 50).mkString(",") + "]", Some(100), page = 2, pageSize = 50)

          assertTrue(page.map(_.hasNext) == Right(false))
        },
        test("stops when a page below 1 already holds the whole collection") {
          val page = decodeIntPage("[1,2,3]", Some(3), page = 0, pageSize = 50)

          assertTrue(page.map(p => (p.page, p.hasNext)) == Right((0, false)))
        },
        test("stops on an empty page") {
          val page = decodeIntPage("[]", Some(200), page = 3, pageSize = 50)

          assertTrue(page.map(_.hasNext) == Right(false))
        },
        test("stops when the response carries no pagination metadata at all") {
          // Neither a Link header nor a total count is evidence of a further
          // page. Continuing on no evidence would add a request to every such
          // stream and would never terminate against a server that keeps
          // answering with a full page.
          val page = decodeIntPage("[1,2,3]", None, page = 1, pageSize = 3)

          assertTrue(page.map(_.hasNext) == Right(false))
        },
        test("trusts an explicit next link even when the counts suggest otherwise") {
          val response =
            ResponseStub(
              "[1,2]",
              StatusCode.Ok,
              Seq(sttp.model.Header("link", """<https://gitea.example/api/v1/x?page=2>; rel="next""""))
            )

          assertTrue(GiteaResponseMapper.decodePage[Int](response, 9, 50).map(_.hasNext) == Right(true))
        },
        test("reports the requested page size, not the received one") {
          // Page.pageSize documents the size that was asked for; only the
          // hasNext decision uses what actually arrived.
          val page = decodeIntPage("[1,2]", Some(200), page = 1, pageSize = 100)

          assertTrue(page.map(_.pageSize) == Right(100))
        }
      ),
      suite("retry timing signals")(
        test("keeps a 429 body on the rate-limit error") {
          val body = """{"message":"slow down"}"""
          val error = GiteaResponseMapper.toError(raw(body, StatusCode.TooManyRequests), fixedNow)

          assertTrue(error == GiteaError.RateLimited(None, body))
        },
        test("truncates an oversized 429 body") {
          val error = GiteaResponseMapper.toError(raw("x" * (100 * 1024), StatusCode.TooManyRequests), fixedNow)

          assertTrue(error == GiteaError.RateLimited(None, "x" * GiteaError.maxBodyChars))
        },
        test("honours Retry-After given as a delay in seconds") {
          val error =
            GiteaResponseMapper.toError(withHeaders("", StatusCode.TooManyRequests, "retry-after" -> "60"), fixedNow)

          assertTrue(error == GiteaError.RateLimited(Some(fixedNow.plusSeconds(60)), ""))
        },
        test("honours Retry-After given as an HTTP date") {
          val header = "Tue, 01 Jan 2030 00:02:00 GMT"
          val expected = java.time.Instant.parse("2030-01-01T00:02:00Z")
          val error =
            GiteaResponseMapper.toError(withHeaders("", StatusCode.TooManyRequests, "retry-after" -> header), fixedNow)

          assertTrue(error == GiteaError.RateLimited(Some(expected), ""))
        },
        test("honours Retry-After given in the obsolete rfc850 and asctime date forms") {
          val expected = java.time.Instant.parse("2030-01-01T00:02:00Z")
          val headers = Seq("Tuesday, 01-Jan-30 00:02:00 GMT", "Tue Jan  1 00:02:00 2030")
          val errors = headers.map { header =>
            GiteaResponseMapper.toError(withHeaders("", StatusCode.TooManyRequests, "retry-after" -> header), fixedNow)
          }

          assertTrue(headers.zip(errors) == headers.map(_ -> GiteaError.RateLimited(Some(expected), "")))
        },
        test("prefers Retry-After over x-ratelimit-reset") {
          val reset = fixedNow.plusSeconds(3600).getEpochSecond
          val error =
            GiteaResponseMapper.toError(
              withHeaders("", StatusCode.TooManyRequests, "retry-after" -> "30", "x-ratelimit-reset" -> reset.toString),
              fixedNow
            )

          assertTrue(error == GiteaError.RateLimited(Some(fixedNow.plusSeconds(30)), ""))
        },
        test("reports an implausibly distant reset instant rather than second-guessing it") {
          // GiteaRequestExecutorSpec covers the cap that stops this becoming
          // an unbounded sleep.
          val error =
            GiteaResponseMapper.toError(
              withHeaders("", StatusCode.TooManyRequests, "x-ratelimit-reset" -> "99999999999"),
              fixedNow
            )

          assertTrue(error == GiteaError.RateLimited(Some(java.time.Instant.ofEpochSecond(99999999999L)), ""))
        },
        test("anchors a delay to the wall clock through the public overload") {
          val before = java.time.Instant.now()
          val error = GiteaResponseMapper.toError(withHeaders("", StatusCode.TooManyRequests, "retry-after" -> "60"))
          val after = java.time.Instant.now()
          val retryAt = Some(error).collect { case GiteaError.RateLimited(at, _) => at }.flatten

          assertTrue(retryAt.exists(at => !at.isBefore(before.plusSeconds(60)) && !at.isAfter(after.plusSeconds(60))))
        },
        test("ignores signed Retry-After delays and uses the reset fallback") {
          val reset = java.time.Instant.parse("2030-01-01T00:00:00Z")
          val delays = Seq("-60", "+60")
          val errors = delays.map { delay =>
            GiteaResponseMapper.toError(
              withHeaders("", StatusCode.TooManyRequests, "retry-after" -> delay, "x-ratelimit-reset" -> reset.getEpochSecond.toString),
              fixedNow
            )
          }

          assertTrue(delays.zip(errors) == delays.map(_ -> GiteaError.RateLimited(Some(reset), "")))
        },
        test("uses the reset fallback when a Retry-After delay overflows a Long or the Instant range") {
          val reset = java.time.Instant.parse("2030-01-01T00:00:00Z")
          val delays = Seq("99999999999999999999", Long.MaxValue.toString)
          val errors = delays.map { delay =>
            GiteaResponseMapper.toError(
              withHeaders("", StatusCode.TooManyRequests, "retry-after" -> delay, "x-ratelimit-reset" -> reset.getEpochSecond.toString),
              fixedNow
            )
          }

          assertTrue(delays.zip(errors) == delays.map(_ -> GiteaError.RateLimited(Some(reset), "")))
        },
        test("uses the alternate reset header when the first is outside Instant's range") {
          val reset = java.time.Instant.parse("2030-01-01T00:00:00Z")
          val error = GiteaResponseMapper.toError(
            withHeaders(
              "", StatusCode.TooManyRequests,
              "x-ratelimit-reset" -> Long.MaxValue.toString,
              "x-rate-limit-reset" -> reset.getEpochSecond.toString
            ),
            fixedNow
          )

          assertTrue(error == GiteaError.RateLimited(Some(reset), ""))
        },
        test("accepts surrounding whitespace in reset headers") {
          val reset = java.time.Instant.parse("2030-01-01T00:00:00Z")
          val error = GiteaResponseMapper.toError(
            withHeaders("", StatusCode.TooManyRequests, "x-ratelimit-reset" -> s"  ${reset.getEpochSecond}\t"),
            fixedNow
          )

          assertTrue(error == GiteaError.RateLimited(Some(reset), ""))
        },
        test("ignores an unparseable reset header") {
          val error =
            GiteaResponseMapper.toError(withHeaders("", StatusCode.TooManyRequests, "x-ratelimit-reset" -> "soon"), fixedNow)

          assertTrue(error == GiteaError.RateLimited(None, ""))
        },
        test("decodeOptionalJsonAt rejects non-2xx statuses even when listed in absent") {
          val response = ResponseStub("""{"message":"gone"}""", StatusCode.NotFound)
          val decoded = GiteaResponseMapper.decodeOptionalJsonAt[String](
            response,
            present = Set(StatusCode.Ok),
            absent = Set(StatusCode.NotFound)
          )
          assertTrue(decoded == Left(GiteaError.NotFound("gone", """{"message":"gone"}""")))
        },
        test("negative x-total-count header is ignored in Page.totalCount") {
          val response = withHeaders("[]", StatusCode.Ok, "x-total-count" -> "-5")
          val page = GiteaResponseMapper.decodePage[String](response, page = 1, pageSize = 10)
          assertTrue(page.map(_.totalCount) == Right(None))
        },
        test("negative x-ratelimit-reset is ignored and falls back to x-rate-limit-reset") {
          val reset = java.time.Instant.parse("2030-01-01T00:00:00Z")
          val error = GiteaResponseMapper.toError(
            withHeaders(
              "",
              StatusCode.TooManyRequests,
              "x-ratelimit-reset" -> "-1",
              "x-rate-limit-reset" -> reset.getEpochSecond.toString
            ),
            fixedNow
          )
          assertTrue(error == GiteaError.RateLimited(Some(reset), ""))
        },
        test("parses asctime with two-digit day and rfc850 with 19xx year") {
          val asctime = GiteaResponseMapper.toError(
            withHeaders("", StatusCode.TooManyRequests, "retry-after" -> "Tue Jan 15 00:02:00 2030"),
            fixedNow
          )
          val rfc850 = GiteaResponseMapper.toError(
            withHeaders("", StatusCode.TooManyRequests, "retry-after" -> "Sunday, 06-Nov-94 08:49:37 GMT"),
            fixedNow
          )
          assertTrue(
            asctime == GiteaError.RateLimited(Some(java.time.Instant.parse("2030-01-15T00:02:00Z")), ""),
            rfc850 == GiteaError.RateLimited(Some(java.time.Instant.parse("1994-11-06T08:49:37Z")), "")
          )
        },
        test("bytesToError keeps prefix on binary bodies full of 0x80 continuation bytes") {
          val bytes = Array.fill[Byte](GiteaResponseMapper.errorBodyLimitBytes + 64)(0x80.toByte)
          val error = GiteaResponseMapper.bytesToError(ResponseStub(bytes, StatusCode.InternalServerError), fixedNow)
          val keptBody = error match
            case GiteaError.ServerError(500, rawBody) => Some(rawBody)
            case _                                    => None
          assertTrue(keptBody.exists(raw => raw.nonEmpty && raw.length <= GiteaError.maxBodyChars))
        }
      ),
      suite("list decoding")(
        test("decodes an absent user-search data field as an empty page") {
          val page = GiteaResponseMapper.decodeUserSearchPage(ResponseStub("""{"ok":true}""", StatusCode.Ok), 1, 50)

          assertTrue(page.map(_.data) == Right(Chunk.empty))
        },
        test("decodes an absent or null topics list as an empty final page") {
          val bodies = Seq("{}", """{"topics":null}""")
          val actual = bodies.map { body =>
            body -> GiteaResponseMapper.decodeTopicNamesPage(ResponseStub(body, StatusCode.Ok), 1, 50)
              .map(page => (page.data, page.hasNext))
          }

          assertTrue(actual == bodies.map(_ -> Right((Chunk.empty, false))))
        },
        test("decodes a list response into a Chunk") {
          assertTrue(GiteaResponseMapper.decodeChunk[Int](ResponseStub("[1,2,3]", StatusCode.Ok)) == Right(Chunk(1, 2, 3)))
        }
      ),
      suite("membership answers")(
        test("204 means yes and 404 means no") {
          assertTrue(
            GiteaResponseMapper.decodeNoContentOrNotFoundBoolean(raw("", StatusCode.NoContent)) == Right(true),
            GiteaResponseMapper.decodeNoContentOrNotFoundBoolean(raw("", StatusCode.NotFound)) == Right(false)
          )
        },
        test("an unexpected 200 is an error, not an affirmative answer") {
          // An identity-aware proxy whose session lapsed answers 200 with an
          // HTML login page. That must not read as "yes, they are a
          // collaborator" to a caller using this as a permission gate.
          val result = GiteaResponseMapper.decodeNoContentOrNotFoundBoolean(raw("<html>login</html>", StatusCode.Ok))

          assertTrue(result == Left(GiteaError.ServerError(200, "<html>login</html>")))
        }
      ),
      suite("status taxonomy")(
        test("maps each message-bearing status and body form to its GiteaError") {
          val cells =
            for
              (status, statusText, error) <- messageBearingStatuses
              (form, body, message) <- List(
                ("JSON", """{"message":"why"}""", "why"),
                ("empty", "", statusText),
                ("non-JSON", "plain text explanation", statusText)
              )
            yield (s"$status $form", raw(body, StatusCode(status)), error(message, body))
          val expected = cells.map((cell, _, error) => cell -> error)
          val actual = cells.map((cell, response, _) => cell -> GiteaResponseMapper.toError(response))

          assertTrue(actual == expected)
        },
        test("maps a status without a dedicated case to ServerError, keeping the body") {
          val body = """{"message":"why"}"""
          val expected = List(
            302 -> GiteaError.ServerError(302, body),
            307 -> GiteaError.ServerError(307, body),
            410 -> GiteaError.ServerError(410, body),
            503 -> GiteaError.ServerError(503, body)
          )
          val actual = expected.map((status, _) => status -> GiteaResponseMapper.toError(raw(body, StatusCode(status))))

          assertTrue(actual == expected)
        }
      ),
      suite("retained error bodies")(
        test("caps an error body at GiteaError.maxBodyChars") {
          val body = "x" * (GiteaError.maxBodyChars + 1)
          val error = GiteaResponseMapper.toError(raw(body, StatusCode.InternalServerError))

          assertTrue(error == GiteaError.ServerError(500, "x" * GiteaError.maxBodyChars))
        },
        test("falls back to the status code when no message and no status text exist") {
          val response = raw("<html>missing</html>", StatusCode.NotFound).copy(statusText = "")

          assertTrue(GiteaResponseMapper.toError(response) == GiteaError.NotFound("HTTP 404", "<html>missing</html>"))
        },
        test("skips a blank JSON message in favour of the status text") {
          val response = raw("""{"message":"  "}""", StatusCode.NotFound).copy(statusText = "Not Found")

          assertTrue(GiteaResponseMapper.toError(response) == GiteaError.NotFound("Not Found", """{"message":"  "}"""))
        },
        test("leaves a normal error body intact") {
          val body = """{"message":"nope"}"""

          assertTrue(GiteaResponseMapper.toError(raw(body, StatusCode.NotFound)) == GiteaError.NotFound("nope", body))
        },
        test("truncates an oversized binary error body without decoding all of it") {
          val body = Array.fill[Byte](100 * 1024)('x'.toByte)
          val result = GiteaResponseMapper.decodeBytes(rawBytes(body, StatusCode.InternalServerError))

          assertTrue(result == Left(GiteaError.ServerError(500, "x" * GiteaError.maxBodyChars)))
        },
        test("keeps a full character cap of a multibyte binary error body") {
          val body = ("\u20AC" * 9000).getBytes(StandardCharsets.UTF_8)
          val result = GiteaResponseMapper.decodeBytes(rawBytes(body, StatusCode.NotFound))

          val keptLength = result match
            case Left(GiteaError.NotFound(_, kept)) => Some(kept.length)
            case _                                  => None

          assertTrue(keptLength == Some(GiteaError.maxBodyChars))
        },
        test("truncates an oversized message carried inside the error body") {
          // The message parsed from an untrusted body obeys the same size cap
          // as the body itself.
          val message = "y" * (100 * 1024)
          val error = GiteaResponseMapper.toError(raw(s"""{"message":"$message"}""", StatusCode.UnprocessableEntity))

          assertTrue(error == GiteaError.UnprocessableEntity(
              "y" * GiteaError.maxBodyChars,
              s"""{"message":"$message"}""".take(GiteaError.maxBodyChars)
            ))
        },
        test("truncates an oversized message sent in the header fallback") {
          val error = GiteaResponseMapper.toError(
            withHeaders("not json", StatusCode.BadRequest, "message" -> "z" * (100 * 1024))
          )

          assertTrue(error == GiteaError.BadRequest("z" * GiteaError.maxBodyChars, "not json"))
        },
        test("does not split a surrogate pair at the character limit") {
          val kept = "x" * (GiteaError.maxBodyChars - 1)
          val error = GiteaResponseMapper.toError(raw(kept + "\uD83D\uDE00tail", StatusCode.InternalServerError))

          assertTrue(error == GiteaError.ServerError(500, kept))
        },
        test("does not split a UTF-8 sequence at the byte limit") {
          // 20000 three-byte chars outrun the byte budget, which is not a multiple of three, so the cut lands
          // inside a sequence; no replacement character may reach the kept text.
          val body = ("\u20AC" * 20000).getBytes(StandardCharsets.UTF_8)
          val result = GiteaResponseMapper.decodeBytes(rawBytes(body, StatusCode.InternalServerError))

          assertTrue(result == Left(GiteaError.ServerError(500, "\u20AC" * GiteaError.maxBodyChars)))
        },
        test("truncates the body kept on a decode failure") {
          val body = "[" + ("\"not-an-int\"," * 5000).dropRight(1) + "]"
          val result = GiteaResponseMapper.decodeChunk[Int](ResponseStub(body, StatusCode.Ok))

          val keptBody = result match
            case Left(GiteaError.DecodeError(_, kept)) => Some(kept)
            case _                                     => None

          assertTrue(keptBody == Some(body.take(GiteaError.maxBodyChars)))
        }
      )
    )

  /** Every status `toError` gives a message, with the status text the stub supplies and the error it builds. */
  private val messageBearingStatuses: List[(Int, String, (String, String) => GiteaError)] = List(
    (400, "Bad Request", GiteaError.BadRequest.apply),
    (401, "Unauthorized", GiteaError.Unauthorized.apply),
    (403, "Forbidden", GiteaError.Forbidden.apply),
    (404, "Not Found", GiteaError.NotFound.apply),
    (405, "Method Not Allowed", GiteaError.MethodNotAllowed.apply),
    (409, "Conflict", GiteaError.Conflict.apply),
    (412, "Precondition Failed", GiteaError.PreconditionFailed.apply),
    (422, "Unprocessable Entity", GiteaError.UnprocessableEntity.apply),
    (423, "Locked", GiteaError.Locked.apply)
  )

  private val fixedNow: java.time.Instant = java.time.Instant.parse("2030-01-01T00:00:00Z")

  private def withHeaders(body: String, statusCode: StatusCode, headers: (String, String)*): Response[String] =
    ResponseStub(body, statusCode, headers.map(sttp.model.Header(_, _)))

  private def decodeIntPage(
      body: String,
      totalCount: Option[Long],
      page: Int,
      pageSize: Int
  ): Either[GiteaError, io.worxbend.gitea4s.model.Page[Int]] =
    val headers = totalCount.map(count => sttp.model.Header("x-total-count", count.toString)).toSeq
    GiteaResponseMapper.decodePage[Int](ResponseStub(body, StatusCode.Ok, headers), page, pageSize)

  private def raw(body: String, statusCode: StatusCode): Response[String] =
    ResponseStub(body, statusCode)

  private def rawBytes(body: Array[Byte], statusCode: StatusCode): Response[Array[Byte]] =
    ResponseStub(body, statusCode)

  private def rawBytesWithHeaders(
      body: Array[Byte],
      statusCode: StatusCode,
      headers: (String, String)*
  ): Response[Array[Byte]] =
    ResponseStub(body, statusCode, headers.map(sttp.model.Header(_, _)))
