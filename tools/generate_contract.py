#!/usr/bin/python3
"""Generate wire models from the vendored Gitea v1.27.3 Swagger contract.

The generated package is separate from hand-written models so the generator can
be rerun without overwriting application code. All fields, including optional
ones, retain their exact JSON names. Use /usr/bin/python3 (PyYAML is installed
there in the project environment).
"""

from __future__ import annotations

import json
import re
import textwrap
from collections.abc import Callable, Iterable
from dataclasses import dataclass
from functools import cache
from pathlib import Path

import yaml


ROOT = Path(__file__).resolve().parent.parent
# The vendored Gitea release the generator reads; ApiReference.gitea1273 names the same document.
SPEC_VERSION = "1.27.3"
SPEC_FILE = f"gitea-v{SPEC_VERSION}.yaml"
SPEC = yaml.safe_load((ROOT / SPEC_FILE).read_text())
# Bodies Gitea sends that the spec does not model. Runner registration answers 200 with JSON `{"token": ...}`, but
# the spec only declares a `token` header on a schema-less `RegistrationToken` response.
SUPPLEMENTARY_DEFINITIONS = {
    "RunnerRegistrationToken": {
        "description": "RunnerRegistrationToken is the token a Gitea Actions runner registers with",
        "type": "object",
        "required": ["token"],
        "properties": {"token": {"type": "string", "description": "The registration token"}},
    },
}
# Every definition the generator emits a model for: the spec's own, then the supplementary ones.
DEFINITIONS = {**SPEC["definitions"], **SUPPLEMENTARY_DEFINITIONS}
MODELS = ROOT / "core/src/io/worxbend/gitea4s/model/contract"
CLIENT = ROOT / "client/src/io/worxbend/gitea4s"
HANDWRITTEN_MODELS = ROOT / "core/src/io/worxbend/gitea4s/model"
# Operations hand-written in api/*Api.scala instead of generated, with the signature the docs list for each.
# The trailing parameters and result every attachment upload signature shares.
ATTACHMENT_UPLOAD_TAIL = "upload: AttachmentUpload, name: Option[String] = None): IO[GiteaError, contract.Attachment]"
EXCEPTIONAL_OPERATIONS = {
    "downloadArtifact": (
        "downloadArtifact(owner: String, repo: String, artifactId: String): IO[GiteaError, Chunk[Byte]]"
    ),
    "issueCreateIssueCommentAttachment": (
        f"createCommentAttachment(owner: String, repo: String, id: Long, {ATTACHMENT_UPLOAD_TAIL}"
    ),
    "issueCreateIssueAttachment": (
        f"createIssueAttachment(owner: String, repo: String, index: Long, {ATTACHMENT_UPLOAD_TAIL}"
    ),
    "repoCreateReleaseAttachment": f"createAttachment(owner: String, repo: String, id: Long, {ATTACHMENT_UPLOAD_TAIL}",
}
# Operation groups wired into GiteaClient; a new group needs hand-written facade and client wiring.
CLIENT_NAMESPACES = {
    "Actions", "Admin", "Catalog", "Issues", "Notifications", "Orgs",
    "Packages", "Releases", "Repos", "Teams", "Users",
}
QUERY_ENUMS = {
    ("adminListHooks", "type"): "AdminHookType",
    ("listPackages", "type"): "PackageType",
    ("issueSearchIssues", "state"): "IssueSearchState",
    ("issueSearchIssues", "type"): "IssueSearchType",
    ("notifyGetRepoList", "subject-type"): "NotificationSubjectType",
    ("repoCompareDiff", "output"): "CompareOutput",
}
# Query enums kept as hand-written files: CompareOutput.scala predates the generator and is
# referenced by hand-written client code, so the generator must not emit it into QueryEnums.scala.
HANDWRITTEN_ENUMS = {"CompareOutput"}
# Hand-written Scala sources that live beside generated output in the model package.
HANDWRITTEN_MODEL_FILES = {"CompareOutput.scala", "TeamSearchResult.scala"}
CONTRACT_MODEL_PACKAGE = "io.worxbend.gitea4s.model.contract"
# Longest line the generator emits; wider code and Scaladoc is wrapped.
MAX_LINE = 120
# Short type names scala_type emits, with the import each needs; no contract definition may shadow them.
IMPORTED_TYPES = {"Instant": "java.time.Instant", "Json": "zio.json.ast.Json"}
# The timestamp every generated fixture and wire sample uses for a date-time value.
SAMPLE_INSTANT = "2026-09-29T00:00:00Z"
# The secret value redaction specs feed in and expect never to see rendered.
REDACTION_SENTINEL = "s3cr3t"


def query_enum(operation_id: str, parameter: str) -> str | None:
    """The Scala enum typing query parameter `parameter` of `operation_id`, or None when it is untyped."""
    return QUERY_ENUMS.get((operation_id, parameter))


def enum_case_name(value: str) -> str:
    """The Scala enum case generated for one allowed query value, e.g. `pull-request` -> `PullRequest`."""
    return "".join(part.capitalize() for part in re.split(r"[-_]", value))


SUPPORTED_METHODS = {"GET", "POST", "PUT", "PATCH", "DELETE"}
TEMPLATED_SEGMENT = re.compile(r"\{[^{}]+\}")
SCALA_KEYWORDS = {
    "abstract", "case", "catch", "class", "def", "do", "else", "enum",
    "export", "extends", "false", "final", "finally", "for", "forSome",
    "given", "if", "implicit", "import", "lazy", "match", "new", "null",
    "object", "override", "package", "private", "protected", "return",
    "sealed", "super", "then", "this", "throw", "trait", "true", "try",
    "type", "val", "var", "while", "with", "yield", "end", "inline",
    "opaque", "open", "transparent", "using", "extension", "infix",
}
SENSITIVE_FIELD_NAMES = {
    "remote_password", "password", "mirror_password", "mirror_token", "auth_password",
    "auth_token", "aws_access_key_id", "aws_secret_access_key", "client_secret",
    "authorization_header",
}
# Fields whose names are too generic to redact everywhere, but which carry a secret in this model.
SENSITIVE_MODEL_FIELDS = {
    ("CreateOrUpdateSecretOption", "data"), ("AccessToken", "sha1"), ("RunnerRegistrationToken", "token"),
    ("EditHookOption", "config"), ("Hook", "config"),
}
# Value-wrapper models whose whole value may carry a secret (hook config holds `secret`).
SENSITIVE_ALIAS_MODELS = {"CreateHookOptionConfig"}
# Property names that look secret; each match must be redacted or listed in NOT_SENSITIVE_FIELDS.
SECRET_LOOKING_FIELD = re.compile(r"password|secret|token|authorization|private_key", re.IGNORECASE)
# Secret-looking properties that carry no secret, each with the reason.
NOT_SENSITIVE_FIELDS = {
    ("AccessToken", "token_last_eight"): "a display hint, not usable as a credential",
    ("CreateOAuth2ApplicationOptions", "skip_secondary_authorization"): "a boolean flag",
    ("OAuth2Application", "skip_secondary_authorization"): "a boolean flag",
    ("CreateUserOption", "must_change_password"): "a boolean flag",
    ("EditUserOption", "must_change_password"): "a boolean flag",
}


def camel_name(value: str) -> str:
    """A wire name in lower camel case, e.g. `subject-type` -> `subjectType`; never quoted."""
    words = re.split(r"[^A-Za-z0-9]+", value)
    return words[0] + "".join(word[:1].upper() + word[1:] for word in words[1:])


def quoted(name: str) -> str:
    """`name` as a Scala identifier: backquoted when it is a reserved word."""
    return f"`{name}`" if name in SCALA_KEYWORDS else name


def identifier(value: str) -> str:
    """The Scala identifier generated for a wire name: camel-cased, backquoted when reserved."""
    return quoted(camel_name(value))


def ref_name(schema: dict) -> str:
    """The definition name a `$ref` schema points at, e.g. `#/definitions/User` -> `User`."""
    return schema["$ref"].split("/")[-1]


def scala_type(schema: dict, qualifier: str = "") -> str:
    """The Scala type of a schema; `qualifier` prefixes every contract definition name, at any depth."""
    if "$ref" in schema:
        return qualifier + ref_name(schema)
    kind = schema.get("type")
    if kind == "string":
        return "Instant" if schema.get("format") == "date-time" else "String"
    if kind == "integer":
        return "Long" if schema.get("format") in ("int64", "uint64") else "Int"
    if kind == "number":
        return "Double"
    if kind == "boolean":
        return "Boolean"
    if kind == "array":
        return f"List[{scala_type(schema.get('items', {}), qualifier)}]"
    if kind == "object":
        additional = schema.get("additionalProperties")
        if isinstance(additional, dict):
            return f"Map[String, {scala_type(additional, qualifier)}]"
        if additional is True:
            return "Map[String, Json]"
        if not schema.get("properties"):
            return "Json"
    if kind is None:
        return "Json"
    raise ValueError(f"no Scala type for schema {schema}: inline objects and unknown kinds need a definition")


DOC_COMMENT = re.compile(r"/\*\*.*?\*/", re.DOTALL)


def uses_type(source: str, name: str) -> bool:
    """Whether code outside doc comments names `name` unqualified (keeps -Wunused:all clean)."""
    return re.search(rf"(?<![\w.]){name}\b", DOC_COMMENT.sub("", source)) is not None


def type_imports(source: str, qualified_prefix: str) -> str:
    """Import lines for IMPORTED_TYPES the source uses, limited to those under `qualified_prefix`."""
    return "".join(
        f"import {qualified}\n"
        for name, qualified in IMPORTED_TYPES.items()
        if qualified.startswith(qualified_prefix) and uses_type(source, name)
    )


def java_imports(source: str) -> str:
    """The java.* import group the source needs, set off by a blank line as hand-written sources do."""
    lines = type_imports(source, "java.")
    return f"{lines}\n" if lines else ""


def doc_text(text: str) -> str:
    """Spec prose as one Scaladoc-safe line: whitespace collapsed, `/*` unable to open a nested comment
    and `*/` unable to close one."""
    return " ".join(text.split()).replace("/*", "/&#42;").replace("*/", "*&#47;")


def doc_comment(text: str, indent: int, tags: tuple[str, ...] = ()) -> str:
    """A Scaladoc comment: one line when it fits, else wrapped to MAX_LINE with tags after a blank line.

    Paragraphs in `text` are separated by blank lines; `tags` are complete lines such as `@param x ...`.
    """
    pad = " " * indent
    paragraphs = [doc_text(paragraph) for paragraph in text.split("\n\n")]
    one_line = f"{pad}/** {paragraphs[0]} */"
    if len(paragraphs) == 1 and not tags and len(one_line) <= MAX_LINE:
        return one_line + "\n"

    def wrapped(line: str, first: str, rest: str) -> list[str]:
        return textwrap.wrap(
            line, MAX_LINE, initial_indent=first, subsequent_indent=rest,
            break_long_words=False, break_on_hyphens=False,
        )

    star = f"{pad}  * "
    lines = wrapped(paragraphs[0], f"{pad}/** ", star)
    for paragraph in paragraphs[1:]:
        lines += [star.rstrip(), *wrapped(paragraph, star, star)]
    if tags:
        lines.append(star.rstrip())
        for tag in tags:
            lines += wrapped(doc_text(tag), star, star + "  ")
    return "\n".join([*lines, f"{pad}  */"]) + "\n"


