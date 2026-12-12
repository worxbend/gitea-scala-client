# Changelog

All notable changes to this project will be documented in this file.

This project follows [Semantic Versioning](https://semver.org). The current
Gitea contract takes priority over compatibility with the previous client
release; version 2.0.0 communicates this breaking change. The
`api-snapshot/` files record the intended current JVM surface.

## Unreleased

- `CreateIssue` and `EditIssue` gain a trailing defaulted `projects: Option[List[Long]] = None` field while retaining 9-arg and 10-arg JVM compatibility bridges; `IssueListState` (`Open`, `Closed`, `All`) and a trailing defaulted `IssueListParams.listState: Option[IssueListState] = None` (with 12-arg JVM compatibility bridges) cover the `"all"` issue-list filter without breaking callers; `ReposApi.contents` adds concrete 2-arg and 3-arg default forwarding overloads. `GiteaObserver.logging` and `GiteaObserver.metrics` normalize HTTP method labels via `EndpointMethods.normalizeMethod`, and `GiteaObserver.metrics` delegates bounded tagged-handle caching to internal `GiteaMetricsCache` (`private[gitea4s]`), removing compiler-generated `GiteaObserver$` lambda/field bridge entries from the public snapshot.
- `IssueState.queryValue` returns the `state` query value, matching the other query enums; `GiteaRequests.issues` now reads it, and the wire output is unchanged. `GiteaRequests.withJsonBody` and `GiteaEndpoints` gain Scaladoc. The private `GiteaRequests$PageWindow` class (the resolved page and size) appears in the binary snapshot.
- `io.worxbend.gitea4s.http.GiteaRequestRunner` runs a `GiteaRequest` the way a client built from the same configuration does: `GiteaRequestRunner.fromConfig(config, backend).send(request)` applies the retry budget, observer and attempt timeout. Use it to send an idempotent write opted into retries with `copy(retryable = true)`. Generated `*Operations` Scaladoc now names the `GiteaClient` accessor serving each trait, points the write-retry opt-in at the runner and links the implementation policy; `GeneratedEndpoints` Scaladoc states that `GiteaEndpoints` catalogues every hand-written operation. Behaviour and generated requests are unchanged.
- `contract.CompareOutput.queryValue` returns the wire value, matching the other query enums; generated requests now read every enum query value through `queryValue`, and the wire output is unchanged. Internal `GiteaRequestExecutor.fromConfig(config, backend)` builds the executor a client uses; the public `GiteaRequestRunner` wraps it for running a write request opted into retries.
- Every `*Params` class, `NotificationStatusType`, `PullRequestUpdateStyle` and `PullRequestDiffType` now has Scaladoc naming the wire parameter, its encoding, what an absent value means and the paging default. The hand-written `*Api` traits link the retryable error set and state that interrupting an effect is not reported as a `GiteaError`.
- A non-2xx `Array[Byte]` response (`GiteaResponseMapper.decodeBytes`) now decodes up to four bytes per kept character of its error body, so multibyte text keeps the full `GiteaError.maxBodyChars` instead of about a third of it, matching `backend-zio` downloads.
- `GiteaConfig.toString` and `GiteaDownloadRequest.toString` replace every query value in the URL with `***`, so a `?access_token=` query no longer reaches logs; keys, userinfo stripping and the real `baseUrl`/`uri` are unchanged. Both config readers and `GiteaConfig.validated` reject a `userAgent` or `otp` with a character outside ISO-8859-1, which both backends already refused on every request; the error names the setting, never the value. Basic-auth credentials are unaffected. A HOCON parse failure reports `String: 5` instead of `String: 5:5`, and an unresolved `${VAR}` substitution keeps Typesafe Config's message naming the variable instead of a generic parse failure. The OkHttp backend, `GiteaConfig.defaultMaxRetries` and the README note that OkHttp's own `retryOnConnectionFailure` may resend a write; pass a client with it off to `usingClient` for strict at-most-once writes. Internal `GiteaConfigParsing.rawHeaderSafe` and `redactedForDisplay` (`private[gitea4s]`) back these.
- `GiteaError.maxBodyChars` (8192) names the cap on server text kept in an error `body` and lifted `message`; the response mapper and `backend-zio` downloads read it instead of their own literals. `BranchProtection.settings` returns the rule's 32 configurable fields as a `BranchProtectionSettings`, for editing a fetched rule. `GiteaRequests.withJsonBody` now applies the OTP redirect policy like every other builder: with an OTP set, the request no longer follows redirects. Internal `decodeUnitAt` and `decodeStringAt` also require a 2xx, as `decodeJsonAt` does; every caller already passes 2xx statuses.
- `client.actions` gains `adminRunnerRegistrationToken`, `orgRunnerRegistrationToken(org)`, `repoRunnerRegistrationToken(owner, repo)` and `userRunnerRegistrationToken`, with matching `GeneratedActionsRequests` builders. Each sends the same request as its `*CreateRunnerRegistrationToken` counterpart and returns the new `contract.RunnerRegistrationToken(token)` that Gitea answers with, instead of `Unit`. The token model's `toString` is redacted, and a body that fails to decode is replaced with `<redacted>` on the `DecodeError`. The existing `*CreateRunnerRegistrationToken` methods are unchanged.
- Generated `*Operations` methods carry `@param` Scaladoc from the spec. Contract models document their required fields, and `GeneratedEndpoints` and `GeneratedEndpoints.all` document that the hand-written exceptional operations are not included.
- `GiteaError.statusCode` returns the HTTP status behind an error (`Some(429)` for `RateLimited`, `Some(status)` for `ServerError`, `None` for `DecodeError` and `TransportError`), so callers no longer match every case to read it.
- `Page.isLastPage` names the stop rule pagination uses: no next page is reported, or the page is empty even when `hasNext` is `true`.
- `LanguageStatistics` rejects a fractional byte count such as `1.5` with "must be a JSON integer" instead of "must fit in a 64-bit integer"; the fit message is now kept for range overflow only.
- `Auth` cases, `EditIssue`, `AddTimeOption` and `MergePullRequestOption` carry Scaladoc on the `Authorization` header each case sends, omitted `None` fields, clearing a deadline, time units, and decode-only aliases.
- Generated requests whose success body is or lists a secret-bearing model (`AccessToken`, `OAuth2Application`, `Hook`) replace the body kept on a `DecodeError` with `<redacted>`, so a malformed response cannot copy a token or `client_secret` into a logged error; the decode message and status errors are unchanged. Internal `GiteaResponseMapper.decodeJsonAtRedacted` (`private[gitea4s]`) backs it.
- `Page.hasNext` no longer reports another page for a `page` below 1 when `x-total-count` shows the reply already holds the whole collection; `Page.page` still reports the page the caller asked for.
- Generated query enums (`AdminHookType`, `PackageType`, `IssueSearchState`, `IssueSearchType`, `contract.NotificationSubjectType`) gain `queryValue`, matching the hand-written query enums; `value` is unchanged. Each carries Scaladoc naming the query parameter and operation it fills. Generated `*Operations` Scaladoc names the retryable failures, the write opt-in and interruption behaviour, and which statuses give `None` for an `Option` result.
- `GiteaConfig.defaultUserAgent` names the `User-Agent` value (`gitea4s`) that `GiteaConfig.default` sends. `backend-zio` downloads anchor a 429 `Retry-After` delay to ZIO's `Clock` instead of `Instant.now()`, so `TestClock` drives it; live behaviour is unchanged.
- `ZioGiteaBackend.downloadsUsingClient(httpClient)` reads `GiteaConfig` from the environment, like `usingClient(httpClient)`; the two-argument overload delegates to it. Both borrowed-client layers (`usingClient`, `downloadsUsingClient`) now die when built if the caller's `HttpClient` does not use `HttpClient.Redirect.NEVER`, because a client that follows redirects itself would forward `X-Gitea-OTP` to the redirect target. `ZioGiteaBackend`, the `withToken`/`withBasic`/`anonymous` layers of both backends, and the `GiteaDownloads` methods carry Scaladoc.
- `GiteaObserver.++` returns the other observer when either side is `GiteaObserver.noop`, so `noop ++ noop` keeps the executor's no-observer short-circuit.
- `GiteaConfig.validated` applies the environment and HOCON readers' checks (HTTP(S) base URL with a host, timeout range, positive `pageSize`, non-negative `maxRetries`, no control characters in credentials, `userAgent` or `otp`) to a config built in code, reporting the first breach as `GiteaConfigError.InvalidConfig` named by field. The constructor and `with*` methods still accept any value. `GiteaConfig`, its factories and layers now carry Scaladoc. Internal `GiteaConfig.Typesafe.settingKeys` and `GiteaConfigParsing.baseUrlRequirement`, `isHttpBaseUrl` and `validate` (all `private[gitea4s]`) back the HOCON near-miss key guard and the shared checks.
- Internal `GiteaResponseMapper.decodeJsonAt` overload taking a `Set[StatusCode]` and `decodeOptionalJsonAt` (both `private[gitea4s]`) replace the inline multi-status decoders in generated request builders; accepted statuses and error mapping are unchanged. Generated contract-model Scaladoc lists each closed-set field's allowed values and notes when a model encodes as a bare JSON value. A new generated `GeneratedRequiredFieldsSpec` pins rejection of missing or null required fields.
- `GiteaConfig.attemptTimeoutCeiling` publishes the five-minute per-attempt ceiling; `backend-okhttp` uses it instead of an internal client symbol. `GiteaConfig.fromEnvironment` reads the environment through `zio.System`, so `TestSystem` can drive it; live behaviour is unchanged.
- `AddTimeOption.seconds` and `TrackedTime.seconds` name a duration whose JSON field stays `time`.
- Internal `GiteaResponseMapper` helpers `decodeUnitAt`, `decodeStringAt`, and `toError`/`retryAt` overloads taking an explicit `Instant`; `GiteaRequests.redirectPolicy` is shared with `backend-zio` downloads. All are `private[gitea4s]`.
- Internal `CredentialHeaders`, `GiteaConfigParsing`, `GiteaConfigEnvReader`, and `GiteaConfigTypesafeReader` split the config readers out of `GiteaConfig`; `Accept` and `GiteaConfigError` move to their own files unchanged. All new objects are `private[gitea4s]`.
- Contract models `AccessToken`, `CreateOrUpdateSecretOption`, `CreateHookOption`, `EditHookOption`, `Hook`, and `CreateHookOptionConfig` render as `Name(<redacted>)` in `toString`, so tokens, secret values, and hook authorization headers stay out of logs. JSON, `copy`, and equality are unchanged; the API snapshot only reorders their `toString` member.
- Internal `GiteaRequests.binaryGet` (`private[gitea4s]`) builds the binary GET once for the buffered builders and `backend-zio` downloads; the request sent is unchanged.
- Generated `*Operations` trait methods carry one-line Scaladoc from the Gitea spec summary.
- Internal `GiteaResponseMapper.decodeJsonUnlessNoContent` (`private[gitea4s]`): `issueComment` and `editIssueComment` report Gitea's 204 for a non-plain comment as a named `DecodeError` instead of an empty-body decode failure.
- `GiteaConfig.toString` and `GiteaDownloadRequest.toString` omit userinfo (`user:password@`) from the base URL and request URI; the values sent on the wire are unchanged. The HOCON near-miss key guard lowercases with `Locale.ROOT`. Internal `GiteaConfigParsing.IntRequirement` and `GiteaConfigParsing.stripUserInfo` (object is `private[gitea4s]`) back both config readers.
- `GiteaError` messages fall back to `HTTP <code>` when the body, `message` header, and status text are all blank; `Retry-After` also accepts the rfc850 and asctime HTTP-date forms; attachment file names percent-encode control characters; `GiteaRequest.isReadOnly` returns `false` instead of throwing for a malformed verb.
- Attachment file names also percent-encode double quotes, so a name cannot close `filename="..."` early. Endpoint verbs are trimmed the same way for request building and `isReadOnly`. A malformed trailing Link value no longer hides an earlier `rel="next"`.
- `OkHttpGiteaBackend.usingClient` turns OkHttp's own redirect following off on the derived client, so sttp's redirect handling (and the OTP redirect policy) decides every 3xx; the caller's client is not mutated. An out-of-range timeout on a borrowed client now surfaces as a layer defect. The proxy authenticator gives up on a second 407 instead of resending rejected credentials; internal `OkHttpGiteaBackend.proxyAuthenticator` is `private[okhttp]`. Backend factories document client ownership.
- `GITEA_TIMEOUT` and HOCON `gitea4s.timeout` must lie between 1ms and `Int.MaxValue` milliseconds (about 24 days); values outside that range, which the JDK and OkHttp backends cannot apply, are rejected at load time with the usual config error.
- The executor anchors a relative `Retry-After` delay to ZIO's `Clock` instead of the wall clock, so a non-live clock waits the stated delay rather than the 60 s cap; `GiteaResponseMapper.toError` still anchors to `Instant.now()`. Internal `GiteaResponseMapper.retryAtFromHeaders` (`private[gitea4s]`) reads the reset time from any response's headers.
- Attachment file names also percent-encode backslashes (`%5C`), so a trailing `\` cannot escape the closing quote of `filename="..."`.
- `IssuesApi.createComment(owner, repo, index, body)` names the write that the `comment` overload with a body performs; both `comment` overloads, the 204/404 boolean checks (`isAssignee`, `isCollaborator`, `isMerged`), and the test-double-only implementation policy for `GiteaClient` and the `api` traits are now documented.
- `LanguageStatistics` rejects counts such as `1e2147483647` with the usual decode error instead of an `ArithmeticException` defect; `0e100` still decodes as `0`.
- `GiteaError.TransportError.message` falls back to the cause's class name when its message is blank, not only when it is null. The `GiteaError.message` Scaladoc now warns that 4xx and transport messages are unsanitised server or exception text that can span lines.
- `AttachmentUpload.toString` renders `AttachmentUpload(<fileName>, <n> bytes)` instead of every byte; fields, equality, and `copy` are unchanged; the API snapshot only reorders its `toString` member.

## 2.0.0 — 2026-10-15

### Breaking changes

- Publish all four libraries under `com.worxbend`, replacing `io.worxbend` Maven
  coordinates. Scala packages remain `io.worxbend.gitea4s`.
- Release the complete current Gitea 1.27.3 contract. Recompile consumers and
  update calls that used the previous client surface.

### Publishing

- Publish signed artifacts to Maven Central and GitHub Packages from the same
  validated release tag, then verify every uploaded POM and jar.

Request telemetry now counts transport failures as attempts. Rate-limit parsing
rejects signed retry delays and falls back between reset headers only after
validating their timestamps. Download credential redaction is independent of
the default locale. Page codec caching enforces its size bound during concurrent
inserts, and pagination fails explicitly instead of wrapping beyond the maximum
supported page number.
Pagination also recognizes multiple Link headers, unquoted relations, and
quoted relation lists while ignoring separators inside URL targets and titles.

The source tree now covers all 482 operation IDs in the vendored v1.27.3
contract. Typed methods for the remaining 312 operations are available from
the ordinary `GiteaClient` namespaces; 222 full-schema DTOs live in
`model.contract`. The generator in `tools/generate_contract.py` produces
operation builders, typed facades, DTOs, contract audits, wire tests, and
reference documentation. Multipart attachments and binary artifact/job-log
downloads have dedicated builders. These additions first ship in `2.0.0`;
they are absent from the `1.0.0` artifacts.

The first full-coverage batch adds all eleven operations introduced in Gitea
1.27.3: current-token metadata and revocation, issue/repository assignee
operations, bulk deletion of organization repositories, pull-review comment
replies, and workflow runs and attempt jobs. Use
`GiteaClient.fromBackend` to access these typed namespaces. The token deletion and bulk
repository deletion decoders accept only the documented success statuses.
The next repository lifecycle batch adds typed repository creation (current
user and both organization routes), edit, deletion, fork, branch creation and
deletion, and ownership transfer request/accept/reject. Destructive writes
accept only their documented success statuses; mirror credentials in
`EditRepoOption.toString` are redacted.
The subsequent branch and Git-hook batch adds typed branch read/update/rename
and Git-hook list/get/edit/delete. Branch writes require the documented 204
status. Tag-protection creation, edit, and deletion now have typed request
bodies and status-checked responses.
Branch-protection create/edit/delete and priority reorder now use typed bodies.
`BranchProtection` and its ordinary list/detail reads include the new bypass
allowlist fields. Version-suffixed client facades and the old-release JVM guard
have been removed; use `GiteaClient` directly. The four public `/settings`
routes now have typed responses on `client.settings`. The remaining 312
operations are included in the full-contract change described above.

This release changes the client API to represent the current Gitea contract;
callers relying on earlier client binaries must recompile and may need to
update their code. Read the notes below before upgrading.

The API target is now Gitea 1.27.3. Its tagged Swagger contract is vendored as
`gitea-v1.27.3.yaml`; the 1.26.2 document and `ApiReference.gitea1262` remain
available. All 130 implemented operations retain their method and path. The
optional branch-list `q` is available through new request-builder and
`ReposApi.branches` overloads; the existing unfiltered stream is unchanged.
Merge-request JSON now uses the lowercase field names declared by 1.27.3;
decoding still accepts the previous capitalized names. Added optional response
fields across the older models still need a full schema audit.

**The three-argument JVM constructors, `apply`, and `copy` from `1.0.0` are
restored** for `UserSearchParams` and `RequestEvent`. Adding defaulted fields
had replaced these methods with wider-arity versions, so pre-compiled callers
would have failed with `NoSuchMethodError`. The restored constructors and
`apply` methods use the new fields' defaults; the restored `copy` methods
retain their receiver's new fields. Focused tests assert the old JVM methods
exist and produce those values. This addresses those known linkage breaks;
`compatibility.check` compares against the checked-in, refreshed snapshot,
not independently against the released `1.0.0` jars. `Auth`'s per-case
`toString` moved onto the `Auth` parent class, which callers still reach through
normal virtual dispatch.

All four modules gained `api-snapshot/` entries, and every entry is an addition:
`GiteaError.message` and the lenient enum decoders in `core`, two environment
variable names in `client`, and test seams in the two backends. Nothing was
re-typed and no signature moved, so code compiled against `1.0.0` keeps
compiling — the recompile note above is about the widened case classes, not
these.

A few entries were removed, all of them `private`/`private[gitea4s]` members
that no Scala code outside the library could name — they appear in the snapshot
only because that tool reads bytecode, where Scala's qualified-private is not
enforced: `GiteaRequest$StringImpl`, and `GiteaConfig.headersAccepting(String)`
with the three loose `applicationJson`/`octetStream`/`textPlain` constants it
matched against, replaced by the closed `Accept` type.

### Security

- **Publishing workflows verify the version they are shipping.** `release.yml`
  validated only the *shape* of a `v*` tag, so tagging `v2.0.0` while
  `build.mill` still said `1.0.0` published 1.0.0 jars under a v2.0.0 release
  and reported success. `publish-central.yml` — whose output is immutable —
  could be dispatched against any ref and would publish it. Both now require the
  tag and `Versions.library` to agree, and Central additionally requires the
  commit to carry that tag.

- **Secrets no longer travel in process arguments.** The Central publish passed
  `--password` and a `--gpgArgs` string containing `--passphrase=`, both
  readable via `/proc/<pid>/cmdline` and `ps`. Mill already reads all four
  credentials from the environment; the flags were redundant as well as leaky.

- **Control characters in credentials are rejected at parse time.** `fromEnv`
  and the HOCON readers trimmed surrounding whitespace but accepted a CR or LF
  *inside* `token`, `username`, `password`, `user-agent` or `otp`. Such a value
  parsed cleanly and then failed on the first request — as an untyped
  `IllegalArgumentException` from the JDK that quoted the credential back, after
  the request had already been retried — and on a backend that does not
  validate header values it is header injection. These five settings now fail
  with a typed `GiteaConfigError` naming the setting (never the value).
  `GiteaConfig.withToken` and `Auth.Token(...)` build a config directly and are
  not covered.

- **`GiteaError.message` is bounded like the body it comes from.**
  `GiteaResponseMapper` capped the response body it kept on an error at 8 KiB so
  a failed request could not put a multi-megabyte payload into a log line, but
  lifted `message` out of that same untrusted body with no cap at all. A
  response of `{"message": "<4 MB>"}` defeated the ceiling entirely. Both fields
  are now capped.

- **Credentials no longer appear in `toString`.** `Auth`, `GiteaConfig` and
  `GiteaDownloadRequest` used the `toString` the compiler generates for a case
  class or enum case, so `Auth.Token("ghp_…").toString` printed the token in
  full and `s"starting with $config"` printed it along with the one-time
  password. All three now redact. Read the fields directly when you need the
  real values.
- **Credentials read from the environment are trimmed.** `GITEA_TOKEN` and
  friends were tested for emptiness after trimming but returned untrimmed, so a
  secret read out of a file kept its trailing newline. With a token, the JDK
  rejected the resulting header with an `IllegalArgumentException` that quoted
  the credential — and that failure was classified retryable, so it repeated.
  With basic auth it was quieter and worse: the newline base64-encoded into a
  valid header and the server simply answered 401 forever.
- **Userinfo is stripped from the configured base URL.** A `GITEA_URL` of
  `https://user:secret@gitea.example` was stored whole, and sttp renders the
  authority into every exception message, so a connection failure surfaced the
  password. Nothing ever transmitted those credentials, so stripping them
  changes no request.
- **HOCON parse failures no longer echo the source text.** A syntax error
  quoted the offending input, which is frequently adjacent to the token — a
  missing `=` after `token` put the token into the message. Parse failures now
  report the origin and line number instead. Type errors were already safe and
  are unchanged.
- **Server-supplied retry delays are bounded.** A 429 carrying
  `x-ratelimit-reset` was believed unconditionally. A proxy that reports the
  reset in milliseconds sends a value that is a valid epoch *second* tens of
  thousands of years out, which parked the fiber indefinitely. The wait is now
  capped at 60 seconds, so a remote header can no longer override your timeout.
  The instant itself is still reported on `GiteaError.RateLimited.resetAt`
  exactly as the server sent it — deciding how long to wait is the client's
  job, and a decoder has no clock to judge "how far ahead" with.
- **JSON responses have a size ceiling.** sttp's default is unlimited, and
  `readTimeout` does not help because a body that arrives steadily never trips
  it. JSON and diff/patch responses are now capped at 32 MiB. The buffered
  binary downloads (`repos.rawFile`, `repos.mediaFile`, `repos.archive`) are
  deliberately left uncapped, because an archive larger than any sensible
  ceiling is ordinary; use `backend-zio`'s streaming `GiteaDownloads` for those.
- **Error bodies retained on a `GiteaError` are truncated to 8 KiB.** A failing
  request could otherwise put a multi-megabyte payload into whatever log line
  the error reached.
- **`repos.checkCollaborator` and `pulls.isMerged` fail closed.** Any
  unexpected 2xx was read as an affirmative answer, so an identity-aware proxy
  whose session had lapsed could answer `200 OK` with an HTML login page and
  have it read as "yes, this user is a collaborator". Only 204 now means yes
  and only 404 means no; anything else is an error.
- **Redirects are not followed when an OTP is configured.** sttp strips
  `Authorization` on every redirect, so the API token was never forwarded, but
  `X-Gitea-OTP` is not in its sensitive-header set and would have been sent to
  whatever host a `Location` named. Configs that set `otp` now decline to
  follow redirects; configs without one are unaffected.

### Fixed

- The compatibility check now rejects missing v1.0.0 JVM signatures from the
  pinned release tag even if the working API snapshot is refreshed. The check
  still cannot independently verify published jars that are unavailable.

- **An unknown enum value no longer discards a whole page.** Every enum decoder
  rejected any string it did not list, and a page decodes as one `Chunk`, so a
  single unrecognised value failed the entire page and then the stream above it.
  Since Gitea adds enum members between minor versions, a server upgrade could
  start emptying a client's collections. Read positions now decode an unknown
  value as `None`; write positions stay strict.

- **HOCON `timeout = 30` meant 30 milliseconds.** Typesafe Config reads a
  unitless number in duration position as milliseconds, so that parsed cleanly
  and gave every request a 30ms budget, while the identical `GITEA_TIMEOUT=30`
  was rejected with a helpful message. The unitless form is now rejected in both
  readers. Settings spelled the environment's way (`maxRetries` for
  `max-retries`) were silently read by nobody, and are now rejected with the
  intended spelling; unrelated keys are still accepted.

