package io.worxbend.gitea4s.internal.http

import io.worxbend.gitea4s.http.{
  ArchiveParams,
  CommitNoteParams,
  CommitStatusListParams,
  ContentsParams,
  GitTreeParams,
  IssueCommentListParams,
  IssueListParams,
  IssueTrackedTimeListParams,
  NotificationListParams,
  PullRequestCommitsParams,
  PullRequestFilesParams,
  PullRequestListParams,
  ReleaseListParams,
  RepositoryCommentListParams,
  SingleCommitParams,
  UserSearchParams,
  WorkflowAttemptJobsParams,
  WorkflowRunsParams
}
import sttp.model.Uri
import zio.Chunk

import java.time.Instant

/** Query parameter encoders for hand-written `GiteaRequests` builders. */
private[gitea4s] object GiteaRequestQueries:

  def issueQuery(params: IssueListParams, pageQuery: List[(String, String)]): List[(String, String)] =
    List(
      params.listState.map(_.queryValue).orElse(params.state.map(_.queryValue)).map("state" -> _),
      nonEmptyCsv("labels", params.labels),
      optionalParam("q", params.q),
      params.issueType.map(issueType => "type" -> issueType.queryValue),
      nonEmptyCsv("milestones", params.milestones)
    ).flatten ++ sinceBefore(params.since, params.before) ++ List(
      optionalParam("created_by", params.createdBy),
      optionalParam("assigned_by", params.assignedBy),
      optionalParam("mentioned_by", params.mentionedBy)
    ).flatten ++ pageQuery

  def workflowRunsQuery(params: WorkflowRunsParams): List[(String, String)] =
    List(
      optionalParam("event", params.event),
      optionalParam("branch", params.branch),
      optionalParam("status", params.status),
      optionalParam("actor", params.actor),
      optionalParam("head_sha", params.headSha),
      optionalParam("exclude_pull_requests", params.excludePullRequests),
      optionalParam("scoped_workflow_source_repo_id", params.scopedWorkflowSourceRepoId),
      optionalParam("page", params.page),
      optionalParam("limit", params.limit)
    ).flatten

  def workflowAttemptJobsQuery(params: WorkflowAttemptJobsParams): List[(String, String)] =
    List(
      optionalParam("status", params.status),
      optionalParam("page", params.page),
      optionalParam("limit", params.limit)
    ).flatten

  def userSearchQuery(params: UserSearchParams, pageQuery: List[(String, String)]): List[(String, String)] =
    List(
      optionalParam("q", params.q),
      optionalParam("uid", params.uid)
    ).flatten ++ pageQuery

  def pullRequestQuery(params: PullRequestListParams, pageQuery: List[(String, String)]): List[(String, String)] =
    List(
      optionalParam("base_branch", params.baseBranch),
      params.state.map(state => "state" -> state.queryValue),
      params.sort.map(sort => "sort" -> sort.queryValue),
      optionalParam("milestone", params.milestone),
      optionalParam("poster", params.poster)
    ).flatten ++ pageQuery ++ params.labels.map(label => "labels" -> label.toString)

  def releaseQuery(params: ReleaseListParams, pageQuery: List[(String, String)]): List[(String, String)] =
    List(
      optionalParam("draft", params.draft),
      optionalParam("pre-release", params.preRelease)
    ).flatten ++ pageQuery

  def pullRequestFilesQuery(params: PullRequestFilesParams, pageQuery: List[(String, String)]): List[(String, String)] =
    List(
      optionalParam("skip-to", params.skipTo),
      params.whitespace.map(value => "whitespace" -> value.queryValue)
    ).flatten ++ pageQuery

  def pullRequestCommitsQuery(
      params: PullRequestCommitsParams,
      pageQuery: List[(String, String)]
  ): List[(String, String)] =
    pageQuery ++ List(
      optionalParam("verification", params.verification),
      optionalParam("files", params.files)
    ).flatten

  def commitStatusQuery(params: CommitStatusListParams, pageQuery: List[(String, String)]): List[(String, String)] =
    List(
      params.sort.map(sort => "sort" -> sort.queryValue),
      params.state.map(state => "state" -> state.queryValue)
    ).flatten ++ pageQuery

  def singleCommitQuery(params: SingleCommitParams): List[(String, String)] =
    List(
      optionalParam("stat", params.stat),
      optionalParam("verification", params.verification),
      optionalParam("files", params.files)
    ).flatten

  def commitNoteQuery(params: CommitNoteParams): List[(String, String)] =
    List(
      optionalParam("verification", params.verification),
      optionalParam("files", params.files)
    ).flatten

  def gitTreeQuery(params: GitTreeParams): List[(String, String)] =
    List(
      optionalParam("recursive", params.recursive),
      optionalParam("page", params.page),
      optionalParam("per_page", params.perPage)
    ).flatten

  def contentsQuery(params: ContentsParams): List[(String, String)] =
    optionalParam("ref", params.ref).toList

  def archiveQuery(params: ArchiveParams): List[(String, String)] =
    params.path.map(value => "path" -> value).toList

  def notificationQuery(params: NotificationListParams, pageQuery: List[(String, String)]): List[(String, String)] =
    optionalParam("all", params.all).toList ++ sinceBefore(params.since, params.before) ++ pageQuery ++
      params.statusTypes.map(statusType => "status-types" -> statusType.queryValue) ++
      params.subjectTypes.map(subjectType => "subject-type" -> subjectType.queryValue)

  def issueCommentQuery(params: IssueCommentListParams): List[(String, String)] =
    sinceBefore(params.since, params.before)

  def repositoryCommentQuery(
      params: RepositoryCommentListParams,
      pageQuery: List[(String, String)]
  ): List[(String, String)] =
    sinceBefore(params.since, params.before) ++ pageQuery

  def trackedTimeQuery(
      params: IssueTrackedTimeListParams,
      pageQuery: List[(String, String)]
  ): List[(String, String)] =
    optionalParam("user", params.user).toList ++ sinceBefore(params.since, params.before) ++ pageQuery

  def optionalParam[A](name: String, value: Option[A]): Option[(String, String)] =
    value.map(present => name -> present.toString)

  private def sinceBefore(since: Option[Instant], before: Option[Instant]): List[(String, String)] =
    List(optionalParam("since", since), optionalParam("before", before)).flatten

  private def nonEmptyCsv(name: String, values: Chunk[String]): Option[(String, String)] =
    Option.when(values.nonEmpty)(name -> values.mkString(","))

  /** Percent-encodes `;` in addition to `QuerySegmentEncoding.Standard` because Go's
    * `net/url.ParseQuery` (used by Gitea) rejects unencoded `;` in query strings.
    */
  val querySegmentEncoding: String => String =
    segment => Uri.QuerySegmentEncoding.Standard(segment).replace(";", "%3B")