def handwritten_model_names() -> set[str]:
    """Simple names of the top-level types declared in the hand-written `model` package."""
    declaration = re.compile(r"^(?:final |sealed |abstract )*(?:case class|class|enum|trait|opaque type|type) (\w+)", re.M)
    return {
        name
        for source in HANDWRITTEN_MODELS.glob("*.scala")
        for name in declaration.findall(source.read_text())
    }


HANDWRITTEN_MODEL_NAMES = handwritten_model_names()


def allowed_values(definition: dict) -> list[str]:
    """The closed set of wire values a property declares, directly or on its array items; empty when open."""
    return definition.get("enum", definition.get("items", {}).get("enum", []))


def property_doc(definition: dict) -> str:
    """A property's spec description followed by its allowed values; empty when the spec gives neither."""
    description = definition.get("description", "")
    allowed = ", ".join(f"`{value}`" for value in allowed_values(definition))
    if not allowed:
        return description
    sentence = doc_text(description)
    if sentence and not sentence.endswith((".", "!", "?")):
        sentence += "."
    return " ".join(part for part in (sentence, f"Allowed values: {allowed}.") if part)


def model_doc(name: str, schema: dict) -> str:
    """Class Scaladoc from the spec description, the hand-written counterpart, the wire shape and properties."""
    paragraphs = [schema["description"]] if schema.get("description") else []
    if name in HANDWRITTEN_MODEL_NAMES:
        paragraphs.append(f"Hand-written counterpart: `io.worxbend.gitea4s.model.{name}`.")
    if not is_record(schema):
        wire_type = schema.get("type")
        paragraphs.append(f"Encodes as the bare JSON {wire_type} value, not as an object with a `value` field.")
    tags = tuple(
        f"@param {camel_name(field)} {doc}"
        for field, definition in schema.get("properties", {}).items()
        if (doc := property_doc(definition))
    )
    if not paragraphs:
        paragraphs.append(fallback_summary(name, schema))
    if is_record(schema) and (note := required_fields_note(schema)):
        paragraphs.append(note)
    return doc_comment("\n\n".join(paragraphs), 0, tags)


def fallback_summary(name: str, schema: dict) -> str:
    """The lead sentence of a model the spec leaves undescribed: its redaction, or the operations that use it."""
    if is_sensitive_model(name, schema):
        return f"`{name}` carries credentials, so its `toString` hides all values."
    users = operations_using_definition().get(name, ())
    if not users:
        return f"`{name}` appears only nested inside other contract models."
    return "Read or sent by " + ", ".join(f"`{operation_id}`" for operation_id in users) + "."


def required_fields_note(schema: dict) -> str:
    """Which fields a record needs on the wire, and how to construct it; empty when every field is optional."""
    names = [f"`{camel_name(field)}`" for field in required_in_order(schema)]
    if not names:
        return ""
    return (
        f"Required on the wire: {', '.join(names)}. Construct with named arguments; optional fields default to "
        "`None` and are omitted from the JSON."
    )


def body_definition(schema: dict) -> dict:
    """The schema a body or response carries: the item schema for an array, else the schema itself."""
    return schema.get("items", {}) if schema.get("type") == "array" else schema


@cache
def operations_using_definition() -> dict[str, tuple[str, ...]]:
    """Definition name -> ids of the spec operations whose body or 2xx response is, or lists, that definition."""
    users: dict[str, list[str]] = {}
    for _, _, operation in spec_operations():
        schemas = [p.get("schema", {}) for p in operation.get("parameters", ()) if p["in"] == "body"]
        schemas += [success_schema(response) or {} for _, response in success_responses(operation)]
        for schema in schemas:
            target = body_definition(schema)
            if "$ref" in target and operation["operationId"] not in users.setdefault(ref_name(target), []):
                users[ref_name(target)].append(operation["operationId"])
    return {name: tuple(ids) for name, ids in users.items()}


def model(name: str, schema: dict) -> str:
    return model_doc(name, schema) + model_definition(name, schema)


def is_record(schema: dict) -> bool:
    """Whether a definition becomes a case class of named fields rather than a single-value wrapper."""
    return schema.get("type") == "object" and bool(schema.get("properties"))


def required_fields(schema: dict) -> set[str]:
    """The properties a definition declares as required on the wire."""
    return set(schema.get("required", ()))


def required_in_order(schema: dict) -> list[str]:
    """The required properties of a record, in declaration order."""
    required = required_fields(schema)
    return [field for field in schema["properties"] if field in required]


def optional_in_order(schema: dict) -> list[str]:
    """The optional properties of a record, in declaration order."""
    required = required_fields(schema)
    return [field for field in schema["properties"] if field not in required]


def model_definition(name: str, schema: dict) -> str:
    if not is_record(schema):
        return alias_model(name, schema)

    required = required_fields(schema)
    params = ",\n".join(
        field_declaration(field, definition, field in required)
        for field, definition in schema["properties"].items()
    )
    return case_class_with_companion(
        name, schema, f"(\n{params}\n)", f"  given JsonCodec[{name}] = DeriveJsonCodec.gen[{name}]\n"
    )


def case_class_with_companion(name: str, schema: dict, params: str, given: str) -> str:
    """A case class with `params`, a redacted `toString` when the model is sensitive, and a companion holding
    `given`."""
    redaction = redacted_to_string(name) if is_sensitive_model(name, schema) else ""
    return (
        f"final case class {name}{params}{':' if redaction else ''}\n{redaction}\n"
        f"object {name}:\n"
        f"{given}"
    )


def field_declaration(field: str, definition: dict, required: bool) -> str:
    """One case class parameter; an optional field is an `Option` defaulting to `None`."""
    annotation = f"@jsonField({scala_literal(field)}) " if camel_name(field) != field else ""
    tpe = scala_type(definition)
    declared = f"{identifier(field)}: {tpe}" if required else f"{identifier(field)}: Option[{tpe}] = None"
    return f"    {annotation}{declared}"


def sensitive_fields(name: str, schema: dict) -> set[str]:
    """Properties of an object model whose values must never appear in `toString`."""
    return {
        field for field in schema.get("properties", {})
        if field in SENSITIVE_FIELD_NAMES or (name, field) in SENSITIVE_MODEL_FIELDS
    }


def is_sensitive_model(name: str, schema: dict) -> bool:
    """The single redaction rule: whether a model's `toString` must hide its values."""
    return name in SENSITIVE_ALIAS_MODELS or bool(sensitive_fields(name, schema))


def check_redaction_lists() -> None:
    """Fails when a redaction list names something the spec lacks, or a secret-looking field is unclassified."""
    properties = {(name, field) for name, schema in DEFINITIONS.items() for field in schema.get("properties", {})}
    field_names = {field for _, field in properties}
    stale = sorted(SENSITIVE_FIELD_NAMES - field_names)
    assert not stale, f"SENSITIVE_FIELD_NAMES entries no definition declares: {stale}"
    stale_pairs = sorted((SENSITIVE_MODEL_FIELDS | set(NOT_SENSITIVE_FIELDS)) - properties)
    assert not stale_pairs, f"SENSITIVE_MODEL_FIELDS or NOT_SENSITIVE_FIELDS pairs the spec lacks: {stale_pairs}"
    stale_models = sorted(SENSITIVE_ALIAS_MODELS - set(DEFINITIONS))
    assert not stale_models, f"SENSITIVE_ALIAS_MODELS names that are not definitions: {stale_models}"
    unclassified = sorted(
        (name, field) for name, field in properties
        if SECRET_LOOKING_FIELD.search(field)
        and field not in sensitive_fields(name, DEFINITIONS[name])
        and (name, field) not in NOT_SENSITIVE_FIELDS
    )
    assert not unclassified, (
        f"secret-looking fields neither redacted nor in NOT_SENSITIVE_FIELDS: {unclassified}"
    )


def redacted_to_string(name: str) -> str:
    return f'  override def toString: String = "{name}(<redacted>)"\n'


def alias_model(name: str, schema: dict) -> str:
    value_type = scala_type(schema)
    return case_class_with_companion(
        name,
        schema,
        f"(value: {value_type})",
        f"  given JsonCodec[{name}] = JsonCodec(\n"
        f"    summon[JsonEncoder[{value_type}]].contramap(_.value),\n"
        f"    summon[JsonDecoder[{value_type}]].map({name}.apply)\n"
        f"  )\n",
    )


# Members every case class synthesizes; a field named the same would clash with or shadow them.
CASE_CLASS_MEMBERS = {
    "copy", "toString", "hashCode", "equals", "canEqual", "productArity", "productPrefix", "productElement",
}


def identifier_clashes(pairs: Iterable[tuple[str, str]], reserved: set[str]) -> dict[str, list[str]]:
    """Scala identifier -> wire names, for identifiers several wire names share or that are reserved."""
    wire_names: dict[str, list[str]] = {}
    for scala_name, wire_name in pairs:
        wire_names.setdefault(scala_name, []).append(wire_name)
    return {name: wires for name, wires in wire_names.items() if len(wires) > 1 or name in reserved}


def check_model_fields(name: str, schema: dict) -> None:
    """Fails when two wire fields map to one Scala identifier, or one clashes with a case class member."""
    clashes = identifier_clashes(
        ((identifier(field), field) for field in schema.get("properties", {})), CASE_CLASS_MEMBERS
    )
    assert not clashes, f"{name}: field identifiers clash (identifier: wire names): {clashes}"


def generate_models() -> None:
    MODELS.mkdir(parents=True, exist_ok=True)
    for name, schema in DEFINITIONS.items():
        source = model(name, schema)
        text = (
            f"package {CONTRACT_MODEL_PACKAGE}\n\n"
            f"{java_imports(source)}"
            "import zio.json.*\n"
            f"{type_imports(source, 'zio.')}\n"
            f"{source}"
        )
        (MODELS / f"{name}.scala").write_text(text)


def query_parameter(operation_id: str, key: str) -> dict:
    """The query parameter `key` of a spec operation; fails naming both when the spec lacks it."""
    for parameter in spec_operation(operation_id).get("parameters", ()):
        if parameter["name"] == key:
            return parameter
    raise KeyError(f"{operation_id}: no parameter named {key} (see QUERY_ENUMS)")


def checked_case_names(enum_name: str, values: list[str]) -> list[str]:
    """The enum case name of each wire value; fails naming the values whose names are invalid or collide."""
    names = [enum_case_name(value) for value in values]
    invalid = [value for value, name in zip(values, names) if not re.fullmatch(r"[A-Z][A-Za-z0-9]*", name)]
    assert not invalid, f"{enum_name}: wire values without a valid case name: {invalid}"
    colliding = [value for value, name in zip(values, names) if names.count(name) > 1]
    assert not colliding, f"{enum_name}: wire values sharing a case name: {colliding}"
    return names


# Extra Scaladoc for a generated query enum that shares its name with a hand-written model enum.
QUERY_ENUM_NOTES = {
    "NotificationSubjectType": (
        "Its JSON-side counterpart, which reads the subject type of a notification, is "
        "[[io.worxbend.gitea4s.model.NotificationSubjectType]]."
    ),
}


