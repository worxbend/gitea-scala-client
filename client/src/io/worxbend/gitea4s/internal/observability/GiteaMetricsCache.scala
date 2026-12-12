package io.worxbend.gitea4s.internal.observability

import zio.metrics.{Metric, MetricKeyType, MetricLabel}
import zio.{Chunk, UIO}

import java.util.concurrent.ConcurrentHashMap

/** Internal cache of tagged ZIO metric handles used by `GiteaObserver.metrics`. */
private[gitea4s] object GiteaMetricsCache:
  /** Latency buckets, in milliseconds.
    *
    * Buckets span 5 ms to 60 s to cover the default 30 s timeout and retry
    * backoff, so `histogram_quantile` stays meaningful for slow and retried
    * calls; nothing below 5 ms, which no real network round trip reaches.
    */
  private val durationBoundaries: MetricKeyType.Histogram.Boundaries =
    MetricKeyType.Histogram.Boundaries.fromChunk(
      Chunk(5.0, 10.0, 25.0, 50.0, 100.0, 250.0, 500.0, 1000.0, 2500.0, 5000.0, 10000.0, 30000.0, 60000.0)
    )

  private val requestsTotal: Metric.Counter[Long] = Metric.counter("gitea4s_requests_total")

  private val requestAttemptsTotal: Metric.Counter[Long] = Metric.counter("gitea4s_request_attempts_total")

  private val requestDurationMs: Metric.Histogram[Double] =
    Metric.histogram("gitea4s_request_duration_ms", durationBoundaries)

  private final case class MetricKey(method: String, operationId: String, succeeded: Boolean)

  private final case class TaggedMetrics(
      requests: Metric.Counter[Long],
      attempts: Metric.Counter[Long],
      duration: Metric.Histogram[Double]
  )

  // Cap cached tag combinations so custom dynamic endpoints cannot grow the map without bound.
  private val maxCachedMetricHandles: Int = 2048

  private val metricCache: ConcurrentHashMap[MetricKey, TaggedMetrics] =
    new ConcurrentHashMap[MetricKey, TaggedMetrics]()

  private def taggedMetrics(method: String, operationId: String, succeeded: Boolean): TaggedMetrics =
    val key = MetricKey(method, operationId, succeeded)
    val hit = metricCache.get(key)
    if hit != null then hit
    else createTaggedMetricsOnMiss(key)

  private def createTaggedMetricsOnMiss(key: MetricKey): TaggedMetrics =
    metricCache.synchronized {
      val hit = metricCache.get(key)
      if hit != null then hit
      else
        val tags = Set(
          MetricLabel("method", key.method),
          MetricLabel("operation", key.operationId),
          MetricLabel("outcome", if key.succeeded then "success" else "failure")
        )
        val handles = TaggedMetrics(
          requests = requestsTotal.tagged(tags),
          attempts = requestAttemptsTotal.tagged(tags),
          duration = requestDurationMs.tagged(tags)
        )
        if metricCache.size < maxCachedMetricHandles then
          val _ = metricCache.put(key, handles)
        handles
    }

  def record(
      method: String,
      operationId: String,
      succeeded: Boolean,
      attempts: Long,
      durationMillis: Double
  ): UIO[Unit] =
    val handles = taggedMetrics(method, operationId, succeeded)
    handles.requests.update(1L) *>
      handles.attempts.update(attempts) *>
      handles.duration.update(durationMillis)
