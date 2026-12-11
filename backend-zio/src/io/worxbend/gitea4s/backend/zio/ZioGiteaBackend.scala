package io.worxbend.gitea4s.backend.zio

import io.worxbend.gitea4s.{GiteaClient, GiteaConfig}
import sttp.capabilities.zio.ZioStreams
import sttp.client4.WebSocketStreamBackend
import sttp.client4.httpclient.zio.HttpClientZioBackend
import sttp.model.Uri
import zio.{Tag, Task, ZIO, ZLayer}

import java.net.http.HttpClient

object ZioGiteaBackend:

  /** A [[GiteaClient]] over a JDK `HttpClient` backend this layer builds, owns
    * and closes when its scope closes. Building the layer sends no request.
    */
  val live: ZLayer[GiteaConfig, Throwable, GiteaClient] =
    scopedBackendLayer(GiteaClient.fromBackend)

  /** [[live]] with the configuration supplied directly; the backend is owned the same way. */
  def configured(config: GiteaConfig): ZLayer[Any, Throwable, GiteaClient] =
    ZLayer.succeed(config) >>> live

  def withToken(baseUrl: Uri, token: String): ZLayer[Any, Throwable, GiteaClient] =
    configured(GiteaConfig.withToken(baseUrl, token))

  def withBasic(baseUrl: Uri, username: String, password: String): ZLayer[Any, Throwable, GiteaClient] =
    configured(GiteaConfig.withBasic(baseUrl, username, password))

  def anonymous(baseUrl: Uri): ZLayer[Any, Throwable, GiteaClient] =
    configured(GiteaConfig.anonymous(baseUrl))

  /** A [[GiteaClient]] over a caller-owned JDK `HttpClient`, which gitea4s
    * borrows and never closes. Building the layer sends no request.
    *
    * An `HttpClient` cannot be reconfigured, so gitea4s uses it as given. It
    * must keep `HttpClient.Redirect.NEVER` (the JDK default): sttp's
    * `FollowRedirectsBackend` and gitea4s' redirect policy decide which
    * redirects are followed, and a client that follows them itself would
    * forward `X-Gitea-OTP` to the redirect target.
    */
  def usingClient(httpClient: HttpClient): ZLayer[GiteaConfig, Nothing, GiteaClient] =
    ZLayer.fromFunction { (config: GiteaConfig) =>
      GiteaClient.fromBackend(config, HttpClientZioBackend.usingClient(httpClient))
    }

  /** `usingClient(httpClient)` with the configuration supplied directly; the client stays borrowed. */
  def usingClient(config: GiteaConfig, httpClient: HttpClient): ZLayer[Any, Nothing, GiteaClient] =
    ZLayer.succeed(config) >>> usingClient(httpClient)

  /** A streaming-downloads service over a ZioStreams backend this layer owns
    * and closes when its scope closes. Building the layer sends no request.
    */
  val downloads: ZLayer[GiteaConfig, Throwable, GiteaDownloads] =
    scopedBackendLayer(ZioGiteaDownloads(_, _))

  /** [[downloads]] with the configuration supplied directly; the backend is owned the same way. */
  def downloadsConfigured(config: GiteaConfig): ZLayer[Any, Throwable, GiteaDownloads] =
    ZLayer.succeed(config) >>> downloads

  /** Streaming downloads over a caller-owned JDK `HttpClient`, borrowed and
    * never closed, under the same `Redirect.NEVER` requirement as `usingClient`.
    */
  def downloadsUsingClient(config: GiteaConfig, httpClient: HttpClient): ZLayer[Any, Nothing, GiteaDownloads] =
    ZLayer.succeed(ZioGiteaDownloads(config, HttpClientZioBackend.usingClient(httpClient)))

  /** Builds a service over a backend this layer owns and closes with its scope. */
  private def scopedBackendLayer[A: Tag](
      build: (GiteaConfig, WebSocketStreamBackend[Task, ZioStreams]) => A
  ): ZLayer[GiteaConfig, Throwable, A] =
    ZLayer.scoped {
      for
        config <- ZIO.service[GiteaConfig]
        backend <- HttpClientZioBackend.scoped()
      yield build(config, backend)
    }
