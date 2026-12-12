package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.ClientSpecFixtures.{hasJsonFields, taskStub}
import io.worxbend.gitea4s.{GiteaClient, GiteaConfig}
import io.worxbend.gitea4s.model.Auth
import sttp.client4.*
import sttp.client4.testing.{BackendStub, ResponseStub, StubBody, SyncBackendStub}
import sttp.model.{Method, StatusCode}
import zio.{Semaphore, UIO, Unsafe, ZIO}
import zio.json.*
import zio.json.ast.Json

import java.util.Locale

/** Shared fixtures for the hand-written request-builder specs. */
private[gitea4s] object HttpSpecFixtures:
  /** The base URI carries a sub-path so that a builder dropping it fails the URI assertions. */
  val config: GiteaConfig = GiteaConfig.default(uri"https://gitea.example/root", Auth.Token("secret"))

  /** A synchronous backend that answers every request with `body` and `code`. */
  def respond(body: String, code: StatusCode = StatusCode.Ok): SyncBackendStub =
    BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(body, code))

  /** A predicate a facade stub routes requests on. */
  type RequestRoute = GenericRequest[?, ?] => Boolean

  /** A facade client answering each request with the response of its first matching route.
    *
    * Anything unmatched gets a 500, never a 404, so a misrouted call cannot pass as "not found".
    */
  def facadeClient(routes: (RequestRoute, Response[StubBody])*): GiteaClient =
    val routed = routes.foldLeft(taskStub) { case (stub, (route, response)) =>
      stub.whenRequestMatches(route).thenRespond(response)
    }
    GiteaClient.fromBackend(config.withMaxRetries(0), routed.whenAnyRequest.thenRespondServerError())

  /** Whether `request` uses `method` on a URI path ending with `path`. */
  def isCall(method: Method, path: List[String])(request: GenericRequest[?, ?]): Boolean =
    request.method == method && request.uri.path.endsWith(path)

  /** Like `isCall`, and the JSON body also holds every field of `expectedFields`. */
  def isJsonCall(method: Method, path: List[String], expectedFields: String)(request: GenericRequest[?, ?]): Boolean =
    isCall(method, path)(request) && hasJsonFields(request, expectedFields)

  /** The serialized body of `request`, or its debug form when it is not a string body. */
  def stringBody(request: Request[?]): String =
    request.body match
      case StringBody(value, _, _) => value
      case other => other.toString

  /** The body of `request` parsed as JSON, so assertions ignore whitespace and compare structure. */
  def jsonBody(request: Request[?]): Either[String, Json] =
    stringBody(request).fromJson[Json]

  /** Serialises callers that swap the JVM-wide default locale within the same JVM. */
  private val defaultLocaleLock: Semaphore = Unsafe.unsafe(unsafe ?=> Semaphore.unsafe.make(1))

  /** Runs `effect` with `locale` as the JVM default and restores the original afterwards.
    *
    * Because `Locale.setDefault` mutates JVM-global state, specs using this helper must also be
    * isolated into separate `testForkGrouping` JVMs in `build.mill` so concurrent sibling suites
    * never observe the temporary locale.
    */
  def withDefaultLocale[A](locale: Locale)(effect: UIO[A]): UIO[A] =
    defaultLocaleLock.withPermit(
      ZIO.acquireReleaseWith(ZIO.succeed(swapDefaultLocale(locale)))(original =>
        ZIO.succeed(Locale.setDefault(original))
      )(_ => effect)
    )

  private def swapDefaultLocale(locale: Locale): Locale =
    val original = Locale.getDefault
    Locale.setDefault(locale)
    original