def operation_route(operation_id: str) -> tuple[str, str]:
    """The (METHOD, path) a spec operation is served at; fails naming an id the spec lacks."""
    if operation_id not in ROUTES_BY_ID:
        raise KeyError(f"no spec operation with id {operation_id}")
    return ROUTES_BY_ID[operation_id]


def query_enum_doc(enum_name: str, operation_id: str, key: str) -> str:
    """The Scaladoc of a generated query enum: which query parameter of which operation it fills."""
    method, path = operation_route(operation_id)
    note = QUERY_ENUM_NOTES.get(enum_name)
    text = f"Fills the `{key}` query parameter of `{method} {path}` (`{operation_id}`)."
    return doc_comment(f"{text} {note}" if note else text, 0)


def query_enum_source(enum_name: str, operation_id: str, key: str) -> list[str]:
    """The Scala enum lines for one QUERY_ENUMS parameter, each case carrying its wire value."""
    values = allowed_values(query_parameter(operation_id, key))
    cases = [
        f"  case {name} extends {enum_name}({scala_literal(value)})"
        for value, name in zip(values, checked_case_names(enum_name, values))
    ]
    query_value = [
        "",
        "  /** The wire value, under the name the hand-written query enums use. */",
        "  def queryValue: String = value",
    ]
    return [query_enum_doc(enum_name, operation_id, key).rstrip("\n"),
            f"enum {enum_name}(val value: String):", *cases, *query_value, ""]


def generate_query_enums() -> None:
    lines = [f"package {CONTRACT_MODEL_PACKAGE}", ""]
    for (operation_id, key), enum_name in QUERY_ENUMS.items():
        if enum_name not in HANDWRITTEN_ENUMS:
            lines += query_enum_source(enum_name, operation_id, key)
    (MODELS / "QueryEnums.scala").write_text("\n".join(lines))


def model_fixture(name: str) -> object:
    """Sample wire JSON for definition `name`, cutting recursion where it refers back to itself."""
    return sample_value(DEFINITIONS[name], frozenset({name}))


def sample_value(schema: dict, visited: frozenset[str] = frozenset()) -> object:
    if schema.get("enum"):
        return schema["enum"][0]
    if "$ref" in schema:
        name = ref_name(schema)
        if name in visited:
            return {}
        return sample_value(DEFINITIONS[name], visited | {name})
    kind = schema.get("type")
    if kind == "object":
        additional = schema.get("additionalProperties")
        if isinstance(additional, dict):
            return {"example": sample_value(additional, visited)}
        if additional is True:
            return {"example": "example"}
        return {
            key: sample_value(value, visited)
            for key, value in schema.get("properties", {}).items()
        }
    if kind == "array":
        item = schema.get("items", {})
        if "$ref" in item and ref_name(item) in visited:
            return []
        return [sample_value(item, visited)]
    if kind == "string":
        return SAMPLE_INSTANT if schema.get("format") == "date-time" else "example"
    if kind == "integer":
        return 3
    if kind == "number":
        return 3.5
    if kind == "boolean":
        return False
    return None


MODEL_SPEC_IMPORTS = ("zio.json.*", "zio.test.*")


def spec_case(name: str, lines: list[str]) -> str:
    """One `test(name) { ... }` of a generated suite; `lines` may carry already-indented continuations."""
    body = "".join(f"        {line}\n" for line in lines)
    return f"      test({scala_literal(name)}) {{\n{body}      }}"


@dataclass(frozen=True)
class SpecFile:
    """A generated ZIO spec object: package, imports, private helper members and suite label."""

    package: str
    imports: tuple[str, ...]
    name: str
    suite: str
    members: str = ""

    def source(self, cases: list[str]) -> str:
        imports = "".join(f"import {name}\n" for name in self.imports)
        return (
            f"package {self.package}\n\n{imports}\n"
            f"object {self.name} extends ZIOSpecDefault:\n{self.members}"
            "  def spec: Spec[Any, Any] =\n"
            f"    suite({scala_literal(self.suite)})(\n" + ",\n".join(cases) + "\n    )\n"
        )


MODEL_SPEC_DIR = ROOT / "core/test/src/io/worxbend/gitea4s/model/contract"
GENERATED_MODEL_SPECS = (
    "GeneratedModelsSpec.scala", "GeneratedRedactionSpec.scala", "GeneratedNullToleranceSpec.scala",
    "GeneratedRequiredFieldsSpec.scala",
)
# Spec member: the top-level JSON keys a model writes after decoding `json`, or None when it does not decode.
ROUND_TRIP_FIELDS = (
    "  private def roundTripFields[A: JsonCodec](json: String): Option[Set[String]] =\n"
    "    json.fromJson[A].toOption.flatMap(_.toJson.fromJson[Json].toOption).collect {\n"
    "      case Json.Obj(values) => values.map(_._1).toSet\n"
    "    }\n\n"
)
ROUND_TRIP_SPEC_IMPORTS = ("zio.json.*", "zio.json.ast.Json", "zio.test.*")


def wire_keys(fixture: dict) -> str:
    """A Scala `Set` of the fixture keys a model writes back: those whose sample is not JSON null."""
    return packed("Set", [json.dumps(key) for key, value in fixture.items() if value is not None], 8)


def generate_model_tests() -> None:
    tests = MODEL_SPEC_DIR
    tests.mkdir(parents=True, exist_ok=True)
    cases = []
    for name, schema in DEFINITIONS.items():
        fixture = model_fixture(name)
        checks = ["decoded.isRight", f"decoded.flatMap(value => value.toJson.fromJson[{name}]) == decoded"]
        lines = [f"val json = {scala_string(fixture)}", f"val decoded = json.fromJson[{name}]"]
        if is_record(schema):
            lines.append(f"val expected = {wire_keys(fixture)}")
            checks.append(f"roundTripFields[{name}](json).contains(expected)")
        cases.append(spec_case(name, [*lines, render(Call("assertTrue", tuple(checks)), 8)]))
    models_spec = SpecFile(
        CONTRACT_MODEL_PACKAGE, ROUND_TRIP_SPEC_IMPORTS, "GeneratedModelsSpec",
        "every current-contract model round-trips all declared fields", ROUND_TRIP_FIELDS,
    )
    (tests / "GeneratedModelsSpec.scala").write_text(models_spec.source(cases))

    legacy_cases = []
    for name in ("User", "Repository", "Issue", "PullRequest", "Comment", "Release", "Team", "PRBranchInfo"):
        schema = DEFINITIONS[name]
        fixture = scala_string(model_fixture(name))
        expected = packed("Set", [json.dumps(field) for field in schema["properties"]], 8)
        legacy_cases.append(spec_case(name, [
            f"val json = {fixture}",
            f"val expected = {expected}",
            f"assertTrue(roundTripFields[{name}](json).contains(expected))",
        ]))
    legacy_spec = SpecFile(
        "io.worxbend.gitea4s.model", ROUND_TRIP_SPEC_IMPORTS, "ExistingContractModelsSpec",
        "handwritten response models retain every current field", ROUND_TRIP_FIELDS,
    )
    (tests.parent / "ExistingContractModelsSpec.scala").write_text(legacy_spec.source(legacy_cases))
    generate_redaction_tests(tests)
    generate_null_tolerance_tests(tests)
    generate_required_field_tests(tests)


def packed(head: str, items: list[str], indent: int) -> str:
    """`head(items...)` on one line when it fits, else items filled into lines of at most MAX_LINE."""
    one_line = f"{head}({', '.join(items)})"
    if indent + len(one_line) <= MAX_LINE:
        return one_line
    inner = " " * (indent + 2)
    lines: list[str] = []
    for item in items:
        candidate = f"{lines[-1]} {item}," if lines else ""
        if lines and len(candidate) <= MAX_LINE:
            lines[-1] = candidate
        else:
            lines.append(f"{inner}{item},")
    lines[-1] = lines[-1].rstrip(",")
    return f"{head}(\n" + "\n".join(lines) + f"\n{' ' * indent})"


def scala_literal(value: str) -> str:
    """`value` as a Scala string literal; JSON string escaping is valid Scala escaping."""
    return json.dumps(value)


def scala_string(value: object) -> str:
    """A Scala string literal holding `value` encoded as compact JSON."""
    return json.dumps(json.dumps(value, separators=(",", ":")))


def secret_fixture(name: str, schema: dict) -> object:
    """Wire JSON for a model that is_sensitive_model accepts, with every secret set to the sentinel."""
    if not is_record(schema):
        return {"example": REDACTION_SENTINEL}
    fixture = model_fixture(name)
    for field in sensitive_fields(name, schema):
        fixture[field] = secret_value(schema["properties"][field])
    return fixture


def secret_value(definition: dict) -> object:
    """The sentinel shaped for a field: inside a `secret` entry for a map, else the bare string."""
    if definition.get("type") == "object" and "additionalProperties" in definition:
        return {"secret": REDACTION_SENTINEL}
    return REDACTION_SENTINEL


def redaction_assertion(name: str) -> Call:
    return Call(
        "assertTrue",
        (f'rendered == Right("{name}(<redacted>)")', f'!rendered.exists(_.contains("{REDACTION_SENTINEL}"))'),
    )


def generate_redaction_tests(tests: Path) -> None:
    cases = [
        spec_case(name, [
            f"val rendered = {scala_string(secret_fixture(name, schema))}.fromJson[{name}].map(_.toString)",
            render(redaction_assertion(name), 8),
        ])
        for name, schema in DEFINITIONS.items()
        if is_sensitive_model(name, schema)
    ]
    redaction_spec = SpecFile(
        CONTRACT_MODEL_PACKAGE, MODEL_SPEC_IMPORTS, "GeneratedRedactionSpec",
        "contract models carrying secrets never render them",
    )
    (tests / "GeneratedRedactionSpec.scala").write_text(redaction_spec.source(cases))


def generate_null_tolerance_tests(tests: Path) -> None:
    cases = []
    for name, schema in DEFINITIONS.items():
        if not is_record(schema):
            continue
        optional = optional_in_order(schema)
        if not optional:
            continue
        fixture = model_fixture(name)
        minimal = {field: fixture[field] for field in required_in_order(schema)}
        nulls = {**minimal, **{field: None for field in optional}, "__unknown": 1}
        assertion = Call("assertTrue", ("decoded.isRight", f"decoded == {scala_string(minimal)}.fromJson[{name}]"))
        cases.append(spec_case(name, [f"val decoded = {scala_string(nulls)}.fromJson[{name}]", render(assertion, 8)]))
    null_tolerance_spec = SpecFile(
        CONTRACT_MODEL_PACKAGE, MODEL_SPEC_IMPORTS, "GeneratedNullToleranceSpec",
        "contract models read null optionals as None and ignore unknown fields",
    )
    (tests / "GeneratedNullToleranceSpec.scala").write_text(null_tolerance_spec.source(cases))


