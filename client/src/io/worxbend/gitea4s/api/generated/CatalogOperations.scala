package io.worxbend.gitea4s.api.generated

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

/** Generated Gitea Catalog operations, served as `client.catalog`.
  *
  * Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a non-success status, on a
  * transport failure or timeout, and on a body that does not decode. A GET or HEAD that fails with a retryable error is
  * retried up to `GiteaConfig.maxRetries` times; see [[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set:
  * a transient transport failure, a 429, or a 500/502/503/504. Other methods are sent once. An idempotent write opts in
  * by taking its request from `GeneratedCatalogRequests`, calling `copy(retryable = true)` and running it with
  * [[io.worxbend.gitea4s.http.GiteaRequestRunner]]: `GiteaRequestRunner.fromConfig(config, backend).send(...)`.
  * Interrupting the effect interrupts the call and any pending retry; it is not reported as a `GiteaError`.
  *
  * Methods returning `Chunk` issue one request and return that single response; they do not follow further pages, even
  * when they take `page` and `limit`.
  *
  * Implement this trait for test doubles only; see the implementation policy in [[io.worxbend.gitea4s.GiteaClient]].
  */
trait CatalogOperations:
  /** Returns a list of all gitignore templates. `GET /gitignore/templates`. */
  def listGitignoresTemplates(): IO[GiteaError, Chunk[String]]

  /** Returns information about a gitignore template. `GET /gitignore/templates/{name}`.
    *
    * @param name name of the template
    */
  def getGitignoreTemplateInfo(name: String): IO[GiteaError, contract.GitignoreTemplateInfo]

  /** Returns a list of all label templates. `GET /label/templates`. */
  def listLabelTemplates(): IO[GiteaError, Chunk[String]]

  /** Returns all labels in a template. `GET /label/templates/{name}`.
    *
    * @param name name of the template
    */
  def getLabelTemplateInfo(name: String): IO[GiteaError, Chunk[contract.LabelTemplate]]

  /** Returns a list of all license templates. `GET /licenses`. */
  def listLicenseTemplates(): IO[GiteaError, Chunk[contract.LicensesTemplateListEntry]]

  /** Returns information about a license template. `GET /licenses/{name}`.
    *
    * @param name name of the license
    */
  def getLicenseTemplateInfo(name: String): IO[GiteaError, contract.LicenseTemplateInfo]

  /** Render a markdown document as HTML. `POST /markdown`. */
  def renderMarkdown(body: contract.MarkdownOption): IO[GiteaError, String]

  /** Render raw markdown as HTML. `POST /markdown/raw`.
    *
    * @param body Request body to render
    */
  def renderMarkdownRaw(body: String): IO[GiteaError, String]

  /** Render a markup document as HTML. `POST /markup`. */
  def renderMarkup(body: contract.MarkupOption): IO[GiteaError, String]

  /** Get a repository by id. `GET /repositories/{id}`.
    *
    * @param id id of the repo to get
    */
  def repoGetByID(id: Long): IO[GiteaError, contract.Repository]

  /** Get default signing-key.gpg. `GET /signing-key.gpg`. */
  def getSigningKey(): IO[GiteaError, String]

  /** Get default signing-key.pub. `GET /signing-key.pub`. */
  def getSigningKeySSH(): IO[GiteaError, String]

  /** search topics via keyword. `GET /topics/search`.
    *
    * @param q keywords to search
    * @param page page number of results to return (1-based)
    * @param limit page size of results
    */
  def topicSearch(
      q: String,
      page: Option[Int] = None,
      limit: Option[Int] = None
  ): IO[GiteaError, contract.TopicListResponse]

  /** Returns the version of the Gitea application. `GET /version`. */
  def getVersion(): IO[GiteaError, contract.ServerVersion]
