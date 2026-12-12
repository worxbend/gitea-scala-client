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
  PullRequestUpdateStyle,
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
      queryEnumParam("state", params.listState)(_.queryValue)
        .orElse(queryEnumParam("state", params.state)(_.queryValue)),
      nonEmptyCsv("labels", params.labels),
      optionalParam("q", params.q),
      queryEnumParam("type", params.issueType)(_.queryValue),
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
      queryEnumParam("state", params.state)(_.queryValue),
      queryEnumParam("sort", params.sort)(_.queryValue),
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
      queryEnumParam("whitespace", params.whitespace)(_.queryValue)
    ).flatten ++ pageQuery

  def pullRequestCommitsQuery(
      params: PullRequestCommitsParams,
      pageQuery: List[(String, String)]
  ): List[(String, String)] =
    pageQuery ++ verificationAndFiles(params.verification, params.files)

  def commitStatusQuery(params: CommitStatusListParams, pageQuery: List[(String, String)]): List[(String, String)] =
    List(
      queryEnumParam("sort", params.sort)(_.queryValue),
      queryEnumParam("state", params.state)(_.queryValue)
    ).flatten ++ pageQuery

  def singleCommitQuery(params: SingleCommitParams): List[(String, String)] =
    optionalParam("stat", params.stat).toList ++ verificationAndFiles(params.verification, params.files)

  def commitNoteQuery(params: CommitNoteParams): List[(String, String)] =
    verificationAndFiles(params.verification, params.files)

  def uploadAttachmentQuery(name: Option[String]): List[(String, String)] =
    optionalParam("name", name).toList

  def repoBranchesQuery(query: String, pageQuery: List[(String, String)]): List[(String, String)] =
    pageQuery :+ ("q" -> query)

  def updatePullRequestQuery(style: PullRequestUpdateStyle): List[(String, String)] =
    List("style" -> style.queryValue)

  def pullRequestDiffOrPatchQuery(binary: Option[Boolean]): List[(String, String)] =
    optionalParam("binary", binary).toList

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

  private def queryEnumParam[A](name: String, value: Option[A])(encode: A => String): Option[(String, String)] =
    value.map(present => name -> encode(present))

  private def verificationAndFiles(
      verification: Option[Boolean],
      files: Option[Boolean]
  ): List[(String, String)] =
    List(
      optionalParam("verification", verification),
      optionalParam("files", files)
    ).flatten

  private def sinceBefore(since: Option[Instant], before: Option[Instant]): List[(String, String)] =
    List(optionalParam("since", since), optionalParam("before", before)).flatten

  private def nonEmptyCsv(name: String, values: Chunk[String]): Option[(String, String)] =
    Option.when(values.nonEmpty)(name -> values.mkString(","))

  private def encodeStandardSegment(segment: String): String =
    Uri.QuerySegmentEncoding.Standard(segment).replace(";", "%3B")

  /** Percent-encodes `;` as `%3B` and literal `+` as `%2B` in addition to
    * `QuerySegmentEncoding.Standard`, because Go's `net/url.ParseQuery` (used by
    * Gitea) and sttp's `paramsMap` reject unencoded `;` and decode literal `+` as
    * a space.
    */
  val querySegmentEncoding: String => String = segment =>
    if segment.indexOf('+') < 0 then encodeStandardSegment(segment)
    else segment.split("\\+", -1).iterator.map(encodeStandardSegment).mkString("%2B")