def generate_required_field_tests(tests: Path) -> None:
    """For each required field: leaving it out fails with zio-json's `(missing)` error, and null fails with an error
    naming that field."""
    cases = []
    for name, schema in DEFINITIONS.items():
        if not is_record(schema):
            continue
        fixture = model_fixture(name)
        required = required_in_order(schema)
        minimal = {field: fixture[field] for field in required}
        for field in required:
            without = {key: value for key, value in minimal.items() if key != field}
            missing = scala_literal(f".{field}(missing)")
            cases.append(spec_case(f"{name}.{field} missing", [
                f"assertTrue({scala_string(without)}.fromJson[{name}] == Left({missing}))",
            ]))
            if fixture[field] is not None:
                field_error = scala_literal(f".{field}(")
                cases.append(spec_case(f"{name}.{field} null", [
                    f"assertTrue({scala_string({**minimal, field: None})}.fromJson[{name}]"
                    f".left.exists(_.startsWith({field_error})))",
                ]))
    required_spec = SpecFile(
        CONTRACT_MODEL_PACKAGE, MODEL_SPEC_IMPORTS, "GeneratedRequiredFieldsSpec",
        "contract models reject a missing or null required field",
    )
    (tests / "GeneratedRequiredFieldsSpec.scala").write_text(required_spec.source(cases))


def spec_operations() -> list[tuple[str, str, dict]]:
    return [
        (path, method.upper(), operation)
        for path, methods in SPEC["paths"].items()
        for method, operation in methods.items()
        if isinstance(operation, dict) and "operationId" in operation
    ]


OPERATIONS_BY_ID = {operation["operationId"]: operation for _, _, operation in spec_operations()}
ROUTES_BY_ID = {operation["operationId"]: (method, path) for path, method, operation in spec_operations()}


def spec_operation(operation_id: str) -> dict:
    return OPERATIONS_BY_ID[operation_id]


@cache
def handwritten_operation_ids() -> frozenset[str]:
    """Operation ids declared in GiteaEndpoints.scala, in named-argument (including `copy`) or positional form.

    The positional path may be a literal or a reference such as `repoGet.path`.
    """
    source = (CLIENT / "http/GiteaEndpoints.scala").read_text()
    named = re.findall(r'\boperationId = "([^"]+)"', source)
    methods = "|".join(sorted(SUPPORTED_METHODS))
    path = r'(?:"/[^"]*"|[\w.]+)'
    positional = re.findall(rf'GiteaEndpoint\(\s*"(?:{methods})",\s*{path},\s*"([^"]+)"', source)
    return frozenset(named) | frozenset(positional)


@cache
def remaining_operations() -> tuple[tuple[str, str, dict], ...]:
    """Spec operations the generator owns: neither hand-written nor exceptional. Computed once per run."""
    implemented = handwritten_operation_ids()
    return tuple(
        (path, method, operation)
        for path, method, operation in spec_operations()
        if operation["operationId"] not in implemented
        and operation["operationId"] not in EXCEPTIONAL_OPERATIONS
    )


def check_query_collection_format(operation: dict, query: dict) -> None:
    """Fails on an array query parameter query_array cannot send: not `multi`, or required."""
    if query.get("type") == "array":
        assert query.get("collectionFormat") == "multi", (
            f"{operation['operationId']}: unsupported collectionFormat for query {query['name']}"
        )
        assert not query.get("required"), (
            f"{operation['operationId']}: required array query {query['name']} is unsupported (query_array expects an Option)"
        )


def check_generated_dirs() -> None:
    """Fails when a generated location holds a Scala file this run did not account for; never deletes.

    Directories shared with hand-written sources are checked only for the `Generated*` files the
    generator owns there.
    """
    groups = operation_groups()
    expected = {
        (MODELS, "*.scala"): {f"{name}.scala" for name in DEFINITIONS} | {"QueryEnums.scala"} | HANDWRITTEN_MODEL_FILES,
        (CLIENT / "api/generated", "*.scala"): {f"{group}Operations.scala" for group in groups},
        (CLIENT / "internal/generated", "*.scala"): {f"Live{group}Operations.scala" for group in groups},
        (CLIENT / "http", "Generated*.scala"): {"GeneratedEndpoints.scala"} | {f"Generated{group}Requests.scala" for group in groups},
        (WIRE_SPEC_DIR, "Generated*.scala"): {f"{name}.scala" for name, _ in wire_spec_chunks()} | {AUDIT_EXPECTATIONS_FILE},
        (MODEL_SPEC_DIR, "Generated*.scala"): set(GENERATED_MODEL_SPECS),
    }
    for (directory, pattern), allowed in expected.items():
        unexpected = {path.name for path in directory.glob(pattern)} - allowed
        assert not unexpected, f"unexpected Scala files in {directory}: {sorted(unexpected)}"


def group_for(path: str) -> str:
    if "/actions/" in path:
        return "Actions"
    if "/notifications" in path:
        return "Notifications"
    if path.startswith("/repos/"):
        for part, name in (
            ("/issues", "Issues"), ("/pulls", "Pulls"),
            ("/releases", "Releases"),
        ):
            if part in path:
                return name
        return "Repos"
    root = path.split("/")[1]
    return {
        "user": "Users", "users": "Users", "org": "Orgs",
        "orgs": "Orgs", "admin": "Admin", "teams": "Teams",
        "packages": "Packages",
    }.get(root, "Catalog")


def client_accessor(group: str) -> str:
    """The `GiteaClient` member serving an operation group: the group name in lower case."""
    assert group in CLIENT_NAMESPACES, f"operation group {group} is not wired into GiteaClient"
    return group.lower()


GENERATED_PARAMETER_LOCATIONS = {"path", "query", "body"}


def check_generated_parameters(operation: dict) -> None:
    """Fails on a parameter location the generated request builders cannot send."""
    operation_id = operation["operationId"]
    for parameter in operation.get("parameters", ()):
        location = parameter["in"]
        assert location != "formData", (
            f"{operation_id}: formData parameters must be hand-written (see EXCEPTIONAL_OPERATIONS)"
        )
        assert location in GENERATED_PARAMETER_LOCATIONS, (
            f"{operation_id}: unsupported parameter location {location} for {parameter['name']}"
        )


def parameters(operation: dict) -> tuple[list[dict], list[dict], dict | None]:
    """Path, query and body parameters of a generated operation."""
    check_generated_parameters(operation)
    all_parameters = operation.get("parameters", ())
    return (
        [p for p in all_parameters if p["in"] == "path"],
        [p for p in all_parameters if p["in"] == "query"],
        next((p for p in all_parameters if p["in"] == "body"), None),
    )


def argument_type(p: dict) -> str:
    """The Scala type of an operation parameter, with contract definitions qualified as `contract.X`."""
    return scala_type(p.get("schema", p), CONTRACT_QUALIFIER)


@dataclass(frozen=True)
class Arg:
    """One generated method parameter; `default` is emitted only where the API declares it."""

    name: str
    tpe: str
    default: str | None = None

    def declared(self) -> str:
        """The parameter with its default, as the public API declares it."""
        return f"{self.bare()} = {self.default}" if self.default is not None else self.bare()

    def bare(self) -> str:
        """The parameter without its default, as an override restates it."""
        return f"{self.name}: {self.tpe}"


def query_arg(operation: dict, p: dict) -> Arg:
    enum_name = query_enum(operation["operationId"], p["name"])
    if enum_name is not None:
        element = f"contract.{enum_name}"
        tpe = f"List[{element}]" if p.get("type") == "array" else element
        return Arg(identifier(p["name"]), f"Option[{tpe}]", "None")
    if p.get("required"):
        return Arg(identifier(p["name"]), argument_type(p))
    return Arg(identifier(p["name"]), f"Option[{argument_type(p)}]", "None")


# Members of the generated Live*Operations traits that a parameter named the same would shadow.
RESERVED_ARGUMENT_NAMES = {"config", "executor"}


def check_argument_names(operation: dict) -> None:
    """Fails when two parameters map to one Scala identifier, or one clashes with a reserved name."""
    clashes = identifier_clashes(
        ((name, p["name"]) for name, p in ordered_parameters(operation)), RESERVED_ARGUMENT_NAMES
    )
    assert not clashes, f"{operation['operationId']}: parameter identifiers clash (identifier: wire names): {clashes}"


def ordered_parameters(operation: dict, naming: Callable[[str], str] = identifier) -> list[tuple[str, dict]]:
    """(Scala name, parameter) in declaration order: path, then body (named `body`), then query parameters."""
    paths, queries, body = parameters(operation)
    return [
        *((naming(p["name"]), p) for p in paths),
        *((("body", body),) if body is not None else ()),
        *((naming(p["name"]), p) for p in queries),
    ]


def args_for(operation: dict) -> list[Arg]:
    check_argument_names(operation)
    return [
        query_arg(operation, p) if p["in"] == "query" else Arg(name, argument_type(p))
        for name, p in ordered_parameters(operation)
    ]


def resolved_response(response: dict) -> dict:
    """A response object, following a `$ref` to the shared responses."""
    return SPEC["responses"][ref_name(response)] if "$ref" in response else response


def success_schema(response: dict) -> dict | None:
    return resolved_response(response).get("schema")


CONTRACT_QUALIFIER = "contract."


def status_literal(code: int) -> str:
    return f"StatusCode({code})"


def status_set(codes: Iterable[int]) -> str:
    return f"Set({', '.join(status_literal(code) for code in codes)})"


def lambda_block(*lines: str) -> str:
    """A `response =>` decoder whose body lines sit one level deeper; render indents it in place."""
    return "\n".join(["response =>", *(f"  {line}" for line in lines)])


COMPARE_DECODER = lambda_block(
    f"if output.isDefined then GiteaResponseMapper.decodeStringAt(response, {status_literal(200)}).map(Right(_))",
    f"else GiteaResponseMapper.decodeJsonAt[contract.Compare](response, {status_literal(200)}).map(Left(_))",
)
# Every per-operation deviation from what the spec alone implies, in one place.
#   result:      (Scala result type, decoder expression) replacing the spec-derived pair
#   accept:      Accept expression replacing the one derived from `produces`
#   expected_accept: Accept header the wire spec expects where `accept` is conditional on an argument
#   binary:      the response body is raw bytes, sent through GiteaRequests.binaryFromContract
#   raw_body:    the body parameter is sent verbatim as text/plain instead of JSON
#   fixture:     success body used by the generated wire spec
#   expected:    decode result the wire spec expects for that fixture
OPERATION_OVERRIDES: dict[str, dict] = {
    "repoCompareDiff": {
        "result": ("Either[contract.Compare, String]", COMPARE_DECODER),
        "accept": "if output.isDefined then Accept.TextPlain else Accept.Json",
        # The wire spec passes `output`, so the conditional above sends text/plain.
        "expected_accept": "text/plain",
        "fixture": "diff --git a/file b/file\n",
        "expected": 'Right(Right("diff --git a/file b/file\\n"))',
    },
    "teamSearch": {
        "result": (
            "contract.TeamSearchResult",
            f"response => GiteaResponseMapper.decodeJsonAt[contract.TeamSearchResult](response, {status_literal(200)})",
        ),
    },
    "downloadActionsRunJobLogs": {"result": ("Chunk[Byte]", ""), "binary": True},
    "repoGetEditorConfig": {
        "result": ("String", f"response => GiteaResponseMapper.decodeStringAt(response, {status_literal(200)})"),
        "fixture": "root = true\n",
    },
    "renderMarkdownRaw": {"raw_body": True},
    # The spec gives no body, so these stay `Unit` for compatibility; RUNNER_TOKEN_COMPANIONS read the token.
    **{
        operation_id: {
            "result": ("Unit", f"response => GiteaResponseMapper.decodeUnitAt(response, {status_set([200])})"),
        }
        for operation_id in (
            "adminCreateRunnerRegistrationToken", "orgCreateRunnerRegistrationToken",
            "repoCreateRunnerRegistrationToken", "userCreateRunnerRegistrationToken",
        )
    },
}
# Spec operation -> generated companion that sends the same request and decodes the RunnerRegistrationToken body.
RUNNER_TOKEN_COMPANIONS = {
    "adminCreateRunnerRegistrationToken": "adminRunnerRegistrationToken",
    "orgCreateRunnerRegistrationToken": "orgRunnerRegistrationToken",
    "repoCreateRunnerRegistrationToken": "repoRunnerRegistrationToken",
    "userCreateRunnerRegistrationToken": "userRunnerRegistrationToken",
}
# Key a companion operation carries naming the spec operation whose GiteaEndpoint it reuses.
COMPANION_OF = "x-companion-of"


