package io.worxbend.gitea4s.model

import zio.Chunk
import zio.json.*
import zio.test.*

/** Forward compatibility with a Gitea that has learned a new enum value.
  *
  * An unknown value in an optional enum field reads as `None`, so one item cannot fail the decode of a whole page.
  */
object EnumDriftSpec extends ZIOSpecDefault:
  def spec =
    suite("unknown enum values")(
      test("a page survives an item carrying an unknown value") {
        // The valid first thread is the point: one item the client cannot fully
        // understand must not take its well-formed neighbours down with it.
        val page =
          """[{"id":1,"unread":true,"subject":{"title":"a","state":"open"}},
             {"id":2,"unread":false,"subject":{"title":"b","state":"quantum-superposition"}}]"""

        page.fromJson[Chunk[NotificationThread]] match
          case Left(error) => assertNever(s"page failed to decode: $error")
          case Right(threads) =>
            assertTrue(
              threads.size == 2,
              threads.headOption.flatMap(_.subject).flatMap(_.state).contains(NotificationSubjectState.Open),
              // Unreadable, so absent — never a wrong value, and never fatal.
              threads(1).subject.flatMap(_.state).isEmpty,
              // Everything the client *can* read is still read.
              threads(1).subject.flatMap(_.title).contains("b")
            )
      },
      test("each read-position enum tolerates an unknown value") {
        val issue = """{"id":1,"state":"archived"}""".fromJson[Issue]
        val review = """{"id":1,"state":"RESCINDED"}""".fromJson[PullReview]
        val team = """{"id":1,"permission":"superuser"}""".fromJson[Team]
        val status = """{"id":1,"status":"cancelled"}""".fromJson[CommitStatus]
        val repo = """{"id":1,"object_format_name":"sha512"}""".fromJson[Repository]
        val unknownSubject = """{"title":"a","type":"Discussion"}""".fromJson[NotificationSubject]
        val knownSubject = """{"title":"a","type":"Pull"}""".fromJson[NotificationSubject]

        assertTrue(
          issue.map(_.state) == Right(None),
          review.map(_.state) == Right(None),
          team.map(_.permission) == Right(None),
          status.map(_.state) == Right(None),
          repo.map(_.objectFormatName) == Right(None),
          unknownSubject.map(_.subjectType) == Right(None),
          knownSubject.map(_.subjectType) == Right(Some(NotificationSubjectType.Pull))
        )
      },
      test("a known value still decodes, and absence is still absence") {
        assertTrue(
          """{"id":1,"state":"closed"}""".fromJson[Issue].map(_.state) == Right(Some(IssueState.Closed)),
          """{"id":1}""".fromJson[Issue].map(_.state) == Right(None),
          """{"id":1,"state":null}""".fromJson[Issue].map(_.state) == Right(None)
        )
      },
      test("write positions stay strict") {
        // Sending a value the server will reject is worth failing on. These are
        // request bodies, so leniency would only hide a caller's mistake.
        val cases: List[(String, Either[String, Any], String)] = List(
          ("IssueState", IssueState.fromString("paused"), "Unknown issue state: paused"),
          ("ObjectFormatName", ObjectFormatName.fromString("md5"), "Unknown object format name: md5"),
          ("TeamPermission", TeamPermission.fromString("maintain"), "Unknown team permission: maintain"),
          (
            "NotificationSubjectState",
            NotificationSubjectState.fromString("stale"),
            "Unknown notification subject state: stale"
          ),
          (
            "NotificationSubjectType",
            NotificationSubjectType.fromString("Message"),
            "Unknown notification subject type: Message"
          ),
          ("PullReviewState", PullReviewState.fromString("STALE"), "Unknown pull review state: STALE"),
          ("CommitStatusState", CommitStatusState.fromString("queued"), "Unknown commit status state: queued"),
          (
            "MergePullRequestMethod",
            MergePullRequestMethod.fromString("cherry-pick"),
            "Unknown merge pull request method: cherry-pick"
          )
        )

        assertTrue(
          cases.map((label, actual, _) => label -> actual) == cases.map((label, _, error) => label -> Left(error)),
          """{"do":"teleport"}""".fromJson[MergePullRequestOption] ==
            Left(".do(Unknown merge pull request method: teleport)")
        )
      }
    ) + suite("hand-written enum wire values")(
      test("each enum writes the documented wire values, in declaration order") {
        val actual = List(
          "IssueState" -> IssueState.values.map(_.jsonValue).toList,
          "TeamPermission" -> TeamPermission.values.map(_.jsonValue).toList,
          "ObjectFormatName" -> ObjectFormatName.values.map(_.jsonValue).toList,
          "RepoTrustModel" -> RepoTrustModel.values.map(_.jsonValue).toList,
          "CommitStatusState" -> CommitStatusState.values.map(_.jsonValue).toList,
          "NotificationSubjectState" -> NotificationSubjectState.values.map(_.jsonValue).toList,
          "NotificationSubjectType" -> NotificationSubjectType.values.map(_.jsonValue).toList,
          "NotificationSubjectType.queryValue" -> NotificationSubjectType.values.map(_.queryValue).toList,
          "PullReviewState" -> PullReviewState.values.map(_.jsonValue).toList,
          "MergePullRequestMethod" -> MergePullRequestMethod.values.map(_.jsonValue).toList
        )
        val expected = List(
          "IssueState" -> List("open", "closed"),
          "TeamPermission" -> List("none", "read", "write", "admin", "owner"),
          "ObjectFormatName" -> List("sha1", "sha256"),
          "RepoTrustModel" -> List("default", "collaborator", "committer", "collaboratorcommitter"),
          "CommitStatusState" -> List("pending", "success", "error", "failure", "warning", "skipped"),
          "NotificationSubjectState" -> List("open", "closed", "merged"),
          "NotificationSubjectType" -> List("Issue", "Pull", "Commit", "Repository"),
          "NotificationSubjectType.queryValue" -> List("issue", "pull", "commit", "repository"),
          "PullReviewState" -> List("APPROVED", "PENDING", "COMMENT", "REQUEST_CHANGES", "REQUEST_REVIEW"),
          "MergePullRequestMethod" ->
            List("merge", "rebase", "rebase-merge", "squash", "fast-forward-only", "manually-merged")
        )

        assertTrue(actual == expected)
      },
      test("fromString accepts every wire value it writes") {
        val parsesEveryValue = List(
          "IssueState" -> readsBack(IssueState.values, _.jsonValue, IssueState.fromString),
          "TeamPermission" -> readsBack(TeamPermission.values, _.jsonValue, TeamPermission.fromString),
          "ObjectFormatName" -> readsBack(ObjectFormatName.values, _.jsonValue, ObjectFormatName.fromString),
          "RepoTrustModel" -> readsBack(RepoTrustModel.values, _.jsonValue, RepoTrustModel.fromString),
          "CommitStatusState" -> readsBack(CommitStatusState.values, _.jsonValue, CommitStatusState.fromString),
          "NotificationSubjectState" ->
            readsBack(NotificationSubjectState.values, _.jsonValue, NotificationSubjectState.fromString),
          "NotificationSubjectType" ->
            readsBack(NotificationSubjectType.values, _.jsonValue, NotificationSubjectType.fromString),
          "PullReviewState" -> readsBack(PullReviewState.values, _.jsonValue, PullReviewState.fromString),
          "MergePullRequestMethod" ->
            readsBack(MergePullRequestMethod.values, _.jsonValue, MergePullRequestMethod.fromString)
        )

        assertTrue(parsesEveryValue.filterNot(_._2).map(_._1) == List.empty)
      }
    )

  private def readsBack[A](
      values: Array[A],
      jsonValue: A => String,
      fromString: String => Either[String, A]
  ): Boolean =
    val parsed = values.toList.map(value => value -> fromString(jsonValue(value)))
    parsed == values.toList.map(value => value -> Right(value))
