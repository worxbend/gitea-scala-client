package io.worxbend.gitea4s.http

/** Paging for `GET /repos/{owner}/{repo}/commits/{ref}/status`.
  *
  * Both values are always sent, even though the reply is a single combined status.
  *
  * @param page 1-based page, sent as `page`; absent means page 1
  * @param limit items per page, sent as `limit`; absent means `GiteaConfig.pageSize`
  */
final case class CombinedStatusParams(
    page: Option[Int] = None,
    limit: Option[Int] = None
)

object CombinedStatusParams:
  val default: CombinedStatusParams = CombinedStatusParams()
