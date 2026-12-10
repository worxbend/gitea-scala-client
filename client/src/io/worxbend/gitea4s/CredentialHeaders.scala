package io.worxbend.gitea4s

/** The request headers that carry a credential.
  *
  * One list, so every place that emits or redacts a credential agrees on the
  * names. A header added here is redacted wherever requests are rendered.
  */
private[gitea4s] object CredentialHeaders:
  val Authorization: String = "Authorization"
  val Otp: String = "X-Gitea-OTP"

  val all: Set[String] = Set(Authorization, Otp)