- **A hanging observer could withhold a completed result.** `catchAllCause`
  covered an observer that fails, not one that never finishes — and the
  documented escape hatch, offering to a `Queue`, is exactly what suspends on a
  full queue. Callbacks are now abandoned after one second and their event
  dropped.

- **A stalled request is no longer retried into a much longer stall.** The
  five-minute end-to-end cap is applied per attempt, and an exhausted cap was
  classified as a retryable transport failure — so against the default
  `maxRetries = 3` a server that answered `200 OK` and then stopped sending held
  the caller for twenty minutes rather than five, across four attempts that
  could not have succeeded. An exhausted budget is now surfaced immediately.
  sttp's own timeouts stay retryable.

- **Streaming downloads had no stall backstop at all.** `GiteaDownloads` sends
  straight at the backend, bypassing the executor, with `readTimeout` as its
  only limit — and that value reaches the JDK as `HttpRequest.timeout`, which
  stops applying the moment response headers arrive. The path meant for the
  *largest* bodies was therefore the one that could hang forever. The stream now
  fails if five minutes pass with no data. The budget measures the gap between
  chunks, so a genuinely large archive is never cut off.

- **The OkHttp backend had no call timeout.** `ownedClient` set `connectTimeout`
  and `readTimeout` but left `callTimeout` at OkHttp's default of `0`, meaning
  no limit. `readTimeout` bounds one socket read, so a server emitting a byte
  every 29 seconds kept a call alive indefinitely — and because this backend
  cannot cancel an orphaned call, and OkHttp's dispatcher runs five requests per
  host and queues the rest unbounded, a handful of stuck calls stalled every
  request behind them. A borrowed client keeps a call timeout it already set.