def override(operation: dict, key: str, default: object = None) -> object:
    return OPERATION_OVERRIDES.get(operation["operationId"], {}).get(key, default)


def success_responses(operation: dict) -> list[tuple[int, dict]]:
    """The 2xx responses of an operation as (status, response), lowest status first."""
    return sorted(
        (int(status), response) for status, response in operation["responses"].items() if status.startswith("2")
    )


def check_success_schemas(operation: dict, typed: list[tuple[int, dict | None]]) -> None:
    """Fails unless every 2xx body shares one schema, and a string body is the only 2xx, as one decoder reads them."""
    codes = [code for code, _ in typed]
    schemas = {json.dumps(schema, sort_keys=True) for _, schema in typed if schema is not None}
    assert len(schemas) <= 1, (
        f"{operation['operationId']}: 2xx responses {codes} declare different schemas; "
        "add a result override to OPERATION_OVERRIDES"
    )
    if any(schema is not None and schema.get("type") == "string" for _, schema in typed):
        assert len(codes) == 1, (
            f"{operation['operationId']}: a string body is decoded at one status, but 2xx responses are {codes}; "
            "add a result override to OPERATION_OVERRIDES"
        )


@dataclass(frozen=True)
class SuccessResult:
    """The Scala result type of an operation and the decoder reading it.

    `present_type` is the type wrapped in `Some` when the result is an `Option` (a 2xx without a body
    gives `None`), and None otherwise.
    """

    scala_type: str
    decoder: str | Call
    present_type: str | None = None


def success(operation: dict) -> SuccessResult:
    """The result an operation's 2xx responses decode to; an OPERATION_OVERRIDES `result` replaces it."""
    forced = override(operation, "result")
    if forced is not None:
        return SuccessResult(*forced)
    codes = success_responses(operation)
    typed = [(status, success_schema(response)) for status, response in codes]
    nonempty = [(status, schema) for status, schema in typed if schema is not None]
    if not nonempty:
        return unit_result(operation, codes)
    check_success_schemas(operation, typed)
    code, schema = nonempty[0]
    if schema.get("type") == "string":
        decoder = f"response => GiteaResponseMapper.decodeStringAt(response, {status_literal(code)})"
        return SuccessResult("String", decoder)
    if carries_secrets(schema):
        return redacted_result(operation, typed, code, schema)
    return json_result(typed, schema)


def unit_result(operation: dict, codes: list[tuple[int, dict]]) -> SuccessResult:
    """`Unit` for 2xx responses without a body; fails when one declares headers that `Unit` would drop."""
    with_headers = [status for status, response in codes if declared_headers(response)]
    assert not with_headers, (
        f"{operation['operationId']}: schema-less 2xx responses {with_headers} declare headers that `Unit` "
        "would drop; add a result override to OPERATION_OVERRIDES"
    )
    return SuccessResult("Unit", unit_decoder([code for code, _ in codes]))


def body_type(schema: dict) -> str:
    """The Scala type a JSON success body decodes to, with an array read as a `Chunk`."""
    if schema.get("type") == "array":
        return f"Chunk[{scala_type(schema['items'], CONTRACT_QUALIFIER)}]"
    return scala_type(schema, CONTRACT_QUALIFIER)


def redacted_result(operation: dict, typed: list[tuple[int, dict | None]], code: int, schema: dict) -> SuccessResult:
    """A secret-bearing body, decoded so a failure never keeps the raw body; only one 2xx is supported."""
    assert len(typed) == 1, (
        f"{operation['operationId']}: a secret-bearing body is decoded redacted at one status, "
        f"but 2xx responses are {[status for status, _ in typed]}; add a redacted decoder for that shape"
    )
    tpe = body_type(schema)
    return SuccessResult(
        tpe, f"response => GiteaResponseMapper.decodeJsonAtRedacted[{tpe}](response, {status_literal(code)})"
    )


def json_result(typed: list[tuple[int, dict | None]], schema: dict) -> SuccessResult:
    """A JSON body: an `Option` when some 2xx has no body, else decoded at every status that has one."""
    tpe = body_type(schema)
    present_codes = [status for status, s in typed if s is not None]
    present = status_set(present_codes)
    if len(present_codes) != len(typed):
        absent = status_set(status for status, s in typed if s is None)
        decoder = Call(f"response => GiteaResponseMapper.decodeOptionalJsonAt[{tpe}]", ("response", present, absent))
        return SuccessResult(f"Option[{tpe}]", decoder, present_type=tpe)
    if len(present_codes) > 1:
        return SuccessResult(tpe, Call(f"response => GiteaResponseMapper.decodeJsonAt[{tpe}]", ("response", present)))
    return SuccessResult(
        tpe, f"response => GiteaResponseMapper.decodeJsonAt[{tpe}](response, {status_literal(present_codes[0])})"
    )


def declared_headers(response: dict) -> dict:
    """The headers a response declares, following a `$ref` to the shared responses."""
    return resolved_response(response).get("headers", {})


def carries_secrets(schema: dict) -> bool:
    """Whether a success body is, or lists, a model whose `toString` is redacted, so a decode failure must not
    keep the raw body."""
    target = body_definition(schema)
    if "$ref" not in target:
        return False
    name = ref_name(target)
    return is_sensitive_model(name, DEFINITIONS[name])


def unit_decoder(codes: list[int]) -> str:
    if codes == [204]:
        return "GiteaResponseMapper.decodeNoContent"
    return f"response => GiteaResponseMapper.decodeUnitAt(response, {status_set(codes)})"


@dataclass(frozen=True)
class Call:
    """A Scala call rendered on one line when it fits, else one argument per line."""

    head: str
    args: tuple[object, ...]
    suffix: str = ""
    step: int = 2

    def flat(self) -> str:
        return f"{self.head}({', '.join(flat(arg) for arg in self.args)}){self.suffix}"


def flat(expr: object) -> str:
    return expr.flat() if isinstance(expr, Call) else str(expr)


def render(expr: object, indent: int) -> str:
    """`expr` placed at column `indent`; continuation lines of a multi-line text are shifted to that column."""
    one_line = flat(expr)
    if not isinstance(expr, Call):
        return one_line.replace("\n", "\n" + " " * indent)
    fits = "\n" not in one_line and indent + len(one_line) <= MAX_LINE
    if not expr.args or fits:
        return one_line
    inner = indent + expr.step
    args = ",\n".join(" " * inner + render(arg, inner) for arg in expr.args)
    return f"{expr.head}(\n{args}\n{' ' * indent}){expr.suffix}"


def text_of(name: str, tpe: str) -> str:
    return name if tpe == "String" else f"{name}.toString"


def path_segments(path: str) -> list[str]:
    return path.lstrip("/").split("/")


def check_path_template(op: dict, path: str) -> None:
    """Fails on a path segment that mixes a `{parameter}` template with literal text."""
    for segment in path_segments(path):
        if "{" in segment or "}" in segment:
            assert TEMPLATED_SEGMENT.fullmatch(segment), f"{op['operationId']}: unsupported path segment {segment}"


def path_expr(path: str, op: dict) -> Call:
    check_path_template(op, path)
    types = {identifier(p["name"]): argument_type(p) for p in parameters(op)[0]}
    values = []
    for segment in path_segments(path):
        if TEMPLATED_SEGMENT.fullmatch(segment):
            name = identifier(segment[1:-1])
            values.append(text_of(name, types[name]))
        else:
            values.append(scala_literal(segment))
    return Call("List", tuple(values))


def query_value_text(op: dict, query: dict, element_schema: dict) -> str:
    """The wire text of one bound `value` of a query parameter: an enum's queryValue, else its text."""
    if query_enum(op["operationId"], query["name"]) is not None:
        return "value.queryValue"
    return text_of("value", argument_type({"schema": element_schema}))


def query_entry(op: dict, query: dict) -> str:
    """One query parameter as an Option[(key, value)]."""
    name = identifier(query["name"])
    key = scala_literal(query["name"])
    if query.get("required") and query_enum(op["operationId"], query["name"]) is None:
        return f"Some(({key}, {text_of(name, argument_type(query))}))"
    return f"{name}.map(value => ({key}, {query_value_text(op, query, query)}))"


def query_array(op: dict, query: dict) -> str:
    """One multi-valued query parameter as a List[(key, value)], one pair per element."""
    check_query_collection_format(op, query)
    name = identifier(query["name"])
    field = query_value_text(op, query, query.get("items", {}))
    return f"{name}.toList.flatMap(_.map(value => ({scala_literal(query['name'])}, {field})))"


def query_expr(op: dict) -> object:
    """The query list, keeping parameter order: runs of scalars are flattened once, arrays appended."""
    segments: list[object] = []
    scalars: list[str] = []
    for query in parameters(op)[1]:
        if query.get("type") == "array":
            if scalars:
                segments.append(Call("List", tuple(scalars), ".flatten"))
                scalars = []
            segments.append(query_array(op, query))
        else:
            scalars.append(query_entry(op, query))
    if scalars:
        segments.append(Call("List", tuple(scalars), ".flatten"))
    if not segments:
        return "Nil"
    return segments[0] if len(segments) == 1 else Call("List.concat", tuple(segments))


def accept_expr(op: dict) -> str:
    produces = op.get("produces", [])
    return override(op, "accept") or (
        "Accept.Html" if produces == ["text/html"]
        else "Accept.TextPlain" if produces == ["text/plain"]
        else "Accept.Json"
    )


def request_method(path: str, op: dict) -> str:
    method_name = identifier(op["operationId"])
    params = ("config: GiteaConfig", *(arg.declared() for arg in args_for(op)))
    result = success(op)
    signature = Call(f"def {method_name}", params, f": GiteaRequest[{result.scala_type}] =", step=4)
    endpoint_ref = f"GeneratedEndpoints.{identifier(op.get(COMPANION_OF, op['operationId']))}"
    if override(op, "binary"):
        call = Call("GiteaRequests.binaryFromContract", ("config", endpoint_ref, path_expr(path, op), query_expr(op)))
    else:
        call = Call(
            "GiteaRequests.fromContract",
            (
                "config", endpoint_ref, path_expr(path, op), query_expr(op), body_expr(op), result.decoder,
                *media_args(op),
            ),
        )
    return f"  {render(signature, 2)}\n    {render(call, 4)}\n"


def body_expr(op: dict) -> str:
    if parameters(op)[2] is None:
        return "None"
    return "Some(body)" if override(op, "raw_body", False) else "Some(body.toJson)"


