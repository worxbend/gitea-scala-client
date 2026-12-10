package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.model.Auth
import sttp.client4.*
import sttp.client4.testing.{BackendStub, ResponseStub, SyncBackendStub}
import sttp.model.StatusCode

/** Shared fixtures for the hand-written request-builder specs. */
private[http] object HttpSpecFixtures:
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