- **Pagination silently dropped data when the server clamped the page size.**
  `hasNext` compared the page number against the page size that was *requested*
  rather than the number of items that actually arrived. Gitea clamps `limit` to
  its `MAX_RESPONSE_ITEMS` setting (50 by default), so with
  `GITEA_PAGE_SIZE=100` against a 200-item collection the stream ended after 100
  items with no error. Endpoints that send a `Link` header were protected by
  it; the ones that send only `X-Total-Count` — issue comments and repository
  topics among them — were not. The count is now taken from the response.
  Because that count is a lower bound on how much has been seen, a final
  partial page can read as "there may be more", so a stream may make one extra
  request that comes back empty and ends it. Responses carrying neither a
  `Link` header nor a total count are unchanged: with no evidence of a further
  page, the collection is treated as complete.
- **Streaming list methods ignored the requested start page.** Of the two paging
  fields on the public `*Params` types, `limit` reached the request while `page`
  was overwritten with 1 on every call. A caller resuming an interrupted crawl
  at page 7 started again at page 1 and re-emitted everything before it.
- **`Retry-After` is honoured.** The standard header for 429 and 503 — and the
  one nginx, HAProxy and Cloudflare actually send — was ignored entirely, so a
  rate-limited request was retried after about 100 ms, three times, all inside
  the window the proxy was trying to protect. Both the delay-seconds and
  HTTP-date forms are now understood, and `Retry-After` takes precedence over
  `x-ratelimit-reset`.