def media_args(op: dict) -> tuple[str, ...]:
    """Named content-type and accept arguments, omitted where fromContract's JSON defaults apply."""
    content_type = "contentType = MediaType.TextPlain" if override(op, "raw_body", False) else None
    accept = accept_expr(op)
    return tuple(arg for arg in (content_type, None if accept == "Accept.Json" else f"accept = {accept}") if arg)


def check_method(op: dict, method: str) -> None:
    assert method in SUPPORTED_METHODS, f"{op['operationId']}: unsupported HTTP method {method}"


def endpoint(path: str, method: str, op: dict) -> str:
    check_method(op, method)
    name = identifier(op["operationId"])
    declared = tuple(
        Call(
            "GiteaParameter",
            (scala_literal(p["name"]), scala_literal(p["in"]), f'required = {str(p.get("required", False)).lower()}'),
        )
        for p in op.get("parameters", [])
    )
    _, response = success_responses(op)[0]
    label = response_label(response).replace("\n", " ")
    value = Call(
        f"val {name}: GiteaEndpoint = GiteaEndpoint",
        tuple(scala_literal(text) for text in (method, path, op["operationId"]))
        + (Call("List", declared), scala_literal(label)),
    )
    return f"  {render(value, 2)}\n"


def grouped(operations: Iterable[tuple[str, str, dict]]) -> dict[str, list[tuple[str, str, dict]]]:
    """Operations keyed by client namespace group, keeping spec order within and across groups."""
    groups: dict[str, list[tuple[str, str, dict]]] = {}
    for path, method, op in operations:
        groups.setdefault(group_for(path), []).append((path, method, op))
    return groups


def operation_groups() -> dict[str, list[tuple[str, str, dict]]]:
    return grouped(generated_operations())


def generated_operations() -> tuple[tuple[str, str, dict], ...]:
    """Every operation the generator emits a method for: the spec-owned ones, then their companions."""
    return (*remaining_operations(), *companion_operations())


def check_runner_token_companions() -> None:
    """Fails when a RUNNER_TOKEN_COMPANIONS entry names an operation the generator does not own."""
    owned = {operation["operationId"] for _, _, operation in remaining_operations()}
    missing = sorted(set(RUNNER_TOKEN_COMPANIONS) - owned)
    assert not missing, f"RUNNER_TOKEN_COMPANIONS names operations the generator does not own: {missing}"


@cache
def companion_operations() -> tuple[tuple[str, str, dict], ...]:
    """A token-returning companion of each RUNNER_TOKEN_COMPANIONS operation, sharing its route and endpoint."""
    check_runner_token_companions()
    owned = {operation["operationId"]: (path, method, operation) for path, method, operation in remaining_operations()}
    companions = []
    for operation_id, companion_id in RUNNER_TOKEN_COMPANIONS.items():
        path, method, operation = owned[operation_id]
        failures = {
            status: response for status, response in operation["responses"].items() if not status.startswith("2")
        }
        companion = {
            **operation,
            "operationId": companion_id,
            COMPANION_OF: operation_id,
            "summary": f"{operation['summary']}, returning the token",
            "responses": {
                "200": {
                    "description": "RunnerRegistrationToken",
                    "schema": {"$ref": "#/definitions/RunnerRegistrationToken"},
                },
                **failures,
            },
        }
        companions.append((path, method, companion))
    return tuple(companions)


def documented_operations() -> list[tuple[str, str, dict]]:
    """Generated operations followed by the hand-written exceptional ones, as the docs and audit list them."""
    exceptional = [
        (path, method, operation)
        for path, method, operation in spec_operations()
        if operation["operationId"] in EXCEPTIONAL_OPERATIONS
    ]
    return [*remaining_operations(), *exceptional]


def scaladoc(method: str, path: str, op: dict) -> str:
    summary = doc_text(op.get("summary", "")).rstrip(".")
    lead = f"{summary}. " if summary else ""
    notes = "".join((
        optional_result_note(op),
        runner_token_companion_note(op),
        no_content_check_note(method, op),
        override_doc_note(op),
    ))
    return doc_comment(f"{lead}`{method} {path}`.{notes}", 2, param_tags(op))


def runner_token_companion_note(op: dict) -> str:
    companion = RUNNER_TOKEN_COMPANIONS.get(op["operationId"])
    if companion is None:
        return ""
    return f" Discards the response body; prefer [[{companion}]] to read the token."


def no_content_check_note(method: str, op: dict) -> str:
    if method != "GET" or success(op).scala_type != "Unit":
        return ""
    responses = op.get("responses", {})
    if "204" in responses and "404" in responses:
        return " Succeeds with `()` on 204 and fails with `GiteaError.NotFound` on 404."
    return ""


def override_doc_note(op: dict) -> str:
    if op["operationId"] == "repoCompareDiff":
        return " Returns `Left` (`contract.Compare`) when `output` is `None`, or `Right` (raw diff/patch) when set."
    return ""


def param_tags(op: dict) -> tuple[str, ...]:
    """`@param` tags for the documented parameters, ordered as args_for declares them and named unquoted."""
    documented = ordered_parameters(op, naming=camel_name)
    return tuple(f"@param {name} {doc}" for name, p in documented if (doc := property_doc(p)))


def optional_result_note(op: dict) -> str:
    """For an `Option[...]` result, which statuses give `None` and which `Some`; empty otherwise."""
    if success(op).present_type is None:
        return ""
    typed = [(status, success_schema(response)) for status, response in success_responses(op)]
    absent = " or ".join(str(status) for status, schema in typed if schema is None)
    present = " or ".join(str(status) for status, schema in typed if schema is not None)
    return f" `None` when the server answers {absent} with no body; `Some` for {present}."


def extending_api(group: str) -> str | None:
    """The hand-written `{group}Api` trait extending `{group}Operations`; None when the client serves it directly."""
    api_file = CLIENT / "api" / f"{group}Api.scala"
    extends = api_file.is_file() and re.search(rf"\btrait {group}Api extends {group}Operations\b", api_file.read_text())
    return f"{group}Api" if extends else None


def operations_scaladoc(group: str, has_chunk: bool) -> str:
    """Scaladoc of a generated {group}Operations trait: where the client exposes it, then the shared run policy."""
    accessor = f"`client.{client_accessor(group)}`"
    api = extending_api(group)
    lead = (
        f"Generated Gitea {group} operations, also reached through {accessor}, whose `{api}` extends this trait."
        if api is not None
        else f"Generated Gitea {group} operations, served as {accessor}."
    )
    run_policy = (
        "Every effect is lazy: nothing is sent until it is run. It fails with `GiteaError` on a non-success status, "
        "on a transport failure or timeout, and on a body that does not decode. A GET or HEAD that fails with a "
        "retryable error is retried up to `GiteaConfig.maxRetries` times; see "
        "[[io.worxbend.gitea4s.http.GiteaRequest.retryable]] for that set: a transient transport failure, a 429, or "
        "a 500/502/503/504. Other methods are sent once. An idempotent write opts in by taking its request from "
        f"`Generated{group}Requests`, calling `copy(retryable = true)` and running it with "
        "[[io.worxbend.gitea4s.http.GiteaRequestRunner]]: `GiteaRequestRunner.fromConfig(config, backend).send(...)`. "
        "Interrupting the effect interrupts the call and any pending retry; it is not reported as a `GiteaError`."
    )
    paging = (
        "Methods returning `Chunk` issue one request and return that single response; they do not follow further "
        "pages, even when they take `page` and `limit`."
    )
    policy = (
        "Implement this trait for test doubles only; see the implementation policy in "
        "[[io.worxbend.gitea4s.GiteaClient]]."
    )
    paragraphs = (lead, run_policy, paging, policy) if has_chunk else (lead, run_policy, policy)
    return doc_comment("\n\n".join(paragraphs), 0)


def requests_scaladoc(group: str) -> str:
    """Scaladoc of a Generated{group}Requests object."""
    return doc_comment(
        f"Request builders for the generated {group} operations. Each method returns a lazy, immutable "
        f"`GiteaRequest` that sends nothing by itself; the client facades run it through the executor.",
        0,
    )


def zio_import(source: str) -> str:
    """The zio import line, naming Chunk only where the source uses it (keeps -Wunused:all clean)."""
    return "import zio.{Chunk, IO}\n" if uses_type(source, "Chunk") else "import zio.IO\n"


GENERATED_ENDPOINTS_DOC = (
    "Contract metadata of every generated Gitea operation, one `GiteaEndpoint` per spec operation the generator "
    "owns. Every hand-written operation, including the exceptional artifact download and attachment uploads, is "
    "catalogued in `GiteaEndpoints` instead; the generator skips any operation id declared there."
)
GENERATED_ENDPOINTS_ALL_DOC = (
    "Every generated spec operation, in spec order. It excludes every hand-written operation catalogued in "
    "`GiteaEndpoints`, including the exceptional artifact download and attachment uploads."
)


def check_operation_groups() -> None:
    """Fails when the generated operation groups differ from the groups wired into GiteaClient."""
    groups = set(operation_groups())
    assert groups == CLIENT_NAMESPACES, (
        f"generated operation groups {sorted(groups)} differ from the wired {sorted(CLIENT_NAMESPACES)}; wire a new "
        "group into api/*.scala, internal/Sttp*Api.scala, GeneratedResourceApis.scala and GiteaClient/SttpGiteaClient"
    )


def check_operation_count() -> None:
    """Fails when the generator owns a different number of operations than EXPECTED_GENERATED_OPERATIONS."""
    count = len(remaining_operations())
    assert count == EXPECTED_GENERATED_OPERATIONS, (
        f"expected {EXPECTED_GENERATED_OPERATIONS} generated operations, found {count}"
    )


def check_exceptional_signatures() -> None:
    """Fails when a documented EXCEPTIONAL_OPERATIONS method is not declared in its group's hand-written api."""
    for operation_id, signature in EXCEPTIONAL_OPERATIONS.items():
        _, path = operation_route(operation_id)
        api_file = CLIENT / "api" / f"{group_for(path)}Api.scala"
        method_name = signature.split("(", 1)[0]
        assert f"def {method_name}(" in api_file.read_text(), (
            f"{operation_id}: {api_file.name} declares no `def {method_name}(` (see EXCEPTIONAL_OPERATIONS)"
        )


def generate_operations() -> None:
    operations = remaining_operations()
    http = CLIENT / "http"
    metadata = "package io.worxbend.gitea4s.http\n\n" + doc_comment(GENERATED_ENDPOINTS_DOC, 0)
    metadata += "object GeneratedEndpoints:\n"
    metadata += "\n".join(endpoint(p, m, o) for p, m, o in operations)
    metadata += "\n" + doc_comment(GENERATED_ENDPOINTS_ALL_DOC, 2)
    metadata += "  val all: List[GiteaEndpoint] = List(\n" + ",\n".join(
        f"    {identifier(o['operationId'])}" for _, _, o in operations
    ) + "\n  )\n"
    (http / "GeneratedEndpoints.scala").write_text(metadata)
    api_dir = CLIENT / "api/generated"
    live_dir = CLIENT / "internal/generated"
    api_dir.mkdir(parents=True, exist_ok=True)
    live_dir.mkdir(parents=True, exist_ok=True)
    for group, entries in operation_groups().items():
        (http / f"Generated{group}Requests.scala").write_text(requests_source(group, entries))
        (api_dir / f"{group}Operations.scala").write_text(operations_trait_source(group, entries))
        (live_dir / f"Live{group}Operations.scala").write_text(live_trait_source(group, entries))


