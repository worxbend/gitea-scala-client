package io.worxbend.gitea4s.model.contract

import zio.json.*

/** PayloadCommitVerification represents the GPG verification of a commit
  *
  * Hand-written counterpart: `io.worxbend.gitea4s.model.PayloadCommitVerification`.
  *
  * @param payload The signed payload content
  * @param reason The reason for the verification status
  * @param signature The GPG signature of the commit
  * @param verified Whether the commit signature is verified
  */
final case class PayloadCommitVerification(
    payload: Option[String] = None,
    reason: Option[String] = None,
    signature: Option[String] = None,
    signer: Option[PayloadUser] = None,
    verified: Option[Boolean] = None
)

object PayloadCommitVerification:
  given JsonCodec[PayloadCommitVerification] = DeriveJsonCodec.gen[PayloadCommitVerification]