- **A total time budget bounds every attempt.** `GiteaConfig.timeout` reaches
  the JDK as `HttpRequest.timeout`, which is cancelled the moment response
  *headers* arrive, leaving the body untimed. A server that answered `200 OK`
  immediately and then dribbled the body one byte at a time hung the call
  forever. Each attempt is now capped at five minutes.
- **Observability no longer loses requests that die with a defect.**
  `Cause.failureOption` sees only typed failures, so a defect produced no event
  at all and the success and failure counters stopped summing to the real
  request count. Interruption still deliberately produces no event.
- **The latency histogram spans the configured timeout.** Its buckets topped out
  at 4096 ms against a 30-second default timeout, so every slow, retried or
  rate-limited call fell into the overflow bucket and p95/p99 read as 4096 ms
  whether the truth was five seconds or thirty.
- **`GiteaEndpoints` is audited in full.** The contract audit checked 57 of the
  130 declared endpoints and silently skipped any operation that was not
  registered, so a new endpoint with a wrong path, operation id or parameter
  list could ship green. Every endpoint is now audited, and an unregistered one
  fails the build.
- **The API compatibility check catches orphaned baselines.** It only iterated
  the generated snapshots, so a baseline whose module had been dropped was never
  compared and the check passed while a published artifact went unverified.

### Changed

- **Idempotent requests are now retried by default** (`maxRetries` moves from
  `0` to `3`). Only GET and HEAD are ever retried, so this cannot duplicate a
  write, and delays are jittered, capped and `Retry-After`-aware. **This can
  affect your tests:** a suite that stubs a 5xx or 429 and runs under zio-test's
  `TestClock` will now block, because the retry sleeps on a clock the test never
  advances. Either set `maxRetries = 0` on the config your tests use — the
  recommended fix, since those tests are usually about request building rather
  than retry policy — or advance the test clock. Set
  `GITEA_MAX_RETRIES=0`, `gitea4s.max-retries = 0`, or
  `config.withMaxRetries(0)` to restore the old behaviour everywhere.
- **The jars now require Java 21.** `-release 21` is enforced, moving the
  class-file major version from 61 to 65. Java 21 has always been the
  documented baseline; the previous jars happened to load on 17 through 20 and
  no longer will.
- **`client` no longer depends on `com.softwaremill.sttp.client4::zio-json`.**
  It was declared but unused — the decode path goes through this library's own
  mapper — and it appeared in the published POM of every consumer. zio-json
  itself is unaffected; it comes from `core`. Declare the sttp integration
  yourself if you were relying on it arriving transitively.

### Added

- **`GiteaError.message`** on the sealed trait, so an error can be logged or
  displayed without a thirteen-case match. The four cases that carried no
  message field derive one. Additive: no constructor, `apply`, `copy` or
  `unapply` changes.

- **`GITEA_USER_AGENT` and `GITEA_OTP`**, so the environment reader accepts the
  same settings as the HOCON reader. Both go through the same
  control-character guard as the credentials. Note that `X-Gitea-OTP` is
  time-based, so a fixed value suits a short-lived command rather than a
  long-running process.

- **`GiteaConfig` builder methods.** `withBaseUrl`, `withAuth`, `withTimeout`,
  `withPageSize`, `withUserAgent`, `withOtp`, `withMaxRetries` and
  `withObserver`. `copy` still works; the builders exist so that configuration
  options can be added in future minor releases without the case class's
  generated `apply`/`copy`/`unapply` arity becoming a compatibility problem.
- **`RequestEvent` reports the HTTP status and the attempt count.** `status` is
  the status of the last response, absent when no response arrived at all;
  `attempts` is how many HTTP requests were actually issued, and `retried` is
  the convenience predicate. `GiteaObserver.metrics` gains a
  `gitea4s_request_attempts_total` counter, which read against
  `gitea4s_requests_total` gives the retry amplification. Both fields have
  defaults, so existing construction sites keep compiling — but as with
  `UserSearchParams`, the generated `apply`/`copy`/constructor arity changes;
  three-argument JVM overloads are retained for pre-compiled callers.
- **`UserSearchParams.uid`.** The endpoint has always declared this query
  parameter; the params type was the only one in `http/` that did not match its
  endpoint, leaving no way to look a user up by numeric id. It is the last
  field, so existing positional constructions keep compiling. The former
  three-argument JVM overloads are retained for pre-compiled callers.
- **More distribution channels.** Besides Maven Central, the four modules are now
  published to GitHub Packages and attached as jars to each GitHub Release by the
  new `Release` workflow (`.github/workflows/release.yml`, triggered on `v*`
  tags), and can be built on demand through JitPack via `jitpack.yml`. See the
  "Distribution channels" table in `README.md`.

### Performance

- **List responses decode directly into `Chunk`.** They were decoded into a
  `List` and then copied, so every item cost a cons cell and a second traversal
  on every page of every stream.
- **Request headers are derived once per config** rather than rebuilt per
  request. For basic auth this also stops a fresh cleartext `username:password`
  string and its backing byte array being left on the heap by every call.
- **The `Page` codec is no longer re-derived on every summon.** Because it takes
  a type parameter the compiler could not cache it in a lazy val, so it compiled
  to a plain method carrying 58 allocations — magnolia metadata, the field-name
  arrays and 34 list cells — that ran again for each element of
  `pages.map(_.toJson)`. It is now memoised against the element codec, with a
  cap so that a caller whose own `given` builds a fresh codec per summon cannot
  grow the cache without limit.

## 1.0.0 - 2026-06-27

First stable release. The public API of `gitea4s-core`, `gitea4s-client`,
`gitea4s-backend-zio`, and `gitea4s-backend-okhttp` is now covered by the
semantic-versioning guarantee above. Notable work since the pre-1.0 line:

### Changed

- **Breaking: reshaped `GiteaClient` into resource namespaces.** Operations are
  now reached through `client.repos`, `client.issues`, `client.pulls`,
  `client.releases`, `client.notifications`, `client.users`, and `client.orgs`
  instead of being mixed flat onto `GiteaClient`. For example, `client.me`
  becomes `client.users.me`, `client.list(owner, params)` becomes
  `client.repos.list(owner, params)`, and `client.create(...)` becomes
  `client.issues.create(...)`. This removes the cross-resource method-name
  collisions (`get`/`list`) that previously blocked default arguments, and the
  `SttpGiteaClient` god-object is now split into one `Sttp*Api` impl per
  namespace sharing a single request executor. `ReposApi.list` regains its
  `RepoListParams` default argument.
- **Breaking: dropped redundant method-name prefixes now that operations are
  namespaced.** Within `client.pulls`, `client.releases`, and
  `client.notifications` the methods no longer echo their resource. Examples:
  `pulls.createPullRequest` → `pulls.create`, `pulls.mergePullRequest` →
  `pulls.merge`, `pulls.pullRequestReviews` → `pulls.reviews`,
  `pulls.pullRequests` → `pulls.list`, `releases.releases` → `releases.list`,
  `releases.latestRelease` → `releases.latest`, `releases.releaseByTag` →
  `releases.byTag`, `notifications.notificationThreads` → `notifications.list`,
  and `notifications.unreadNotificationCount` → `notifications.unreadCount`.
  Method signatures are unchanged.
- **Relicensed from GPL-2.0-only to Apache-2.0** (`LICENSE` and generated POM
  metadata) to make the library freely depended upon. No code changes.
- Reworked documentation: `README.md` slimmed to a user guide, with build,
  testing, and API-design conventions moved to a new `CONTRIBUTING.md`. Added a
  forward-looking `PLAN.md` roadmap (replacing the prior changelog-style plan).

### Removed

- Stray empty marker files and directories (`core/.hiden`, `http-client/`,
  `util/`).

### Fixed

- Pagination now stops after an empty page even if the response still advertises
  a next page, so a missing or misleading `rel="next"`/total-count header can no
  longer cause a trailing empty fetch or an unbounded loop.

### Added

- Streaming binary downloads on `backend-zio` through a new `GiteaDownloads`
  service (`rawFile`/`mediaFile`/`archive`), returning
  `ZStream[Any, GiteaError, Byte]` so large files and archives are streamed
  lazily instead of buffered into a `Chunk[Byte]`. Obtained via
  `ZioGiteaBackend.downloads` / `downloadsConfigured` / `downloadsUsingClient`.
  Requires a `ZioStreams` backend (backend-zio only; OkHttp keeps the buffered
  `GiteaClient` methods). Streaming downloads are not retried. The shared request
  shape is exposed in the client module as `GiteaDownloadRequest` plus
  `GiteaRequests.rawFileDownload`/`mediaFileDownload`/`archiveDownload`.
- Observability seam: a `GiteaObserver` hook (in
  `io.worxbend.gitea4s.observability`) invoked after every request with the
  endpoint, total duration (including retries), and success/failure outcome.
  Set it through `GiteaConfig.copy(observer = ...)`. Built-ins: `noop` (default,
  fully short-circuited so zero overhead), `logging` (per-request ZIO log lines;
  error type only, never bodies/credentials), and `metrics` (a
  `gitea4s_requests_total` counter and `gitea4s_request_duration_ms` histogram
  tagged by method/operation/outcome). Observers compose with `++` and a
  defecting observer can never break the underlying request.
