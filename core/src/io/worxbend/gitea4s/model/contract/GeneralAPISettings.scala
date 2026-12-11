package io.worxbend.gitea4s.model.contract

import zio.json.*

/** GeneralAPISettings contains global api settings exposed by it
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.GeneralAPISettings`.
  *
  * @param defaultGitTreesPerPage DefaultGitTreesPerPage is the default number of Git tree items per page
  * @param defaultMaxBlobSize DefaultMaxBlobSize is the default maximum blob size for API responses
  * @param defaultMaxResponseSize DefaultMaxResponseSize is the default maximum response size
  * @param defaultPagingNum DefaultPagingNum is the default number of items per page
  * @param maxResponseItems MaxResponseItems is the maximum number of items returned in API responses
  */
final case class GeneralAPISettings(
    @jsonField("default_git_trees_per_page") defaultGitTreesPerPage: Option[Long] = None,
    @jsonField("default_max_blob_size") defaultMaxBlobSize: Option[Long] = None,
    @jsonField("default_max_response_size") defaultMaxResponseSize: Option[Long] = None,
    @jsonField("default_paging_num") defaultPagingNum: Option[Long] = None,
    @jsonField("max_response_items") maxResponseItems: Option[Long] = None
)

object GeneralAPISettings:
  given JsonCodec[GeneralAPISettings] = DeriveJsonCodec.gen[GeneralAPISettings]
