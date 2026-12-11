package io.worxbend.gitea4s.http

/** Filters for `GET /repos/{owner}/{repo}/releases`.
  *
  * @param draft only drafts (`true`) or only published releases (`false`), sent as `draft`; absent returns both
  * @param preRelease only pre-releases (`true`) or only full releases (`false`), sent as `pre-release`;
  *   absent returns both
  * @param page 1-based page, sent as `page`; absent means page 1
  * @param limit items per page, sent as `limit`; absent means `GiteaConfig.pageSize`
  */
final case class ReleaseListParams(
    draft: Option[Boolean] = None,
    preRelease: Option[Boolean] = None,
    page: Option[Int] = None,
    limit: Option[Int] = None
)

object ReleaseListParams:
  val default: ReleaseListParams = ReleaseListParams()