- Mill-built Scala 3 rewrite under the `io.worxbend.gitea4s` package root.
- Typed core models, zio-json codecs, and the `GiteaError` ADT.
- Read-only ZIO client APIs for users, organizations, repositories, issues,
  releases, pull requests, and notifications.
- Read-only repository collaborator APIs for
  `GET /repos/{owner}/{repo}/collaborators`
  (`repoListCollaborators`),
  `GET /repos/{owner}/{repo}/collaborators/{collaborator}`
  (`repoCheckCollaborator`), and
  `GET /repos/{owner}/{repo}/collaborators/{collaborator}/permission`
  (`repoGetRepoPermissions`) with `ReposApi.collaborators`,
  `ReposApi.isCollaborator`, and `ReposApi.collaboratorPermission`. The
  collaborator list streams paginated `User` values, the check endpoint maps
  `204` to `true` and endpoint-specific `404` to `false`, and the permission
  endpoint decodes `RepoCollaboratorPermission`. These methods are read-only
  retryable; collaborator add/delete/write operations remain out of scope.
- Read-only repository team visibility APIs for
  `GET /repos/{owner}/{repo}/teams` (`repoListTeams`) and
  `GET /repos/{owner}/{repo}/teams/{team}` (`repoCheckTeam`) with the new
  `Team` model, `GiteaRequests.repoTeams`, `GiteaRequests.repoTeam`,
  `ReposApi.teams`, and `ReposApi.team`. Team lists stream paginated `Team`
  values from page 1 with the configured page size, single-team lookups encode
  slash/space team names as one path segment, documented `404`/`405` failures
  use the shared mapper, and both methods are read-only retryable. Team
  add/delete/write operations are not implemented.
- Read-only repository tag lookup for
  `GET /repos/{owner}/{repo}/tags/{tag}` (`repoGetTag`) with the existing
  `Tag` model, `GiteaRequests.repoTag`, and `ReposApi.tag(owner, repo, tag)`.
  The request has no query parameters or body, propagates documented `404`
  failures through the shared mapper, and is read-only retryable. Tags with
  punctuation such as `v1.0.0` and slash-containing names such as
  `release/candidate` are covered by request-layer and facade tests as one
  encoded path segment. This is repository tag metadata, not
  `ReleasesApi.releaseByTag`; slash-containing repository tag routing still
  needs real Gitea live observation before it should be claimed as live
  evidence.
- Read-only repository language statistics for
  `GET /repos/{owner}/{repo}/languages` (`repoGetLanguages`) with the new
  map-shaped `LanguageStatistics` model, `GiteaRequests.repoLanguages`, and
  `ReposApi.languages(owner, repo)`. The response preserves Gitea's plain JSON
  object from language name to byte count, for example
  `{"Scala":1234,"Java":55}`, rather than wrapping it in a nested wire field.
  The request has no query parameters or body, sends no JSON `Content-Type`,
  propagates documented `404` failures through the shared mapper, and is
  read-only retryable. Repository language write behavior is not implemented.
- Read-only repository GPG signing-key lookup for
  `GET /repos/{owner}/{repo}/signing-key.gpg` (`repoSigningKey`) with
  `GiteaRequests.repoSigningKey` and `ReposApi.gpgSigningKey(owner, repo)`.
  The API returns the raw `text/plain` response body as `String`, sends
  `Accept: text/plain`, sends no query parameters or request body, sends no
  JSON `Content-Type`, and is read-only retryable. SSH signing-key reads,
  default `/signing-key.*` endpoints, repository key management, and
  signing-key write endpoints are not implemented.
- Read-only repository assignee metadata for
  `GET /repos/{owner}/{repo}/assignees` (`repoGetAssignees`) with the existing
  `User` model, `GiteaRequests.repoAssignees`, and
  `ReposApi.assignees(owner, repo)`. The local Swagger contract declares no
  `page`, `limit`, or other query parameters, so the facade returns
  `IO[GiteaError, Chunk[User]]` rather than a stream. The request sends no
  body, sends no JSON `Content-Type`, propagates documented `404` failures
  through the shared mapper, and is read-only retryable. Assignee assignment
  and removal write operations are not implemented.
- Read-only repository social metadata for
  `GET /repos/{owner}/{repo}/reviewers` (`repoGetReviewers`),
  `GET /repos/{owner}/{repo}/stargazers` (`repoListStargazers`), and
  `GET /repos/{owner}/{repo}/subscribers` (`repoListSubscribers`) with the
  existing `User` model, `GiteaRequests.repoReviewers`,
  `GiteaRequests.repoStargazers`, `GiteaRequests.repoSubscribers`,
  `ReposApi.reviewers`, `ReposApi.stargazers`, and `ReposApi.watchers`.
  Reviewers return `IO[GiteaError, Chunk[User]]` because the local Swagger
  contract declares no pagination parameters for that endpoint. Stargazers and
  watchers stream paginated `User` values from page 1 with the configured page
  size; the public `watchers` facade maps to the `/subscribers` operation to
  match Gitea's summary wording while keeping request names traceable to
  Swagger. These methods send no request body, send no JSON `Content-Type`,
  propagate documented reviewer `404`, stargazer `403`/`404`, and subscriber
  `404` failures through the shared mapper, and are read-only retryable. Star,
  watch, and reviewer write behavior is not implemented.
- Read-only repository tag-protection metadata APIs for
  `GET /repos/{owner}/{repo}/tag_protections` (`repoListTagProtection`) and
  `GET /repos/{owner}/{repo}/tag_protections/{id}` (`repoGetTagProtection`)
  with the new `TagProtection` model, `GiteaRequests.repoTagProtections`,
  `GiteaRequests.repoTagProtection`, `ReposApi.tagProtections`, and
  `ReposApi.tagProtection`. The list endpoint decodes the Swagger
  `TagProtectionList` array as a non-paginated `Chunk[TagProtection]`, because
  the local Swagger contract declares no `page`, `limit`, or other query
  parameters. Both methods are read-only retryable, send no request body, send
  no JSON `Content-Type`, and preserve `created_at`, `id`, `name_pattern`,
  `updated_at`, `whitelist_teams`, and `whitelist_usernames`. Tag-protection
  create/edit/delete write operations are not implemented.
- Read-only repository branch-protection metadata APIs for
  `GET /repos/{owner}/{repo}/branch_protections`
  (`repoListBranchProtection`) and
  `GET /repos/{owner}/{repo}/branch_protections/{name}`
  (`repoGetBranchProtection`) with the new `BranchProtection` model,
  `GiteaRequests.repoBranchProtections`, `GiteaRequests.repoBranchProtection`,
  `ReposApi.branchProtections`, and `ReposApi.branchProtection`. The list
  endpoint decodes the Swagger `BranchProtectionList` array as a
  non-paginated `Chunk[BranchProtection]`, because the local Swagger contract
  declares no `page`, `limit`, or other query parameters. The detail endpoint
  encodes slash-containing branch/rule names such as `release/2026` as one
  path segment. Both methods are read-only retryable, send no request body,
  send no JSON `Content-Type`, and preserve the broad local Swagger metadata
  response, including approval whitelists, review blockers, deprecated
  `branch_name`, timestamps, `enable_*` toggles, force-push/merge/push
  allowlists, priority, file patterns, required approvals, rule names, and
  status-check contexts. Branch-protection create/edit/delete/priority write
  operations are not implemented.
- Typed commit-status models and repository APIs with `CommitStatus`,
  `CombinedStatus`, `CreateStatusOption`, `CommitStatusState`,
  `CommitStatusListParams`, and request construction for
  `repoGetCombinedStatusByRef`, `repoListStatusesByRef`, `repoListStatuses`,
  and `repoCreateStatus`.
- Commit-status endpoint metadata audit coverage for operation IDs, methods,
  paths, required path parameters, success responses, body presence,
  retryability, and the documented sort/state query enum values.
- Public combined-status pagination controls through `CombinedStatusParams` on
  `ReposApi.combinedStatusByRef`.
- Typed pull-request merge, scheduled auto-merge cancellation, and branch update
  commands with `MergePullRequestOption`, `MergePullRequestMethod`,
  `PullRequestUpdateStyle`, `repoMergePullRequest`,
  `repoCancelScheduledAutoMerge`, and `repoUpdatePullRequest`.
- Typed pull-request creation and editing with `CreatePullRequestOption`,
  `EditPullRequestOption`, `repoCreatePullRequest`, `repoEditPullRequest`,
  `PullRequestsApi.createPullRequest`, and `PullRequestsApi.editPullRequest`;
  the POST/PATCH request builders send JSON bodies and remain non-retryable
  writes.
- Typed commit-to-pull-request lookup for
  `GET /repos/{owner}/{repo}/commits/{sha}/pull` with
  `repoGetCommitPullRequest`, `GiteaRequests.repoCommitPullRequest`, and
  `PullRequestsApi.commitPullRequest`; the read-only request is retryable and
  decodes a single `PullRequest`.
- Typed single-commit lookup for
  `GET /repos/{owner}/{repo}/git/commits/{sha}` with
  `SingleCommitParams`, `repoGetSingleCommit`,
  `GiteaRequests.repoSingleCommit`, and `ReposApi.commit`; the read-only
  request is retryable, omits `stat`, `verification`, and `files` by default,
  and encodes explicitly supplied boolean controls.