def check_query_enums_complete() -> None:
    """Fails naming every enum-valued query parameter of a generated operation that QUERY_ENUMS does not type."""
    missing = sorted(
        (operation["operationId"], p["name"])
        for _, _, operation in remaining_operations()
        for p in operation.get("parameters", ())
        if p["in"] == "query" and allowed_values(p) and query_enum(operation["operationId"], p["name"]) is None
    )
    assert not missing, f"enum-valued query parameters missing from QUERY_ENUMS: {missing}"


def selector_import(prefix: str, names: list[str]) -> str:
    """An import line for `names` under `prefix`: nothing when empty, braces only for several names."""
    if not names:
        return ""
    selector = names[0] if len(names) == 1 else f"{{{', '.join(names)}}}"
    return f"import {prefix}.{selector}\n"


def used_names(source: str, candidates: tuple[str, ...]) -> list[str]:
    """The candidate simple names the source mentions, sorted as import selectors are."""
    return sorted(name for name in candidates if uses_type(source, name))


def requests_source(group: str, entries: list[tuple[str, str, dict]]) -> str:
    methods = "\n".join(request_method(p, o) for p, _, o in entries)
    gitea = used_names(methods, ("Accept", "GiteaConfig"))
    sttp_model = used_names(methods, ("MediaType", "StatusCode"))
    chunk = "import zio.Chunk\n" if uses_type(methods, "Chunk") else ""
    return (
        "package io.worxbend.gitea4s.http\n\n"
        f"{java_imports(methods)}"
        f"{selector_import('io.worxbend.gitea4s', gitea)}"
        f"import {CONTRACT_MODEL_PACKAGE}\n"
        f"{selector_import('sttp.model', sttp_model)}"
        f"{chunk}"
        "import zio.json.*\n"
        f"{type_imports(methods, 'zio.')}\n"
        f"{requests_scaladoc(group)}"
        f"object Generated{group}Requests:\n"
    ) + methods


def operation_signature(op: dict, prefix: str, argument: Callable[[Arg], str], suffix: str) -> Call:
    """`prefix name(args): IO[GiteaError, Result]suffix` for one generated operation."""
    result_type = success(op).scala_type
    return Call(
        f"{prefix} {identifier(op['operationId'])}",
        tuple(argument(arg) for arg in args_for(op)),
        f": IO[GiteaError, {result_type}]{suffix}",
        step=4,
    )


def operations_trait_source(group: str, entries: list[tuple[str, str, dict]]) -> str:
    decls = [
        scaladoc(method, path, op) + f"  {render(operation_signature(op, 'def', Arg.declared, ''), 2)}\n"
        for path, method, op in entries
    ]
    methods = "\n".join(decls)
    return (
        "package io.worxbend.gitea4s.api.generated\n\n"
        f"{java_imports(methods)}"
        "import io.worxbend.gitea4s.error.GiteaError\n"
        f"import {CONTRACT_MODEL_PACKAGE}\n"
        f"{zio_import(methods)}"
        f"{type_imports(methods, 'zio.')}\n"
        f"{operations_scaladoc(group, uses_type(methods, 'Chunk'))}"
        f"trait {group}Operations:\n"
    ) + methods


def live_trait_source(group: str, entries: list[tuple[str, str, dict]]) -> str:
    methods = []
    for _, _, op in entries:
        name = identifier(op["operationId"])
        signature = operation_signature(op, "override def", Arg.bare, " =")
        # Named arguments: a trait/builder parameter mismatch fails to compile instead of shifting values.
        forwarded = (f"{arg.name} = {arg.name}" for arg in args_for(op))
        send = Call("executor.send", (Call(f"Generated{group}Requests.{name}", ("config", *forwarded)),))
        methods.append(f"  {render(signature, 2)}\n    {render(send, 4)}\n")
    body = "\n".join(methods)
    return (
        "package io.worxbend.gitea4s.internal.generated\n\n"
        f"{java_imports(body)}"
        "import io.worxbend.gitea4s.GiteaConfig\n"
        f"import io.worxbend.gitea4s.api.generated.{group}Operations\n"
        "import io.worxbend.gitea4s.error.GiteaError\n"
        f"import io.worxbend.gitea4s.http.Generated{group}Requests\n"
        "import io.worxbend.gitea4s.internal.GiteaRequestExecutor\n"
        f"import {CONTRACT_MODEL_PACKAGE}\n"
        f"{zio_import(body)}"
        f"{type_imports(body, 'zio.')}\n"
        f"private[gitea4s] trait Live{group}Operations extends {group}Operations:\n"
        "  protected def config: GiteaConfig\n"
        "  protected def executor: GiteaRequestExecutor\n\n"
    ) + body


def sample_argument(operation_id: str, parameter: dict) -> tuple[str, list[str]]:
    """A path or query parameter's wire-spec sample: the Scala literal passed (before any `Some`) and
    the values it puts on the wire, in order."""
    enum_name = query_enum(operation_id, parameter["name"])
    if enum_name is not None:
        value = allowed_values(parameter)[0]
        case = f"contract.{enum_name}.{enum_case_name(value)}"
        return (f"List({case})" if parameter.get("type") == "array" else case), [value]
    schema = parameter.get("schema", parameter)
    kind = schema.get("type")
    if kind == "array":
        return 'List("one", "two")', ["one", "two"]
    if kind == "boolean":
        return "true", ["true"]
    if kind == "integer":
        return ("11L" if schema.get("format") in ("int64", "uint64") else "11"), ["11"]
    if schema.get("format") == "date-time":
        return f'java.time.Instant.parse("{SAMPLE_INSTANT}")', [SAMPLE_INSTANT]
    if parameter["in"] == "path":
        return '"space name"', ["space name"]
    return '"example"', ["example"]


def test_argument(parameter: dict, operation_id: str) -> str:
    """The sample Scala literal a wire case passes for one parameter, before any `Some`."""
    if parameter["in"] == "body":
        value = sample_value(parameter.get("schema", parameter))
        tpe = argument_type(parameter)
        if tpe == "String":
            return json.dumps(value)
        return f"fixture[{tpe}]({scala_string(value)})"
    literal, _ = sample_argument(operation_id, parameter)
    return literal


def success_fixture(op: dict, responses: list[tuple[int, dict]]) -> tuple[int, str]:
    """The success status the wire spec answers with, and the body it sends."""
    success_with_schema = [(code, success_schema(r)) for code, r in responses if success_schema(r) is not None]
    if success_with_schema:
        code, schema = success_with_schema[0]
        sample = sample_value(schema)
        fixture = sample if schema.get("type") == "string" else json.dumps(sample, separators=(",", ":"))
    else:
        code, fixture = responses[0][0], ""
    return code, override(op, "fixture", fixture)


def expected_query(op: dict) -> list[tuple[str, str]]:
    expected = []
    for query in parameters(op)[1]:
        check_query_collection_format(op, query)
        _, values = sample_argument(op["operationId"], query)
        expected.extend((query["name"], value) for value in values)
    return expected


# The Accept header each Accept expression sends; Accept.Json is the default and is not asserted.
EXPECTED_ACCEPT_HEADERS = {"Accept.Html": "text/html", "Accept.TextPlain": "text/plain"}


def expected_accept(op: dict) -> str | None:
    """The Accept header the wire spec expects, or None for the JSON default."""
    return override(op, "expected_accept") or EXPECTED_ACCEPT_HEADERS.get(accept_expr(op))


def wire_argument(op: dict, parameter: dict, arg: Arg) -> str:
    """One sample argument, wrapped in `Some` where the API declares it with a `None` default."""
    literal = test_argument(parameter, op["operationId"])
    return f"Some({literal})" if arg.default is not None else literal


def wire_arguments(op: dict) -> str:
    """The sample arguments a wire case passes, in args_for order."""
    return ", ".join(
        wire_argument(op, parameter, arg)
        for (_, parameter), arg in zip(ordered_parameters(op), args_for(op), strict=True)
    )


def expected_uri(path: str, op: dict) -> str:
    """The request URI, query excluded, that the sample path arguments produce."""
    by_name = {p["name"]: p for p in parameters(op)[0]}
    expected_path = re.sub(
        r"\{([^}]+)\}",
        lambda match: "11" if by_name[match.group(1)].get("type") == "integer" else "space%20name",
        path,
    )
    return f"https://gitea.example/root/api/v1{expected_path}"


def binary_wire_case(op: dict, build: str, uri: str) -> str:
    """A wire case for a raw-bytes download: GET, octet-stream Accept, and the bytes returned unchanged."""
    return spec_case(op["operationId"], [
        build,
        "val request = built.request",
        "val bytes = Array[Byte](0, 1, -1, 80)",
        "val backend = BackendStub.synchronous.whenAnyRequest.thenRespond(ResponseStub.adjust(bytes))",
        "val decoded = built.decode(request.send(backend))",
        f'assertTrue(request.method == sttp.model.Method.GET, request.uri.toString == "{uri}",',
        '  request.header("Accept").contains("application/octet-stream"), decoded == Right(Chunk.fromArray(bytes)), built.retryable)',
    ])


def status_assertions(op: dict, code: int, success_schemas: dict[int, dict | None]) -> list[str]:
    """The decode at the fixture status, every failure status against toError, then every other 2xx."""
    failures = [int(status) for status in op["responses"] if not status.startswith("2") and int(status) != 404]
    failure_statuses = ["StatusCode.NotFound", *(f"StatusCode({status})" for status in failures)]
    assertions = [
        f"decoded == {expected_decoded(op, success_schemas[code], 'body')}",
        *(failure_assertion(status) for status in failure_statuses),
    ]
    for status, schema in success_schemas.items():
        if status == code:
            continue
        body_for_status = json.dumps("" if schema is None else json.dumps(sample_value(schema), separators=(",", ":")))
        assertions.append(
            f"decodeAt(built, {body_for_status}, StatusCode({status})) == "
            f"{expected_decoded(op, schema, body_for_status)}"
        )
    return assertions


def accept_assertions(op: dict) -> list[str]:
    accept = expected_accept(op)
    return [] if accept is None else [f'request.header("Accept").contains("{accept}")']


def body_assertions(op: dict) -> list[str]:
    """The Content-Type and body the request sends: raw text, JSON compared structurally, or no body."""
    body = parameters(op)[2]
    if body is None:
        return ["request.body == NoBody"]
    if override(op, "raw_body"):
        return [
            'request.header("Content-Type").exists(_.startsWith("text/plain"))',
            f"stringBody(request) == {json.dumps(sample_value(body['schema']))}",
        ]
    body_value = json.dumps(sample_value(body.get("schema", {})), separators=(",", ":"))
    return [
        'request.header("Content-Type").exists(_.startsWith("application/json"))',
        f"stringBody(request).fromJson[zio.json.ast.Json] == {json.dumps(body_value)}.fromJson[zio.json.ast.Json]",
    ]


