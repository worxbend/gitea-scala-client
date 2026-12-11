package io.worxbend.gitea4s.model

import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path, Paths}

/** Locates the OpenAPI documents vendored at the repository root.
  *
  * Walks up from the working directory so a suite runs from any module, and fails loudly when the document is absent:
  * a test that silently read nothing would pass green.
  */
private[model] object VendoredSpecs:
  def path(document: String): Path =
    Iterator
      .unfold(Option(Paths.get("").toAbsolutePath))(_.map(dir => (dir, Option(dir.getParent))))
      .map(_.resolve(document))
      .find(Files.isRegularFile(_))
      .getOrElse(throw IllegalStateException(s"Cannot find $document"))

  def read(document: String): String =
    Files.readString(path(document), StandardCharsets.UTF_8)
