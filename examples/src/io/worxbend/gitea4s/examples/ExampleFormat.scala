package io.worxbend.gitea4s.examples

import io.worxbend.gitea4s.model.{Branch, NotificationThread, PullRequest, Release, Repository, Tag, User}

/** One-line, human-readable renderings of the models the examples print. */
private[examples] object ExampleFormat:
  def repositoryName(repository: Repository): String =
    repository.fullName
      .orElse(repository.name)
      .orElse(repository.id.map(id => s"repository#$id"))
      .getOrElse("<unknown repository>")

  def userName(user: User): String =
    user.login
      .orElse(user.loginName)
      .orElse(user.fullName)
      .orElse(user.id.map(id => s"user#$id"))
      .getOrElse("<unknown user>")

  def notificationSummary(thread: NotificationThread): String =
    val id = thread.id.map(_.toString).getOrElse("?")
    val state = if thread.unread.contains(true) then "unread" else "read"
    val repo = thread.repository.map(repositoryName).getOrElse("<unknown repository>")
    val title = thread.subject.flatMap(_.title).getOrElse("<untitled notification>")
    s"#$id [$state] $repo - $title"

  def releaseSummary(release: Release): String =
    val title =
      release.name
        .orElse(release.tagName)
        .orElse(release.id.map(id => s"release#$id"))
        .getOrElse("<untitled release>")
    val tag = release.tagName.filterNot(_ == title).fold("")(value => s" ($value)")
    val state =
      if release.draft.contains(true) then "draft"
      else if release.prerelease.contains(true) then "prerelease"
      else "published"
    val published = release.publishedAt.fold("")(instant => s" at $instant")
    s"$title$tag [$state$published]"

  def pullRequestSummary(pullRequest: PullRequest): String =
    val number =
      pullRequest.number
        .map(value => s"#$value")
        .orElse(pullRequest.id.map(value => s"pull#$value"))
        .getOrElse("#?")
    val title = pullRequest.title.getOrElse("<untitled pull request>")
    val state = pullRequest.state.fold("unknown")(_.jsonValue)
    val draft = if pullRequest.draft.contains(true) then " draft" else ""
    val branches =
      for
        head <- pullRequest.head.flatMap(branch => branch.label.orElse(branch.ref))
        base <- pullRequest.base.flatMap(branch => branch.label.orElse(branch.ref))
      yield s" $head -> $base"
    s"$number [$state$draft]${branches.getOrElse("")} $title"


  def branchSummary(branch: Branch): String =
    val name = branch.name.getOrElse("<unnamed branch>")
    val commit = branch.commit.flatMap(_.id).fold("")(sha => s" @ ${shortSha(sha)}")
    val protectedLabel = if branch.isProtected.contains(true) then " protected" else ""
    s"$name$commit$protectedLabel"

  def tagSummary(tag: Tag): String =
    val name = tag.name.orElse(tag.id).getOrElse("<unnamed tag>")
    val commit = tag.commit.flatMap(_.sha).fold("")(sha => s" @ ${shortSha(sha)}")
    s"$name$commit"

  private def shortSha(value: String): String =
    value.take(12)
