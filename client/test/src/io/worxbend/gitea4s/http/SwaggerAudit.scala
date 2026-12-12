package io.worxbend.gitea4s.http

import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path, Paths}
import java.util.Locale

private[http] final case class SwaggerOperation(
    path: String,
    method: String,
    operationId: String,
    parameters: List[GiteaParameter],
    requiredPathParameters: List[String],
    optionalQueryParameters: List[String],
    successResponseLabels: List[String],
    successResponses: List[GiteaResponseLabel],
    nonSuccessResponses: List[GiteaResponseLabel],
    produces: List[String],
    hasRequestBody: Boolean
)

private[http] final case class GiteaResponseLabel(status: String, label: String)

/** Line-based reader for the pinned Gitea swagger document used by the endpoint audit. */
private[http] final class SwaggerAudit(lines: Vector[String]):
  def operationIds: Set[String] =
    lines.iterator
      .filter(_.startsWith("      operationId: "))
      .map(_.stripPrefix("      operationId: ").trim)
      .toSet

  def operation(path: String, method: String): Either[String, SwaggerOperation] =
    for
      pathIndex <- findPath(path)
      methodIndex <- findMethod(pathIndex, method)
      methodBlock = blockAfter(methodIndex, minimumIndent = 6)
      operationId <- findValue(methodBlock, "operationId", s"${method.toUpperCase(Locale.ROOT)} $path")
      parameters = parseParameters(methodBlock)
      responses = parseResponseLabels(methodBlock)
    yield SwaggerOperation(
      path = path,
      method = method.toUpperCase(Locale.ROOT),
      operationId = operationId,
      parameters = parameters.map(p => GiteaParameter(p.name, p.in, p.required)),
      requiredPathParameters = parameters.collect {
        case SwaggerParameter(name, "path", true, _) => name
      },
      optionalQueryParameters = parameters.collect {
        case SwaggerParameter(name, "query", false, _) => name
      },
      successResponseLabels = responses.collect {
        case GiteaResponseLabel(status, label) if status.startsWith("2") => label
      },
      successResponses = responses.filter(_.status.startsWith("2")),
      nonSuccessResponses = responses.filterNot(_.status.startsWith("2")),
      produces = parseProduces(methodBlock),
      hasRequestBody = parameters.exists(_.in == "body")
    )

  def parameterEnumValues(path: String, method: String, name: String): Either[String, List[String]] =
    parameterValues(path, method, name, in = None)

  def pathParameterEnumValues(path: String, method: String, name: String): Either[String, List[String]] =
    parameterValues(path, method, name, in = Some("path"))

  private def parameterValues(
      path: String,
      method: String,
      name: String,
      in: Option[String]
  ): Either[String, List[String]] =
    for
      pathIndex <- findPath(path)
      methodIndex <- findMethod(pathIndex, method)
      methodBlock = blockAfter(methodIndex, minimumIndent = 6)
      parameters = parseParameters(methodBlock)
      parameter <- parameters
        .find(parameter => parameter.name == name && in.forall(_ == parameter.in))
        .toRight {
          val available = parameters.map(parameter => s"${parameter.name}:${parameter.in}").mkString(", ")
          val location = in.fold("")(value => s" $value")
          s"Swagger parameter lookup failed: parameter '$name'$location not found in ${method.toUpperCase(Locale.ROOT)} $path; available parameters: [$available]"
        }
    yield parameter.enumValues

  private lazy val pathLineIndex: Map[String, Int] =
    lines.iterator.zipWithIndex
      .filter((line, _) => line.startsWith("  /") && line.trim.endsWith(":"))
      .map((line, index) => line.trim -> index)
      .distinctBy((key, _) => key)
      .toMap

  private def findPath(path: String): Either[String, Int] =
    pathLineIndex
      .get(s"$path:")
      .toRight(s"Swagger path lookup failed: path not found in ${SwaggerAudit.document}: $path")

  private def findMethod(pathIndex: Int, method: String): Either[String, Int] =
    val needle = s"${method.toLowerCase(Locale.ROOT)}:"
    val path = lines(pathIndex).trim.stripSuffix(":")
    val nextPathIndex = lines.indexWhere(line => line.startsWith("  /") && line.trim.endsWith(":"), pathIndex + 1)
    val end = if nextPathIndex == -1 then lines.length else nextPathIndex
    (pathIndex + 1 until end)
      .find(index => lines(index).trim == needle)
      .toRight(s"Swagger method lookup failed: method ${method.toUpperCase(Locale.ROOT)} not found for path $path")

  private def blockAfter(index: Int, minimumIndent: Int): Vector[String] =
    lines
      .drop(index + 1)
      .takeWhile(line => line.trim.isEmpty || indentation(line) >= minimumIndent)

  private def findValue(block: Vector[String], key: String, context: String): Either[String, String] =
    block
      .find(_.trim.startsWith(s"$key: "))
      .map(_.trim.stripPrefix(s"$key: ").trim)
      .toRight(s"Swagger operation lookup failed: $key not found for $context")

  private def parseParameters(block: Vector[String]): List[SwaggerParameter] =
    val parameterLines = section(block, "parameters:", "responses:")
    parameterEntries(parameterLines).flatMap { entry =>
      for
        name <- entryValue(entry, "name")
        in <- entryValue(entry, "in")
      yield SwaggerParameter(
        name = name,
        in = in,
        required = entryValue(entry, "required").contains("true"),
        enumValues = enumValues(entry)
      )
    }

  private def parseResponseLabels(block: Vector[String]): List[GiteaResponseLabel] =
    val responseLines = block.dropWhile(_.trim != "responses:").drop(1)
    responseEntries(responseLines).flatMap {
      case (status, entry) =>
        responseLabel(entry).map(label => GiteaResponseLabel(status, label))
    }

  private def parseProduces(block: Vector[String]): List[String] =
    block
      .dropWhile(_.trim != "produces:")
      .drop(1)
      .takeWhile(_.trim.startsWith("- "))
      .map(_.trim.stripPrefix("- ").trim)
      .toList

  private def section(block: Vector[String], start: String, end: String): Vector[String] =
    block.dropWhile(_.trim != start).drop(1).takeWhile(_.trim != end)

  private def parameterEntries(parameterLines: Vector[String]): List[Vector[String]] =
    entries(parameterLines, line => line.startsWith(" " * 8 + "- "))

  private def responseEntries(responseLines: Vector[String]): List[(String, Vector[String])] =
    val grouped = entries(responseLines, line => responseStatus(line).nonEmpty)
    grouped.flatMap(entry => responseStatus(entry.headOption.getOrElse("")).map(_ -> entry))

  private def entries(rawLines: Vector[String], entryStart: String => Boolean): List[Vector[String]] =
    rawLines
      .foldLeft(List.empty[Vector[String]]) {
        case (reversedEntries, line) if entryStart(line) => Vector(line) :: reversedEntries
        case (Nil, _)                                    => Nil
        case (current :: done, line)                     => (current :+ line) :: done
      }
      .reverse

  private def responseStatus(line: String): Option[String] =
    val trimmed = line.trim
    Option.when(trimmed.startsWith("'") && trimmed.endsWith(":"))(trimmed.stripPrefix("'").stripSuffix("':"))

  private def entryValue(entry: Vector[String], key: String): Option[String] =
    entry
      .find(_.trim.startsWith(s"$key:"))
      .map(_.trim.stripPrefix(s"$key:").trim.stripPrefix("'").stripSuffix("'"))
      .orElse {
        entry
          .find(_.trim.startsWith(s"- $key:"))
          .map(_.trim.stripPrefix(s"- $key:").trim.stripPrefix("'").stripSuffix("'"))
      }

  private def responseLabel(entry: Vector[String]): Option[String] =
    entry
      .find(_.startsWith(" " * 10 + "$ref:"))
      .map(_.trim.stripPrefix("$ref:").trim.stripPrefix("'").stripSuffix("'"))
      .orElse(responseSchemaType(entry).map(schemaType => s"type:$schemaType"))
      .orElse(entryValue(entry, "description").map(description => s"description: $description"))

  private def responseSchemaType(entry: Vector[String]): Option[String] =
    entry
      .find(_.trim.startsWith("type:"))
      .map(_.trim.stripPrefix("type:").trim)

  private def enumValues(entry: Vector[String]): List[String] =
    entry
      .dropWhile { line =>
        val trimmed = line.trim
        trimmed != "enum:" && trimmed != "- enum:"
      }
      .drop(1)
      .takeWhile(line => line.trim.startsWith("- "))
      .map(_.trim.stripPrefix("- ").trim)
      .toList

  private def indentation(line: String): Int =
    line.takeWhile(_ == ' ').length

private[http] object SwaggerAudit:
  def load(): SwaggerAudit =
    val path = swaggerPath()
    val content = Files.readString(path, StandardCharsets.UTF_8)
    SwaggerAudit(content.linesIterator.toVector)

  private val document = "gitea-v1.27.3.yaml"

  private def swaggerPath(): Path =
    Iterator
      .unfold(Option(Paths.get("").toAbsolutePath))(_.map(dir => (dir, Option(dir.getParent))))
      .map(_.resolve(document))
      .find(Files.isRegularFile(_))
      .getOrElse(throw IllegalStateException(s"Cannot find $document"))

private[http] final case class SwaggerParameter(name: String, in: String, required: Boolean, enumValues: List[String])
