package io.worxbend.gitea4s

import io.worxbend.gitea4s.api.{
  ActionsApi,
  IssuesApi,
  NotificationsApi,
  OrgsApi,
  PullRequestsApi,
  ReleasesApi,
  ReposApi,
  SettingsApi,
  TokensApi,
  UsersApi
}
import io.worxbend.gitea4s.api.generated.{AdminOperations, CatalogOperations, PackagesOperations, TeamsOperations}
import io.worxbend.gitea4s.internal.SttpGiteaClient
import sttp.client4.Backend
import zio.Task

/** Entry point to the Gitea API, organized into resource namespaces.
  *
  * Each namespace groups the operations for one resource family:
  *   - [[repos]] — repositories, Git data, contents, collaborators, statuses
  *   - [[issues]] — issues, comments, labels, reactions, tracked time
  *   - [[pulls]] — pull requests, reviews, merges, diffs
  *   - [[releases]] — releases and release assets
  *   - [[notifications]] — notification threads and counts
  *   - [[users]] — the current user, user lookup, search, followers
  *   - [[orgs]] — organizations and their members/repositories
  *   - [[tokens]] — current access-token metadata and revocation
  *   - [[actions]] — workflows, runs, and jobs
  *   - [[settings]] — public instance settings
  *   - [[admin]] — site administration: users, organizations, hooks, cron tasks, emails
  *   - [[teams]] — organization teams and their members/repositories
  *   - [[packages]] — package registry entries, versions, and files
  *   - [[catalog]] — instance-wide lookups: templates, markup rendering, signing keys, topics, version
  *
  * Implementation policy: obtain instances from [[GiteaClient.fromBackend]].
  * Implementing `GiteaClient` or any namespace trait (`ReposApi`, `IssuesApi`,
  * and the other `api` traits) is supported for test doubles only. Minor
  * releases may add abstract members to these traits, which breaks source and
  * binary compatibility for such implementations.
  */
trait GiteaClient:
  def admin: AdminOperations
  def teams: TeamsOperations
  def packages: PackagesOperations
  def catalog: CatalogOperations
  def settings: SettingsApi
  def actions: ActionsApi
  def tokens: TokensApi
  def repos: ReposApi
  def issues: IssuesApi
  def pulls: PullRequestsApi
  def releases: ReleasesApi
  def notifications: NotificationsApi
  def users: UsersApi
  def orgs: OrgsApi

object GiteaClient:

  /** Builds a client that sends every request through `backend`.
    *
    * The caller owns `backend` and closes it; the client never does. Building
    * the client sends nothing. Every operation returns a lazy `IO` or `ZStream`
    * that performs its request(s) only when run and fails with
    * [[io.worxbend.gitea4s.error.GiteaError]].
    */
  def fromBackend(config: GiteaConfig, backend: Backend[Task]): GiteaClient =
    new SttpGiteaClient(config, backend)
