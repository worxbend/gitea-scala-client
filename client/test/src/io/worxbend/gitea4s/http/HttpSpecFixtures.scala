package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.model.Auth
import sttp.client4.*
import sttp.client4.testing.{BackendStub, ResponseStub, SyncBackendStub}
import sttp.model.StatusCode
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

  /** The serialized body of `request`, or its debug form when it is not a string body. */
  def stringBody(request: Request[?]): String =
    request.body match
      case StringBody(value, _, _) => value
      case other => other.toString

  /** The body of `request` parsed as JSON, so assertions ignore whitespace and compare structure. */
  def jsonBody(request: Request[?]): Either[String, Json] =
    stringBody(request).fromJson[Json]

  /** Serialises every spec that swaps the JVM-wide default locale. */
  private val defaultLocaleLock: Semaphore = Unsafe.unsafe(unsafe ?=> Semaphore.unsafe.make(1))

  /** Runs `effect` with `locale` as the JVM default and restores the original afterwards.
    *
    * The default locale is global state, so concurrent callers take turns.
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