def wire_case(path: str, method: str, op: dict) -> str:
    """One wire spec case: build the request from sample arguments, then check what it sends and decodes."""
    args_text = wire_arguments(op)
    builder = f"Generated{group_for(path)}Requests.{identifier(op['operationId'])}"
    build = f'val built = {builder}(config{", " if args_text else ""}{args_text})'
    uri = expected_uri(path, op)
    if override(op, "binary"):
        return binary_wire_case(op, build, uri)
    responses = success_responses(op)
    code, fixture = success_fixture(op, responses)
    success_schemas = {status: success_schema(response) for status, response in responses}
    query_pairs = ", ".join(f"({scala_literal(key)}, {scala_literal(value)})" for key, value in expected_query(op))
    assertions = [
        f"request.method == sttp.model.Method.{method}",
        f'request.uri.copy(querySegments = Nil).toString == "{uri}"',
        'request.header("Authorization").contains("token secret")',
        f'built.retryable == {str(method == "GET").lower()}',
        *status_assertions(op, code, success_schemas),
        f"request.uri.paramsSeq == Seq({query_pairs})",
        *accept_assertions(op),
        *body_assertions(op),
    ]
    return spec_case(op["operationId"], [
        build,
        "val request = built.request",
        f"val body = {json.dumps(fixture)}",
        f"val decoded = decodeAt(built, body, StatusCode({code}))",
        render(Call("assertTrue", tuple(assertions)), 8),
    ])


def failure_assertion(status: str) -> str:
    """Compares what a request decodes from an error status with GiteaResponseMapper.toError, so both sides print."""
    return f"decodedFailure(built, {status}) == mappedFailure(built, {status})"


def expected_decoded(op: dict, schema: dict | None, body: str) -> str:
    """The decode result for a success response whose body is the Scala expression `body`."""
    forced = override(op, "expected")
    if forced is not None:
        return forced
    result = success(op)
    if result.scala_type == "Unit":
        return "Right(())"
    if result.scala_type == "String":
        return f"Right({body})"
    if result.present_type is not None:
        return "Right(None)" if schema is None else f"Right(Some(fixture[{result.present_type}]({body})))"
    return f"Right(fixture[{result.scala_type}]({body}))"


# Operations per generated wire spec file, keeping each file small enough to compile and review quickly.
WIRE_CASES_PER_SPEC = 30
# Spec operations minus the hand-written ones; a change means the spec or the hand-written catalog moved.
EXPECTED_GENERATED_OPERATIONS = 308
WIRE_SPEC_DIR = ROOT / "client/test/src/io/worxbend/gitea4s/http/contract"


def wire_spec_chunks() -> list[tuple[str, tuple[tuple[str, str, dict], ...]]]:
    """Generated operations split into wire spec files, each paired with its spec object name."""
    entries = generated_operations()
    chunks = [entries[start:start + WIRE_CASES_PER_SPEC] for start in range(0, len(entries), WIRE_CASES_PER_SPEC)]
    return [(f"GeneratedWire{number:02d}Spec", chunk) for number, chunk in enumerate(chunks)]


def generate_wire_tests() -> None:
    WIRE_SPEC_DIR.mkdir(parents=True, exist_ok=True)
    for name, chunk in wire_spec_chunks():
        cases = [wire_case(p, m, o) for p, m, o in chunk]
        joined = ",\n".join(cases)
        fixture_helper = (
            "  private def fixture[A: JsonDecoder](json: String): A =\n"
            '    json.fromJson[A].fold(message => throw AssertionError(s"fixture does not decode: $message"), identity)\n\n'
            if "fixture[" in joined else ""
        )
        chunk_import = ("zio.Chunk",) if re.search(r"\bChunk\b", joined) else ()
        stub_import = ("sttp.client4.testing.{BackendStub, ResponseStub}",) if "BackendStub" in joined else ()
        imports = (
            "io.worxbend.gitea4s.error.GiteaError",
            "io.worxbend.gitea4s.http.*",
            "io.worxbend.gitea4s.http.HttpSpecFixtures.*",
            CONTRACT_MODEL_PACKAGE,
            "sttp.client4.*",
            *stub_import,
            "sttp.model.StatusCode",
            *chunk_import,
            "zio.json.*",
            "zio.test.*",
        )
        members = (
            "  /** A non-empty error payload, so a decoder that dropped the body on an error status would fail. */\n"
            '  private val errorBody = """{"message":"wire failure"}"""\n\n'
            "  private def decodeAt[A](built: GiteaRequest[A], body: String, status: StatusCode): Either[GiteaError, A] =\n"
            "    built.decode(built.request.send(respond(body, status)))\n\n"
            "  /** What `built` decodes from an `errorBody` response with `status`. */\n"
            "  private def decodedFailure(built: GiteaRequest[?], status: StatusCode): Either[GiteaError, Any] =\n"
            "    decodeAt(built, errorBody, status)\n\n"
            "  /** What `GiteaResponseMapper.toError` makes of that same response. */\n"
            "  private def mappedFailure(built: GiteaRequest[?], status: StatusCode): Either[GiteaError, Any] =\n"
            "    val response = built.request.send(respond(errorBody, status))\n"
            "    // The body type is abstract here; restating the body gives toError its Response[String].\n"
            "    Left(GiteaResponseMapper.toError(response.copy(body = errorBody)))\n\n"
            + fixture_helper
        )
        wire_spec = SpecFile("io.worxbend.gitea4s.http.contract", imports, name, "generated contract wire requests", members)
        (WIRE_SPEC_DIR / f"{name}.scala").write_text(wire_spec.source(cases))


def response_label(response: dict) -> str:
    if "$ref" in response:
        return response["$ref"]
    schema = response.get("schema", {})
    if "type" in schema:
        return "type:" + schema["type"]
    if "$ref" in schema:
        return schema["$ref"]
    return "description: " + next(iter(response.get("description", "").splitlines()), "")


AUDIT_EXPECTATIONS_FILE = "GeneratedAuditExpectations.scala"


def generate_audit_expectations() -> None:
    operations = documented_operations()
    entries = []
    for _, _, op in operations:
        labels = ", ".join(
            f"({json.dumps(status)}, {json.dumps(response_label(response))})"
            for status, response in op["responses"].items()
        )
        entries.append(f'    {json.dumps(op["operationId"])} -> List({labels})')
    source = (
        "package io.worxbend.gitea4s.http.contract\n\n"
        "object GeneratedAuditExpectations:\n"
        "  val responseLabels: Map[String, List[(String, String)]] = Map(\n"
        + ",\n".join(entries) + "\n  )\n"
    )
    (WIRE_SPEC_DIR / AUDIT_EXPECTATIONS_FILE).write_text(source)


def render_type(schema: dict) -> str:
    if "$ref" in schema:
        return "`contract." + ref_name(schema) + "`"
    if schema.get("type") == "array":
        return "list of " + render_type(schema.get("items", {}))
    if schema.get("type") == "object":
        additional = schema.get("additionalProperties")
        if isinstance(additional, dict):
            return "map of " + render_type(additional)
        if additional is True:
            return "map of unspecified JSON value"
    if schema.get("format") == "date-time":
        return "timestamp"
    return schema.get("type", "unspecified JSON value")


def generate_operation_docs() -> None:
    operations = [*documented_operations(), *companion_operations()]
    text = [
        f"# Gitea {SPEC_VERSION} operation reference",
        "",
        f"This page covers the {len(operations)} operations added after the initial handwritten client surface.",
        "Every method is available on the ordinary `GiteaClient` namespace named below.",
        f"The wire models live in `{CONTRACT_MODEL_PACKAGE}`; see [contract models](contract-models.md).",
        "Path arguments are escaped as individual segments. Optional query arguments default to `None`.",
        "Mutating requests are not automatically retried. Multipart uploads require `AttachmentUpload`.",
        "",
    ]
    for group, entries in grouped(operations).items():
        text.extend([f"## {group}", ""])
        for path, method, op in entries:
            text += operation_doc_lines(group, path, method, op)
    (ROOT / "docs/contract-operations.md").write_text("\n".join(text))


def documented_signature(op: dict) -> str:
    """The method signature the docs list: the hand-written one for an exceptional operation, else the generated."""
    op_id = op["operationId"]
    if op_id in EXCEPTIONAL_OPERATIONS:
        return EXCEPTIONAL_OPERATIONS[op_id]
    params = ", ".join(arg.declared() for arg in args_for(op))
    return f"{identifier(op_id)}({params}): IO[GiteaError, {success(op).scala_type}]"


def operation_doc_lines(group: str, path: str, method: str, op: dict) -> list[str]:
    """The contract-operations.md section of one operation: its call, parameters and responses."""
    lines = [
        f"### `{op['operationId']}`",
        "",
        f"**{method} `{path}`** — ``client.{client_accessor(group)}.{documented_signature(op)}``",
        "",
    ]
    for p in op.get("parameters", []):
        description = p.get("description", "").strip().replace("\n", " ")
        required = "required" if p.get("required") else "optional"
        shape = render_type(p.get("schema", p))
        lines.append(f"- `{p['name']}` ({p['in']}, {required}, {shape})" + (f": {description}" if description else ""))
    for status, response in op["responses"].items():
        lines.append(f"- HTTP {status}: `{response_label(response)}`")
    lines.append("")
    return lines


def generate_model_docs() -> None:
    model_lines = [
        f"# Gitea {SPEC_VERSION} wire models", "",
        f"Generated Scala models for every schema definition in `{SPEC_FILE}`.",
        "Fields whose Scala name differs from the wire name carry `@jsonField`; absent optional fields remain `None`.",
        "Schema fields without a declared type use `zio.json.ast.Json` rather than guessing a shape.",
        "",
    ]
    for name, definition in DEFINITIONS.items():
        model_lines += model_doc_lines(name, definition)
    (ROOT / "docs/contract-models.md").write_text("\n".join(model_lines))


def model_doc_lines(name: str, definition: dict) -> list[str]:
    """The contract-models.md section of one definition: its fields, or the wrapped value type."""
    heading = [f"## `{name}`", ""]
    if not is_record(definition):
        return [*heading, f"Value: {render_type(definition)}.", ""]
    required = required_fields(definition)
    fields = []
    for field, shape in definition["properties"].items():
        presence = "required" if field in required else "optional"
        fields.append(f"- `{field}` — {render_type(shape)} ({presence})")
    return [*heading, *fields, ""]


def check_shadowed_imports() -> None:
    """Fails when a contract definition shares its name with a type scala_type imports."""
    shadowing = set(IMPORTED_TYPES) & set(DEFINITIONS)
    assert not shadowing, f"contract definitions shadow imported types: {sorted(shadowing)}"


def check_operation(path: str, method: str, operation: dict) -> None:
    """Every per-operation check the emitters would otherwise trip over midway through writing files."""
    check_generated_parameters(operation)
    check_argument_names(operation)
    for query in parameters(operation)[1]:
        check_query_collection_format(operation, query)
    check_method(operation, method)
    check_path_template(operation, path)
    success(operation)


def validate() -> None:
    """Every whole-contract check, run before any file is written so a failure leaves the tree untouched."""
    check_redaction_lists()
    check_shadowed_imports()
    for name, schema in DEFINITIONS.items():
        check_model_fields(name, schema)
    check_operation_groups()
    check_query_enums_complete()
    check_operation_count()
    check_runner_token_companions()
    for path, method, operation in generated_operations():
        check_operation(path, method, operation)
    check_exceptional_signatures()
    check_generated_dirs()


if __name__ == "__main__":
    validate()
    generate_models()
    generate_query_enums()
    generate_model_tests()
    generate_operations()
    generate_wire_tests()
    generate_audit_expectations()
    generate_operation_docs()
    generate_model_docs()
