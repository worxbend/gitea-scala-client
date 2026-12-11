package io.worxbend.gitea4s.backend.zio

import io.worxbend.gitea4s.{GiteaClient, GiteaConfig}
import sttp.capabilities.zio.ZioStreams
import sttp.client4.WebSocketStreamBackend
import sttp.client4.httpclient.zio.HttpClientZioBackend
import sttp.model.Uri
import zio.{Tag, Task, ZIO, ZLayer}

import java.net.http.HttpClient

object ZioGiteaBackend:
  val live: ZLayer[GiteaConfig, Throwable, GiteaClient] =
    scopedBackendLayer(GiteaClient.fromBackend)

  def configured(config: GiteaConfig): ZLayer[Any, Throwable, GiteaClient] =
    ZLayer.succeed(config) >>> live

  def withToken(baseUrl: Uri, token: String): ZLayer[Any, Throwable, GiteaClient] =
    configured(GiteaConfig.withToken(baseUrl, token))

  def withBasic(baseUrl: Uri, username: String, password: String): ZLayer[Any, Throwable, GiteaClient] =
    configured(GiteaConfig.withBasic(baseUrl, username, password))

  def anonymous(baseUrl: Uri): ZLayer[Any, Throwable, GiteaClient] =
    configured(GiteaConfig.anonymous(baseUrl))

  def usingClient(httpClient: HttpClient): ZLayer[GiteaConfig, Nothing, GiteaClient] =
    ZLayer.fromFunction { (config: GiteaConfig) =>
      GiteaClient.fromBackend(config, HttpClientZioBackend.usingClient(httpClient))
    }

  def usingClient(config: GiteaConfig, httpClient: HttpClient): ZLayer[Any, Nothing, GiteaClient] =
    ZLayer.succeed(config) >>> usingClient(httpClient)

  /** A streaming-downloads service backed by a scoped ZioStreams backend. */
  val downloads: ZLayer[GiteaConfig, Throwable, GiteaDownloads] =
    scopedBackendLayer(ZioGiteaDownloads(_, _))

  def downloadsConfigured(config: GiteaConfig): ZLayer[Any, Throwable, GiteaDownloads] =
    ZLayer.succeed(config) >>> downloads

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
