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
  * @param hasNext whether the server reports another page: a `Link` header `next` relation, or a
  *   non-empty page whose items so far fall short of `totalCount`. An empty page still ends the
  *   listing even when this is `true`; see [[isLastPage]]
  */
final case class Page[A](
    data: Chunk[A],
    totalCount: Option[Long],
    page: Int,
    pageSize: Int,
    hasNext: Boolean
):
  /** Whether a listing stops after this page: no next page is reported, or this page is empty.
    *
    * An empty page ends the listing even when `hasNext` is `true`, so a server that keeps advertising a next
    * page cannot make pagination loop forever.
    */
  def isLastPage: Boolean = !hasNext || data.isEmpty

object Page:
  /** Reuses a page codec for each element codec, avoiding repeated derivation.
    *
    * The cache holds at most 64 entries so callers that create fresh element
    * codecs cannot retain unbounded state. Once full, uncached element codecs
    * still derive a working page codec. Cache misses share a lock to keep the
    * bound strict and publish one codec per cached key; hits remain lock-free.
    */
  given [A](using elementCodec: JsonCodec[A]): JsonCodec[Page[A]] =
    cachedCodec(elementCodec).getOrElse(
      cache.synchronized(cachedCodec(elementCodec).getOrElse(deriveAndCache[A]))
    )

  private def cachedCodec[A](elementCodec: JsonCodec[A]): Option[JsonCodec[Page[A]]] =
    Option(cache.get(elementCodec)).map(_.asInstanceOf[JsonCodec[Page[A]]])

  // Callers hold the cache lock, so the capacity check and insertion cannot race.
  private def deriveAndCache[A](using elementCodec: JsonCodec[A]): JsonCodec[Page[A]] =
    val derived = DeriveJsonCodec.gen[Page[A]]
    if cache.size < maxCachedElementCodecs then
      val _ = cache.put(elementCodec, derived.asInstanceOf[JsonCodec[Page[Any]]])
    derived

  private val maxCachedElementCodecs: Int = 64

  private val cache: ConcurrentHashMap[JsonCodec[?], JsonCodec[Page[Any]]] =
    new ConcurrentHashMap[JsonCodec[?], JsonCodec[Page[Any]]]()
