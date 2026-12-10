package io.worxbend.gitea4s.api.generated

import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.model.contract
import zio.IO

trait CatalogOperations:
  /** Returns a list of all gitignore templates. `GET /gitignore/templates`; fails with GiteaError on a non-success status. */
  def listGitignoresTemplates(): IO[GiteaError, zio.Chunk[String]]
  /** Returns information about a gitignore template. `GET /gitignore/templates/{name}`; fails with GiteaError on a non-success status. */
  def getGitignoreTemplateInfo(name: String): IO[GiteaError, contract.GitignoreTemplateInfo]
  /** Returns a list of all label templates. `GET /label/templates`; fails with GiteaError on a non-success status. */
  def listLabelTemplates(): IO[GiteaError, zio.Chunk[String]]
  /** Returns all labels in a template. `GET /label/templates/{name}`; fails with GiteaError on a non-success status. */
  def getLabelTemplateInfo(name: String): IO[GiteaError, zio.Chunk[contract.LabelTemplate]]
  /** Returns a list of all license templates. `GET /licenses`; fails with GiteaError on a non-success status. */
  def listLicenseTemplates(): IO[GiteaError, zio.Chunk[contract.LicensesTemplateListEntry]]
  /** Returns information about a license template. `GET /licenses/{name}`; fails with GiteaError on a non-success status. */
  def getLicenseTemplateInfo(name: String): IO[GiteaError, contract.LicenseTemplateInfo]
  /** Render a markdown document as HTML. `POST /markdown`; fails with GiteaError on a non-success status. */
  def renderMarkdown(body: contract.MarkdownOption): IO[GiteaError, String]
  /** Render raw markdown as HTML. `POST /markdown/raw`; fails with GiteaError on a non-success status. */
  def renderMarkdownRaw(body: String): IO[GiteaError, String]
  /** Render a markup document as HTML. `POST /markup`; fails with GiteaError on a non-success status. */
  def renderMarkup(body: contract.MarkupOption): IO[GiteaError, String]
  /** Get a repository by id. `GET /repositories/{id}`; fails with GiteaError on a non-success status. */
  def repoGetByID(id: Long): IO[GiteaError, contract.Repository]
  /** Get default signing-key.gpg. `GET /signing-key.gpg`; fails with GiteaError on a non-success status. */
  def getSigningKey(): IO[GiteaError, String]
  /** Get default signing-key.pub. `GET /signing-key.pub`; fails with GiteaError on a non-success status. */
  def getSigningKeySSH(): IO[GiteaError, String]
  /** search topics via keyword. `GET /topics/search`; fails with GiteaError on a non-success status. */
  def topicSearch(q: String, page: Option[Int] = None, limit: Option[Int] = None): IO[GiteaError, contract.TopicListResponse]
  /** Returns the version of the Gitea application. `GET /version`; fails with GiteaError on a non-success status. */
  def getVersion(): IO[GiteaError, contract.ServerVersion]
