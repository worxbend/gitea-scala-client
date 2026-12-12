package io.worxbend.gitea4s.model

import zio.json.*
import zio.json.ast.Json
import zio.test.*

import JsonFieldNames.{branchProtectionSharedFields, topLevel, topLevelSet}

object BranchProtectionModelSpec extends ZIOSpecDefault:
  private val settings = BranchProtectionSettings(
    approvalsWhitelistTeams = Some(List("team")),
    approvalsWhitelistUsernames = Some(List("alice")),
    blockAdminMergeOverride = Some(false),
    blockOnOfficialReviewRequests = Some(false),
    blockOnOutdatedBranch = Some(false),
    blockOnRejectedReviews = Some(false),
    bypassAllowlistTeams = Some(Nil),
    bypassAllowlistUsernames = Some(Nil),
    dismissStaleApprovals = Some(false),
    enableApprovalsWhitelist = Some(false),
    enableBypassAllowlist = Some(false),
    enableForcePush = Some(false),
    enableForcePushAllowlist = Some(false),
    enableMergeWhitelist = Some(false),
    enablePush = Some(false),
    enablePushWhitelist = Some(false),
    enableStatusCheck = Some(false),
    forcePushAllowlistDeployKeys = Some(false),
    forcePushAllowlistTeams = Some(Nil),
    forcePushAllowlistUsernames = Some(Nil),
    ignoreStaleApprovals = Some(false),
    mergeWhitelistTeams = Some(Nil),
    mergeWhitelistUsernames = Some(Nil),
    priority = Some(0L),
    protectedFilePatterns = Some("*.lock"),
    pushWhitelistDeployKeys = Some(false),
    pushWhitelistTeams = Some(Nil),
    pushWhitelistUsernames = Some(Nil),
    requireSignedCommits = Some(false),
    requiredApprovals = Some(0L),
    statusCheckContexts = Some(Nil),
    unprotectedFilePatterns = Some("README.md")
  )

  private val listFields = Set(
    "approvals_whitelist_teams", "approvals_whitelist_username", "bypass_allowlist_teams",
    "bypass_allowlist_usernames", "force_push_allowlist_teams", "force_push_allowlist_usernames",
    "merge_whitelist_teams", "merge_whitelist_usernames", "push_whitelist_teams",
    "push_whitelist_usernames", "status_check_contexts"
  )
  private val patternFields = Set("protected_file_patterns", "unprotected_file_patterns")
  private val longFields = Set("priority", "required_approvals")

  /** A non-default value for a shared field, unique to that field where its type allows. */
  private def distinctValue(name: String): Json =
    if listFields(name) then Json.Arr(Json.Str(name))
    else if patternFields(name) then Json.Str(name)
    else if longFields(name) then Json.Num(7L)
    else Json.Bool(true)

  def spec =
    suite("branch protection models")(
      test("create and edit cover all schema fields and keep false, zero, and empty lists") {
        val editFields = topLevelSet(EditBranchProtectionOption(settings).toJsonBody)
        val createFields = topLevelSet(CreateBranchProtectionOption(settings, Some("main"), Some("main rule")).toJsonBody)
        assertTrue(
          editFields == Right(branchProtectionSharedFields),
          createFields == Right(branchProtectionSharedFields ++ Set("branch_name", "rule_name")),
          topLevelSet(CreateBranchProtectionOption().toJsonBody) == Right(Set.empty[String]),
          topLevelSet(EditBranchProtectionOption().toJsonBody) == Right(Set.empty[String]),
          settings.toJson.fromJson[BranchProtectionSettings] == Right(settings)
        )
      },
      test("create body is one object: settings keys, then branch_name, then rule_name") {
        val partial = BranchProtectionSettings(
          bypassAllowlistTeams = Some(Nil),
          enableBypassAllowlist = Some(false),
          priority = Some(0L),
          protectedFilePatterns = Some("a\"b\\c"),
          requiredApprovals = Some(2L)
        )
        val partialBody = CreateBranchProtectionOption(partial, Some("release/*"), Some("rel\"ease")).toJsonBody
        val fullBody = CreateBranchProtectionOption(settings, Some("main"), Some("main rule")).toJsonBody
        val hugeBody = CreateBranchProtectionOption(
          BranchProtectionSettings(requiredApprovals = Some(Long.MaxValue)),
          branchName = Some("main")
        ).toJsonBody
        val expectedPartial =
          """{"bypass_allowlist_teams":[],"enable_bypass_allowlist":false,"priority":0,""" +
            """"protected_file_patterns":"a\"b\\c","required_approvals":2,""" +
            """"branch_name":"release/*","rule_name":"rel\"ease"}"""

        assertTrue(
          CreateBranchProtectionOption().toJsonBody == "{}",
          CreateBranchProtectionOption(branchName = Some("release/*")).toJsonBody == """{"branch_name":"release/*"}""",
          CreateBranchProtectionOption(ruleName = Some("release")).toJsonBody == """{"rule_name":"release"}""",
          CreateBranchProtectionOption(branchName = Some("release/*"), ruleName = Some("release")).toJsonBody ==
            """{"branch_name":"release/*","rule_name":"release"}""",
          partialBody == expectedPartial,
          hugeBody == s"""{"required_approvals":${Long.MaxValue},"branch_name":"main"}""",
          topLevel(fullBody) == topLevel(settings.toJson).map(_ ++ List("branch_name", "rule_name")),
          fullBody == settings.toJson.init + ""","branch_name":"main","rule_name":"main rule"}"""
        )
      },
      test("response decodes bypass allowlist fields") {
        val json = """{"rule_name":"main","bypass_allowlist_teams":[],"bypass_allowlist_usernames":["alice"],"enable_bypass_allowlist":false}"""
        assertTrue(
          json.fromJson[BranchProtection].map(_.enableBypassAllowlist) == Right(Some(false)),
          json.fromJson[BranchProtection].map(_.bypassAllowlistUsernames) == Right(Some(List("alice")))
        )
      },
      test("response round-trips every current response field") {
        val stringFields = patternFields ++ Set("branch_name", "rule_name")
        val dateFields = Set("created_at", "updated_at")
        val allFields = branchProtectionSharedFields ++ Set("branch_name", "rule_name", "created_at", "updated_at")
        val fields = allFields.toList.sorted.map { name =>
          val value =
            if listFields(name) then Json.Arr(Json.Str("alice"))
            else if stringFields(name) then Json.Str("main")
            else if dateFields(name) then Json.Str("2026-01-01T00:00:00Z")
            else if longFields(name) then Json.Num(2)
            else Json.Bool(false)
          name -> value
        }
        val decoded = Json.Obj(fields*).toJson.fromJson[BranchProtection]
        assertTrue(decoded.flatMap(value => topLevelSet(value.toJson)) == Right(allFields))
      },
      test("settings carries every shared field of a protection rule") {
        val protection = settings.toJson.fromJson[BranchProtection].map(_.copy(ruleName = Some("main")))

        assertTrue(
          protection.flatMap(value => topLevelSet(value.settings.toJson)) == Right(branchProtectionSharedFields),
          protection.map(_.settings) == Right(settings)
        )
      },
      test("settings maps each shared field to itself, not to a sibling") {
        // One field set per decode, so two swapped mappings cannot hide behind equal fixture values.
        val names = branchProtectionSharedFields.toList.sorted
        val actual = names.map { name =>
          val onlyThisField = Json.Obj(name -> distinctValue(name)).toJson
          name -> onlyThisField.fromJson[BranchProtection].flatMap(_.settings.toJsonAST)
        }
        val expected = names.map(name => name -> Right(Json.Obj(name -> distinctValue(name))))

        assertTrue(actual == expected)
      },
      test("create and edit options round-trip via JsonCodec") {
        val emptyCreate = CreateBranchProtectionOption()
        val namedCreate = CreateBranchProtectionOption(branchName = Some("release/*"), ruleName = Some("release"))
        val fullCreate = CreateBranchProtectionOption(settings, Some("main"), Some("main rule"))
        val emptyEdit = EditBranchProtectionOption()
        val fullEdit = EditBranchProtectionOption(settings)
        val createBatch = List(
          CreateBranchProtectionOption(BranchProtectionSettings(priority = Some(0L))),
          CreateBranchProtectionOption(
            BranchProtectionSettings(requiredApprovals = Some(2L)),
            branchName = Some("main"),
            ruleName = Some("main rule")
          )
        )
        val withNullAndUnknown = """{"priority":1,"branch_name":null,"rule_name":"r","unknown":{"nested":[1,2]}}"""

        assertTrue(
          emptyCreate.toJson == "{}",
          emptyCreate.toJson.fromJson[CreateBranchProtectionOption] == Right(emptyCreate),
          namedCreate.toJson == namedCreate.toJsonBody,
          namedCreate.toJson.fromJson[CreateBranchProtectionOption] == Right(namedCreate),
          fullCreate.toJson == fullCreate.toJsonBody,
          fullCreate.toJson.fromJson[CreateBranchProtectionOption] == Right(fullCreate),
          fullCreate.toJsonPretty.fromJson[CreateBranchProtectionOption] == Right(fullCreate),
          CreateBranchProtectionOption(branchName = Some("main")).toJsonPretty.fromJson[CreateBranchProtectionOption] ==
            Right(CreateBranchProtectionOption(branchName = Some("main"))),
          createBatch.toJson.fromJson[List[CreateBranchProtectionOption]] == Right(createBatch),
          withNullAndUnknown.fromJson[CreateBranchProtectionOption] ==
            Right(CreateBranchProtectionOption(BranchProtectionSettings(priority = Some(1L)), ruleName = Some("r"))),
          """{"branch_name":123}""".fromJson[CreateBranchProtectionOption].isLeft,
          """{"priority":0,"rule_name":false}""".fromJson[CreateBranchProtectionOption].isLeft,
          emptyEdit.toJson == "{}",
          emptyEdit.toJson.fromJson[EditBranchProtectionOption] == Right(emptyEdit),
          fullEdit.toJson == fullEdit.toJsonBody,
          fullEdit.toJson == settings.toJson,
          fullEdit.toJson.fromJson[EditBranchProtectionOption] == Right(fullEdit)
        )
      },
      test("priority request uses the documented ids field") {
        val body = UpdateBranchProtectionPriorities(List(2L, 1L))
        val json = """{"ids":[2,1]}"""
        assertTrue(body.toJson == json, json.fromJson[UpdateBranchProtectionPriorities] == Right(body))
      }
    )
