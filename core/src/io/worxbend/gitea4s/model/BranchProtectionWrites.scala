package io.worxbend.gitea4s.model

import zio.Chunk
import zio.json.*
import zio.json.ast.Json
import zio.json.internal.Write

/** Fields shared by the create and edit contracts; absent values are omitted on the wire. */
final case class BranchProtectionSettings(
    @jsonField("approvals_whitelist_teams") approvalsWhitelistTeams: Option[List[String]] = None,
    @jsonField("approvals_whitelist_username") approvalsWhitelistUsernames: Option[List[String]] = None,
    @jsonField("block_admin_merge_override") blockAdminMergeOverride: Option[Boolean] = None,
    @jsonField("block_on_official_review_requests") blockOnOfficialReviewRequests: Option[Boolean] = None,
    @jsonField("block_on_outdated_branch") blockOnOutdatedBranch: Option[Boolean] = None,
    @jsonField("block_on_rejected_reviews") blockOnRejectedReviews: Option[Boolean] = None,
    @jsonField("bypass_allowlist_teams") bypassAllowlistTeams: Option[List[String]] = None,
    @jsonField("bypass_allowlist_usernames") bypassAllowlistUsernames: Option[List[String]] = None,
    @jsonField("dismiss_stale_approvals") dismissStaleApprovals: Option[Boolean] = None,
    @jsonField("enable_approvals_whitelist") enableApprovalsWhitelist: Option[Boolean] = None,
    @jsonField("enable_bypass_allowlist") enableBypassAllowlist: Option[Boolean] = None,
    @jsonField("enable_force_push") enableForcePush: Option[Boolean] = None,
    @jsonField("enable_force_push_allowlist") enableForcePushAllowlist: Option[Boolean] = None,
    @jsonField("enable_merge_whitelist") enableMergeWhitelist: Option[Boolean] = None,
    @jsonField("enable_push") enablePush: Option[Boolean] = None,
    @jsonField("enable_push_whitelist") enablePushWhitelist: Option[Boolean] = None,
    @jsonField("enable_status_check") enableStatusCheck: Option[Boolean] = None,
    @jsonField("force_push_allowlist_deploy_keys") forcePushAllowlistDeployKeys: Option[Boolean] = None,
    @jsonField("force_push_allowlist_teams") forcePushAllowlistTeams: Option[List[String]] = None,
    @jsonField("force_push_allowlist_usernames") forcePushAllowlistUsernames: Option[List[String]] = None,
    @jsonField("ignore_stale_approvals") ignoreStaleApprovals: Option[Boolean] = None,
    @jsonField("merge_whitelist_teams") mergeWhitelistTeams: Option[List[String]] = None,
    @jsonField("merge_whitelist_usernames") mergeWhitelistUsernames: Option[List[String]] = None,
    priority: Option[Long] = None,
    @jsonField("protected_file_patterns") protectedFilePatterns: Option[String] = None,
    @jsonField("push_whitelist_deploy_keys") pushWhitelistDeployKeys: Option[Boolean] = None,
    @jsonField("push_whitelist_teams") pushWhitelistTeams: Option[List[String]] = None,
    @jsonField("push_whitelist_usernames") pushWhitelistUsernames: Option[List[String]] = None,
    @jsonField("require_signed_commits") requireSignedCommits: Option[Boolean] = None,
    @jsonField("required_approvals") requiredApprovals: Option[Long] = None,
    @jsonField("status_check_contexts") statusCheckContexts: Option[List[String]] = None,
    @jsonField("unprotected_file_patterns") unprotectedFilePatterns: Option[String] = None
)

object BranchProtectionSettings:
  given JsonCodec[BranchProtectionSettings] = DeriveJsonCodec.gen[BranchProtectionSettings]

/** Flattens the shared settings into the create payload. */
final case class CreateBranchProtectionOption(
    settings: BranchProtectionSettings = BranchProtectionSettings(),
    branchName: Option[String] = None,
    ruleName: Option[String] = None
):
  def toJsonBody: String = this.toJson

object CreateBranchProtectionOption:
  private val settingsCodec: JsonCodec[BranchProtectionSettings] = summon[JsonCodec[BranchProtectionSettings]]

  private val encoder: JsonEncoder[CreateBranchProtectionOption] = new JsonEncoder[CreateBranchProtectionOption]:
    override def unsafeEncode(option: CreateBranchProtectionOption, indent: Option[Int], out: Write): Unit =
      if option.branchName.isEmpty && option.ruleName.isEmpty then
        settingsCodec.encoder.unsafeEncode(option.settings, indent, out)
      else
        val hasSettingsFields = writeObjectOpen(option.settings, indent, out)
        val nextIndent = JsonEncoder.bump(indent)
        option.branchName.foreach { branch =>
          if hasSettingsFields then out.write(',')
          writeStringField("branch_name", branch, nextIndent, out)
        }
        option.ruleName.foreach { rule =>
          if hasSettingsFields || option.branchName.isDefined then out.write(',')
          writeStringField("rule_name", rule, nextIndent, out)
        }
        if indent.isDefined then JsonEncoder.pad(indent, out)
        out.write('}')

  private val decoder: JsonDecoder[CreateBranchProtectionOption] =
    summon[JsonDecoder[Json]].mapOrFail {
      case jsonObject @ Json.Obj(fields) =>
        for
          settings <- settingsCodec.decoder.fromJsonAST(jsonObject)
          branchName <- extractOptionalString(fields, "branch_name")
          ruleName <- extractOptionalString(fields, "rule_name")
        yield CreateBranchProtectionOption(settings, branchName, ruleName)
      case _ =>
        Left("CreateBranchProtectionOption must be a JSON object")
    }

  private def writeObjectOpen(settings: BranchProtectionSettings, indent: Option[Int], out: Write): Boolean =
    if settings == BranchProtectionSettings() then
      out.write('{')
      false
    else
      val settingsJson = settingsCodec.encoder.encodeJson(settings, indent).toString
      val closeIndex =
        if indent.isDefined then
          val newlineIdx = settingsJson.lastIndexOf('\n')
          if newlineIdx >= 0 then newlineIdx else settingsJson.length - 1
        else settingsJson.length - 1
      out.write(settingsJson.substring(0, closeIndex))
      true

  private def writeStringField(name: String, text: String, indent: Option[Int], out: Write): Unit =
    if indent.isDefined then JsonEncoder.pad(indent, out)
    out.write('"')
    out.write(name)
    out.write(if indent.isDefined then "\" : " else "\":")
    JsonEncoder.string.unsafeEncode(text, indent, out)

  private def extractOptionalString(fields: Chunk[(String, Json)], key: String): Either[String, Option[String]] =
    fields.collect { case (`key`, json) => json }.lastOption match
      case None | Some(Json.Null) => Right(None)
      case Some(Json.Str(text)) => Right(Some(text))
      case Some(_) => Left(s"expected a string for '$key'")

  given JsonCodec[CreateBranchProtectionOption] = JsonCodec(encoder, decoder)

final case class EditBranchProtectionOption(settings: BranchProtectionSettings = BranchProtectionSettings()):
  def toJsonBody: String = this.toJson

object EditBranchProtectionOption:
  given JsonCodec[EditBranchProtectionOption] =
    summon[JsonCodec[BranchProtectionSettings]].transform(EditBranchProtectionOption.apply, _.settings)

final case class UpdateBranchProtectionPriorities(ids: List[Long])

object UpdateBranchProtectionPriorities:
  given JsonCodec[UpdateBranchProtectionPriorities] = DeriveJsonCodec.gen[UpdateBranchProtectionPriorities]
