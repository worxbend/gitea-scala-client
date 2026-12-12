package io.worxbend.gitea4s.internal

import java.util.concurrent.ConcurrentHashMap

/** Thread-safe bounded cache with lock-free reads and serialized miss creation.
  *
  * Once `maxEntries` is reached, misses still evaluate `create` without retaining
  * unbounded state.
  */
private[gitea4s] final class BoundedCache[K, V](maxEntries: Int):
  require(maxEntries >= 0, s"maxEntries must be non-negative: $maxEntries")

  private val entries = new ConcurrentHashMap[K, V]()

  def getOrElseCreate(key: K)(create: => V): V =
    val hit = entries.get(key)
    if hit != null then hit
    else createOnMiss(key)(create)

  private def createOnMiss(key: K)(create: => V): V =
    entries.synchronized {
      val hit = entries.get(key)
      if hit != null then hit
      else
        val created = create
        if entries.size < maxEntries then
          val _ = entries.put(key, created)
        created
    }
