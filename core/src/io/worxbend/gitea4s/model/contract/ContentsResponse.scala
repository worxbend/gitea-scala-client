package io.worxbend.gitea4s.model.contract

import java.time.Instant

import zio.json.*

/** ContentsResponse contains information about a repo's entry's (dir, file, symlink, submodule) metadata and content
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.ContentsResponse`.
  *
  * @param content `content` is populated when `type` is `file`, otherwise null
  * @param downloadUrl DownloadURL is the direct download URL for this file
  * @param encoding `encoding` is populated when `type` is `file`, otherwise null
  * @param gitUrl GitURL is the Git API URL for this blob or tree
  * @param htmlUrl HTMLURL is the web URL for this file or directory
  * @param lastCommitMessage LastCommitMessage is the message of the last commit that affected this file
  * @param lastCommitSha LastCommitSHA is the SHA of the last commit that affected this file
  * @param lfsOid LfsOid is the Git LFS object ID if this file is stored in LFS
  * @param lfsSize LfsSize is the file size if this file is stored in LFS
  * @param name Name is the file or directory name
  * @param path Path is the full path to the file or directory
  * @param sha SHA is the Git blob or tree SHA
  * @param size Size is the file size in bytes
  * @param submoduleGitUrl `submodule_git_url` is populated when `type` is `submodule`, otherwise null
  * @param target `target` is populated when `type` is `symlink`, otherwise null
  * @param type `type` will be `file`, `dir`, `symlink`, or `submodule`
  * @param url URL is the API URL for this file or directory
  */
final case class ContentsResponse(
    @jsonField("_links") Links: Option[FileLinksResponse] = None,
    @jsonField("content") content: Option[String] = None,
    @jsonField("download_url") downloadUrl: Option[String] = None,
    @jsonField("encoding") encoding: Option[String] = None,
    @jsonField("git_url") gitUrl: Option[String] = None,
    @jsonField("html_url") htmlUrl: Option[String] = None,
    @jsonField("last_author_date") lastAuthorDate: Option[Instant] = None,
    @jsonField("last_commit_message") lastCommitMessage: Option[String] = None,
    @jsonField("last_commit_sha") lastCommitSha: Option[String] = None,
    @jsonField("last_committer_date") lastCommitterDate: Option[Instant] = None,
    @jsonField("lfs_oid") lfsOid: Option[String] = None,
    @jsonField("lfs_size") lfsSize: Option[Long] = None,
    @jsonField("name") name: Option[String] = None,
    @jsonField("path") path: Option[String] = None,
    @jsonField("sha") sha: Option[String] = None,
    @jsonField("size") size: Option[Long] = None,
    @jsonField("submodule_git_url") submoduleGitUrl: Option[String] = None,
    @jsonField("target") target: Option[String] = None,
    @jsonField("type") `type`: Option[String] = None,
    @jsonField("url") url: Option[String] = None
)

object ContentsResponse:
  given JsonCodec[ContentsResponse] = DeriveJsonCodec.gen[ContentsResponse]