- Typed commit note lookup for
  `GET /repos/{owner}/{repo}/git/notes/{sha}` with `Note`,
  `CommitNoteParams`, `repoGetNote`, `GiteaRequests.repoCommitNote`, and
  `ReposApi.commitNote`; the read-only request is retryable, omits
  `verification` and `files` by default, decodes a single `Note`, and
  propagates documented `404`/`422` failures through the shared error mapper.
- Typed Git tree lookup for
  `GET /repos/{owner}/{repo}/git/trees/{sha}` with `GitTreeResponse`,
  `GitEntry`, `GitTreeParams`, `GetTree` endpoint metadata,
  `GiteaRequests.gitTree`, and `ReposApi.gitTree`; the read-only request is
  retryable, omits `recursive`, `page`, and `per_page` by default, preserves
  the Swagger body-pagination response shape through `page`, `total_count`,
  and `truncated`, and propagates documented `400`/`404` failures through the
  shared error mapper.
- `ReposApi.gitTree` now has a `GitTreeParams.default` default argument,
  matching the surrounding `commit` and `commitNote` repository Git facades.
- Typed Git blob lookup for
  `GET /repos/{owner}/{repo}/git/blobs/{sha}` with `GitBlobResponse`,
  `GetBlob` endpoint metadata, `GiteaRequests.gitBlob`, and
  `ReposApi.gitBlob`; the read-only request has no query parameters or request
  body, keeps blob content as the documented encoded string, and propagates
  documented `400`/`404` failures through the shared error mapper.
- Typed annotated Git tag lookup for
  `GET /repos/{owner}/{repo}/git/tags/{sha}` with `AnnotatedTag`,
  `AnnotatedTagObject`, `GetAnnotatedTag` endpoint metadata,
  `GiteaRequests.annotatedTag`, and `ReposApi.annotatedTag`; the read-only
  request has no query parameters or request body, decodes the Swagger
  annotated-tag object response including `object`, `tagger`, and
  `verification`, stays distinct from repository tag-list/lightweight tag
  handling, and propagates documented `400`/`404` failures through the shared
  error mapper.
- Typed Git reference lookup for
  `GET /repos/{owner}/{repo}/git/refs` and
  `GET /repos/{owner}/{repo}/git/refs/{ref}` with `Reference`, `GitObject`,
  `repoListAllGitRefs`, `repoListGitRefs`, non-paginated `ReferenceList`
  decoding, and overloaded `ReposApi.gitRefs` facade methods; the read-only
  requests have no query parameters or request bodies, encode slash-containing
  refs such as `heads/main` as one path segment, and propagate documented `404`
  failures through the shared error mapper.
- Typed repository contents metadata lookup for
  `GET /repos/{owner}/{repo}/contents` and
  `GET /repos/{owner}/{repo}/contents/{filepath}` with `ContentsResponse`,
  nested `FileLinksResponse`, `ContentsParams`, `repoGetContentsList`,
  `repoGetContents`, non-paginated `ContentsListResponse` decoding, single
  `ContentsResponse` decoding, and overloaded `ReposApi.contents` facade
  methods; the read-only requests omit `ref` by default, encode supplied
  `ref` query values, encode slash-containing filepaths such as
  `docs/readme.md` as one path segment, keep `content` as the encoded string
  returned by Gitea, and propagate documented `404` failures through the
  shared error mapper.
- Binary-safe raw response handling for successful `application/octet-stream`
  bodies, returning `Chunk[Byte]` without passing byte payloads through JSON or
  `String` response assumptions while preserving existing JSON, text, unit,
  pagination, and error mapping behavior.
- Raw and media repository file byte downloads for
  `GET /repos/{owner}/{repo}/raw/{filepath}` (`repoGetRawFile`) and
  `GET /repos/{owner}/{repo}/media/{filepath}` (`repoGetRawFileOrLFS`) with
  `GiteaRequests.repoRawFile`, `GiteaRequests.repoMediaFile`,
  `ReposApi.rawFile`, and `ReposApi.mediaFile`; both read-only APIs return
  `Chunk[Byte]`, accept `ContentsParams` for optional `ref`, encode
  slash-containing filepaths such as `docs/readme.md` as one path segment,
  send `Accept: application/octet-stream`, send no request body, and propagate
  documented `404` failures through the shared error mapper.
- Repository archive byte downloads for
  `GET /repos/{owner}/{repo}/archive/{archive}` (`repoGetArchive`) with
  `GiteaRequests.repoGetArchive` and `ReposApi.archive`; the read-only API
  returns buffered `Chunk[Byte]`, accepts archive values such as `main.zip` and
  `v1.0.0.tar.gz`, encodes slash-containing archive values as one path
  segment, accepts `ArchiveParams` for repeated `path` query values such as
  `path=src&path=docs/readme.md`, omits query parameters by default for whole
  archive downloads, sends `Accept: application/octet-stream`, sends no request
  body, and propagates documented `404` failures through the shared error
  mapper. This is a pragmatic buffered byte-download facade; the local
  `plugin-redoc-2.yaml` operation records `produces: application/json` and a
  bare `200` success description, not an `application/octet-stream` Swagger
  `type: file` response schema.
- Release asset metadata reads for
  `GET /repos/{owner}/{repo}/releases/{id}/assets`
  (`repoListReleaseAttachments`) and
  `GET /repos/{owner}/{repo}/releases/{id}/assets/{attachment_id}`
  (`repoGetReleaseAttachment`) with `ReleaseAsset`,
  `GiteaRequests.repoReleaseAssets`, `GiteaRequests.repoReleaseAsset`,
  `ReleasesApi.releaseAssets`, and `ReleasesApi.releaseAsset`; the read-only
  list decodes the non-paginated Swagger `AttachmentList` response as
  `Chunk[ReleaseAsset]`, has no documented query params, and the detail lookup
  decodes one `Attachment` as `ReleaseAsset`.
- Release-by-tag metadata lookup for
  `GET /repos/{owner}/{repo}/releases/tags/{tag}` (`repoGetReleaseByTag`) with
  `GiteaRequests.repoReleaseByTag` and `ReleasesApi.releaseByTag`; the
  read-only request is retryable, has no query parameters or request body,
  returns `Release` metadata, and encodes punctuation-heavy tags such as
  `v1.0.0` and slash-containing tags such as `release/candidate` as one path
  segment. Release create/edit/delete and release asset
  upload/edit/delete/download surfaces remain out of scope.
- Latest-release metadata lookup for
  `GET /repos/{owner}/{repo}/releases/latest` (`repoGetLatestRelease`) with
  `GiteaRequests.repoLatestRelease` and
  `ReleasesApi.latestRelease(owner, repo)`; the read-only request is retryable,
  has no query parameters or request body, returns the server-selected latest
  `Release` metadata, and propagates documented `404` failures through the
  shared error mapper.
- Release confidence hardening for the existing read-only release metadata
  surface: Swagger audit coverage now explicitly includes release list/detail
  (`repoListReleases`, `repoGetRelease`) and latest-release
  (`repoGetLatestRelease`) alongside release-by-tag and release asset metadata
  endpoints, and opt-in live probes document the variables for release detail,
  release-by-tag, release asset list, and single release asset metadata
  lookups. This adds validation coverage only; it does not add release
  create/edit/delete, release asset upload/edit/delete, or asset binary
  download APIs.
- Typed release-list filtering for
  `GET /repos/{owner}/{repo}/releases` (`repoListReleases`) with
  `ReleaseListParams`, `GiteaRequests.repoReleases`, and
  `ReleasesApi.releases(owner, repo, params)`. The read-only stream keeps
  existing `client.releases(owner, repo)` call sites source-compatible through
  `ReleaseListParams.default`, omits absent filters by default, preserves the
  wire query name `pre-release` through the Scala field `preRelease`, and
  preserves explicit `draft`, `pre-release`, and page-size `limit` controls.
  The high-level stream facade always starts at page 1 through the shared
  pagination helper; `ReleaseListParams.page` remains a low-level
  request-builder control for `GiteaRequests.repoReleases`, not a
  `client.releases` stream start-page selector.
- Typed commit diff/patch downloads for
  `GET /repos/{owner}/{repo}/git/commits/{sha}.{diffType}` with
  `CommitDiffType.diff`, `CommitDiffType.patch`,
  `repoDownloadCommitDiffOrPatch`, `GiteaRequests.repoCommitDiffOrPatch`, and
  `ReposApi.commitDiffOrPatch`; the read-only request is retryable, accepts
  `text/plain`, decodes successful responses as raw `String` content, and
  propagates the documented `404` through the shared error mapper.
- Pull-request create/edit endpoint metadata audit coverage for operation IDs,
  methods, paths, required path parameters, success responses, request-body
  presence, retryability, and documented non-2xx response status/ref labels.
- Commit-to-pull-request endpoint metadata audit coverage for operation ID,
  method, path, required path parameters, success response, request-body
  absence, retryability, and documented non-2xx response status/ref labels.
- Single-commit endpoint metadata audit coverage for operation ID, method, path,
  required path parameters, optional `stat`/`verification`/`files` query
  parameters, success response, request-body absence, retryability, and
  documented 404/422 response status/ref labels.
