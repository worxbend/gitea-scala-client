package io.worxbend.gitea4s.internal

import io.worxbend.gitea4s.http.{
  CommitStatusListParams,
  IssueListParams,
  IssueTrackedTimeListParams,
  NotificationListParams,
  PullRequestCommitsParams,
  PullRequestFilesParams,
  PullRequestListParams,
  ReleaseListParams,
  RepoListParams,
  RepositoryCommentListParams,
  UserSearchParams
}

/** How a listing's query parameters name their first page and point at another.
  *
  * Lets [[GiteaRequestExecutor.streamFrom]] move the page cursor itself, so a
  * facade cannot stream with the caller's unchanged parameters by mistake.
  */
private[gitea4s] trait PagedParams[P]:
  def startPage(params: P): Option[Int]
  def atPage(params: P, page: Int): P

private[gitea4s] object PagedParams:
  private def instance[P](start: P => Option[Int], at: (P, Int) => P): PagedParams[P] =
    new PagedParams[P]:
      def startPage(params: P): Option[Int] = start(params)
      def atPage(params: P, page: Int): P = at(params, page)

  given PagedParams[CommitStatusListParams] = instance(_.page, (params, page) => params.copy(page = Some(page)))
  given PagedParams[IssueListParams] = instance(_.page, (params, page) => params.copy(page = Some(page)))
  given PagedParams[IssueTrackedTimeListParams] = instance(_.page, (params, page) => params.copy(page = Some(page)))
  given PagedParams[NotificationListParams] = instance(_.page, (params, page) => params.copy(page = Some(page)))
  given PagedParams[PullRequestCommitsParams] = instance(_.page, (params, page) => params.copy(page = Some(page)))
  given PagedParams[PullRequestFilesParams] = instance(_.page, (params, page) => params.copy(page = Some(page)))
  given PagedParams[PullRequestListParams] = instance(_.page, (params, page) => params.copy(page = Some(page)))
  given PagedParams[ReleaseListParams] = instance(_.page, (params, page) => params.copy(page = Some(page)))
  given PagedParams[RepoListParams] = instance(_.page, (params, page) => params.copy(page = Some(page)))
  given PagedParams[RepositoryCommentListParams] = instance(_.page, (params, page) => params.copy(page = Some(page)))
  given PagedParams[UserSearchParams] = instance(_.page, (params, page) => params.copy(page = Some(page)))
