package io.worxbend.gitea4s.http

import io.worxbend.gitea4s.{Accept, GiteaConfig}
import io.worxbend.gitea4s.model.contract
import sttp.model.{MediaType, StatusCode}
import zio.Chunk
import zio.json.*

/** Request builders for the generated Catalog operations. Each method returns a lazy, immutable `GiteaRequest` that
  * sends nothing by itself; the client facades run it through the executor.
  */
object GeneratedCatalogRequests:
  def listGitignoresTemplates(config: GiteaConfig): GiteaRequest[Chunk[String]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.listGitignoresTemplates,
      List("gitignore", "templates"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[String]](response, StatusCode(200))
    )

  def getGitignoreTemplateInfo(config: GiteaConfig, name: String): GiteaRequest[contract.GitignoreTemplateInfo] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.getGitignoreTemplateInfo,
      List("gitignore", "templates", name),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.GitignoreTemplateInfo](response, StatusCode(200))
    )

  def listLabelTemplates(config: GiteaConfig): GiteaRequest[Chunk[String]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.listLabelTemplates,
      List("label", "templates"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[String]](response, StatusCode(200))
    )

  def getLabelTemplateInfo(config: GiteaConfig, name: String): GiteaRequest[Chunk[contract.LabelTemplate]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.getLabelTemplateInfo,
      List("label", "templates", name),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.LabelTemplate]](response, StatusCode(200))
    )

  def listLicenseTemplates(config: GiteaConfig): GiteaRequest[Chunk[contract.LicensesTemplateListEntry]] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.listLicenseTemplates,
      List("licenses"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[Chunk[contract.LicensesTemplateListEntry]](response, StatusCode(200))
    )

  def getLicenseTemplateInfo(config: GiteaConfig, name: String): GiteaRequest[contract.LicenseTemplateInfo] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.getLicenseTemplateInfo,
      List("licenses", name),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.LicenseTemplateInfo](response, StatusCode(200))
    )

  def renderMarkdown(config: GiteaConfig, body: contract.MarkdownOption): GiteaRequest[String] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.renderMarkdown,
      List("markdown"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeStringAt(response, StatusCode(200)),
      accept = Accept.Html
    )

  def renderMarkdownRaw(config: GiteaConfig, body: String): GiteaRequest[String] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.renderMarkdownRaw,
      List("markdown", "raw"),
      Nil,
      Some(body),
      response => GiteaResponseMapper.decodeStringAt(response, StatusCode(200)),
      contentType = MediaType.TextPlain,
      accept = Accept.Html
    )

  def renderMarkup(config: GiteaConfig, body: contract.MarkupOption): GiteaRequest[String] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.renderMarkup,
      List("markup"),
      Nil,
      Some(body.toJson),
      response => GiteaResponseMapper.decodeStringAt(response, StatusCode(200)),
      accept = Accept.Html
    )

  def repoGetByID(config: GiteaConfig, id: Long): GiteaRequest[contract.Repository] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.repoGetByID,
      List("repositories", id.toString),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.Repository](response, StatusCode(200))
    )

  def getSigningKey(config: GiteaConfig): GiteaRequest[String] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.getSigningKey,
      List("signing-key.gpg"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeStringAt(response, StatusCode(200)),
      accept = Accept.TextPlain
    )

  def getSigningKeySSH(config: GiteaConfig): GiteaRequest[String] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.getSigningKeySSH,
      List("signing-key.pub"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeStringAt(response, StatusCode(200)),
      accept = Accept.TextPlain
    )

  def topicSearch(
      config: GiteaConfig,
      q: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): GiteaRequest[contract.TopicListResponse] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.topicSearch,
      List("topics", "search"),
      List(
        Some(("q", q)),
        page.map(value => ("page", value.toString)),
        limit.map(value => ("limit", value.toString))
      ).flatten,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.TopicListResponse](response, StatusCode(200))
    )

  def getVersion(config: GiteaConfig): GiteaRequest[contract.ServerVersion] =
    GiteaRequests.fromContract(
      config,
      GeneratedEndpoints.getVersion,
      List("version"),
      Nil,
      None,
      response => GiteaResponseMapper.decodeJsonAt[contract.ServerVersion](response, StatusCode(200))
    )
