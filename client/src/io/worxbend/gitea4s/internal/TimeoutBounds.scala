package io.worxbend.gitea4s.internal

import io.worxbend.gitea4s.GiteaConfig

/** Millisecond bounds shared by config readers and HTTP backends for `GiteaConfig.timeout`. */
private[gitea4s] object TimeoutBounds:

  val minMillis: Long = 1L
  val maxMillis: Long = Int.MaxValue.toLong

  def validTimeoutMillis(config: GiteaConfig): Either[String, Long] =
    val millis = config.timeout.toMillis
    if millis >= minMillis && millis <= maxMillis then Right(millis)
    else Left(s"Invalid config.timeout (${config.timeout}): must be between ${minMillis}ms and ${maxMillis}ms")
