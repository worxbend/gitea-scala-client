package io.worxbend.gitea4s.internal.generated

import io.worxbend.gitea4s.GiteaConfig
import io.worxbend.gitea4s.api.generated.AdminOperations
import io.worxbend.gitea4s.error.GiteaError
import io.worxbend.gitea4s.http.GeneratedAdminRequests
import io.worxbend.gitea4s.internal.GiteaRequestExecutor
import io.worxbend.gitea4s.model.contract
import zio.{Chunk, IO}

private[gitea4s] trait LiveAdminOperations extends AdminOperations:
  protected def config: GiteaConfig
  protected def executor: GiteaRequestExecutor

  override def adminCronList(page: Option[Int], limit: Option[Int]): IO[GiteaError, Chunk[contract.Cron]] =
    executor.send(GeneratedAdminRequests.adminCronList(config, page = page, limit = limit))

  override def adminCronRun(task: String): IO[GiteaError, Unit] =
    executor.send(GeneratedAdminRequests.adminCronRun(config, task = task))

  override def adminGetAllEmails(page: Option[Int], limit: Option[Int]): IO[GiteaError, Chunk[contract.Email]] =
    executor.send(GeneratedAdminRequests.adminGetAllEmails(config, page = page, limit = limit))

  override def adminSearchEmails(
      q: Option[String],
      page: Option[Int],
      limit: Option[Int]
  ): IO[GiteaError, Chunk[contract.Email]] =
    executor.send(GeneratedAdminRequests.adminSearchEmails(config, q = q, page = page, limit = limit))

  override def adminListHooks(
      page: Option[Int],
      limit: Option[Int],
      `type`: Option[contract.AdminHookType]
  ): IO[GiteaError, Chunk[contract.Hook]] =
    executor.send(GeneratedAdminRequests.adminListHooks(config, page = page, limit = limit, `type` = `type`))

  override def adminCreateHook(body: contract.CreateHookOption): IO[GiteaError, contract.Hook] =
    executor.send(GeneratedAdminRequests.adminCreateHook(config, body = body))

  override def adminGetHook(id: Long): IO[GiteaError, contract.Hook] =
    executor.send(GeneratedAdminRequests.adminGetHook(config, id = id))

  override def adminDeleteHook(id: Long): IO[GiteaError, Unit] =
    executor.send(GeneratedAdminRequests.adminDeleteHook(config, id = id))

  override def adminEditHook(id: Long, body: contract.EditHookOption): IO[GiteaError, contract.Hook] =
    executor.send(GeneratedAdminRequests.adminEditHook(config, id = id, body = body))

  override def adminGetAllOrgs(page: Option[Int], limit: Option[Int]): IO[GiteaError, Chunk[contract.Organization]] =
    executor.send(GeneratedAdminRequests.adminGetAllOrgs(config, page = page, limit = limit))

  override def adminUnadoptedList(
      page: Option[Int],
      limit: Option[Int],
      pattern: Option[String]
  ): IO[GiteaError, Chunk[String]] =
    executor.send(GeneratedAdminRequests.adminUnadoptedList(config, page = page, limit = limit, pattern = pattern))

  override def adminAdoptRepository(owner: String, repo: String): IO[GiteaError, Unit] =
    executor.send(GeneratedAdminRequests.adminAdoptRepository(config, owner = owner, repo = repo))

  override def adminDeleteUnadoptedRepository(owner: String, repo: String): IO[GiteaError, Unit] =
    executor.send(GeneratedAdminRequests.adminDeleteUnadoptedRepository(config, owner = owner, repo = repo))

  override def adminSearchUsers(
      sourceId: Option[Long],
      loginName: Option[String],
      page: Option[Int],
      limit: Option[Int],
      sort: Option[String],
      order: Option[String],
      q: Option[String],
      visibility: Option[String],
      isActive: Option[Boolean],
      isAdmin: Option[Boolean],
      isRestricted: Option[Boolean],
      is2faEnabled: Option[Boolean],
      isProhibitLogin: Option[Boolean]
  ): IO[GiteaError, Chunk[contract.User]] =
    executor.send(
      GeneratedAdminRequests.adminSearchUsers(
        config,
        sourceId = sourceId,
        loginName = loginName,
        page = page,
        limit = limit,
        sort = sort,
        order = order,
        q = q,
        visibility = visibility,
        isActive = isActive,
        isAdmin = isAdmin,
        isRestricted = isRestricted,
        is2faEnabled = is2faEnabled,
        isProhibitLogin = isProhibitLogin
      )
    )

  override def adminCreateUser(body: contract.CreateUserOption): IO[GiteaError, contract.User] =
    executor.send(GeneratedAdminRequests.adminCreateUser(config, body = body))

  override def adminDeleteUser(username: String, purge: Option[Boolean]): IO[GiteaError, Unit] =
    executor.send(GeneratedAdminRequests.adminDeleteUser(config, username = username, purge = purge))

  override def adminEditUser(username: String, body: contract.EditUserOption): IO[GiteaError, contract.User] =
    executor.send(GeneratedAdminRequests.adminEditUser(config, username = username, body = body))

  override def adminListUserBadges(username: String): IO[GiteaError, Chunk[contract.Badge]] =
    executor.send(GeneratedAdminRequests.adminListUserBadges(config, username = username))

  override def adminAddUserBadges(username: String, body: contract.UserBadgeOption): IO[GiteaError, Unit] =
    executor.send(GeneratedAdminRequests.adminAddUserBadges(config, username = username, body = body))

  override def adminDeleteUserBadges(username: String, body: contract.UserBadgeOption): IO[GiteaError, Unit] =
    executor.send(GeneratedAdminRequests.adminDeleteUserBadges(config, username = username, body = body))

  override def adminCreatePublicKey(
      username: String,
      body: contract.CreateKeyOption
  ): IO[GiteaError, contract.PublicKey] =
    executor.send(GeneratedAdminRequests.adminCreatePublicKey(config, username = username, body = body))

  override def adminDeleteUserPublicKey(username: String, id: Long): IO[GiteaError, Unit] =
    executor.send(GeneratedAdminRequests.adminDeleteUserPublicKey(config, username = username, id = id))

  override def adminCreateOrg(username: String, body: contract.CreateOrgOption): IO[GiteaError, contract.Organization] =
    executor.send(GeneratedAdminRequests.adminCreateOrg(config, username = username, body = body))

  override def adminRenameUser(username: String, body: contract.RenameUserOption): IO[GiteaError, Unit] =
    executor.send(GeneratedAdminRequests.adminRenameUser(config, username = username, body = body))

  override def adminCreateRepo(username: String, body: contract.CreateRepoOption): IO[GiteaError, contract.Repository] =
    executor.send(GeneratedAdminRequests.adminCreateRepo(config, username = username, body = body))
