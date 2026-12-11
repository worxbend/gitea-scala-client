package io.worxbend.gitea4s.model

import zio.Chunk
import zio.json.*

import java.util.concurrent.ConcurrentHashMap

/** One page of a paginated Gitea list response.
  *
  * @param data the items on this page; the last page may hold fewer than `pageSize`
  * @param totalCount the total number of items across all pages, from the `X-Total-Count` header when Gitea sends it
  * @param page the 1-based page number that was requested
  * @param pageSize the page size that was requested, not the number of items returned
  * @param hasNext whether another page follows: a `Link` header `next` relation, or a
  *   non-empty page whose items so far fall short of `totalCount`
  */
final case class Page[A](
    data: Chunk[A],
    totalCount: Option[Long],
    page: Int,
    pageSize: Int,
    hasNext: Boolean
)

object Page:
  /** Reuses a page codec for each element codec, avoiding repeated derivation.
    *
    * The cache holds at most 64 entries so callers that create fresh element
    * codecs cannot retain unbounded state. Once full, uncached element codecs
    * still derive a working page codec. Cache misses share a lock to keep the
    * bound strict and publish one codec per cached key; hits remain lock-free.
    */
  given [A](using elementCodec: JsonCodec[A]): JsonCodec[Page[A]] =
    val cached = Option(cache.get(elementCodec))
    cached match
      case Some(codec) => codec.asInstanceOf[JsonCodec[Page[A]]]
      case None =>
        cache.synchronized {
          val existing = Option(cache.get(elementCodec))
          existing match
            case Some(codec) => codec.asInstanceOf[JsonCodec[Page[A]]]
            case None =>
              val derived = DeriveJsonCodec.gen[Page[A]]
              // Capacity checks and insertion share the lock so concurrent misses
              // cannot exceed the bound or publish competing codecs for one key.
              if cache.size < maxCachedElementCodecs then
                val _ = cache.put(elementCodec, derived.asInstanceOf[JsonCodec[Page[Any]]])
              derived
        }

  private val maxCachedElementCodecs: Int = 64

  private val cache: ConcurrentHashMap[JsonCodec[?], JsonCodec[Page[Any]]] =
    new ConcurrentHashMap[JsonCodec[?], JsonCodec[Page[Any]]]()
