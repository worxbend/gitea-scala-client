package io.worxbend.gitea4s.model

import zio.json.*

/** A vendored Gitea OpenAPI document the library is built against.
  *
  * @param version the Gitea release the document describes
  * @param document the file name of the vendored OpenAPI document
  */
final case class ApiReference(version: String, document: String)

object ApiReference:
  /** The earlier Gitea 1.26.2 spec, kept for source compatibility. */
  val gitea1262: ApiReference =
    ApiReference(version = "1.26.2", document = "plugin-redoc-2.yaml")

  /** The spec the generated contract and endpoints come from (`SPEC_VERSION` in `tools/generate_contract.py`). */
  val gitea1273: ApiReference =
    ApiReference(version = "1.27.3", document = "gitea-v1.27.3.yaml")

  given JsonCodec[ApiReference] = DeriveJsonCodec.gen[ApiReference]