- Commit note endpoint metadata audit coverage for operation ID, method, path,
  required path parameters, optional `verification`/`files` query parameters,
  success response, request-body absence, retryability, and documented 404/422
  response status/ref labels.
- Git tree endpoint metadata audit coverage for uppercase operation ID
  `GetTree`, method, path, required `owner`/`repo`/`sha` path parameters,
  optional `recursive`/`page`/`per_page` query parameters, success response,
  request-body absence, retryability, and documented 400/404 response
  status/ref labels.
- Git blob endpoint metadata audit coverage for uppercase operation ID
  `GetBlob`, method, path, required `owner`/`repo`/`sha` path parameters, no
  query parameters, success response, request-body absence, retryability, and
  documented 400/404 response status/ref labels.
- Annotated Git tag endpoint metadata audit coverage for uppercase operation ID
  `GetAnnotatedTag`, method, path, required `owner`/`repo`/`sha` path
  parameters, no query parameters, success response `AnnotatedTag`,
  request-body absence, retryability, and documented 400/404 response
  status/ref labels.
- Git refs endpoint metadata audit coverage for operation IDs
  `repoListAllGitRefs` and `repoListGitRefs`, methods, paths, required
  path parameters, no query parameters, success response `ReferenceList`,
  request-body absence, retryability, and documented 404 response status/ref
  labels.
- Repository contents endpoint metadata audit coverage for operation IDs
  `repoGetContentsList` and `repoGetContents`, methods, paths, required
  `owner`/`repo`/`filepath` path parameters, optional `ref` query parameter,
  success responses `ContentsListResponse` and `ContentsResponse`,
  request-body absence, retryability, and documented 404 response status/ref
  labels.
- Raw/media repository file endpoint metadata audit coverage for operation IDs
  `repoGetRawFile` and `repoGetRawFileOrLFS`, methods, paths, required
  `owner`/`repo`/`filepath` path parameters, optional `ref` query parameter,
  absence of request bodies, read-only retryability, success response shape as
  Swagger `type: file` / `application/octet-stream`, and documented 404
  response status/ref labels.
- Repository archive endpoint metadata audit coverage for operation ID
  `repoGetArchive`, method, path, required `owner`/`repo`/`archive` path
  parameters, optional repeated `path` query parameter, absence of request
  bodies, read-only retryability, bare `200` success description from
  `plugin-redoc-2.yaml`, and documented 404 response status/ref labels.
- Repository tag-protection endpoint metadata audit coverage for operation IDs
  `repoListTagProtection` and `repoGetTagProtection`, methods, paths, required
  `owner`/`repo`/`id` path parameters, exact absence of query parameters,
  absence of request bodies, read-only retryability, success response refs
  `TagProtectionList` and `TagProtection`, no documented non-2xx responses for
  the list endpoint, and documented `404` response status/ref labels for the
  detail endpoint.
- Repository branch-protection endpoint metadata audit coverage for operation
  IDs `repoListBranchProtection` and `repoGetBranchProtection`, methods,
  paths, required `owner`/`repo`/`name` path parameters, exact absence of query
  parameters, absence of request bodies, read-only retryability, success
  response refs `BranchProtectionList` and `BranchProtection`, and documented
  non-2xx response status/ref labels kept private to endpoint audit tests.
- Repository assignee endpoint metadata audit coverage for operation ID
  `repoGetAssignees`, method, path, required `owner`/`repo` path parameters,
  exact absence of query parameters, absence of request bodies, read-only
  retryability, success response ref `UserList`, and documented `404`
  response status/ref labels kept private to endpoint audit tests.
- Repository social metadata endpoint audit coverage for operation IDs
  `repoGetReviewers`, `repoListStargazers`, and `repoListSubscribers`, methods,
  paths, required `owner`/`repo` path parameters, exact reviewers no-query
  contract, stargazers/subscribers `page` and `limit` query parameters,
  absence of request bodies, read-only retryability, success response ref
  `UserList`, and documented reviewer `404`, stargazer `403`/`404`, and
  subscriber `404` response status/ref labels kept private to endpoint audit
  tests.
- Release asset endpoint metadata audit coverage for operation IDs
  `repoListReleaseAttachments` and `repoGetReleaseAttachment`, methods, paths,
  required `owner`/`repo`/`id`/`attachment_id` path parameters, no query
  parameters, absence of request bodies, read-only retryability, success
  response refs `AttachmentList` and `Attachment`, and documented 404 response
  status/ref labels.
- Release list/detail/latest endpoint metadata audit coverage for operation
  IDs `repoListReleases`, `repoGetRelease`, and `repoGetLatestRelease`,
  methods, paths, required `owner`/`repo` path parameters plus release-detail
  `id`, optional release-list query parameters `draft`, `pre-release`, `page`,
  and `limit`, absence of request bodies, read-only retryability, success
  response refs `ReleaseList` and `Release`, and documented non-2xx response
  status/ref labels.
- Commit diff/patch endpoint metadata audit coverage for operation ID, method,
  path, required `owner`/`repo`/`sha`/`diffType` path parameters, success
  response, documented 404 response status/ref label, request-body absence,
  retryability, and proof that the operation has no query parameters.
- Path enum audit coverage for commit and pull-request diff/patch `diffType`
  values, comparing local typed path values against `plugin-redoc-2.yaml`
  without adding audit-only fields to published endpoint metadata.
- Pull-request merge/update endpoint metadata audit coverage for operation IDs,
  methods, paths, required path parameters, success responses, request-body
  presence, retryability, `repoUpdatePullRequest` `style` enum values, and
  documented non-2xx response status/ref labels.
- Documented non-2xx response status/ref label audit coverage for the already
  audited pull-request review lifecycle and commit-status endpoint groups.
- Audit-only non-success response metadata kept out of the published client API:
  `GiteaEndpoint` no longer exposes `nonSuccessResponses`, and
  `GiteaResponseLabel` is confined to endpoint audit tests.
- Reusable Swagger audit helpers that fail loudly when path, method, or
  parameter lookup cannot be matched against `plugin-redoc-2.yaml`.
- Explicit `GiteaError.MethodNotAllowed` and `GiteaError.Locked` cases with
  response mapping for documented 405/423 resource-state failures while
  preserving decoded payload messages and raw bodies.
- Explicit `GiteaError.PreconditionFailed` with response mapping for documented
  412 conditional-write failures while preserving decoded payload messages and
  raw bodies.
- Mapper-level tests for global 405/423 classification with JSON error payloads,
  empty bodies, and non-JSON raw bodies.
- Mapper-level tests for global 412 classification with JSON error payloads,
  empty bodies, and non-JSON raw bodies.
- Typed issue creation with `CreateIssue` and `issueCreateIssue` request
  construction.
- Typed issue deletion with `issueDelete` request construction.
- Typed issue pinning, unpinning, and pin moving with `pinIssue`,
  `unpinIssue`, and `moveIssuePin` request construction.
- Typed pinned issue listing and repository pin-capacity checks with
  `repoListPinnedIssues`, `repoNewPinAllowed`, and `NewIssuePinsAllowed`.
- Typed pinned pull-request listing with `repoListPinnedPullRequests` request
  construction.
- Typed pull-request lookup by base and head with
  `repoGetPullRequestByBaseHead` request construction.
- Typed pull-request changed-file streaming with `ChangedFile`,
  `PullRequestFilesParams`, and `repoGetPullRequestFiles` request construction.
- Typed pull-request commit streaming with `Commit`, `RepoCommit`,
  `PullRequestCommitsParams`, and `repoGetPullRequestCommits` request
  construction.
- Typed pull-request diff/patch downloads with `PullRequestDiffType` and
  `repoDownloadPullDiffOrPatch` request construction.
- Typed pull-request merge status checks with `repoPullRequestIsMerged` request
  construction and endpoint-specific 204/404 boolean decoding.
- Typed pull-request review streaming with `PullReview`, `PullReviewState`, and
  `repoListPullReviews` request construction.
- Typed pull-request review detail, comment listing, and deletion with
  `PullReviewComment`, `repoGetPullReview`, `repoGetPullReviewComments`, and
  `repoDeletePullReview` request construction.
- Typed pull-request review request creation and cancellation with
  `PullReviewRequestOptions`, `repoCreatePullReviewRequests`, and
  `repoDeletePullReviewRequests` request construction.
- Typed pull-request review creation, submission, dismissal, and undismissal
  with `CreatePullReviewOptions`, `SubmitPullReviewOptions`,
  `DismissPullReviewOptions`, `repoCreatePullReview`, `repoSubmitPullReview`,
  `repoDismissPullReview`, and `repoUnDismissPullReview` request construction.
- Typed pull-request review-comment resolution and unresolution with
  `repoResolvePullReviewComment` and `repoUnresolvePullReviewComment` request
  construction.
- Typed issue editing and closing with `EditIssue` and `issueEditIssue` request
  construction.
- Typed issue comments with `CreateIssueComment` and `issueCreateComment` request
  construction.
- Typed issue comment listing, lookup, editing, and deletion with
  `IssueCommentListParams`, `RepositoryCommentListParams`, `EditIssueComment`,
  and schema-traceable issue comment request construction.
- Typed issue and issue-comment reactions with `Reaction`, `EditReactionOption`,
  and schema-traceable reaction request construction.
- Typed issue subscriptions with `WatchInfo`, paginated subscriber listing, and
  schema-traceable subscription request construction.
- Typed issue tracked-time listing, addition, reset, and deletion with
  `TrackedTime`, `AddTimeOption`, `IssueTrackedTimeListParams`, and
  schema-traceable tracked-time request construction.
- Typed current-user stopwatch listing and issue stopwatch start/stop/delete
  commands with `StopWatch` and schema-traceable stopwatch request construction.
- Typed issue label listing, replacement, addition, clearing, and removal with
  `IssueLabelsOption` and schema-traceable issue label request construction.
- Typed issue locking and unlocking with `LockIssueOption` and
  schema-traceable issue lock request construction.
- Typed issue deadline editing and clearing with `EditDeadlineOption`,
  `IssueDeadline`, and schema-traceable deadline request construction.
- Typed issue dependency and blocking relationship management with `IssueMeta`
  and schema-traceable dependency/blocking request construction.
- Primary Java `HttpClient` backend through sttp `HttpClientZioBackend`.
- Optional OkHttp backend bridge isolated in `backend-okhttp`.
- Environment and Typesafe config loading, retry handling, examples, and
  opt-in live integration tests.
- Opt-in live integration probes for slash-containing Git refs and annotated
  tag lookup. The Git ref probe requires `GITEA_URL`, `GITEA_TOKEN`,
  `GITEA_OWNER`, `GITEA_REPO`, and `GITEA_REF` such as `heads/main`; the
  annotated tag probe requires `GITEA_ANNOTATED_TAG_SHA` and does not infer
  annotated tag object SHAs from repository tag listings.
- Opt-in live integration probe for repository contents filepath routing
  through `ReposApi.contents(owner, repo, filepath, ContentsParams)`, gated on
  non-empty `GITEA_URL`, `GITEA_TOKEN`, `GITEA_OWNER`, `GITEA_REPO`, and
  `GITEA_CONTENTS_FILEPATH`, with optional `GITEA_CONTENTS_REF` passed through
  as `ContentsParams(ref = Some(value))`.
- Opt-in live integration probes for existing release metadata lookups. The
  release detail and release asset list probes require `GITEA_RELEASE_ID`, the
  release-by-tag probe requires `GITEA_RELEASE_TAG`, and the single release
  asset probe requires both `GITEA_RELEASE_ID` and
  `GITEA_RELEASE_ASSET_ID`, in addition to non-empty `GITEA_URL`,
  `GITEA_TOKEN`, `GITEA_OWNER`, and `GITEA_REPO`.
- Release asset-list live probe confidence now improves when
  `GITEA_RELEASE_ASSET_ID` is configured by asserting that the listed release
  assets include the configured id; without that variable, the probe remains a
  read-only endpoint check that can accept an empty list.
- Opt-in latest-release live confidence probe for the existing
  `client.latestRelease(owner, repo)` facade. The probe runs only when
  `GITEA_LATEST_RELEASE_TAG` is configured alongside the required live
  repository credentials, and asserts that the returned tag matches the
  repository's actual latest non-draft, non-prerelease release tag.
- Opt-in release-by-tag live confidence probe for the existing read-only
  `client.releaseByTag(owner, repo, tag)` facade. This is validation coverage
  for already implemented release metadata lookup, not a new release API. The
  probe is gated by `GITEA_RELEASE_TAG` plus non-empty `GITEA_URL`,
  `GITEA_TOKEN`, `GITEA_OWNER`, and `GITEA_REPO`. A live run with a normal tag
  such as `v1.0.0` is only generic release-by-tag confidence; slash-containing
  release-tag routing for values such as `release/candidate` remains pending
  live observation until an enabled probe is run with a slash-containing
  `GITEA_RELEASE_TAG`.
- Test-side schema-field checklist coverage for recent Swagger Git response
  models: `Reference`, `GitObject`, `AnnotatedTag`, `AnnotatedTagObject`, and
  `GitBlobResponse`.
- Test-side schema-field checklist coverage for Swagger repository contents
  response models: `ContentsResponse` and nested `FileLinksResponse`.
- Test-side schema-field checklist coverage for Swagger repository
  tag-protection metadata through the public `TagProtection` model.
- Test-side schema-field checklist coverage for Swagger repository
  branch-protection metadata through the public `BranchProtection` model.
- Test-side schema-field checklist coverage for Swagger release attachment
  metadata through the public `ReleaseAsset` model.
- Local Maven publishing metadata, source jars, and javadoc jars.
- Java 21 CI validation and release-process documentation.
- Sonatype Central Portal publishing groundwork through Mill and a manual
  GitHub Actions workflow.
- Renovate regex managers for Mill, Scala, ZIO, zio-json, zio-config, and sttp
  version pins.
- Checked-in public API snapshots and a Mill `compatibility.check` release
  guard for the published modules.

### Notes

- `1.0.0` is the first version published from this Mill rewrite. The Maven
  Central deployment runs through the gated `Publish Central` workflow described
  in `RELEASE.md`.
- Git refs slice validation passed with `./mill core.test`, `./mill client.test`,
  `./mill compatibility.check`, and
  `env -u GITEA_URL -u GITEA_TOKEN -u GITEA_USERNAME -u GITEA_PASSWORD ./mill __.test it.test examples.run`;
  the credential-stripped run reported live integration tests as ignored.
- Repository contents metadata validation passed with `git diff --check`,
  `./mill --no-server core.test client.test compatibility.check`, and
  `./mill --no-server client.test.testOnly io.worxbend.gitea4s.http.GiteaRequestsSpec io.worxbend.gitea4s.http.GiteaEndpointAuditSpec io.worxbend.gitea4s.GiteaClientSpec`.
- Raw/media repository file documentation and snapshot validation passed with
  `git diff --check`, `./mill --no-server compatibility.writeSnapshot`,
  `./mill --no-server core.test client.test compatibility.check`, and
  `./mill --no-server client.test.testOnly io.worxbend.gitea4s.http.GiteaRequestsSpec io.worxbend.gitea4s.http.GiteaEndpointAuditSpec io.worxbend.gitea4s.http.GiteaResponseMapperSpec io.worxbend.gitea4s.GiteaClientSpec`.
- Credential-stripped integration validation passed with
  `env -u GITEA_URL -u GITEA_TOKEN -u GITEA_USERNAME -u GITEA_PASSWORD ./mill --no-server it.test`; all five live probes were reported as ignored and no live credentials were required.
- Release asset metadata documentation and snapshot validation passed with
  `git diff --check`, `./mill --no-server compatibility.writeSnapshot`,
  `./mill --no-server core.test client.test compatibility.check`, focused
  request/audit/facade specs, and credential-stripped integration testing with
  `GITEA_ARCHIVE_PATHS` unset alongside the other live-probe variables; all
  seven live probes were reported as ignored.
- Release audit and live-probe documentation now records
  `GITEA_RELEASE_ID`, `GITEA_RELEASE_TAG`, and `GITEA_RELEASE_ASSET_ID`; the
  credential-stripped integration command unsets those release variables
  alongside the existing live-probe variables.
- Release-list filtering documentation is aligned with `ReleaseListParams`.
  Documentation whitespace validation passed with `git diff --check`; full
  implementation validation is expected through
  `./mill --no-server compatibility.writeSnapshot`,
  `git diff --check`,
  `./mill --no-server core.test client.test compatibility.check`, focused
  request/audit/facade specs, and credential-stripped `it.test`.
- Repository social metadata documentation and validation are aligned with the
  implemented `client.reviewers(owner, repo)`,
  `client.stargazers(owner, repo)`, and `client.watchers(owner, repo)` facade.
  Validation passed with `git diff --check`,
  `./mill --no-server core.test client.test compatibility.check`, focused
  `./mill --no-server client.test.testOnly io.worxbend.gitea4s.http.GiteaRequestsSpec io.worxbend.gitea4s.http.GiteaEndpointAuditSpec io.worxbend.gitea4s.GiteaClientSpec`,
  and credential-stripped
  `env -u GITEA_URL -u GITEA_TOKEN -u GITEA_USERNAME -u GITEA_PASSWORD -u GITEA_OWNER -u GITEA_REPO -u GITEA_COLLABORATOR -u GITEA_TEAM -u GITEA_REPO_TAG -u GITEA_REF -u GITEA_ANNOTATED_TAG_SHA -u GITEA_CONTENTS_FILEPATH -u GITEA_CONTENTS_REF -u GITEA_RAW_FILEPATH -u GITEA_RAW_REF -u GITEA_ARCHIVE -u GITEA_ARCHIVE_PATHS -u GITEA_RELEASE_ID -u GITEA_RELEASE_TAG -u GITEA_LATEST_RELEASE_TAG -u GITEA_RELEASE_ASSET_ID -u GITEA_ORG -u GITEA_USER_QUERY -u GITEA_PAGE_SIZE -u GITEA_TIMEOUT -u GITEA_MAX_RETRIES -u GITEA_BRANCH_PROTECTION_NAME -u GITEA_TAG_PROTECTION_ID ./mill --no-server it.test`;
  all twelve live probes were ignored without credentials, so this is
  hermetic skip evidence only and not live reviewers/stargazers/watchers
  evidence.
